package com.aman.searchengine.ds;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LRUCacheTest {

    @Test
    void putAndGet() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(1, cache.get("a"));
        assertEquals(2, cache.get("b"));
    }

    @Test
    void missingKeyReturnsNull() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        assertNull(cache.get("x"));
    }

    @Test
    void evictsLeastRecentlyUsedWhenFull() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3); // evicts "a"

        assertNull(cache.get("a"));
        assertEquals(2, cache.get("b"));
        assertEquals(3, cache.get("c"));
        assertEquals(2, cache.size());
    }

    @Test
    void getRefreshesRecency() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.get("a");     // "a" is now most recent
        cache.put("c", 3);  // evicts "b", not "a"

        assertEquals(1, cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals(3, cache.get("c"));
    }

    @Test
    void putExistingKeyUpdatesValueAndRecency() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("a", 100); // update, "a" is now most recent
        cache.put("c", 3);   // evicts "b"

        assertEquals(100, cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals(2, cache.size());
    }

    @Test
    void removeWorks() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(1, cache.remove("a"));
        assertNull(cache.get("a"));
        assertNull(cache.remove("a"));
        assertEquals(1, cache.size());
    }

    @Test
    void capacityOfOneKeepsOnlyLatest() {
        LRUCache<Integer, String> cache = new LRUCache<>(1);
        cache.put(1, "one");
        cache.put(2, "two");
        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
    }

    @Test
    void keysAreOrderedByRecency() {
        LRUCache<String, Integer> cache = new LRUCache<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.get("a");
        assertEquals(List.of("a", "c", "b"), cache.keysMostRecentFirst());
    }

    @Test
    void containsKeyDoesNotChangeOrder() {
        LRUCache<String, Integer> cache = new LRUCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        assertTrue(cache.containsKey("a"));
        cache.put("c", 3); // "a" was only peeked at, so it is still the LRU and is evicted
        assertFalse(cache.containsKey("a"));
    }

    @Test
    void invalidCapacityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<String, Integer>(0));
    }

    @Test
    void manyOperationsStayWithinCapacity() {
        LRUCache<Integer, Integer> cache = new LRUCache<>(100);
        for (int i = 0; i < 10_000; i++) {
            cache.put(i, i);
        }
        assertEquals(100, cache.size());
        assertEquals(9_999, cache.get(9_999));
        assertNull(cache.get(0));
    }
}