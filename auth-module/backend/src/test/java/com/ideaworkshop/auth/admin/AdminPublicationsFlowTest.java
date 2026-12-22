package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import org.springframework.test.web.servlet.MockMvc;

/**
 * Modération des publications avec la vraie base de test.
 * Les publications ci-dessous sont des jeux d'essai créés par le test dans la base de TEST
 * (vidée avant chaque test) : aucune donnée n'est ajoutée à la base de développement.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AdminPublicationsFlowTest {

    private static final String PASSWORD = "first-pass-1";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private MongoTemplate mongo;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder encoder;

    private ObjectId authorId;
    private ObjectId parkBench;
    private ObjectId greenhouse;

    @BeforeEach
    void prepare() {
        mongo.remove(new Query(), "users");
        mongo.getCollection("posts").deleteMany(new Document());

        User author = users.save(new User("Alex Morgan", "alex@example.com", encoder.encode(PASSWORD)));
        authorId = new ObjectId(author.getId());
        User admin = users.save(new User("Admin One", "admin@example.com", encoder.encode(PASSWORD)));
        mongo.updateFirst(Query.query(Criteria.where("id").is(admin.getId())), Update.update("role", Role.ADMIN), User.class);

        parkBench = insert("A park bench that brings people together", "Community", "PUBLIC", authorId, "2026-12-02");
        greenhouse = insert("The greenhouse", "Garden", "PRIVATE", authorId, "2026-12-01");
    }

    private ObjectId insert(String title, String category, String visibility, ObjectId author, String day) {
        ObjectId id = new ObjectId();
        mongo.getCollection("posts").insertOne(new Document("_id", id)
                .append("title", title)
                .append("description", "Details about " + title)
                .append("category", category)
                .append("visibility", visibility)
                .append("author_id", author)
                .append("created_at", Date.from(java.time.Instant.parse(day + "T10:00:00Z")))
                .append("updated_at", Date.from(java.time.Instant.parse(day + "T11:00:00Z"))));
        return id;
    }

    private MockHttpSession signIn(String email) throws Exception {
        return (MockHttpSession) mvc.perform(post("/api/auth/login").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk()).andReturn().getRequest().getSession(false);
    }

    @Test
    void onlyAdministratorsReachThePublicationRoutes() throws Exception {
        mvc.perform(get("/api/admin/publications")).andExpect(status().isUnauthorized());
        MockHttpSession member = signIn("alex@example.com");
        mvc.perform(get("/api/admin/publications").session(member)).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/publications/" + parkBench + "/hide").session(member).with(csrf()))
                .andExpect(status().isForbidden());
        assertFalse(mongo.getCollection("posts").find(new Document("_id", parkBench)).first().containsKey("hidden"));
    }

    @Test
    void administratorListsSearchesAndFiltersPublications() throws Exception {
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(get("/api/admin/publications").session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2))
                .andExpect(jsonPath("$.items[0].title").value("A park bench that brings people together"))
                .andExpect(jsonPath("$.items[0].authorName").value("Alex Morgan"))
                .andExpect(jsonPath("$.items[0].hidden").value(false));
        mvc.perform(get("/api/admin/publications").param("query", "greenhouse").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].category").value("Garden"));
        mvc.perform(get("/api/admin/publications").param("query", ".*").session(admin))
                .andExpect(jsonPath("$.totalItems").value(0));
        mvc.perform(get("/api/admin/publications").param("category", "Community").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(get("/api/admin/publications").param("visibility", "PRIVATE").session(admin))
                .andExpect(jsonPath("$.items[0].title").value("The greenhouse"));
        mvc.perform(get("/api/admin/publications").param("size", "1").session(admin))
                .andExpect(jsonPath("$.totalPages").value(2));
        mvc.perform(get("/api/admin/publications/categories").session(admin))
                .andExpect(jsonPath("$[0]").value("Community"))
                .andExpect(jsonPath("$[1]").value("Garden"));
    }

    @Test
    void detailShowsTheFullPublicationAndUnknownIdsAreNotFound() throws Exception {
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(get("/api/admin/publications/" + greenhouse).session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Details about The greenhouse"))
                .andExpect(jsonPath("$.authorId").value(authorId.toHexString()));
        mvc.perform(get("/api/admin/publications/" + new ObjectId()).session(admin)).andExpect(status().isNotFound());
    }

    @Test
    void hidingAndRestoringKeepsOwnershipAndContent() throws Exception {
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(post("/api/admin/publications/" + parkBench + "/hide").session(admin).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hidden").value(true))
                .andExpect(jsonPath("$.hiddenAt").exists());
        Document hidden = mongo.getCollection("posts").find(new Document("_id", parkBench)).first();
        assertEquals(true, hidden.get("hidden"));
        assertNotNull(hidden.get("hidden_by"));
        // Propriétaire, contenu et dates de l'auteur inchangés.
        assertEquals(authorId, hidden.get("author_id"));
        assertEquals("A park bench that brings people together", hidden.get("title"));
        assertEquals(Date.from(java.time.Instant.parse("2026-12-02T11:00:00Z")), hidden.get("updated_at"));

        mvc.perform(get("/api/admin/publications").param("status", "HIDDEN").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1));
        mvc.perform(get("/api/admin/publications").param("status", "VISIBLE").session(admin))
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].title").value("The greenhouse"));

        mvc.perform(post("/api/admin/publications/" + parkBench + "/restore").session(admin).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hidden").value(false));
        Document restored = mongo.getCollection("posts").find(new Document("_id", parkBench)).first();
        assertEquals(false, restored.get("hidden"));
        assertFalse(restored.containsKey("hidden_at"));
        assertEquals(authorId, restored.get("author_id"));
    }

    @Test
    void moderationNeedsTheCsrfTokenAndAnExistingPublication() throws Exception {
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(post("/api/admin/publications/" + parkBench + "/hide").session(admin))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/publications/" + new ObjectId() + "/hide").session(admin).with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void aPublicationWhoseAuthorAccountWasDeletedStillAppears() throws Exception {
        ObjectId orphan = insert("Orphan idea", "Tech", "PUBLIC", new ObjectId(), "2026-12-03");
        MockHttpSession admin = signIn("admin@example.com");

        mvc.perform(get("/api/admin/publications/" + orphan).session(admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.authorName").doesNotExist());
    }
}
