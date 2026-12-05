package com.comp2042;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Obstacle {
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int width;
    private int height;

    public Obstacle(int width, int height) {
        this.width = width;
        this.height = height;
    }

    /**
     * Plants up to {@code num} bushes on free cells, never within two steps of the
     * caterpillar's head. At least one cell is always left for the next butterfly.
     *
     * @return the number of bushes actually planted
     */
    public int newObstacles(Snake snek, Butterfly butterfly, int num) {
        Random rnd = new Random();
        List<Point> free = new ArrayList<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Point candidate = new Point(x, y);
                if (!isBlocked(candidate, snek, butterfly)) {
                    free.add(candidate);
                }
            }
        }
        int planted = 0;
        while (planted < num && free.size() > 1) {
            Point candidate = free.remove(rnd.nextInt(free.size()));
            if (snek != null && snek.getHead() != null
                    && Math.abs(candidate.x - snek.getHead().x) + Math.abs(candidate.y - snek.getHead().y) <= 2) {
                continue;
            }
            obstacles.add(candidate);
            planted++;
        }
        return planted;
    }

    private boolean isBlocked(Point candidate, Snake snek, Butterfly butterfly) {
        if (butterfly != null && butterfly.getPos() != null && butterfly.getPos().equals(candidate)) {
            return true;
        }
        if (snek != null) {
            if (snek.getHead() != null && snek.getHead().equals(candidate)) {
                return true;
            }
            if (snek.getBody() != null) {
                for (Point part : snek.getBody()) {
                    if (part.equals(candidate)) {
                        return true;
                    }
                }
            }
        }
        for (Point existing : obstacles) {
            if (existing.equals(candidate)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
