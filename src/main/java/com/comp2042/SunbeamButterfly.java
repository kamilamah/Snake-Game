package com.comp2042;

public class SunbeamButterfly extends Butterfly {

    public SunbeamButterfly(int width, int height, Snake snek, Obstacle obstacle) {
        super(width, height, snek, obstacle);
        this.points = 25;
    }

    @Override
    public Game.ButterflyType getButterflyType() {
        return Game.ButterflyType.SUNBEAM_SWALLOWTAIL;
    }
}
