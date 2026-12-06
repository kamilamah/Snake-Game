package com.comp2042.persistence;

import java.util.HashMap;
import java.util.Map;

/** Keeps scores only while the program runs; used by tests so real records are untouched. */
public class InMemoryScoreStore implements ScoreStore {

    private final Map<String, Integer> values = new HashMap<>();

    /** Creates an empty store. */
    public InMemoryScoreStore() {
    }

    @Override
    public int get(String key) {
        return values.getOrDefault(key, 0);
    }

    @Override
    public void put(String key, int value) {
        values.put(key, value);
    }
}
