package com.comp2042;

import javafx.scene.paint.Color;
import java.util.prefs.Preferences;

public class Game {
    private Color color = Color.web("feffe4");
    private int width;
    private int height;
    private int score;
    private int maxScore;
    private double multiplier;
    private int scorePoints;
    private int highScore;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;

    private static final String HIGH_SCORE_KEY = "snake_garden_high_score";
    private final Preferences prefs = Preferences.userNodeForPackage(Game.class);

    public Game(int x, int y, boolean powerUp, char difficulty) {
        if (difficulty == 'E') {
            speed = 8.5;
            noBorder = true;
        } else if (difficulty == 'N') {
            speed = 8.5;
            noBorder = false;
        } else if (difficulty == 'H') {
            speed = 13;
            noBorder = false;
        }
        this.powerUp = powerUp;
        width = x;
        height = y;
        maxScore = x * y - 2;
        if (height > 50) {
            multiplier = 16;
        } else {
            multiplier = 32;
        }
        this.highScore = prefs.getInt(HIGH_SCORE_KEY, 0);
    }

    public boolean gameWon() {
        return score == maxScore;
    }

    public void incScore() {
        score++;
    }

    public void decMaxScore(int num) {
        this.maxScore -= (num - 1);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void resetScore() {
        score = 0;
        scorePoints = 0;
    }

    public Color getColor() {
        return color;
    }

    public double getMultiplier() {
        return multiplier;
    }

    public void addPoints(int n) {
        scorePoints += n;
        if (scorePoints > highScore) {
            highScore = scorePoints;
            prefs.putInt(HIGH_SCORE_KEY, highScore);
        }
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }
}
