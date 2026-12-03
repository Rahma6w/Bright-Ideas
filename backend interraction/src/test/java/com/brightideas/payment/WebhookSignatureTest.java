package com.brightideas.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WebhookSignatureTest {

    private static final String BODY = "{\"providerReference\":\"mock_1\",\"status\":\"paid\"}";

    @Test
    void acceptsTheSignatureOfTheSameBodyAndSecret() {
        String signature = WebhookSignature.sign("secret", BODY);
        assertTrue(WebhookSignature.matches("secret", BODY, signature));
        assertEquals(64, signature.length());
    }

    @Test
    void rejectsAnotherSecretATamperedBodyOrNoSignature() {
        String signature = WebhookSignature.sign("secret", BODY);
        assertFalse(WebhookSignature.matches("other-secret", BODY, signature));
        assertFalse(WebhookSignature.matches("secret", BODY.replace("paid", "failed"), signature));
        assertFalse(WebhookSignature.matches("secret", BODY, null));
        assertFalse(WebhookSignature.matches("secret", BODY, ""));
    }
}
