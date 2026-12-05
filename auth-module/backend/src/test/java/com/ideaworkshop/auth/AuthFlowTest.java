package com.ideaworkshop.auth;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ideaworkshop.auth.passwordreset.ResetRequested;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@RecordApplicationEvents
class AuthFlowTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ApplicationEvents events;

    @Autowired
    private MongoTemplate mongo;

    @BeforeEach
    void emptyTestDatabase() {
        // Efface les documents mais conserve les index.
        mongo.remove(new Query(), "users");
        mongo.remove(new Query(), "password_reset_tokens");
    }

    @Test
    void registerSignInResetAndSignOut() throws Exception {
        String account = "{\"fullName\":\"Test Member\",\"email\":\"member@example.com\",\"password\":\"first-pass-1\"}";
        send("/api/auth/register", account).andExpect(status().isCreated());
        send("/api/auth/register", account).andExpect(status().isConflict());

        send("/api/auth/login", credentials("wrong-pass-1")).andExpect(status().isUnauthorized());
        MockHttpSession session = signIn("first-pass-1");
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("MEMBER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        mvc.perform(get("/api/account").session(session)).andExpect(status().isOk());

        send("/api/auth/forgot-password", "{\"email\":\"member@example.com\"}").andExpect(status().isOk());
        String link = events.stream(ResetRequested.class).findFirst().orElseThrow().link();
        String token = link.substring(link.indexOf("#token=") + "#token=".length());
        String reset = "{\"token\":\"" + token + "\",\"password\":\"second-pass-2\"}";
        send("/api/auth/reset-password", reset).andExpect(status().isOk());
        send("/api/auth/reset-password", reset).andExpect(status().isBadRequest());

        // L'ancienne session et l'ancien mot de passe ne fonctionnent plus.
        mvc.perform(get("/api/auth/me").session(session)).andExpect(status().isUnauthorized());
        send("/api/auth/login", credentials("first-pass-1")).andExpect(status().isUnauthorized());

        MockHttpSession renewed = signIn("second-pass-2");
        mvc.perform(post("/api/auth/logout").session(renewed).with(csrf())).andExpect(status().isNoContent());
        Assertions.assertTrue(renewed.isInvalid());
    }

    @Test
    void guestCannotReachMemberRoutes() throws Exception {
        MockHttpSession session = (MockHttpSession) mvc.perform(post("/api/auth/guest").with(csrf()))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);

        mvc.perform(get("/api/auth/me").session(session)).andExpect(jsonPath("$.role").value("GUEST"));
        mvc.perform(get("/api/account").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/api/account")).andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsInvalidInputAndMissingCsrfToken() throws Exception {
        send("/api/auth/register", "{\"fullName\":\"\",\"email\":\"nope\",\"password\":\"short\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
        mvc.perform(post("/api/auth/guest")).andExpect(status().isForbidden());
    }

    private ResultActions send(String path, String json) throws Exception {
        MockHttpServletRequestBuilder request = post(path).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content(json);
        return mvc.perform(request);
    }

    private MockHttpSession signIn(String password) throws Exception {
        return (MockHttpSession) send("/api/auth/login", credentials(password))
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession(false);
    }

    private static String credentials(String password) {
        return "{\"email\":\"member@example.com\",\"password\":\"" + password + "\"}";
    }
}
