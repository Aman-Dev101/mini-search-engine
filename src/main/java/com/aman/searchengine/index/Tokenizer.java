package com.aman.searchengine.index;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits text into lowercase alphanumeric tokens.
 * Complexity: O(length of text)
 */
public final class Tokenizer {

    private Tokenizer() {
    }

    public static List<String> tokenize(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                current.append(Character.toLowerCase(c));
            } else if (current.length() > 0) {
                tokens.add(current.toString());
                current.setLength(0);
            }
        }
        if (current.length() > 0) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}