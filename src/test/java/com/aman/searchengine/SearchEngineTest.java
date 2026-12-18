package com.aman.searchengine;

import com.aman.searchengine.index.SearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SearchEngineTest {

    @Test
    void returnsRankedResults() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java java java");
        engine.addDocument("d2", "java python");

        List<SearchResult> results = engine.search("java", 5);
        assertEquals(2, results.size());
        assertEquals("d1", results.get(0).docId());
    }

    @Test
    void repeatedQueryIsServedFromCache() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java");

        List<SearchResult> first = engine.search("java", 5);
        List<SearchResult> second = engine.search("java", 5);

        assertEquals(first, second);
        assertEquals(1, engine.cacheMisses());
        assertEquals(1, engine.cacheHits());
    }

    @Test
    void equivalentQueriesShareOneCacheEntry() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java");

        engine.search("java", 5);
        engine.search("  JAVA! ", 5);

        assertEquals(1, engine.cacheMisses());
        assertEquals(1, engine.cacheHits());
    }

    @Test
    void differentKIsCachedSeparately() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java");

        engine.search("java", 1);
        engine.search("java", 2);

        assertEquals(2, engine.cacheMisses());
        assertEquals(0, engine.cacheHits());
    }

    @Test
    void addingDocumentInvalidatesCache() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java");
        assertEquals(1, engine.search("java", 5).size());

        engine.addDocument("d2", "java java");
        List<SearchResult> results = engine.search("java", 5);

        assertEquals(2, results.size());
        assertEquals("d2", results.get(0).docId());
        assertEquals(2, engine.cacheMisses());
        assertEquals(0, engine.cacheHits());
    }

    @Test
    void oldQueriesAreEvictedWhenCacheIsFull() {
        SearchEngine engine = new SearchEngine(2);
        engine.addDocument("d1", "a b c");

        engine.search("a", 5);
        engine.search("b", 5);
        engine.search("c", 5); // evicts "a"
        engine.search("a", 5); // miss again

        assertEquals(4, engine.cacheMisses());
        assertEquals(0, engine.cacheHits());
    }

    @Test
    void emptyQueryDoesNotTouchCache() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java");

        assertTrue(engine.search("", 5).isEmpty());
        assertTrue(engine.search("!!!", 5).isEmpty());
        assertEquals(0, engine.cacheMisses());
        assertEquals(0, engine.cacheHits());
    }

    @Test
    void cachedResultsCannotBeModified() {
        SearchEngine engine = new SearchEngine(10);
        engine.addDocument("d1", "java");

        List<SearchResult> results = engine.search("java", 5);
        assertThrows(UnsupportedOperationException.class,
                () -> results.add(new SearchResult("x", 1.0)));
    }

    @Test
    void invalidCacheCapacityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SearchEngine(0));
    }
}