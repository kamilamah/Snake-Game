package com.comp2042.model;

import javafx.scene.paint.Color;

/** Colour schemes the player can choose for the caterpillar. */
public enum SnakeSkin {
    /** Pink. */
    LIGHT_PINK("Rose", "#ffb3c6", "#ffc8dd", "#e57a9b"),
    /** Blue. */
    BABY_BLUE("Skye", "#a2d2ff", "#bde0fe", "#66a6e8"),
    /** Yellow. */
    DUSTY_PASTEL_YELLOW("Buttercup", "#ffe699", "#fff1bd", "#d9ad45"),
    /** Purple. */
    LILAC("Wisteria", "#d8bbff", "#e7d4ff", "#a678eb");

    private final String displayName;
    private final String headHex;
    private final String bodyHex;
    private final String accentHex;

    SnakeSkin(String displayName, String headHex, String bodyHex, String accentHex) {
        this.displayName = displayName;
        this.headHex = headHex;
        this.bodyHex = bodyHex;
        this.accentHex = accentHex;
    }

    /**
     * @return name shown in the menu
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return head colour
     */
    public Color getHeadColor() {
        return Color.web(headHex);
    }

    /**
     * @return body colour
     */
    public Color getBodyColor() {
        return Color.web(bodyHex);
    }

    /**
     * @return outline and detail colour
     */
    public Color getAccentColor() {
        return Color.web(accentHex);
    }
}
