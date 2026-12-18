package com.aman.searchengine;

import com.aman.searchengine.ds.LRUCache;
import com.aman.searchengine.index.InvertedIndex;
import com.aman.searchengine.index.SearchResult;
import com.aman.searchengine.index.Tokenizer;

import java.util.List;

/**
 * Search facade: inverted index + LRU query cache.
 *
 * Complexity:
 *   addDocument: O(L) average (L = tokens in the document)
 *   search, cache hit:  O(Q) average (Q = query length, to build the cache key)
 *   search, cache miss: O(Q + P + M log K), same as InvertedIndex.search
 */
public class SearchEngine {

    private static final int DEFAULT_CACHE_CAPACITY = 100;

    private final InvertedIndex index = new InvertedIndex();
    private final int cacheCapacity;
    private LRUCache<String, List<SearchResult>> cache;
    private boolean cacheStale;

    private long cacheHits;
    private long cacheMisses;

    public SearchEngine() {
        this(DEFAULT_CACHE_CAPACITY);
    }

    public SearchEngine(int cacheCapacity) {
        this.cacheCapacity = cacheCapacity;
        this.cache = new LRUCache<>(cacheCapacity); // validates capacity > 0
    }

    public void addDocument(String docId, String text) {
        index.addDocument(docId, text);
        cacheStale = true; // cached results may no longer be correct
    }

    public List<SearchResult> search(String query, int k) {
        List<String> tokens = Tokenizer.tokenize(query);
        if (tokens.isEmpty() || k <= 0) {
            return List.of();
        }

        if (cacheStale) {
            cache = new LRUCache<>(cacheCapacity);
            cacheStale = false;
        }

        String key = String.join(" ", tokens) + "|" + k;
        List<SearchResult> cached = cache.get(key);
        if (cached != null) {
            cacheHits++;
            return cached;
        }

        cacheMisses++;
        List<SearchResult> results = List.copyOf(index.search(query, k));
        cache.put(key, results);
        return results;
    }

    public int documentCount() {
        return index.documentCount();
    }

    public long cacheHits() {
        return cacheHits;
    }

    public long cacheMisses() {
        return cacheMisses;
    }
}