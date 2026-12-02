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
    private static final Preferences prefs = Preferences.userNodeForPackage(Game.class);

    public enum ButterflyType {
        ROSE_MONARCH("Blush Rose Monarch", "Common", "Standard garden butterfly (+10 pts)", "#ff7aa2", "#ffa6c1", "#592e3e"),
        LILAC_LACEWING("Frosted Lilac Lacewing", "Uncommon", "Spawns garden pebbles (+10 pts)", "#c77dff", "#e0aaff", "#3c096c"),
        BLUE_MORPHO("Moonlit Sky Morpho", "Rare", "Pass through garden borders (+10 pts)", "#4cc9f0", "#72efdd", "#1d3557"),
        GOLD_SWALLOWTAIL("Sunbeam Swallowtail", "Epic", "Bonus points treasure (+15 pts)", "#ffc300", "#ffd60a", "#663d00"),
        RAINBOW_PRISM("Iridescent Prism Fairy", "Legendary", "Grants a burst of speed (+10 pts)", "#ff8fab", "#90dbf4", "#4a2c6b");

        private final String displayName;
        private final String rarity;
        private final String effectDesc;
        private final String upperHex;
        private final String lowerHex;
        private final String trimHex;

        ButterflyType(String displayName, String rarity, String effectDesc, String upperHex, String lowerHex, String trimHex) {
            this.displayName = displayName;
            this.rarity = rarity;
            this.effectDesc = effectDesc;
            this.upperHex = upperHex;
            this.lowerHex = lowerHex;
            this.trimHex = trimHex;
        }

        public String getDisplayName() { return displayName; }
        public String getRarity() { return rarity; }
        public String getEffectDesc() { return effectDesc; }
        public Color getUpperColor() { return Color.web(upperHex); }
        public Color getLowerColor() { return Color.web(lowerHex); }
        public Color getTrimColor() { return Color.web(trimHex); }
    }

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

    public static void recordButterflyCaught(Coin coin) {
        if (coin == null) return;
        ButterflyType type;
        if (coin instanceof GoldCoin) {
            type = ButterflyType.GOLD_SWALLOWTAIL;
        } else if (coin instanceof RainbowCoin) {
            type = ButterflyType.RAINBOW_PRISM;
        } else if (coin instanceof BlueCoin) {
            type = ButterflyType.BLUE_MORPHO;
        } else if (coin instanceof SilverCoin) {
            type = ButterflyType.LILAC_LACEWING;
        } else {
            type = ButterflyType.ROSE_MONARCH;
        }
        String key = "butterfly_count_" + type.name();
        int current = prefs.getInt(key, 0);
        prefs.putInt(key, current + 1);
    }

    public static int getButterflyCaughtCount(ButterflyType type) {
        return prefs.getInt("butterfly_count_" + type.name(), 0);
    }

    public static int getSavedHighScore() {
        return prefs.getInt(HIGH_SCORE_KEY, 0);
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
