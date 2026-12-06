package com.comp2042.persistence;

import java.util.prefs.Preferences;

/** Keeps scores between runs using the operating system's user preferences. */
public class PreferencesScoreStore implements ScoreStore {

    private final Preferences preferences = Preferences.userRoot().node("com/comp2042");

    /** Creates a store backed by the current user's preferences. */
    public PreferencesScoreStore() {
    }

    @Override
    public int get(String key) {
        return preferences.getInt(key, 0);
    }

    @Override
    public void put(String key, int value) {
        preferences.putInt(key, value);
    }
}
