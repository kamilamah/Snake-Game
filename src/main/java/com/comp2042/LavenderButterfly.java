package com.comp2042;

import java.util.Random;

public class LavenderButterfly extends Butterfly {

    public LavenderButterfly(int width, int height, Snake snek, Obstacle obstacle) {
        super(width, height, snek, obstacle);
        this.points = 10;
    }

    @Override
    public Game.ButterflyType getButterflyType() {
        return Game.ButterflyType.LAVENDER_WING;
    }

    @Override
    public double applyEffect(Game game, Snake snek, Obstacle obstacle) {
        snek.ignoreBorders(false);
        Random rnd = new Random();
        int baseBatch = game.getGameMode().getObstacleBatchSize();
        int count = (game.getGameMode() == Game.GameMode.EASY)
                ? 1
                : rnd.nextInt(Math.max(1, baseBatch)) + 2;
        int planted = obstacle.newObstacles(snek, this, count);
        game.decMaxScore(planted);
        return game.getSpeed();
    }
}