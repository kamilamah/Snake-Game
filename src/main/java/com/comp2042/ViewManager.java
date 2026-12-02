package com.comp2042;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.net.URL;

public class ViewManager {

    private Stage primaryStage = new Stage();
    private StackPane root;
    private Stage gameStage;
    private Image snakeLogo;

    public ViewManager() {
        try {
            URL logoUrl = getClass().getResource("/views/res/SnakeLogoWhite.png");
            if (logoUrl == null) {
                logoUrl = getClass().getResource("/resources/views/res/SnakeLogoWhite.png");
            }
            if (logoUrl != null) {
                snakeLogo = new Image(logoUrl.toExternalForm());
            }
        } catch (Exception ignored) {
        }
    }

    public void initalizeMainMenu() {
        double width = 680;
        double height = 560;

        root = new StackPane();

        // 1. Illustrated Garden Canvas Background
        Canvas bgCanvas = new Canvas(width, height);
        drawTitleGardenScene(bgCanvas.getGraphicsContext2D(), width, height);

        // 2. Center Cottagecore Title Card
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(460);
        card.setMaxHeight(410);
        card.setPadding(new Insets(30, 36, 30, 36));
        card.setStyle(
                "-fx-background-color: rgba(255, 252, 247, 0.92); " +
                "-fx-background-radius: 28px; " +
                "-fx-border-color: #d8e6cf; " +
                "-fx-border-width: 3px; " +
                "-fx-border-radius: 28px; " +
                "-fx-effect: dropshadow(gaussian, rgba(95, 115, 88, 0.22), 18, 0, 0, 6);"
        );

        // Main Title
        DropShadow titleGlow = new DropShadow();
        titleGlow.setColor(Color.web("#ffd6e7", 0.85));
        titleGlow.setRadius(8);

        Label titleLabel = new Label("Fairy Caterpillar");
        titleLabel.setFont(new Font("Georgia", 42));
        titleLabel.setStyle("-fx-text-fill: #4f6b49; -fx-font-weight: bold;");
        titleLabel.setEffect(titleGlow);

        // Saved High Score Pill ("Best Score")
        int savedHighScore = Game.getSavedHighScore();
        Label highScoreBadge = new Label("★  Best Score: " + savedHighScore + "  ★");
        highScoreBadge.setFont(new Font("Georgia", 15));
        highScoreBadge.setStyle(
                "-fx-background-color: #fff8db; " +
                "-fx-text-fill: #7a6236; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #ebd38c; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 16px; " +
                "-fx-background-radius: 16px; " +
                "-fx-padding: 7 22 7 22;"
        );

        // Primary Start Button
        Button startButton = new Button("Start Game");
        startButton.setFont(new Font("Georgia", 20));
        startButton.setPrefWidth(260);
        String startBaseStyle =
                "-fx-background-color: linear-gradient(to bottom, #ffe5ec, #ffd1df); " +
                "-fx-text-fill: #5c4352; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #e6b2c6; " +
                "-fx-border-width: 2.5px; " +
                "-fx-border-radius: 24px; " +
                "-fx-background-radius: 24px; " +
                "-fx-padding: 12 36 12 36; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(168, 120, 140, 0.28), 10, 0, 0, 4);";

        String startHoverStyle =
                "-fx-background-color: linear-gradient(to bottom, #ffd6e2, #ffc2d4); " +
                "-fx-text-fill: #4f3746; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #d99bb3; " +
                "-fx-border-width: 2.5px; " +
                "-fx-border-radius: 24px; " +
                "-fx-background-radius: 24px; " +
                "-fx-padding: 12 36 12 36; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(168, 120, 140, 0.42), 14, 0, 0, 5);";

        startButton.setStyle(startBaseStyle);
        startButton.setOnMouseEntered(e -> startButton.setStyle(startHoverStyle));
        startButton.setOnMouseExited(e -> startButton.setStyle(startBaseStyle));
        startButton.setOnAction(e -> {
            MainMenuController controller = new MainMenuController();
            controller.handleStart();
        });

        // How to Play Button (underneath Start Game)
        Button howToPlayButton = createSecondaryMenuButton("How to Play", "#f3f9ec", "#c5dec0", "#4f6b49");
        howToPlayButton.setPrefWidth(260);
        howToPlayButton.setOnAction(e -> showHowToPlayOverlay());

        // Butterfly Collection Button
        int unlockedCount = 0;
        for (Game.ButterflyType t : Game.ButterflyType.values()) {
            if (Game.getButterflyCaughtCount(t) > 0) unlockedCount++;
        }
        Button collectionButton = createSecondaryMenuButton(
                "Butterfly Collection (" + unlockedCount + "/" + Game.ButterflyType.values().length + ")",
                "#f6eeff", "#d8c4f2", "#5e467a"
        );
        collectionButton.setPrefWidth(260);
        collectionButton.setOnAction(e -> showButterflyCollectionOverlay());

        card.getChildren().addAll(
                titleLabel,
                highScoreBadge,
                startButton,
                howToPlayButton,
                collectionButton
        );

        root.getChildren().addAll(bgCanvas, card);

        Scene mainScene = new Scene(root, width, height);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        if (snakeLogo != null) {
            primaryStage.getIcons().add(snakeLogo);
        }
        primaryStage.setTitle("Fairy Caterpillar — Garden Edition");
        primaryStage.show();
    }

    private Button createSecondaryMenuButton(String text, String bgHex, String borderHex, String textHex) {
        Button btn = new Button(text);
        btn.setFont(new Font("Georgia", 15));
        String base =
                "-fx-background-color: " + bgHex + "; " +
                "-fx-text-fill: " + textHex + "; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: " + borderHex + "; " +
                "-fx-border-width: 2px; " +
                "-fx-border-radius: 20px; " +
                "-fx-background-radius: 20px; " +
                "-fx-padding: 9 24 9 24; " +
                "-fx-cursor: hand;";
        String hover =
                "-fx-background-color: #ffffff; " +
                "-fx-text-fill: " + textHex + "; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: " + borderHex + "; " +
                "-fx-border-width: 2.5px; " +
                "-fx-border-radius: 20px; " +
                "-fx-background-radius: 20px; " +
                "-fx-padding: 9 24 9 24; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(120, 100, 125, 0.22), 8, 0, 0, 3);";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(hover));
        btn.setOnMouseExited(e -> btn.setStyle(base));
        return btn;
    }

    private void showHowToPlayOverlay() {
        StackPane backdrop = new StackPane();
        backdrop.setStyle("-fx-background-color: rgba(45, 38, 52, 0.45);");

        VBox modal = new VBox(14);
        modal.setAlignment(Pos.CENTER);
        modal.setMaxWidth(450);
        modal.setMaxHeight(400);
        modal.setPadding(new Insets(26, 30, 26, 30));
        modal.setStyle(
                "-fx-background-color: #fffcf7; " +
                "-fx-background-radius: 24px; " +
                "-fx-border-color: #c5dec0; " +
                "-fx-border-width: 3px; " +
                "-fx-border-radius: 24px; " +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.28), 20, 0, 0, 6);"
        );

        Label header = new Label("How to Play");
        header.setFont(new Font("Georgia", 26));
        header.setStyle("-fx-text-fill: #4f6b49; -fx-font-weight: bold;");

        VBox rulesList = new VBox(10);
        rulesList.setAlignment(Pos.CENTER_LEFT);
        rulesList.setPadding(new Insets(6, 8, 6, 8));

        rulesList.getChildren().addAll(
                createRuleRow("Arrow Keys", "Guide your caterpillar around the garden"),
                createRuleRow("Butterflies", "Collect glowing butterflies to grow & score"),
                createRuleRow("Watch Out", "Avoid garden borders, pebbles, and your own tail"),
                createRuleRow("P / TAB", "Pause the game (P) or quick-restart (TAB)"),
                createRuleRow("ESC", "Return to the main title screen")
        );

        Button closeBtn = createSecondaryMenuButton("Got It!", "#ffe5ec", "#e6b2c6", "#5c4352");
        closeBtn.setPrefWidth(160);
        closeBtn.setOnAction(e -> root.getChildren().remove(backdrop));

        modal.getChildren().addAll(header, rulesList, closeBtn);
        backdrop.getChildren().add(modal);
        root.getChildren().add(backdrop);
    }

    private HBox createRuleRow(String badgeText, String descText) {
        Label badge = new Label(badgeText);
        badge.setFont(new Font("Georgia", 12));
        badge.setMinWidth(105);
        badge.setAlignment(Pos.CENTER);
        badge.setStyle(
                "-fx-background-color: #eaf6e3; " +
                "-fx-text-fill: #4f6b49; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 5 10 5 10; " +
                "-fx-background-radius: 12px;"
        );

        Label desc = new Label(descText);
        desc.setFont(new Font("Georgia", 13));
        desc.setWrapText(true);
        desc.setStyle("-fx-text-fill: #5c4d58;");

        HBox row = new HBox(12, badge, desc);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void showButterflyCollectionOverlay() {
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

        for (Game.ButterflyType type : Game.ButterflyType.values()) {
            int count = Game.getButterflyCaughtCount(type);
            boolean unlocked = count > 0;
            listContainer.getChildren().add(createButterflyEntryCard(type, count, unlocked));
        }

        Button closeBtn = createSecondaryMenuButton("Close Journal", "#ffe5ec", "#e6b2c6", "#5c4352");
        closeBtn.setPrefWidth(180);
        closeBtn.setOnAction(e -> root.getChildren().remove(backdrop));

        modal.getChildren().addAll(header, listContainer, closeBtn);
        backdrop.getChildren().add(modal);
        root.getChildren().add(backdrop);
    }

    private HBox createButterflyEntryCard(Game.ButterflyType type, int count, boolean unlocked) {
        Canvas iconCanvas = new Canvas(42, 36);
        GraphicsContext ig = iconCanvas.getGraphicsContext2D();
        if (unlocked) {
            drawMenuButterfly(ig, 21, 19, 14, type.getUpperColor(), type.getLowerColor());
        } else {
            drawMenuButterfly(ig, 21, 19, 14, Color.web("#d8d2dc"), Color.web("#e8e3ec"));
        }

        Label nameLabel = new Label(unlocked ? type.getDisplayName() : "??? Undiscovered Butterfly");
        nameLabel.setFont(new Font("Georgia", 13));
        nameLabel.setStyle(unlocked
                ? "-fx-text-fill: #4a3b47; -fx-font-weight: bold;"
                : "-fx-text-fill: #9b91a1; -fx-font-weight: bold;");

        Label effectLabel = new Label(unlocked ? type.getEffectDesc() : "Collect in the garden to reveal");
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

    private String getRarityBadgeStyle(String rarity, boolean unlocked) {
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
            default: // Legendary
                return "-fx-background-color: linear-gradient(to right, #ffd6e7, #e0c3fc, #bde0fe); -fx-text-fill: #4a2c6b; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
        }
    }

    private void drawTitleGardenScene(GraphicsContext gc, double w, double h) {
        LinearGradient skyGrad = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fdf6f9")),
                new Stop(0.45, Color.web("#f3f9ec")),
                new Stop(1.0, Color.web("#dff0d5"))
        );
        gc.setFill(skyGrad);
        gc.fillRect(0, 0, w, h);

        RadialGradient sunGlow = new RadialGradient(
                0, 0, w * 0.5, h * 0.42, w * 0.55,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff9d6", 0.75)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(sunGlow);
        gc.fillRect(0, 0, w, h);

        gc.setFill(Color.web("#cde5c1"));
        gc.fillOval(-80, h - 175, w * 0.75, 220);

        gc.setFill(Color.web("#bfe0b2"));
        gc.fillOval(w * 0.35, h - 160, w * 0.80, 220);

        gc.setFill(Color.web("#d8edd0"));
        gc.fillOval(w * 0.12, h - 115, w * 0.85, 190);

        drawMenuMushroom(gc, 75, h - 95, 44, 30, Color.web("#ffafcc"));
        drawMenuMushroom(gc, 112, h - 78, 28, 20, Color.web("#cdb4db"));
        drawMenuMushroom(gc, w - 115, h - 92, 42, 28, Color.web("#f4a261", 0.85));
        drawMenuMushroom(gc, w - 76, h - 74, 26, 18, Color.web("#ffafcc"));

        Color[] petals = {
                Color.web("#ffc8dd"),
                Color.web("#e0c3fc"),
                Color.web("#fff1a8"),
                Color.web("#bde0fe")
        };
        double[][] flowerSpots = {
                {48, h - 42}, {155, h - 55}, {225, h - 35}, {310, h - 48},
                {395, h - 34}, {475, h - 52}, {555, h - 38}, {625, h - 45}
        };
        for (int i = 0; i < flowerSpots.length; i++) {
            drawMenuFlower(gc, flowerSpots[i][0], flowerSpots[i][1], 6.5, petals[i % petals.length]);
        }

        drawMenuButterfly(gc, 92, 105, 18, Color.web("#ff9ebb"), Color.web("#ffc2d4"));
        drawMenuButterfly(gc, w - 95, 115, 17, Color.web("#a2d2ff"), Color.web("#bde0fe"));
        drawMenuButterfly(gc, 82, h - 175, 15, Color.web("#d8bbff"), Color.web("#e8d7ff"));
        drawMenuButterfly(gc, w - 88, h - 180, 16, Color.web("#ffd166"), Color.web("#ffe699"));

        double[][] sparkles = {
                {55, 65}, {165, 52}, {515, 58}, {620, 75},
                {48, 250}, {630, 265}, {145, 165}, {535, 170}
        };
        for (double[] sp : sparkles) {
            drawMenuSparkle(gc, sp[0], sp[1], 11);
        }

        gc.setStroke(Color.web("#8fb388"));
        gc.setLineWidth(10);
        gc.strokeRect(5, 5, w - 10, h - 10);

        gc.setStroke(Color.web("#f7cad0"));
        gc.setLineWidth(3);
        gc.strokeRect(11, 11, w - 22, h - 22);
    }

    private void drawMenuMushroom(GraphicsContext gc, double x, double y, double w, double h, Color capColor) {
        gc.setFill(Color.web("#7a9972", 0.25));
        gc.fillOval(x + w * 0.05, y + h * 1.25, w * 0.9, h * 0.4);

        gc.setFill(Color.web("#fff8eb"));
        gc.fillRoundRect(x + w * 0.32, y + h * 0.65, w * 0.36, h * 0.8, 6, 6);

        gc.setFill(capColor);
        gc.fillArc(x, y, w, h * 1.5, 0, 180, ArcType.ROUND);

        gc.setFill(Color.web("#fffdf7", 0.92));
        gc.fillOval(x + w * 0.22, y + h * 0.25, w * 0.16, w * 0.16);
        gc.fillOval(x + w * 0.58, y + h * 0.20, w * 0.18, w * 0.18);
        gc.fillOval(x + w * 0.42, y + h * 0.48, w * 0.14, w * 0.14);
    }

    private void drawMenuFlower(GraphicsContext gc, double cx, double cy, double r, Color petalColor) {
        gc.setStroke(Color.web("#8fb884"));
        gc.setLineWidth(1.8);
        gc.strokeLine(cx, cy, cx, cy + r * 2.2);

        gc.setFill(petalColor);
        gc.fillOval(cx - r * 1.4, cy - r * 0.4, r * 1.1, r * 1.1);
        gc.fillOval(cx + r * 0.3, cy - r * 0.4, r * 1.1, r * 1.1);
        gc.fillOval(cx - r * 0.55, cy - r * 1.35, r * 1.1, r * 1.1);
        gc.fillOval(cx - r * 1.1, cy + r * 0.35, r, r);
        gc.fillOval(cx + r * 0.1, cy + r * 0.35, r, r);

        gc.setFill(Color.web("#ffd166"));
        gc.fillOval(cx - r * 0.45, cy - r * 0.45, r * 0.9, r * 0.9);
    }

    private void drawMenuButterfly(GraphicsContext gc, double cx, double cy, double size, Color upper, Color lower) {
        gc.setFill(lower);
        gc.fillOval(cx - size * 0.85, cy - size * 0.05, size * 0.8, size * 0.75);
        gc.fillOval(cx + size * 0.05, cy - size * 0.05, size * 0.8, size * 0.75);

        gc.setFill(upper);
        gc.fillOval(cx - size * 1.1, cy - size * 0.85, size, size * 0.88);
        gc.fillOval(cx + size * 0.1, cy - size * 0.85, size, size * 0.88);

        gc.setFill(Color.web("#6d5965"));
        gc.fillOval(cx - size * 0.11, cy - size * 0.55, size * 0.22, size * 1.1);
    }

    private void drawMenuSparkle(GraphicsContext gc, double sx, double sy, double size) {
        gc.setFill(Color.web("#fff6cc", 0.55));
        gc.fillOval(sx - size * 0.9, sy - size * 0.9, size * 1.8, size * 1.8);

        gc.setFill(Color.web("#ffffff", 0.95));
        gc.fillOval(sx - size / 2, sy - size * 0.14, size, size * 0.28);
        gc.fillOval(sx - size * 0.14, sy - size / 2, size * 0.28, size);
    }

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Fairy Caterpillar — Garden Edition");
        if (snakeLogo != null) {
            gameStage.getIcons().add(snakeLogo);
        }
        gameStage.setResizable(false);
    }

    public Stage getGameStage() {
        return gameStage;
    }
}
