package com.brightideas;

/* Bright Ideas — Tests unitaires/intégration JUnit (MessagingFlowTest). */
import com.brightideas.repository.ConversationRepository;
import com.brightideas.repository.MessageRepository;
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
class MessagingFlowTest {
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired ConversationRepository conversations;
    @Autowired MessageRepository messages;
    @Autowired ObjectMapper json;

    @BeforeEach void emptyDatabase() { users.deleteAll(); conversations.deleteAll(); messages.deleteAll(); }

    private String[] register(String username) throws Exception {
        String account = "{\"name\":\"" + username + " Tester\",\"username\":\"" + username + "\",\"email\":\"" + username + "@example.test\",\"password\":\"first-pass-1\"}";
        String body = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(account))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new String[] {"Bearer " + json.readTree(body).get("token").asText(), json.readTree(body).get("user").get("userId").asText()};
    }

    @Test void twoMembersExchangeMessages() throws Exception {
        String[] ana = register("ana"), ben = register("ben"), eve = register("eve");

        mvc.perform(get("/api/conversations")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/conversations").header("Authorization", ana[0]).contentType(MediaType.APPLICATION_JSON)
            .content("{\"userId\":\"" + ana[1] + "\"}")).andExpect(status().isBadRequest());

        String opened = mvc.perform(post("/api/conversations").header("Authorization", ana[0]).contentType(MediaType.APPLICATION_JSON)
            .content("{\"userId\":\"" + ben[1] + "\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.other.username").value("ben"))
            .andReturn().getResponse().getContentAsString();
        String conversationId = json.readTree(opened).get("conversationId").asText();

        // Ben opening it from his side gives the same conversation (one per pair).
        mvc.perform(post("/api/conversations").header("Authorization", ben[0]).contentType(MediaType.APPLICATION_JSON)
            .content("{\"userId\":\"" + ana[1] + "\"}")).andExpect(jsonPath("$.conversationId").value(conversationId));

        String path = "/api/conversations/" + conversationId + "/messages";
        mvc.perform(post(path).header("Authorization", ana[0]).contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"   \"}")).andExpect(status().isBadRequest());
        mvc.perform(post(path).header("Authorization", ana[0]).contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"Hello Ben\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.senderId").value(ana[1]));

        // Ben sees one unread message; reading clears it.
        mvc.perform(get("/api/conversations").header("Authorization", ben[0])).andExpect(jsonPath("$[0].unreadCount").value(1))
            .andExpect(jsonPath("$[0].lastMessage").value("Hello Ben"));
        mvc.perform(get("/api/conversations/unread-count").header("Authorization", ben[0])).andExpect(jsonPath("$.count").value(1));
        mvc.perform(get(path).header("Authorization", ben[0])).andExpect(status().isOk()).andExpect(jsonPath("$[0].body").value("Hello Ben"));
        mvc.perform(post("/api/conversations/" + conversationId + "/read").header("Authorization", ben[0])).andExpect(status().isNoContent());
        mvc.perform(get("/api/conversations/unread-count").header("Authorization", ben[0])).andExpect(jsonPath("$.count").value(0));
        // The sender never has unread messages for what they wrote.
        mvc.perform(get("/api/conversations/unread-count").header("Authorization", ana[0])).andExpect(jsonPath("$.count").value(0));

        // A third member cannot read or write, and cannot tell the conversation exists.
        mvc.perform(get(path).header("Authorization", eve[0])).andExpect(status().isNotFound());
        mvc.perform(post(path).header("Authorization", eve[0]).contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"hi\"}")).andExpect(status().isNotFound());

        // Searching for someone to write to never returns yourself.
        mvc.perform(get("/api/conversations/contacts?search=be").header("Authorization", ana[0])).andExpect(jsonPath("$[0].username").value("ben")).andExpect(jsonPath("$.length()").value(1));
    }
}
