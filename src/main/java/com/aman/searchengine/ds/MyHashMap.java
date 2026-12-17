package com.aman.searchengine.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic hash map using separate chaining.
 * Resizes (doubles) when size / capacity exceeds the load factor.
 *
 * Complexity (n = number of entries):
 *   put / get / remove / containsKey: O(1) average, O(n) worst case (all keys collide)
 *   resize: O(n), but amortized O(1) per put
 */
public class MyHashMap<K, V> {

    private static final int DEFAULT_CAPACITY = 16;
    private static final double LOAD_FACTOR = 0.75;

    private static class Node<K, V> {
        final K key;
        V value;
        Node<K, V> next;

        Node(K key, V value, Node<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node<K, V>[] buckets;
    private int size;

    public MyHashMap() {
        this(DEFAULT_CAPACITY);
    }

    @SuppressWarnings("unchecked")
    public MyHashMap(int initialCapacity) {
        if (initialCapacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        int capacity = 1;
        while (capacity < initialCapacity) {
            capacity <<= 1;
        }
        buckets = (Node<K, V>[]) new Node[capacity];
    }

    private int indexFor(K key, int capacity) {
        int h = key.hashCode();
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }

    private void requireKey(K key) {
        if (key == null) {
            throw new IllegalArgumentException("Null keys are not supported");
        }
    }

    /** Inserts or updates. Returns the previous value, or null if none. */
    public V put(K key, V value) {
        requireKey(key);
        int index = indexFor(key, buckets.length);

        for (Node<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                V old = node.value;
                node.value = value;
                return old;
            }
        }

        buckets[index] = new Node<>(key, value, buckets[index]);
        size++;

        if (size > buckets.length * LOAD_FACTOR) {
            resize();
        }
        return null;
    }

    /** Returns the value for the key, or null if absent. */
    public V get(K key) {
        requireKey(key);
        int index = indexFor(key, buckets.length);

        for (Node<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                return node.value;
            }
        }
        return null;
    }

    public boolean containsKey(K key) {
        requireKey(key);
        int index = indexFor(key, buckets.length);

        for (Node<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                return true;
            }
        }
        return false;
    }

    /** Removes the key. Returns the removed value, or null if absent. */
    public V remove(K key) {
        requireKey(key);
        int index = indexFor(key, buckets.length);

        Node<K, V> prev = null;
        for (Node<K, V> node = buckets[index]; node != null; node = node.next) {
            if (node.key.equals(key)) {
                if (prev == null) {
                    buckets[index] = node.next;
                } else {
                    prev.next = node.next;
                }
                size--;
                return node.value;
            }
            prev = node;
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Returns all keys (order is not guaranteed). O(capacity + n). */
    public List<K> keys() {
        List<K> result = new ArrayList<>(size);
        for (Node<K, V> head : buckets) {
            for (Node<K, V> node = head; node != null; node = node.next) {
                result.add(node.key);
            }
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private void resize() {
        Node<K, V>[] old = buckets;
        Node<K, V>[] bigger = (Node<K, V>[]) new Node[old.length * 2];

        for (Node<K, V> head : old) {
            for (Node<K, V> node = head; node != null; ) {
                Node<K, V> next = node.next;
                int index = indexFor(node.key, bigger.length);
                node.next = bigger[index];
                bigger[index] = node;
                node = next;
            }
        }
        buckets = bigger;
    }
}