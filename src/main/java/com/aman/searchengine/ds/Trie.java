package com.aman.searchengine.ds;

import java.util.ArrayList;
import java.util.List;

/**
 * Trie (prefix tree) for lowercase-insensitive word storage.
 * Children are stored in our own MyHashMap.
 *
 * Complexity (L = length of the word or prefix, n = words in the result):
 *   insert / contains / startsWith / delete: O(L)
 *   wordsWithPrefix: O(L + total characters in the matching subtree)
 */
public class Trie {

    private static class Node {
        final MyHashMap<Character, Node> children = new MyHashMap<>(4);
        boolean isWord;
    }

    private final Node root = new Node();
    private int wordCount;

    private String normalize(String word) {
        if (word == null) {
            throw new IllegalArgumentException("Word must not be null");
        }
        return word.toLowerCase();
    }

    /** Adds a word. Returns true if it was not already present. */
    public boolean insert(String word) {
        String w = normalize(word);
        if (w.isEmpty()) {
            return false;
        }
        Node current = root;
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            Node next = current.children.get(c);
            if (next == null) {
                next = new Node();
                current.children.put(c, next);
            }
            current = next;
        }
        if (current.isWord) {
            return false;
        }
        current.isWord = true;
        wordCount++;
        return true;
    }

    /** True only if this exact word was inserted. */
    public boolean contains(String word) {
        Node node = findNode(normalize(word));
        return node != null && node.isWord;
    }

    /** True if any inserted word starts with this prefix. */
    public boolean startsWith(String prefix) {
        return findNode(normalize(prefix)) != null;
    }

    /** Returns up to 'limit' words that start with the prefix. */
    public List<String> wordsWithPrefix(String prefix, int limit) {
        String p = normalize(prefix);
        List<String> results = new ArrayList<>();
        Node start = findNode(p);
        if (start == null || limit <= 0) {
            return results;
        }
        collect(start, new StringBuilder(p), results, limit);
        return results;
    }

    /** Removes a word. Returns true if it was present. */
    public boolean delete(String word) {
        String w = normalize(word);
        if (w.isEmpty() || !contains(w)) {
            return false;
        }
        deleteRecursive(root, w, 0);
        wordCount--;
        return true;
    }

    public int size() {
        return wordCount;
    }

    private Node findNode(String s) {
        Node current = root;
        for (int i = 0; i < s.length(); i++) {
            current = current.children.get(s.charAt(i));
            if (current == null) {
                return null;
            }
        }
        return current;
    }

    private void collect(Node node, StringBuilder path, List<String> results, int limit) {
        if (results.size() >= limit) {
            return;
        }
        if (node.isWord) {
            results.add(path.toString());
        }
        for (Character c : node.children.keys()) {
            if (results.size() >= limit) {
                return;
            }
            path.append(c);
            collect(node.children.get(c), path, results, limit);
            path.deleteCharAt(path.length() - 1);
        }
    }

    /** Returns true if the child node can be removed from its parent. */
    private boolean deleteRecursive(Node node, String word, int index) {
        if (index == word.length()) {
            node.isWord = false;
            return node.children.isEmpty();
        }
        char c = word.charAt(index);
        Node child = node.children.get(c);
        boolean childIsRemovable = deleteRecursive(child, word, index + 1);
        if (childIsRemovable) {
            node.children.remove(c);
        }
        return !node.isWord && node.children.isEmpty();
    }
}