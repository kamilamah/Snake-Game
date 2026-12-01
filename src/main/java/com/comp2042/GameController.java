package com.comp2042;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.awt.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;
import java.util.Random;

public class GameController {
    private Snake snek;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private String coinSoundPath = "resources/views/res/coinSound.wav";
    private Obstacle obstacle;

    public static KeyCode key = KeyCode.LEFT;
    public static KeyCode lastKey = KeyCode.LEFT;

    // Input queue prevents dropped inputs during fast double-turns
    private final Queue<KeyCode> inputQueue = new ArrayDeque<>();

    // Smooth movement timing & previous-tick positions for interpolation
    private boolean running = false;
    private double currentRate;
    private long lastFrameNanos = 0;
    private double moveAccumulator = 0.0;

    private Point prevHead;
    private ArrayList<Point> prevBody = new ArrayList<>();

    private int legacyScoreMultiplier = 2;

    private void calculateBonusScore() {
        int bonus = game.getScorePoints() * legacyScoreMultiplier;
        System.out.println("Bonus score: " + bonus);
    }

    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;

        this.currentRate = game.getSpeed();
        syncPreviousPositions();
        renderFrame(1.0);
        gameLoop.start();
    }

    private void syncPreviousPositions() {
        prevHead = new Point(snek.getHead());
        prevBody = new ArrayList<>();
        for (Point p : snek.getBody()) {
            prevBody.add(new Point(p));
        }
    }

    private final AnimationTimer gameLoop = new AnimationTimer() {
        @Override
        public void handle(long now) {
            if (lastFrameNanos == 0) {
                lastFrameNanos = now;
                return;
            }
            double deltaSeconds = (now - lastFrameNanos) / 1_000_000_000.0;
            lastFrameNanos = now;

            // Clamp delta in case window was dragged or unfocused
            if (deltaSeconds > 0.1) {
                deltaSeconds = 0.1;
            }

            if (!running || snek.getDead() || game.gameWon()) {
                return;
            }

            double stepDuration = 1.0 / currentRate;
            moveAccumulator += deltaSeconds;

            while (moveAccumulator >= stepDuration) {
                moveAccumulator -= stepDuration;
                stepGridLogic();
                if (snek.getDead() || game.gameWon()) {
                    moveAccumulator = 0;
                    renderFrame(1.0);
                    return;
                }
            }

            double progress = Math.min(1.0, moveAccumulator / stepDuration);
            renderFrame(progress);
        }
    };

    private void stepGridLogic() {
        // Save positions before moving so we can smoothly interpolate toward the new tile
        syncPreviousPositions();

        // Apply next queued direction if available
        if (!inputQueue.isEmpty()) {
            lastKey = key;
            key = inputQueue.poll();
        }

        if (key.equals(KeyCode.LEFT)) {
            snek.move('L');
        } else if (key.equals(KeyCode.RIGHT)) {
            snek.move('R');
        } else if (key.equals(KeyCode.UP)) {
            snek.move('U');
        } else if (key.equals(KeyCode.DOWN)) {
            snek.move('D');
        }

        if (!snek.getDead() && snek.ateCoin(coin)) {
            powerCoin();
            game.incScore();
            if (game.gameWon()) {
                gameView.gameWon();
                gameView.updateScoreLabel();
                return;
            }
            newCoin();
        }

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();
    }

    private void renderFrame(double progress) {
        gameView.drawSmoothGrid(coin, snek, prevHead, prevBody, progress, obstacle);
    }

    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();

        if (code.isArrowKey() && !snek.getDead() && !game.gameWon()) {
            running = true;
            queueDirection(code);
        }

        if (code.equals(KeyCode.P)) {
            running = false;
        }

        if (code.equals(KeyCode.TAB)) {
            reset();
        }

        if (code.equals(KeyCode.PLUS) || code.equals(KeyCode.EQUALS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
            gameView.scoreLabel.setStyle("-fx-font-size: 35;");
        }

        if (code.equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snek, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
            gameView.scoreLabel.setStyle("-fx-font-size: 15;");
        }

        if (code.equals(KeyCode.ESCAPE)) {
            running = false;
            gameLoop.stop();
            Main.getViewManager().getGameStage().close();
            Main.getViewManager().initalizeMainMenu();
        }
    }

    private void queueDirection(KeyCode newKey) {
        if (!newKey.isArrowKey() || inputQueue.size() >= 2) {
            return;
        }
        // Compare against the last queued direction (or current direction if queue is empty)
        KeyCode referenceDir = inputQueue.isEmpty() ? key : ((ArrayDeque<KeyCode>) inputQueue).peekLast();

        if (newKey.equals(referenceDir)) {
            return;
        }
        if (newKey.equals(KeyCode.LEFT) && !referenceDir.equals(KeyCode.RIGHT)) {
            inputQueue.offer(newKey);
        } else if (newKey.equals(KeyCode.RIGHT) && !referenceDir.equals(KeyCode.LEFT)) {
            inputQueue.offer(newKey);
        } else if (newKey.equals(KeyCode.DOWN) && !referenceDir.equals(KeyCode.UP)) {
            inputQueue.offer(newKey);
        } else if (newKey.equals(KeyCode.UP) && !referenceDir.equals(KeyCode.DOWN)) {
            inputQueue.offer(newKey);
        }
    }

    public void reset() {
        running = false;
        moveAccumulator = 0.0;
        inputQueue.clear();

        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        currentRate = game.getSpeed();
        key = KeyCode.LEFT;
        lastKey = KeyCode.LEFT;
        game.resetScore();
        obstacle.reset();
        gameView.resetTurns();

        syncPreviousPositions();

        gameView.gameWon();
        gameView.gameOver(snek);
        gameView.updateScoreLabel();

        renderFrame(1.0);
    }

    private void powerCoin() {
        currentRate = game.getSpeed();
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            currentRate = game.getSpeed() + tempCoin.getSpeedBonus();
        } else if (coin.getClass().equals(SilverCoin.class)) {
            Random rnd = new Random();
            obstacle.newObstacles(snek, coin, rnd.nextInt(game.getWidth() * game.getHeight() / 20) + 3);
            game.decMaxScore(obstacle.getObstacles().size());
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    private void newCoin() {
        if (game.isPowerUp()) {
            Random rnd = new Random();
            int ran = rnd.nextInt(12);
            if (ran == 1) {
                coin = new GoldCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            } else if (ran == 2) {
                coin = new RainbowCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            } else if (ran == 3) {
                coin = new BlueCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            } else if (ran == 4 && obstacle.getObstacles().size() == 0) {
                coin = new SilverCoin(game.getWidth(), game.getHeight(), snek, obstacle);
            } else {
                coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
            }
        } else {
            coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);
        }
    }
}
