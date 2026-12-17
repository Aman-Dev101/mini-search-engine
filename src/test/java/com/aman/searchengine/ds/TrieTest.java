package com.aman.searchengine.ds;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TrieTest {

    @Test
    void insertAndContains() {
        Trie trie = new Trie();
        assertTrue(trie.insert("apple"));
        assertTrue(trie.contains("apple"));
        assertFalse(trie.contains("app"));
        assertEquals(1, trie.size());
    }

    @Test
    void duplicateInsertReturnsFalse() {
        Trie trie = new Trie();
        trie.insert("cat");
        assertFalse(trie.insert("cat"));
        assertEquals(1, trie.size());
    }

    @Test
    void startsWithChecksPrefixes() {
        Trie trie = new Trie();
        trie.insert("apple");
        assertTrue(trie.startsWith("app"));
        assertTrue(trie.startsWith("apple"));
        assertFalse(trie.startsWith("apx"));
    }

    @Test
    void isCaseInsensitive() {
        Trie trie = new Trie();
        trie.insert("Hello");
        assertTrue(trie.contains("hello"));
        assertTrue(trie.contains("HELLO"));
    }

    @Test
    void wordsWithPrefixReturnsMatches() {
        Trie trie = new Trie();
        trie.insert("car");
        trie.insert("card");
        trie.insert("care");
        trie.insert("dog");

        Set<String> found = new HashSet<>(trie.wordsWithPrefix("car", 10));
        assertEquals(Set.of("car", "card", "care"), found);
    }

    @Test
    void wordsWithPrefixRespectsLimit() {
        Trie trie = new Trie();
        trie.insert("car");
        trie.insert("card");
        trie.insert("care");
        assertEquals(2, trie.wordsWithPrefix("car", 2).size());
    }

    @Test
    void wordsWithPrefixForMissingPrefixIsEmpty() {
        Trie trie = new Trie();
        trie.insert("car");
        assertTrue(trie.wordsWithPrefix("zzz", 5).isEmpty());
    }

    @Test
    void deleteRemovesOnlyThatWord() {
        Trie trie = new Trie();
        trie.insert("car");
        trie.insert("card");

        assertTrue(trie.delete("card"));
        assertFalse(trie.contains("card"));
        assertTrue(trie.contains("car"));
        assertEquals(1, trie.size());
    }

    @Test
    void deleteWordThatIsPrefixOfAnother() {
        Trie trie = new Trie();
        trie.insert("car");
        trie.insert("card");

        assertTrue(trie.delete("car"));
        assertFalse(trie.contains("car"));
        assertTrue(trie.contains("card"));
        assertTrue(trie.startsWith("car"));
    }

    @Test
    void deleteMissingWordReturnsFalse() {
        Trie trie = new Trie();
        trie.insert("car");
        assertFalse(trie.delete("cat"));
        assertEquals(1, trie.size());
    }

    @Test
    void deletePrunesUnusedBranch() {
        Trie trie = new Trie();
        trie.insert("hello");
        trie.delete("hello");
        assertFalse(trie.startsWith("h"));
        assertEquals(0, trie.size());
    }

    @Test
    void nullWordRejected() {
        Trie trie = new Trie();
        assertThrows(IllegalArgumentException.class, () -> trie.insert(null));
    }
}