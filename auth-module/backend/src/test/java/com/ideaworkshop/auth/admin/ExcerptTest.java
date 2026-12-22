package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ExcerptTest {

    @Test
    void shortTextIsKeptAsIs() {
        assertEquals("Hello", Excerpt.of("  Hello  ", 10));
    }

    @Test
    void longTextIsCutAndMarked() {
        assertEquals("abcde…", Excerpt.of("abcde fghij", 6));
        assertEquals("abc…", Excerpt.of("abc defg", 4));
    }

    @Test
    void nullStaysNull() {
        assertNull(Excerpt.of(null, 10));
    }
}
