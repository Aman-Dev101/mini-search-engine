package com.aman.searchengine;

import com.aman.searchengine.index.SearchResult;

import java.util.List;

public class App {
    public static void main(String[] args) {
        SearchEngine engine = new SearchEngine(100);
        engine.addDocument("doc1", "Java is a popular programming language used for backend systems");
        engine.addDocument("doc2", "Python is a programming language loved for data science");
        engine.addDocument("doc3", "A hash map gives constant time lookup for keys");
        engine.addDocument("doc4", "Java programming with Spring Boot builds REST APIs");

        String query = args.length > 0 ? String.join(" ", args) : "java programming";

        System.out.println("Query: " + query);
        for (int run = 1; run <= 2; run++) {
            List<SearchResult> results = engine.search(query, 3);
            System.out.println("Run " + run + ":");
            for (SearchResult r : results) {
                System.out.printf("  %s  score=%.3f%n", r.docId(), r.score());
            }
        }
        System.out.println("Cache hits: " + engine.cacheHits()
                + ", misses: " + engine.cacheMisses());
    }
}