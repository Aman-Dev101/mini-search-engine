package com.aman.searchengine.index;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InvertedIndexTest {

    @Test
    void findsDocumentContainingTerm() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "java is fun");
        index.addDocument("d2", "python is fun");

        List<SearchResult> results = index.search("java", 5);
        assertEquals(1, results.size());
        assertEquals("d1", results.get(0).docId());
    }

    @Test
    void noMatchReturnsEmpty() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "java is fun");
        assertTrue(index.search("rust", 5).isEmpty());
    }

    @Test
    void moreOccurrencesRankHigher() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "java java java");
        index.addDocument("d2", "java python");
        index.addDocument("d3", "python");

        List<SearchResult> results = index.search("java", 5);
        assertEquals(2, results.size());
        assertEquals("d1", results.get(0).docId());
        assertEquals("d2", results.get(1).docId());
        assertTrue(results.get(0).score() > results.get(1).score());
    }

    @Test
    void rareTermOutweighsCommonTerm() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "common");
        index.addDocument("d2", "rare");
        index.addDocument("d3", "common");
        index.addDocument("d4", "common");

        List<SearchResult> results = index.search("common rare", 1);
        assertEquals("d2", results.get(0).docId());
    }

    @Test
    void documentMatchingMoreQueryTermsRanksFirst() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "cat dog");
        index.addDocument("d2", "cat");
        index.addDocument("d3", "dog");

        List<SearchResult> results = index.search("cat dog", 3);
        assertEquals("d1", results.get(0).docId());
    }

    @Test
    void respectsK() {
        InvertedIndex index = new InvertedIndex();
        for (int i = 1; i <= 5; i++) {
            index.addDocument("d" + i, "java");
        }
        List<SearchResult> results = index.search("java", 3);
        assertEquals(3, results.size());
        assertEquals("d1", results.get(0).docId());
        assertEquals("d2", results.get(1).docId());
        assertEquals("d3", results.get(2).docId());
    }

    @Test
    void ties_AreBrokenByDocIdAscending() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d2", "same text");
        index.addDocument("d1", "same text");

        List<SearchResult> results = index.search("same", 5);
        assertEquals("d1", results.get(0).docId());
        assertEquals("d2", results.get(1).docId());
    }

    @Test
    void ignoresCaseAndPunctuation() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "Hello, World!");
        assertEquals(1, index.search("HELLO", 5).size());
    }

    @Test
    void duplicateDocumentIdRejected() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "text");
        assertThrows(IllegalArgumentException.class, () -> index.addDocument("d1", "other"));
    }

    @Test
    void emptyQueryOrNonPositiveKReturnsEmpty() {
        InvertedIndex index = new InvertedIndex();
        index.addDocument("d1", "java");
        assertTrue(index.search("", 5).isEmpty());
        assertTrue(index.search("java", 0).isEmpty());
    }
}