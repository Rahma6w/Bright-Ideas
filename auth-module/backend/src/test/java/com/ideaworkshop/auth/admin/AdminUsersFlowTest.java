package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ideaworkshop.auth.user.Role;
import com.ideaworkshop.auth.user.User;
import com.ideaworkshop.auth.user.UserRepository;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Parcours complet de l'administration des comptes, avec la vraie base de test. */
@SpringBootTest
@AutoConfigureMockMvc
class AdminUsersFlowTest {

    private static final String PASSWORD = "first-pass-1";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder encoder;

    @BeforeEach
    void emptyTestDatabase() {
        mongo.remove(new Query(), "users");
        mongo.remove(new Query(), "password_reset_tokens");
    }

    @Test
    void onlyAdministratorsReachTheAdministrationRoutes() throws Exception {
        createUser("Member One", "member@example.com", false);
        createUser("Admin One", "admin@example.com", true);

        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());

        MockHttpSession guest = (MockHttpSession) mvc.perform(post("/api/auth/guest").with(csrf()))
                .andReturn().getRequest().getSession(false);
        mvc.perform(get("/api/admin/users").session(guest)).andExpect(status().isForbidden());

        MockHttpSession member = signIn("member@example.com");
        mvc.perform(get("/api/admin/users").session(member)).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/users/anything/suspend").session(member).with(csrf()))
                .andExpect(status().isForbidden());

        MockHttpSession admin = signIn("admin@example.com");
        mvc.perform(get("/api/admin/users").session(admin)).andExpect(status().isOk());
    }

    @Test
    void administratorListsSearchesAndReadsAccounts() throws Exception {
        String memberId = createUser("Jean Dupont", "jean@example.com", false);
        createUser("Marie Curie", "marie@example.com", false);
        createUser("Admin One", "admin@example.com", true);
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(get("/api/admin/users").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(3))
                .andExpect(jsonPath("$.items[0].passwordHash").doesNotExist());

        mvc.perform(get("/api/admin/users").param("query", "jean").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].email").value("jean@example.com"));

        // Les caractères spéciaux sont cherchés tels quels : ce n'est pas une expression régulière.
        mvc.perform(get("/api/admin/users").param("query", ".*").session(admin))
                .andExpect(jsonPath("$.totalItems").value(0));

        mvc.perform(get("/api/admin/users").param("role", "ADMIN").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].email").value("admin@example.com"));
        mvc.perform(get("/api/admin/users").param("role", "MEMBER").session(admin))
                .andExpect(jsonPath("$.totalItems").value(2));

        mvc.perform(get("/api/admin/users/" + memberId).session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Jean Dupont"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        mvc.perform(get("/api/admin/users/000000000000000000000000").session(admin))
                .andExpect(status().isNotFound());
    }

    @Test
    void suspendedAccountLosesItsSessionCannotSignInAndCanBeReactivated() throws Exception {
        String memberId = createUser("Jean Dupont", "jean@example.com", false);
        createUser("Admin One", "admin@example.com", true);
        MockHttpSession admin = signIn("admin@example.com");
        MockHttpSession member = signIn("jean@example.com");
        mvc.perform(get("/api/auth/me").session(member)).andExpect(status().isOk());

        mvc.perform(post("/api/admin/users/" + memberId + "/suspend").session(admin).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUSPENDED"));

        // La session ouverte est fermée à la requête suivante.
        mvc.perform(get("/api/auth/me").session(member)).andExpect(status().isUnauthorized());
        // Bon mot de passe : on explique la suspension. Mauvais mot de passe : rien n'est révélé.
        login("jean@example.com", PASSWORD).andExpect(status().isForbidden());
        login("jean@example.com", "wrong-pass-1").andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users").param("status", "SUSPENDED").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(get("/api/admin/users").param("status", "ACTIVE").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1));

        mvc.perform(post("/api/admin/users/" + memberId + "/reactivate").session(admin).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        login("jean@example.com", PASSWORD).andExpect(status().isOk());
    }

    @Test
    void administratorCannotSuspendHimselfAndWritesNeedTheCsrfToken() throws Exception {
        String adminId = createUser("Admin One", "admin@example.com", true);
        String memberId = createUser("Jean Dupont", "jean@example.com", false);
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(post("/api/admin/users/" + adminId + "/suspend").session(admin).with(csrf()))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/admin/users/" + memberId + "/suspend").session(admin))
                .andExpect(status().isForbidden());
        assertEquals(false, users.findById(memberId).orElseThrow().isSuspended());
    }

    @Test
    void accountsCreatedBeforeTheStatusFieldExistedCountAsActive() throws Exception {
        String memberId = createUser("Old Member", "old@example.com", false);
        // Simule un ancien document : le champ status n'existe pas.
        mongo.updateFirst(Query.query(Criteria.where("id").is(memberId)), new Update().unset("status"), User.class);
        createUser("Admin One", "admin@example.com", true);
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(get("/api/admin/users/" + memberId).session(admin))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        mvc.perform(get("/api/admin/users").param("status", "ACTIVE").session(admin))
                .andExpect(jsonPath("$.totalItems").value(2));
        signIn("old@example.com");
    }

    private String createUser(String name, String email, boolean admin) {
        User user = users.save(new User(name, email, encoder.encode(PASSWORD)));
        if (admin) {
            mongo.updateFirst(Query.query(Criteria.where("id").is(user.getId())),
                    Update.update("role", Role.ADMIN), User.class);
        }
        return user.getId();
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
