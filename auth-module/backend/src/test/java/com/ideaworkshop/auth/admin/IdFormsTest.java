package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

class IdFormsTest {

    @Test
    void anObjectIdLookingTextGivesBothForms() {
        String id = "65f1a2b3c4d5e6f7a8b9c0d1";
        assertEquals(List.of(id, new ObjectId(id)), IdForms.of(id));
    }

    @Test
    void anyOtherTextGivesOnlyItself() {
        assertEquals(List.of("post-1"), IdForms.of("post-1"));
    }
}
