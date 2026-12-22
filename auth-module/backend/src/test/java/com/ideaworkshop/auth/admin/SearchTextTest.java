package com.ideaworkshop.auth.admin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class SearchTextTest {

    @Test
    void specialCharactersAreEscapedSoTheyAreSearchedLiterally() {
        assertEquals("a\\.b\\+", SearchText.escape("a.b+"));
        assertEquals("x\\(y\\)\\[z\\]\\{1\\}", SearchText.escape("x(y)[z]{1}"));
    }

    @Test
    void surroundingSpacesAreRemoved() {
        assertEquals("Jean", SearchText.escape("  Jean  "));
    }

    @Test
    void escapedTextMatchesItselfAsARegularExpression() {
        String typed = "$^|?*";
        assertTrue(Pattern.compile(SearchText.escape(typed)).matcher(typed).find());
    }
}
