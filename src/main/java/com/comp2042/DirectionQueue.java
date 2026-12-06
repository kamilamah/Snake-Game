package com.comp2042.model;

import java.util.ArrayDeque;
import java.util.Deque;

/**
    refuses turns that would reverse the caterpillar into itself.
 */
public class DirectionQueue {

    private static final int CAPACITY = 2;

    private final Deque<Direction> pending = new ArrayDeque<>();
    private Direction current;

    /**
     * @param initial direction of travel before any key is pressed
     */
    public DirectionQueue(Direction initial) {
        this.current = initial;
    }

    /**
     * @param next requested direction
     * @return true if accepted; false if null, repeated, a U-turn or the queue is full
     */
    public boolean offer(Direction next) {
        Direction last = pending.isEmpty() ? current : pending.peekLast();
        if (next == null || pending.size() >= CAPACITY || next == last || next.isOpposite(last)) {
            return false;
        }
        pending.add(next);
        return true;
    }

    /**
     * Advances to the next queued turn, if there is one.
     *
     * @return the direction to move in for this step
     */
    public Direction next() {
        if (!pending.isEmpty()) {
            current = pending.poll();
        }
        return current;
    }
}
