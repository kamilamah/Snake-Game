package com.comp2042.model;

/** The four ways the caterpillar can travel. */
public enum Direction {
    /** Towards the top of the board. */
    UP(0, -1, 0),
    /** Towards the right edge. */
    RIGHT(1, 0, 90),
    /** Towards the bottom of the board. */
    DOWN(0, 1, 180),
    /** Towards the left edge. */
    LEFT(-1, 0, 270);

    private final int dx;
    private final int dy;
    private final int degrees;

    Direction(int dx, int dy, int degrees) {
        this.dx = dx;
        this.dy = dy;
        this.degrees = degrees;
    }

    /**
     * @return change in column for one step
     */
    public int dx() {
        return dx;
    }

    /**
     * @return change in row for one step
     */
    public int dy() {
        return dy;
    }

    /**
     * @return clockwise rotation from "up", used to turn the head sprite
     */
    public int degrees() {
        return degrees;
    }

    /**
     * @param other another direction
     * @return true if {@code other} points the exact opposite way
     */
    public boolean isOpposite(Direction other) {
        return other != null && dx + other.dx == 0 && dy + other.dy == 0;
    }
}
