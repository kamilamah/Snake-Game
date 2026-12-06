package com.comp2042.view;

import javafx.scene.control.Button;
import javafx.scene.text.Font;

final class UiStyles {

    private UiStyles() {
    }

    /**
     * @param text      label
     * @param bgHex     background colour
     * @param borderHex border colour
     * @param textHex   text colour
     * @return the button
     */
    static Button pillButton(String text, String bgHex, String borderHex, String textHex) {
        Button btn = new Button(text);
        btn.setFont(new Font("Georgia", 14));
        btn.setFocusTraversable(false);
        String base =
                "-fx-background-color: " + bgHex + "; " +
                        "-fx-text-fill: " + textHex + "; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: " + borderHex + "; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 18px; " +
                        "-fx-background-radius: 18px; " +
                        "-fx-padding: 8 16 8 16; " +
                        "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #ffffff; " +
                        "-fx-text-fill: #4a3b47; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: " + borderHex + "; " +
                        "-fx-border-width: 2.5px; " +
                        "-fx-border-radius: 18px; " +
                        "-fx-background-radius: 18px; " +
                        "-fx-padding: 8 16 8 16; " +
                        "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    /**
     * Creates a secondary menu button.
     *
     * @param text      label
     * @param bgHex     background colour
     * @param borderHex border colour
     * @param textHex   text colour
     * @return the button
     */
    static Button menuButton(String text, String bgHex, String borderHex, String textHex) {
        Button btn = new Button(text);
        btn.setFont(new Font("Georgia", 14));
        String base =
                "-fx-background-color: " + bgHex + "; " +
                        "-fx-text-fill: " + textHex + "; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: " + borderHex + "; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 20px; " +
                        "-fx-background-radius: 20px; " +
                        "-fx-padding: 8 18 8 18; " +
                        "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #ffffff; " +
                        "-fx-text-fill: " + textHex + "; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: " + borderHex + "; " +
                        "-fx-border-width: 2.5px; " +
                        "-fx-border-radius: 20px; " +
                        "-fx-background-radius: 20px; " +
                        "-fx-padding: 8 18 8 18; " +
                        "-fx-cursor: hand;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }
}
