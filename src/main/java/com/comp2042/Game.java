package com.comp2042.model;

import com.comp2042.model.butterfly.ButterflyType;
import com.comp2042.persistence.ScoreStore;

import java.util.EnumMap;
import java.util.Map;

/** Points, records and level progress. */
public class Game {

    /** Key under which the best score is stored. */
    public static final String HIGH_SCORE_KEY = "snake_garden_high_score";

    private static final int START_LENGTH = 3;

    private final int width;
    private final int height;
    private final GameMode mode;
    private final ScoreStore store;
    private final Map<ButterflyType, Integer> runCounts = new EnumMap<>(ButterflyType.class);

    private int growth;
    private int capacity;
    private int points;
    private int highScore;
    private boolean newRecord;
    private Level level;
    private int levelCatches;
    private boolean adventureComplete;

    /**
     * @param width  board width in cells
     * @param height board height in cells
     * @param mode   rules to play by
     * @param store  where records are kept
     */
    public Game(int width, int height, GameMode mode, ScoreStore store) {
        this.width = width;
        this.height = height;
        this.mode = mode;
        this.store = store;
        this.highScore = store.get(HIGH_SCORE_KEY);
        reset();
    }

    /** Starts the run again, keeping saved records. */
    public final void reset() {
        points = 0;
        newRecord = false;
        level = Level.values()[0];
        adventureComplete = false;
        runCounts.clear();
        resetBoardProgress();
    }

    private void resetBoardProgress() {
        growth = 0;
        capacity = width * height - START_LENGTH;
        levelCatches = 0;
    }

    /**
     * Records a catch: lengthens the run, updates totals.
     *
     * @param type kind of butterfly caught
     */
    public void recordCatch(ButterflyType type) {
        growth++;
        levelCatches++;
        runCounts.merge(type, 1, Integer::sum);
        store.put(type.storageKey(), store.get(type.storageKey()) + 1);
    }

    /**
     * Adds to the score. A new best score is saved immediately.
     *
     * @param amount points earned
     */
    public void addPoints(int amount) {
        points += amount;
        if (points > highScore) {
            highScore = points;
            newRecord = true;
            store.put(HIGH_SCORE_KEY, highScore);
        }
    }

    /**
     * Removes cells that bushes now cover from the space the caterpillar can fill.
     *
     * @param cells number of cells taken
     */
    public void reduceCapacity(int cells) {
        capacity -= cells;
    }

    /**
     * @return true if the board is full or every Adventure level has been cleared
     */
    public boolean isWon() {
        return adventureComplete || growth >= capacity;
    }

    /**
     * @return true in Adventure mode once the level's target has been reached
     */
    public boolean isLevelComplete() {
        return mode == GameMode.ADVENTURE && !adventureComplete && levelCatches >= level.getTarget();
    }

    /** Moves to the next level, or marks the adventure complete after the last one. */
    public void advanceLevel() {
        if (!isLevelComplete()) {
            return;
        }
        if (level.ordinal() == Level.values().length - 1) {
            adventureComplete = true;
        } else {
            level = Level.values()[level.ordinal() + 1];
            resetBoardProgress();
        }
    }

    /**
     * @return cells per second before any butterfly effect
     */
    public double getSpeed() {
        return mode == GameMode.ADVENTURE ? level.getSpeed() : mode.getBaseSpeed();
    }

    /**
     * Runs the program.
     *
     * @param type kind of butterfly
     * @return how many were caught this run
     */
    public int getRunCount(ButterflyType type) {
        return runCounts.getOrDefault(type, 0);
    }

    /**
     * @return butterflies caught this run
     */
    public int getTotalCatches() {
        return runCounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * @return butterflies caught on the current board
     */
    public int getLevelCatches() {
        return levelCatches;
    }

    /**
     * @return current Adventure level
     */
    public Level getLevel() {
        return level;
    }

    /**
     * @return rules being played
     */
    public GameMode getMode() {
        return mode;
    }

    /**
     * @return board width in cells
     */
    public int getWidth() {
        return width;
    }

    /**
     * @return board height in cells
     */
    public int getHeight() {
        return height;
    }

    /**
     * @return points scored this run
     */
    public int getPoints() {
        return points;
    }

    /**
     * @return best score ever
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * @return true if this run set a record
     */
    public boolean isNewRecord() {
        return newRecord;
    }
}

    public boolean isNoBorder() {
        return noBorder;
    }
}
