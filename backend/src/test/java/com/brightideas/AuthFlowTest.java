package com.brightideas;

/* Bright Ideas — Tests unitaires/intégration JUnit (AuthFlowTest). */
import com.brightideas.repository.PostRepository;
import com.brightideas.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Needs a running MongoDB. Run with: MONGODB_TEST_URI=mongodb://localhost:27017/bright_ideas_test mvn test */
@EnabledIfEnvironmentVariable(named = "MONGODB_TEST_URI", matches = ".+")
@SpringBootTest(properties = {"spring.data.mongodb.uri=${MONGODB_TEST_URI}", "app.seed.enabled=false"})
@AutoConfigureMockMvc
class AuthFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired PostRepository posts;
    @Autowired ObjectMapper json;

    @BeforeEach void emptyDatabase() { users.deleteAll(); posts.deleteAll(); }

    @Test void registerSignInAndPublishAnIdea() throws Exception {
        String account = "{\"name\":\"Test Member\",\"username\":\"tester\",\"email\":\"tester@example.test\",\"password\":\"first-pass-1\"}";
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(account))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.user.username").value("tester"))
            .andReturn().getResponse().getContentAsString();
        String bearer = "Bearer " + json.readTree(body).get("token").asText();

        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(account))
            .andExpect(status().isConflict()).andExpect(jsonPath("$.errors.email").exists());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"tester@example.test\",\"password\":\"wrong-pass-1\"}"))
            .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.message").value("Incorrect email or password."));
        mvc.perform(get("/api/auth/me").header("Authorization", bearer)).andExpect(status().isOk());
        mvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());

        String idea = "{\"title\":\"Test idea\",\"description\":\"Words\",\"category\":\"TECH\",\"visibility\":\"PUBLIC\",\"status\":\"ACTIVE\"}";
        mvc.perform(post("/api/posts").contentType(MediaType.APPLICATION_JSON).content(idea)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/posts").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON).content(idea)).andExpect(status().isCreated());
        mvc.perform(get("/api/feed")).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].title").value("Test idea"));
        mvc.perform(get("/api/posts/mine")).andExpect(status().isUnauthorized());
    }
}
