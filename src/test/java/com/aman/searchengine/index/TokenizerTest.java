package com.aman.searchengine.index;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TokenizerTest {

    @Test
    void lowercasesAndSplitsOnPunctuation() {
        assertEquals(List.of("hello", "world"), Tokenizer.tokenize("Hello, World!"));
    }

    @Test
    void keepsDigits() {
        assertEquals(List.of("java21", "rocks"), Tokenizer.tokenize("Java21 rocks"));
    }

    @Test
    void blankTextGivesNoTokens() {
        assertTrue(Tokenizer.tokenize("  ,, !! ").isEmpty());
        assertTrue(Tokenizer.tokenize("").isEmpty());
    }

    @Test
    void nullRejected() {
        assertThrows(IllegalArgumentException.class, () -> Tokenizer.tokenize(null));
    }
}