package com.aman.searchengine.bench;

import com.aman.searchengine.SearchEngine;

import java.util.LinkedHashSet;
import java.util.Random;
import java.util.Set;

/**
 * Benchmarks indexing and querying on a synthetic corpus.
 *
 * Corpus: 5,000-word vocabulary with a skewed distribution (some words are common,
 * most are rare), 40 words per document, fixed random seed for reproducibility.
 * Queries: 200 distinct two-word queries, top-10 results.
 *
 * Usage: java -cp target/classes com.aman.searchengine.bench.Benchmark [sizes...]
 */
public class Benchmark {

    private static final int VOCABULARY = 5_000;
    private static final int WORDS_PER_DOC = 40;
    private static final int QUERIES = 200;
    private static final int HIT_REPEATS = 200;
    private static final int TOP_K = 10;
    private static final long SEED = 42L;

    private static long sink; // keeps the JIT from discarding search results

    private record Result(int docs, double indexMs, double missUs, double hitUs) {
    }

       public static void main(String[] args) {
        int[] sizes = {1_000, 10_000, 100_000};
        if (args.length > 0) {
            sizes = new int[args.length];
            for (int i = 0; i < args.length; i++) {
                sizes[i] = Integer.parseInt(args[i]);
            }
        }

        System.out.println("Warming up the JVM...");
        run(2_000);

        System.out.println();
        System.out.println("| Documents | Index time (ms) | Docs/sec | Uncached query (us) | Cached query (us) |");
        System.out.println("|-----------|-----------------|----------|---------------------|-------------------|");

        for (int size : sizes) {
            Result r = run(size);
            System.out.printf("| %,d | %.0f | %,.0f | %.1f | %.2f |%n",
                    r.docs(), r.indexMs(), r.docs() / (r.indexMs() / 1000.0),
                    r.missUs(), r.hitUs());
        }

        System.out.println();
        System.out.println("(checksum " + sink + ")");
    }

    private static Result run(int docCount) {
        Random random = new Random(SEED);

        // Generate the corpus first so generation time is not counted as index time.
        String[] texts = new String[docCount];
        for (int i = 0; i < docCount; i++) {
            StringBuilder sb = new StringBuilder();
            for (int w = 0; w < WORDS_PER_DOC; w++) {
                sb.append('w').append(skewedWord(random)).append(' ');
            }
            texts[i] = sb.toString();
        }

        SearchEngine engine = new SearchEngine(QUERIES * 2);

        long start = System.nanoTime();
        for (int i = 0; i < docCount; i++) {
            engine.addDocument("d" + i, texts[i]);
        }
        double indexMs = (System.nanoTime() - start) / 1e6;

        Set<String> queries = new LinkedHashSet<>();
        while (queries.size() < QUERIES) {
            queries.add("w" + skewedWord(random) + " w" + skewedWord(random));
        }

        // Pass 1: every query is new, so every search is a cache miss.
        start = System.nanoTime();
        for (String q : queries) {
            sink += engine.search(q, TOP_K).size();
        }
        double missUs = (System.nanoTime() - start) / 1e3 / QUERIES;

        if (engine.cacheMisses() != QUERIES) {
            System.out.println("Warning: expected " + QUERIES + " misses but saw " + engine.cacheMisses());
        }

        // Pass 2: the same queries again, repeated several times, so every search is a hit.
        start = System.nanoTime();
        for (int rep = 0; rep < HIT_REPEATS; rep++) {
            for (String q : queries) {
                sink += engine.search(q, TOP_K).size();
            }
        }
        double hitUs = (System.nanoTime() - start) / 1e3 / (QUERIES * HIT_REPEATS);

        return new Result(docCount, indexMs, missUs, hitUs);
    }

    /** Word ids in [0, VOCABULARY), skewed towards small ids so some words are very common. */
    private static int skewedWord(Random random) {
        return (int) (VOCABULARY * Math.pow(random.nextDouble(), 3));
    }
}