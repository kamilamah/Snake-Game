package com.comp2042.model;

/** The ways of playing, each with its own speed and rules. */
public enum GameMode {
    /** Slow, with few bushes. */
    EASY("Easy Mode", "Slower pace & fewer bushes", 6.2, 1),
    /** The standard game. */
    CLASSIC("Classic Mode", "Standard garden survival challenge", 8.5, 4),
    /** Three levels. */
    ADVENTURE("Adventure", "Clear three garden levels", 7.0, 2);

    private final String displayName;
    private final String subtitle;
    private final double baseSpeed;
    private final int bushBatchSize;

    GameMode(String displayName, String subtitle, double baseSpeed, int bushBatchSize) {
        this.displayName = displayName;
        this.subtitle = subtitle;
        this.baseSpeed = baseSpeed;
        this.bushBatchSize = bushBatchSize;
    }

    /**
     * @return name shown to the player
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return one-line description
     */
    public String getSubtitle() {
        return subtitle;
    }

    /**
     * @return cells moved per second
     */
    public double getBaseSpeed() {
        return baseSpeed;
    }

    /**
     * @return largest typical number of bushes grown at once
     */
    public int getBushBatchSize() {
        return bushBatchSize;
    }
}
