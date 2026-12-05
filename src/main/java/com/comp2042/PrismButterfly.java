package com.comp2042;

public class PrismButterfly extends Butterfly {
    private final double speedBonus = 2.0;

    public PrismButterfly(int width, int height, Snake snek, Obstacle obstacle) {
        super(width, height, snek, obstacle);
        this.points = 15;
    }

    public double getSpeedBonus() {
        return speedBonus;
    }

    @Override
    public Game.ButterflyType getButterflyType() {
        return Game.ButterflyType.PRISM_FAIRY;
    }

    @Override
    public double applyEffect(Game game, Snake snek, Obstacle obstacle) {
        snek.ignoreBorders(false);
        return game.getSpeed() + speedBonus;
    }
}