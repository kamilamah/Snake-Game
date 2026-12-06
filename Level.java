package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;


public enum Level {
    /** Open ground with four small clumps. */
    SUNNY_MEADOW("Sunny Meadow", 5, 7.0) {
        @Override
        public List<Point> bushes() {
            List<Point> cells = new ArrayList<>();
            for (int x : new int[]{4, 15}) {
                for (int y : new int[]{4, 15}) {
                    cells.add(new Point(x, y));
                    cells.add(new Point(x + 1, y));
                }
            }
            return cells;
        }
    },
    /** Two long hedges. */
    HEDGE_ROWS("Hedge Rows", 7, 8.0) {
        @Override
        public List<Point> bushes() {
            List<Point> cells = new ArrayList<>();
            for (int x = 4; x <= 15; x++) {
                cells.add(new Point(x, 5));
                cells.add(new Point(x, 14));
            }
            return cells;
        }
    },
    /** Hedges plus two walls that split the middle. */
    MOONLIT_MAZE("Moonlit Maze", 9, 9.0) {
        @Override
        public List<Point> bushes() {
            List<Point> cells = new ArrayList<>(HEDGE_ROWS.bushes());
            for (int y = 7; y <= 12; y++) {
                if (y != 10) {
                    cells.add(new Point(4, y));
                    cells.add(new Point(15, y));
                }
            }
            return cells;
        }
    };

    private final String displayName;
    private final int target;
    private final double speed;

    Level(String displayName, int target, double speed) {
        this.displayName = displayName;
        this.target = target;
        this.speed = speed;
    }

    /**
     * @return the bush cells that make up this level
     */
    public abstract List<Point> bushes();

    /**
     * @return name shown to the player
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return butterflies needed to clear the level
     */
    public int getTarget() {
        return target;
    }

    /**
     * @return cells moved per second
     */
    public double getSpeed() {
        return speed;
    }
}
