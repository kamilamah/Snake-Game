package com.comp2042.view;

import com.comp2042.model.butterfly.ButterflyType;
import com.comp2042.persistence.ScoreStore;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/** The "How to Play" and "Collection" pop-ups. */
final class MenuOverlays {

    private MenuOverlays() {
    }

    /**
     * Shows the rules on top of a screen.
     *
     * @param root screen to cover
     */
    static void showHowToPlay(StackPane root) {
        StackPane backdrop = new StackPane();
        backdrop.setStyle("-fx-background-color: rgba(45, 38, 52, 0.45);");

        VBox modal = new VBox(12);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxWidth(480);
        modal.setMaxHeight(470);
        modal.setPadding(new Insets(24, 28, 24, 28));
        modal.setStyle(
                "-fx-background-color: #fffcf7; " +
                        "-fx-background-radius: 24px; " +
                        "-fx-border-color: #c5dec0; " +
                        "-fx-border-width: 3px; " +
                        "-fx-border-radius: 24px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.28), 20, 0, 0, 6);"
        );

        Label header = new Label("How to Play");
        header.setFont(new Font("Georgia", 25));
        header.setStyle("-fx-text-fill: #4f6b49; -fx-font-weight: bold;");

        VBox rulesList = new VBox(9);
        rulesList.setAlignment(Pos.CENTER_LEFT);
        rulesList.setPadding(new Insets(6, 8, 6, 8));

        rulesList.getChildren().addAll(
                createRuleRow("Easy Mode", "Slower movement speed & fewer bushes"),
                createRuleRow("Classic Mode", "Standard speed & normal garden survival"),
                createRuleRow("Adventure", "Three levels: reach each butterfly target"),
                createRuleRow("Arrow Keys", "Guide your caterpillar & avoid walls/bushes"),
                createRuleRow("P / TAB / ESC", "Pause (P), Restart (TAB), or Main Menu (ESC)")
        );

        Button closeBtn = UiStyles.menuButton("Got It!", "#ffe5ec", "#e6b2c6", "#5c4352");
        closeBtn.setPrefWidth(160);
        closeBtn.setOnAction(e -> root.getChildren().remove(backdrop));

        modal.getChildren().addAll(header, rulesList, closeBtn);
        backdrop.getChildren().add(modal);
        root.getChildren().add(backdrop);
    }

    private static HBox createRuleRow(String badgeText, String descText) {
        Label badge = new Label(badgeText);
        badge.setFont(new Font("Georgia", 11.5));
        badge.setMinWidth(112);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle(
                "-fx-background-color: #eaf6e3; " +
                        "-fx-text-fill: #4f6b49; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 5 10 5 10; " +
                        "-fx-background-radius: 12px;"
        );

        Label desc = new Label(descText);
        desc.setFont(new Font("Georgia", 12.5));
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #5c4d58;");

        HBox row = new HBox(12, badge, desc);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Shows which butterflies have been caught.
     *
     * @param root  screen to cover
     * @param store lifetime catch counts
     */
    static void showCollection(StackPane root, ScoreStore store) {
        StackPane backdrop = new StackPane();
        backdrop.setStyle("-fx-background-color: rgba(45, 38, 52, 0.45);");

        VBox modal = new VBox(12);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxWidth(520);
        modal.setMaxHeight(485);
        modal.setPadding(new Insets(22, 26, 22, 26));
        modal.setStyle(
                "-fx-background-color: #fffcf7; " +
                        "-fx-background-radius: 24px; " +
                        "-fx-border-color: #d8c4f2; " +
                        "-fx-border-width: 3px; " +
                        "-fx-border-radius: 24px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.28), 20, 0, 0, 6);"
        );

        Label header = new Label("Butterfly Collection");
        header.setFont(new Font("Georgia", 24));
        header.setStyle("-fx-text-fill: #5e467a; -fx-font-weight: bold;");

        VBox listContainer = new VBox(8);
        listContainer.setAlignment(Pos.CENTER);

        for (ButterflyType type : ButterflyType.values()) {
            int count = store.get(type.storageKey());
            boolean unlocked = count > 0;
            listContainer.getChildren().add(createButterflyEntryCard(type, count, unlocked));
        }

        Button closeBtn = UiStyles.menuButton("Close", "#ffe5ec", "#e6b2c6", "#5c4352");
        closeBtn.setPrefWidth(180);
        closeBtn.setOnAction(e -> root.getChildren().remove(backdrop));

        modal.getChildren().addAll(header, listContainer, closeBtn);
        backdrop.getChildren().add(modal);
        root.getChildren().add(backdrop);
    }

    private static HBox createButterflyEntryCard(ButterflyType type, int count, boolean unlocked) {
        Canvas iconCanvas = new Canvas(40, 36);
        GraphicsContext ig = iconCanvas.getGraphicsContext2D();
        if (unlocked) {
            ButterflyRenderer.drawMiniButterflyIcon(ig, 20, 18, 11.5, type.getUpperWingColor(), type.getLowerWingColor());
        } else {
            ButterflyRenderer.drawMiniButterflyIcon(ig, 20, 18, 11.5, Color.web("#d8d2dc"), Color.web("#e8e3ec"));
        }

        Label nameLabel = new Label(unlocked ? type.getDisplayName() : "??? Undiscovered");
        nameLabel.setFont(new Font("Georgia", 13));
        nameLabel.setStyle(unlocked
                ? "-fx-text-fill: #4a3b47; -fx-font-weight: bold;"
                : "-fx-text-fill: #9b91a1; -fx-font-weight: bold;");

        Label effectLabel = new Label(unlocked ? type.getEffect() : "Collect in the garden to reveal");
        effectLabel.setFont(new Font("Georgia", 11));
        effectLabel.setStyle("-fx-text-fill: #7d707d;");

        VBox textCol = new VBox(2, nameLabel, effectLabel);
        textCol.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label rarityBadge = new Label(type.getRarity());
        rarityBadge.setFont(new Font("Georgia", 11));
        rarityBadge.setStyle(getRarityBadgeStyle(type.getRarity(), unlocked));

        Label countLabel = new Label(unlocked ? ("Caught: " + count) : "Locked");
        countLabel.setFont(new Font("Georgia", 11));
        countLabel.setStyle("-fx-text-fill: #6e5e6d; -fx-font-weight: bold;");

        VBox rightCol = new VBox(3, rarityBadge, countLabel);
        rightCol.setAlignment(Pos.CENTER_RIGHT);

        HBox row = new HBox(10, iconCanvas, textCol, spacer, rightCol);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6, 12, 6, 12));
        row.setStyle(unlocked
                ? "-fx-background-color: #ffffff; -fx-border-color: #e6dce8; -fx-border-width: 1.5px; -fx-border-radius: 14px; -fx-background-radius: 14px;"
                : "-fx-background-color: #f7f4f8; -fx-border-color: #e8e2ea; -fx-border-width: 1px; -fx-border-radius: 14px; -fx-background-radius: 14px;");
        return row;
    }

    private static String getRarityBadgeStyle(String rarity, boolean unlocked) {
        if (!unlocked) {
            return "-fx-background-color: #ebe6ed; -fx-text-fill: #8c8291; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
        }
        switch (rarity) {
            case "Common":
                return "-fx-background-color: #ffe5ec; -fx-text-fill: #8c4a60; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
            case "Uncommon":
                return "-fx-background-color: #f3e8ff; -fx-text-fill: #6b469c; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
            case "Rare":
                return "-fx-background-color: #e0f4ff; -fx-text-fill: #2c6e91; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
            case "Epic":
                return "-fx-background-color: #fff3bf; -fx-text-fill: #8c6514; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
            default:
                return "-fx-background-color: linear-gradient(to right, #ffd6e7, #e0c3fc, #bde0fe); -fx-text-fill: #4a2c6b; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
        }
    }
}
