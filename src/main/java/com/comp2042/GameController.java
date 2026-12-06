package com.comp2042.controller;

import com.comp2042.model.Direction;
import com.comp2042.model.GameSession;
import com.comp2042.view.GameView;
import com.comp2042.view.Navigator;
import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/** Turns key presses into moves and runs the animation loop. */
public class GameController {

    private static final double MAX_FRAME_SECONDS = 0.1;

    private final GameSession session;
    private final GameView view;
    private final Navigator navigator;

    private boolean running;
    private long lastFrameNanos;
    private double accumulator;
    private double progress = 1.0;
    private Point previousHead;
    private List<Point> previousBody;

    private final AnimationTimer loop = new AnimationTimer() {
        @Override
        public void handle(long now) {
            double seconds = lastFrameNanos == 0 ? 0
                    : Math.min(MAX_FRAME_SECONDS, (now - lastFrameNanos) / 1_000_000_000.0);
            lastFrameNanos = now;
            update(seconds);
        }
    };

    /**
     * Creates the object.
     *
     * @param session   game being played
     * @param view      screen showing it
     * @param navigator used to leave the screen
     */
    public GameController(GameSession session, GameView view, Navigator navigator) {
        this.session = session;
        this.view = view;
        this.navigator = navigator;
        rememberPositions();
    }

    /** Starts the animation loop. The caterpillar waits for an arrow key. */
    public void start() {
        loop.start();
    }

    /** Stops the animation loop for good. */
    public void stop() {
        running = false;
        loop.stop();
    }

    /** Starts the run again. */
    public void restart() {
        running = false;
        accumulator = 0;
        progress = 1.0;
        session.restart();
        rememberPositions();
        view.reset();
    }

    /**
     * Reacts to a key: arrows steer, P pauses, TAB restarts, +/- toggle full screen
     * and ESC returns to the menu.
     *
     * @param code key pressed
     */
    public void handle(KeyCode code) {
        if (code.isArrowKey() && !session.isOver()) {
            running = true;
            view.setBanner(null);
            session.turn(Direction.valueOf(code.name()));
        } else if (code == KeyCode.P && !session.isOver()) {
            running = false;
            view.setBanner("Paused - press an arrow key");
        } else if (code == KeyCode.TAB) {
            restart();
        } else if (code == KeyCode.PLUS || code == KeyCode.EQUALS) {
            navigator.setFullScreen(true);
        } else if (code == KeyCode.MINUS) {
            navigator.setFullScreen(false);
        } else if (code == KeyCode.ESCAPE) {
            navigator.showMainMenu();
        }
    }

    private void update(double seconds) {
        if (running && !session.isOver()) {
            advance(seconds);
        }
        view.render(previousHead, previousBody, progress, seconds);
    }

    private void advance(double seconds) {
        accumulator += seconds;
        // Speed can change mid-loop (speed burst or new level), so read it each time
        while (running && accumulator >= 1.0 / session.getSpeed()) {
            accumulator -= 1.0 / session.getSpeed();
            step();
        }
        if (running) {
            progress = Math.min(1.0, accumulator * session.getSpeed());
        }
        view.updateScoreLabel();
    }

    private void step() {
        rememberPositions();
        Point target = session.getButterfly().getPosition();
        javafx.scene.paint.Color color = session.getButterfly().getType().getUpperWingColor();
        GameSession.StepResult result = session.step();
        switch (result) {
            case CAUGHT:
                view.sparkle(target, color);
                break;
            case LEVEL_COMPLETE:
                view.sparkle(target, color);
                view.setBanner("Next: " + session.getGame().getLevel().getDisplayName() + " - press an arrow key");
                rememberPositions();
                running = false;
                accumulator = 0;
                progress = 1.0;
                break;
            case WON:
                view.sparkle(target, color);
                finish(true);
                break;
            case DIED:
                finish(false);
                break;
            default:
                break;
        }
    }

    private void finish(boolean won) {
        running = false;
        accumulator = 0;
        progress = 1.0;
        view.updateScoreLabel();
        view.showSummary(won);
    }

    private void rememberPositions() {
        previousHead = session.getSnake().getHead();
        previousBody = new ArrayList<>(session.getSnake().getBody());
    }
}
