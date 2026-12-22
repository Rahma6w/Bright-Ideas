package com.ideaworkshop.auth.account;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
import java.util.Date;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Parcours complet de la suppression de son propre compte, avec la vraie base de test. */
@SpringBootTest
@AutoConfigureMockMvc
@RecordApplicationEvents
class AccountDeletionFlowTest {

    private static final String PASSWORD = "first-pass-1";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder encoder;
    @Autowired
    private ApplicationEvents events;

    @BeforeEach
    void emptyTestDatabase() {
        mongo.remove(new Query(), "users");
        mongo.remove(new Query(), "password_reset_tokens");
    }

    @Test
    void deletingTheAccountEndsTheSessionAndRemovesEverything() throws Exception {
        String id = createUser("member@example.com");
        insertResetToken(id);
        MockHttpSession session = signIn("member@example.com");
        MockHttpSession otherDevice = signIn("member@example.com");

        delete(session, PASSWORD, "DELETE").andExpect(status().isNoContent());

        assertTrue(session.isInvalid(), "la session qui a demandé la suppression est fermée");
        assertTrue(users.findById(id).isEmpty());
        assertEquals(0, resetTokenCount(id));
        assertEquals(1, events.stream(AccountDeleted.class).filter(e -> e.userId().equals(id)).count());
        // Une autre session du même compte est fermée à sa prochaine requête.
        mvc.perform(get("/api/auth/me").session(otherDevice)).andExpect(status().isUnauthorized());
        login("member@example.com", PASSWORD).andExpect(status().isUnauthorized());
        // L'adresse e-mail est de nouveau disponible.
        mvc.perform(post("/api/auth/register").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fullName\":\"New Member\",\"email\":\"member@example.com\","
                                + "\"password\":\"another-pass-2\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void wrongPasswordOrConfirmationKeepsTheAccountAndTheSession() throws Exception {
        String id = createUser("member@example.com");
        MockHttpSession session = signIn("member@example.com");

        delete(session, "wrong-pass-1", "DELETE")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").value("Incorrect password."));
        delete(session, PASSWORD, "REMOVE")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.confirmation").exists());

        assertTrue(users.findById(id).isPresent());
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isOk());
    }

    @Test
    void routeRequiresASignedInMemberAndTheCsrfToken() throws Exception {
        String id = createUser("member@example.com");
        MockHttpSession session = signIn("member@example.com");

        mvc.perform(post("/api/account/delete").contentType(MediaType.APPLICATION_JSON)
                        .content(body(PASSWORD, "DELETE")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/account/delete").session(session).contentType(MediaType.APPLICATION_JSON)
                        .content(body(PASSWORD, "DELETE")))
                .andExpect(status().isForbidden());
        delete(null, PASSWORD, "DELETE").andExpect(status().isUnauthorized());

        MockHttpSession guest = (MockHttpSession) mvc.perform(post("/api/auth/guest").with(csrf()))
                .andReturn().getRequest().getSession(false);
        delete(guest, PASSWORD, "DELETE").andExpect(status().isForbidden());

        assertTrue(users.findById(id).isPresent());
    }

    @Test
    void administratorAccountCannotBeDeletedThroughThisRoute() throws Exception {
        String id = createUser("admin@example.com");
        mongo.updateFirst(Query.query(Criteria.where("id").is(id)), Update.update("role", Role.ADMIN), User.class);
        MockHttpSession session = signIn("admin@example.com");

        delete(session, PASSWORD, "DELETE").andExpect(status().isConflict());

        assertTrue(users.findById(id).isPresent());
    }

    private String createUser(String email) {
        return users.save(new User("Test Member", email, encoder.encode(PASSWORD))).getId();
    }

    private void insertResetToken(String userId) {
        // Même forme que PasswordResetToken : _id = identifiant du compte (un ObjectId).
        mongo.getCollection("password_reset_tokens").insertOne(new Document("_id", new ObjectId(userId))
                .append("token_hash", "hash-" + userId)
                .append("expires_at", new Date(System.currentTimeMillis() + 600_000))
                .append("created_at", new Date()));
    }

    private long resetTokenCount(String userId) {
        return mongo.getCollection("password_reset_tokens")
                .countDocuments(new Document("_id", new ObjectId(userId)));
    }

    private static String body(String password, String confirmation) {
        return "{\"password\":\"" + password + "\",\"confirmation\":\"" + confirmation + "\"}";
    }

    private ResultActions delete(MockHttpSession session, String password, String confirmation) throws Exception {
        var request = post("/api/account/delete").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body(password, confirmation));
        if (session != null) {
            request.session(session);
        }
        return mvc.perform(request);
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"));
    }

    private MockHttpSession signIn(String email) throws Exception {
        return (MockHttpSession) login(email, PASSWORD).andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }
}
