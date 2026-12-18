package com.aman.searchengine.index;

/** One ranked search hit. */
public record SearchResult(String docId, double score) {
}