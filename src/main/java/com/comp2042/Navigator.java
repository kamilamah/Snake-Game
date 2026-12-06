package com.comp2042.view;

/** The screen changes that views and controllers may ask for. */
public interface Navigator {

    /** Shows the title screen. */
    void showMainMenu();

    /** Shows the caterpillar and time-of-day choices. */
    void showCustomize();

    /** Starts a new game with the current settings. */
    void startGame();

    /**
     * Enters or leaves full screen.
     *
     * @param fullScreen true to fill the whole display
     */
    void setFullScreen(boolean fullScreen);
}
