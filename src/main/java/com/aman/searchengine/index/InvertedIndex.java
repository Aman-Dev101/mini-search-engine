package com.aman.searchengine.index;

import com.aman.searchengine.ds.MyHashMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Inverted index with TF-IDF ranking.
 *
 *   term -> (docId -> occurrences of the term in that document)
 *
 * Score for a document = sum over query terms of tf * idf, where
 *   tf  = 1 + ln(count)
 *   idf = ln((N + 1) / (df + 1)) + 1     (smoothed, always positive)
 *
 * Complexity (L = tokens in a document, P = total postings of the query terms,
 *             M = matching documents, k = results requested):
 *   addDocument: O(L) average
 *   search:      O(P + M log k) average
 */
public class InvertedIndex {

    // Lowest score first; for equal scores, the larger docId is "worse".
    private static final Comparator<SearchResult> WORST_FIRST =
            Comparator.comparingDouble(SearchResult::score)
                    .thenComparing(SearchResult::docId, Comparator.reverseOrder());

    private final MyHashMap<String, MyHashMap<String, Integer>> postings = new MyHashMap<>();
    private final MyHashMap<String, Integer> docLengths = new MyHashMap<>();

    public void addDocument(String docId, String text) {
        if (docId == null || docId.isEmpty()) {
            throw new IllegalArgumentException("Document id must not be empty");
        }
        if (docLengths.containsKey(docId)) {
            throw new IllegalArgumentException("Duplicate document id: " + docId);
        }

        List<String> tokens = Tokenizer.tokenize(text);

        MyHashMap<String, Integer> counts = new MyHashMap<>();
        for (String token : tokens) {
            Integer c = counts.get(token);
            counts.put(token, c == null ? 1 : c + 1);
        }

        for (String term : counts.keys()) {
            MyHashMap<String, Integer> docsForTerm = postings.get(term);
            if (docsForTerm == null) {
                docsForTerm = new MyHashMap<>();
                postings.put(term, docsForTerm);
            }
            docsForTerm.put(docId, counts.get(term));
        }
        docLengths.put(docId, tokens.size());
    }

    /** Returns up to k results, best first (score descending, docId ascending on ties). */
    public List<SearchResult> search(String query, int k) {
        List<SearchResult> results = new ArrayList<>();
        if (k <= 0 || docLengths.isEmpty()) {
            return results;
        }

        int totalDocs = docLengths.size();
        MyHashMap<String, Boolean> seenTerms = new MyHashMap<>();
        MyHashMap<String, Double> scores = new MyHashMap<>();

        for (String term : Tokenizer.tokenize(query)) {
            if (seenTerms.containsKey(term)) {
                continue; // repeated query words count once
            }
            seenTerms.put(term, true);

            MyHashMap<String, Integer> docsForTerm = postings.get(term);
            if (docsForTerm == null) {
                continue;
            }

            double idf = Math.log((totalDocs + 1.0) / (docsForTerm.size() + 1.0)) + 1.0;
            for (String docId : docsForTerm.keys()) {
                double tf = 1.0 + Math.log(docsForTerm.get(docId));
                Double previous = scores.get(docId);
                scores.put(docId, (previous == null ? 0.0 : previous) + tf * idf);
            }
        }

        // Keep only the k best using a min-heap of size k.
        PriorityQueue<SearchResult> heap = new PriorityQueue<>(WORST_FIRST);
        for (String docId : scores.keys()) {
            heap.add(new SearchResult(docId, scores.get(docId)));
            if (heap.size() > k) {
                heap.poll();
            }
        }

        while (!heap.isEmpty()) {
            results.add(heap.poll());
        }
        Collections.reverse(results);
        return results;
    }

    public int documentCount() {
        return docLengths.size();
    }
}
