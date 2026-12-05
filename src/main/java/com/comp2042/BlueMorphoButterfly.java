package com.comp2042;

public class BlueMorphoButterfly extends Butterfly {

    public BlueMorphoButterfly(int width, int height, Snake snek, Obstacle obstacle) {
        super(width, height, snek, obstacle);
        this.points = 20;
    }

    @Override
    public Game.ButterflyType getButterflyType() {
        return Game.ButterflyType.BLUE_MORPHO;
    }

    @Override
    public double applyEffect(Game game, Snake snek, Obstacle obstacle) {
        snek.ignoreBorders(false);
        return game.getSpeed();
    }
}