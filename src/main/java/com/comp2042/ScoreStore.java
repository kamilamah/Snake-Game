package com.comp2042.persistence;

/** Somewhere to keep named whole numbers such as high scores and catch counts. */
public interface ScoreStore {

    /**
     * Reads a stored value.
     *
     * @param key name of the value
     * @return the stored value, or 0 if nothing has been stored under that name
     */
    int get(String key);

    /**
     * Stores a value, replacing any previous one.
     *
     * @param key   name of the value
     * @param value value to store
     */
    void put(String key, int value);
}
