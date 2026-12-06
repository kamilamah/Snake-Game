package com.comp2042.view;

import com.comp2042.model.GameMode;
import com.comp2042.model.SnakeSkin;

/** The choices the player has made in the menus. */
public class GameSettings {

    private GameMode mode = GameMode.CLASSIC;
    private SnakeSkin skin = SnakeSkin.LIGHT_PINK;
    private boolean nightMode;

    /** Creates the default settings: Classic, Rose, daytime. */
    public GameSettings() {
    }

    /**
     * @return chosen mode
     */
    public GameMode getMode() {
        return mode;
    }

    /**
     * @param mode chosen mode; null is ignored
     */
    public void setMode(GameMode mode) {
        if (mode != null) {
            this.mode = mode;
        }
    }

    /**
     * @return chosen colours
     */
    public SnakeSkin getSkin() {
        return skin;
    }

    /**
     * @param skin chosen colours; null is ignored
     */
    public void setSkin(SnakeSkin skin) {
        if (skin != null) {
            this.skin = skin;
        }
    }

    /**
     * @return true for the night garden
     */
    public boolean isNightMode() {
        return nightMode;
    }

    /**
     * @param nightMode true for the night garden
     */
    public void setNightMode(boolean nightMode) {
        this.nightMode = nightMode;
    }
}
