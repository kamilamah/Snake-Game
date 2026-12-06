package com.comp2042.model;

import com.comp2042.model.butterfly.Butterfly;
import com.comp2042.model.butterfly.ButterflyFactory;

/**
 * It has no user interface code, so whole turns can be unit tested.
 */
public class GameSession {

    /** What happened during a step. */
    public enum StepResult {
        /** An ordinary move. */
        MOVED,
        /** A butterfly was caught. */
        CAUGHT,
        /** A catch finished a level and the next one is ready. */
        LEVEL_COMPLETE,
        /** The caterpillar crashed. */
        DIED,
        /** The game has been won. */
        WON
    }

    private final Game game;
    private final ButterflyFactory factory;
    private final Obstacle obstacle;
    private Snake snake;
    private Butterfly butterfly;
    private DirectionQueue directions;
    private double speed;

    /**
     * @param game     rules and score
     * @param factory  creates butterflies
     * @param obstacle bushes for this board
     */
    public GameSession(Game game, ButterflyFactory factory, Obstacle obstacle) {
        this.game = game;
        this.factory = factory;
        this.obstacle = obstacle;
        prepareBoard();
    }

    /** Restarts the whole run. */
    public void restart() {
        game.reset();
        prepareBoard();
    }

    private void prepareBoard() {
        obstacle.reset();
        snake = new Snake(game.getWidth(), game.getHeight(), obstacle);
        if (game.getMode() == GameMode.ADVENTURE) {
            game.reduceCapacity(obstacle.plantAll(game.getLevel().bushes()));
        }
        butterfly = factory.createCommon(game.getWidth(), game.getHeight(), snake, obstacle);
        directions = new DirectionQueue(Direction.LEFT);
        speed = game.getSpeed();
    }

    /**
     * Requests a turn.
     *
     * @param direction new direction
     * @return true if the turn was accepted
     */
    public boolean turn(Direction direction) {
        return directions.offer(direction);
    }

    /**
     * Moves the caterpillar one cell and applies the consequences.
     *
     * @return what happened
     */
    public StepResult step() {
        if (snake.isDead()) {
            return StepResult.DIED;
        }
        if (game.isWon()) {
            return StepResult.WON;
        }
        snake.move(directions.next());
        if (snake.isDead()) {
            return StepResult.DIED;
        }
        if (!snake.getHead().equals(butterfly.getPosition())) {
            return StepResult.MOVED;
        }
        return collect();
    }

    private StepResult collect() {
        snake.grow();
        game.recordCatch(butterfly.getType());
        speed = butterfly.applyEffect(game, snake, obstacle);
        game.addPoints(butterfly.getPoints());
        if (game.isLevelComplete()) {
            game.advanceLevel();
            if (!game.isWon()) {
                prepareBoard();
                return StepResult.LEVEL_COMPLETE;
            }
        }
        if (game.isWon()) {
            return StepResult.WON;
        }
        butterfly = factory.createRandom(game.getWidth(), game.getHeight(), snake, obstacle);
        return StepResult.CAUGHT;
    }

    /**
     * @return true if no further steps are possible
     */
    public boolean isOver() {
        return snake.isDead() || game.isWon();
    }

    /**
     * @return cells per second at the moment
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * @return rules and score
     */
    public Game getGame() {
        return game;
    }

    /**
     * @return the caterpillar
     */
    public Snake getSnake() {
        return snake;
    }

    /**
     * @return the butterfly waiting to be caught
     */
    public Butterfly getButterfly() {
        return butterfly;
    }

    /**
     * @return the bushes
     */
    public Obstacle getObstacle() {
        return obstacle;
    }
}
