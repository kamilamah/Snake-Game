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

import java.util.prefs.Preferences;

public class ViewManager {

    private Stage primaryStage = new Stage();
    private StackPane root;

    private Stage gameStage;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    public ViewManager() {
    }

    public void initalizeMainMenu() {
        double width = 680;
        double height = 560;

        root = new StackPane();

        // 1. Illustrated Fairy Garden Canvas Background
        Canvas bgCanvas = new Canvas(width, height);
        drawTitleGardenScene(bgCanvas.getGraphicsContext2D(), width, height);

        // 2. Center Cottagecore Title Card
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(470);
        card.setMaxHeight(410);
        card.setPadding(new Insets(28, 36, 28, 36));
        card.setStyle(
                "-fx-background-color: rgba(255, 252, 247, 0.90); " +
                "-fx-background-radius: 28px; " +
                "-fx-border-color: #d8e6cf; " +
                "-fx-border-width: 3px; " +
                "-fx-border-radius: 28px; " +
                "-fx-effect: dropshadow(gaussian, rgba(95, 115, 88, 0.22), 18, 0, 0, 6);"
        );

        // Decorative pastel pill tag
        Label tagLabel = new Label("✦  PASTEL MEADOW EDITION  ✦");
        tagLabel.setFont(new Font("Georgia", 11));
        tagLabel.setStyle(
                "-fx-background-color: #f3e8ff; " +
                "-fx-text-fill: #6e597a; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 5 14 5 14; " +
                "-fx-background-radius: 14px;"
        );

        // Main Title
        DropShadow titleGlow = new DropShadow();
        titleGlow.setColor(Color.web("#ffd6e7", 0.85));
        titleGlow.setRadius(8);

        Label titleLabel = new Label("Fairy Snake");
        titleLabel.setFont(new Font("Georgia", 44));
        titleLabel.setStyle("-fx-text-fill: #4f6b49; -fx-font-weight: bold;");
        titleLabel.setEffect(titleGlow);

        Label subtitleLabel = new Label("Flutter through the enchanted garden & collect fairy butterflies");
        subtitleLabel.setFont(new Font("Georgia", 13));
        subtitleLabel.setWrapText(true);
        subtitleLabel.setStyle("-fx-text-fill: #7d6b78; -fx-text-alignment: center;");

        // Saved High Score Pill
        int savedHighScore = Preferences.userNodeForPackage(Game.class)
                .getInt("snake_garden_high_score", 0);
        Label highScoreBadge = new Label("★  Best Garden Score: " + savedHighScore + "  ★");
        highScoreBadge.setFont(new Font("Georgia", 14));
        highScoreBadge.setStyle(
                "-fx-background-color: #fff8db; " +
                "-fx-text-fill: #7a6236; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #ebd38c; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 16px; " +
                "-fx-background-radius: 16px; " +
                "-fx-padding: 6 18 6 18;"
        );

        // Styled Start Button
        Button startButton = new Button("Start Game");
        startButton.setFont(new Font("Georgia", 20));
        String startBaseStyle =
                "-fx-background-color: linear-gradient(to bottom, #ffe5ec, #ffd1df); " +
                "-fx-text-fill: #5c4352; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #e6b2c6; " +
                "-fx-border-width: 2.5px; " +
                "-fx-border-radius: 24px; " +
                "-fx-background-radius: 24px; " +
                "-fx-padding: 12 44 12 44; " +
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
                "-fx-padding: 12 44 12 44; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(168, 120, 140, 0.42), 14, 0, 0, 5);";

        startButton.setStyle(startBaseStyle);
        startButton.setOnMouseEntered(e -> startButton.setStyle(startHoverStyle));
        startButton.setOnMouseExited(e -> startButton.setStyle(startBaseStyle));
        startButton.setOnAction(e -> {
            MainMenuController controller = new MainMenuController();
            controller.handleStart();
        });

        // Subtle Controls Hint Bar
        Label controlsHint = new Label("Arrow Keys: Move   •   P: Pause   •   TAB: Restart   •   ESC: Menu");
        controlsHint.setFont(new Font("Georgia", 11));
        controlsHint.setStyle("-fx-text-fill: #8c7f88;");

        HBox hintBox = new HBox(controlsHint);
        hintBox.setAlignment(Pos.CENTER);
        hintBox.setPadding(new Insets(4, 0, 0, 0));

        card.getChildren().addAll(
                tagLabel,
                titleLabel,
                subtitleLabel,
                highScoreBadge,
                startButton,
                hintBox
        );

        root.getChildren().addAll(bgCanvas, card);

        Scene mainScene = new Scene(root, width, height);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Fairy Snake — Garden Edition");
        primaryStage.show();
    }

    private void drawTitleGardenScene(GraphicsContext gc, double w, double h) {
        // 1. Soft pastel morning sky-to-meadow gradient
        LinearGradient skyGrad = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fdf6f9")),
                new Stop(0.45, Color.web("#f3f9ec")),
                new Stop(1.0, Color.web("#dff0d5"))
        );
        gc.setFill(skyGrad);
        gc.fillRect(0, 0, w, h);

        // 2. Soft sunlit radial glow behind the center card
        RadialGradient sunGlow = new RadialGradient(
                0, 0, w * 0.5, h * 0.42, w * 0.55,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff9d6", 0.75)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(sunGlow);
        gc.fillRect(0, 0, w, h);

        // 3. Rolling pastel meadow hills at the bottom
        gc.setFill(Color.web("#cde5c1"));
        gc.fillOval(-80, h - 175, w * 0.75, 220);

        gc.setFill(Color.web("#bfe0b2"));
        gc.fillOval(w * 0.35, h - 160, w * 0.80, 220);

        gc.setFill(Color.web("#d8edd0"));
        gc.fillOval(w * 0.12, h - 115, w * 0.85, 190);

        // 4. Decorative Toadstool Mushrooms along the lower meadow
        drawMenuMushroom(gc, 75, h - 95, 44, 30, Color.web("#ffafcc"));
        drawMenuMushroom(gc, 112, h - 78, 28, 20, Color.web("#cdb4db"));
        drawMenuMushroom(gc, w - 115, h - 92, 42, 28, Color.web("#f4a261", 0.85));
        drawMenuMushroom(gc, w - 76, h - 74, 26, 18, Color.web("#ffafcc"));

        // 5. Scattered Wildflowers across the grass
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

        // 6. Floating Pastel Butterflies around the frame
        drawMenuButterfly(gc, 92, 105, 18, Color.web("#ff9ebb"), Color.web("#ffc2d4"));
        drawMenuButterfly(gc, w - 95, 115, 17, Color.web("#a2d2ff"), Color.web("#bde0fe"));
        drawMenuButterfly(gc, 82, h - 175, 15, Color.web("#d8bbff"), Color.web("#e8d7ff"));
        drawMenuButterfly(gc, w - 88, h - 180, 16, Color.web("#ffd166"), Color.web("#ffe699"));

        // 7. Fairy Sparkles scattered in the air
        double[][] sparkles = {
                {55, 65}, {165, 52}, {515, 58}, {620, 75},
                {48, 250}, {630, 265}, {145, 165}, {535, 170}
        };
        for (double[] sp : sparkles) {
            drawMenuSparkle(gc, sp[0], sp[1], 11);
        }

        // 8. Matching Cottagecore Garden Frame Border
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
        gameStage.setTitle("Fairy Snake — Garden Edition");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    public Stage getGameStage() {
        return gameStage;
    }
}
