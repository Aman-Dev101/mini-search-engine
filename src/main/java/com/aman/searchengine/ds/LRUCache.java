package com.aman.searchengine.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * LRU cache with O(1) get and put.
 * Uses MyHashMap for lookup and a doubly linked list for recency order.
 * Front of the list = most recently used, back = least recently used.
 *
 * Complexity:
 *   get / put / remove / containsKey: O(1) average
 *   keysMostRecentFirst: O(n)
 */
public class LRUCache<K, V> {

    private static class Node<K, V> {
        final K key;
        V value;
        Node<K, V> prev;
        Node<K, V> next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final MyHashMap<K, Node<K, V>> map;
    private final Node<K, V> head; // sentinel: head.next is most recently used
    private final Node<K, V> tail; // sentinel: tail.prev is least recently used

    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        this.capacity = capacity;
        this.map = new MyHashMap<>(capacity * 2);
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }

    /** Returns the value and marks the key as most recently used. Null if absent. */
    public V get(K key) {
        Node<K, V> node = map.get(key);
        if (node == null) {
            return null;
        }
        unlink(node);
        addToFront(node);
        return node.value;
    }

    /** Inserts or updates. Evicts the least recently used entry if over capacity. */
    public void put(K key, V value) {
        Node<K, V> existing = map.get(key);
        if (existing != null) {
            existing.value = value;
            unlink(existing);
            addToFront(existing);
            return;
        }

        if (map.size() == capacity) {
            Node<K, V> lru = tail.prev;
            unlink(lru);
            map.remove(lru.key);
        }

        Node<K, V> node = new Node<>(key, value);
        map.put(key, node);
        addToFront(node);
    }

    /** Checks presence without changing recency order. */
    public boolean containsKey(K key) {
        return map.containsKey(key);
    }

    /** Removes the key. Returns the removed value, or null if absent. */
    public V remove(K key) {
        Node<K, V> node = map.remove(key);
        if (node == null) {
            return null;
        }
        unlink(node);
        return node.value;
    }

    public int size() {
        return map.size();
    }

    public int capacity() {
        return capacity;
    }

    /** Keys from most to least recently used. */
    public List<K> keysMostRecentFirst() {
        List<K> keys = new ArrayList<>(map.size());
        for (Node<K, V> n = head.next; n != tail; n = n.next) {
            keys.add(n.key);
        }
        return keys;
    }

    private void unlink(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void addToFront(Node<K, V> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }
}
