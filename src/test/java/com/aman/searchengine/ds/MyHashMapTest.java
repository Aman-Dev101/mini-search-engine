package com.aman.searchengine.ds;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyHashMapTest {

    @Test
    void putAndGet() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("apple", 1);
        map.put("banana", 2);
        assertEquals(1, map.get("apple"));
        assertEquals(2, map.get("banana"));
        assertEquals(2, map.size());
    }

    @Test
    void getMissingKeyReturnsNull() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertNull(map.get("nothing"));
    }

    @Test
    void putOverwritesAndReturnsOldValue() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        assertEquals(1, map.put("a", 99));
        assertEquals(99, map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    void removeWorks() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("a", 1);
        assertEquals(1, map.remove("a"));
        assertNull(map.get("a"));
        assertFalse(map.containsKey("a"));
        assertTrue(map.isEmpty());
        assertNull(map.remove("a"));
    }

    @Test
    void survivesResizing() {
        MyHashMap<Integer, String> map = new MyHashMap<>(2);
        for (int i = 0; i < 1000; i++) {
            map.put(i, "v" + i);
        }
        assertEquals(1000, map.size());
        for (int i = 0; i < 1000; i++) {
            assertEquals("v" + i, map.get(i));
        }
    }

    @Test
    void handlesCollisions() {
        // "Aa" and "BB" have the same hashCode in Java
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("Aa", 1);
        map.put("BB", 2);
        assertEquals(1, map.get("Aa"));
        assertEquals(2, map.get("BB"));
        map.remove("Aa");
        assertEquals(2, map.get("BB"));
    }

    @Test
    void keysReturnsAllKeys() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        assertEquals(2, map.keys().size());
        assertTrue(map.keys().containsAll(java.util.List.of("x", "y")));
    }

    @Test
    void nullKeyRejected() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        assertThrows(IllegalArgumentException.class, () -> map.put(null, 1));
    }
}