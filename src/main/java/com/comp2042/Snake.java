package com.comp2042.model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The player's caterpillar: where it is and how it moves. Drawing is done by the view. */
public class Snake {

    private final int width;
    private final int height;
    private final Obstacle obstacle;
    private final List<Point> body = new ArrayList<>();
    private Point head;
    private Direction direction = Direction.LEFT;
    private boolean dead;

    /**
     * Places a three-cell caterpillar in the middle of the board, facing left.
     *
     * @param width    board width in cells
     * @param height   board height in cells
     * @param obstacle bushes the caterpillar can crash into
     */
    public Snake(int width, int height, Obstacle obstacle) {
        this.width = width;
        this.height = height;
        this.obstacle = obstacle;
        this.head = new Point(width / 2, height / 2);
        body.add(new Point(head.x + 2, head.y));
        body.add(new Point(head.x + 1, head.y));
    }

    /**
     * Moves one cell. Hitting a wall, a bush or the body kills the caterpillar instead.
     *
     * @param next direction to move
     */
    public void move(Direction next) {
        if (dead) {
            return;
        }
        direction = next;
        Point target = new Point(head.x + next.dx(), head.y + next.dy());
        boolean outside = target.x < 0 || target.x >= width || target.y < 0 || target.y >= height;
        // Index 0 is the tail tip, which moves out of the way during this step
        if (outside || obstacle.contains(target) || body.subList(1, body.size()).contains(target)) {
            dead = true;
            return;
        }
        body.add(head);
        body.remove(0);
        head = target;
    }

    /** Makes the caterpillar one segment longer. */
    public void grow() {
        body.add(0, new Point(body.get(0)));
    }

    /**
     * Tests whether a cell is covered by the caterpillar.
     *
     * @param cell cell to test
     * @return true if the head or body is there
     */
    public boolean occupies(Point cell) {
        return head.equals(cell) || body.contains(cell);
    }

    /**
     * @return a copy of the head position
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * @return read-only body cells, ordered from tail to neck
     */
    public List<Point> getBody() {
        return Collections.unmodifiableList(body);
    }

    /**
     * @return direction of the last move
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * @return true once the caterpillar has crashed
     */
    public boolean isDead() {
        return dead;
    }
}
