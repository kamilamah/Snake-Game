package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Butterfly {
    protected Point pos;
    protected int points = 10;

    public Butterfly(int width, int height, Snake snek, Obstacle obstacle) {
        this.pos = spawnValidPosition(width, height, snek, obstacle);
    }

    private Point spawnValidPosition(int width, int height, Snake snek, Obstacle obstacle) {
        List<Point> free = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Point candidate = new Point(x, y);
                if (!isOccupied(candidate, snek, obstacle)) {
                    free.add(candidate);
                }
            }
        }
        if (free.isEmpty()) {
            return new Point(-1, -1); // board is full; the game is already won
        }
        return free.get(new Random().nextInt(free.size()));
    }

    private boolean isOccupied(Point candidate, Snake snek, Obstacle obstacle) {
        if (snek != null) {
            if (snek.getHead() != null && snek.getHead().equals(candidate)) {
                return true;
            }
            if (snek.getBody() != null) {
                for (Point bodyPart : snek.getBody()) {
                    if (bodyPart.equals(candidate)) {
                        return true;
                    }
                }
            }
        }
        if (obstacle != null && obstacle.getObstacles() != null) {
            for (Point obs : obstacle.getObstacles()) {
                if (obs.equals(candidate)) {
                    return true;
                }
            }
        }
        return false;
    }

    public Point getPos() {
        return pos;
    }

    public int getPoints() {
        return points;
    }

    public Game.ButterflyType getButterflyType() {
        return Game.ButterflyType.ROSEWOOD_MONARCH;
    }

    /**
     * Polymorphic hook for butterfly-specific gameplay effects.
     */
    public double applyEffect(Game game, Snake snek, Obstacle obstacle) {
        snek.ignoreBorders(false);
        return game.getSpeed();
    }
}