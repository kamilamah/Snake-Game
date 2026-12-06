package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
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
import javafx.geometry.VPos;
import javafx.scene.layout.Pane;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/** The title screen: mode selection, records, rules and collection. */
final class MainMenuView {

    private final Navigator navigator;
    private final GameSettings settings;
    private final ScoreStore store;
    private final StackPane root = new StackPane();

    /**
     * @param navigator used to change screens
     * @param settings  the player's choices
     * @param store     saved records
     */
    MainMenuView(Navigator navigator, GameSettings settings, ScoreStore store) {
        this.navigator = navigator;
        this.settings = settings;
        this.store = store;
        build();
    }

    /**
     * @return the screen's root node
     */
    StackPane getRoot() {
        return root;
    }

    private void build() {
        // The illustration is redrawn whenever the window changes size
        Canvas bgCanvas = new Canvas();
        Pane background = new Pane(bgCanvas) {
            @Override
            protected void layoutChildren() {
                if (bgCanvas.getWidth() != getWidth() || bgCanvas.getHeight() != getHeight()) {
                    bgCanvas.setWidth(getWidth());
                    bgCanvas.setHeight(getHeight());
                    drawTitleGardenScene(bgCanvas.getGraphicsContext2D(), getWidth(), getHeight());
                }
            }
        };
        background.setMinSize(0, 0);

        // Center Cottagecore Card
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(760);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(20, 28, 22, 28));
        card.setStyle(
                "-fx-background-color: rgba(255, 252, 247, 0.88); " +
                        "-fx-background-radius: 30px; " +
                        "-fx-border-color: #d8c4f2; " +
                        "-fx-border-width: 3px; " +
                        "-fx-border-radius: 30px; " +
                        "-fx-effect: dropshadow(gaussian, rgba(45, 55, 85, 0.28), 20, 0, 0, 6);"
        );

        // Curved Arched Title Canvas
        Canvas curvedTitle = createCurvedTitleCanvas("Fairy Caterpillar", 460, 96);

        // Saved Best Records Badge
        int savedHighScore = store.get(Game.HIGH_SCORE_KEY);
        Label highScoreBadge = new Label("★  Best Score: " + savedHighScore + "  ★");
        highScoreBadge.setFont(new Font("Georgia", 13));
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

        // Mode Selector Cards on Main Screen (Easy | Classic | Adventure)
        Label modeHeader = new Label("Select Garden Mode");
        modeHeader.setFont(new Font("Georgia", 14));
        modeHeader.setStyle("-fx-text-fill: #5c4d58; -fx-font-weight: bold;");

        ToggleGroup modeGroup = new ToggleGroup();
        HBox modeRow = new HBox(10);
        modeRow.setAlignment(Pos.CENTER);

        for (GameMode mode : GameMode.values()) {
            ToggleButton modeCard = createModeCard(mode, modeGroup);
            if (mode == settings.getMode()) {
                modeCard.setSelected(true);
            }
            modeRow.getChildren().add(modeCard);
        }

        // Primary Start Button
        Button startButton = new Button("Start Game");
        startButton.setFont(new Font("Georgia", 19));
        startButton.setPrefWidth(270);
        String startBaseStyle =
                "-fx-background-color: linear-gradient(to right, #ffe5ec, #f3e8ff); " +
                        "-fx-text-fill: #543e59; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: #dfb4d4; " +
                        "-fx-border-width: 2.5px; " +
                        "-fx-border-radius: 24px; " +
                        "-fx-background-radius: 24px; " +
                        "-fx-padding: 10 34 10 34; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(145, 115, 155, 0.28), 10, 0, 0, 4);";

        String startHoverStyle =
                "-fx-background-color: linear-gradient(to right, #ffd6e2, #e7d4ff); " +
                        "-fx-text-fill: #44304a; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: #cfa0c4; " +
                        "-fx-border-width: 2.5px; " +
                        "-fx-border-radius: 24px; " +
                        "-fx-background-radius: 24px; " +
                        "-fx-padding: 10 34 10 34; " +
                        "-fx-cursor: hand; " +
                        "-fx-effect: dropshadow(gaussian, rgba(145, 115, 155, 0.42), 14, 0, 0, 5);";

        startButton.setStyle(startBaseStyle);
        startButton.setOnMouseEntered(e -> startButton.setStyle(startHoverStyle));
        startButton.setOnMouseExited(e -> startButton.setStyle(startBaseStyle));
        startButton.setOnAction(e -> {
            navigator.showCustomize();
        });

        // Secondary Row: How to Play & Collection
        Button howToPlayButton = UiStyles.menuButton("How to Play", "#f3f9ec", "#c5dec0", "#4f6b49");
        howToPlayButton.setPrefWidth(195);
        howToPlayButton.setOnAction(e -> MenuOverlays.showHowToPlay(root));

        int unlockedCount = 0;
        for (ButterflyType t : ButterflyType.values()) {
            if (store.get(t.storageKey()) > 0) unlockedCount++;
        }
        Button collectionButton = UiStyles.menuButton(
                "Collection (" + unlockedCount + "/" + ButterflyType.values().length + ")",
                "#f6eeff", "#d8c4f2", "#5e467a"
        );
        collectionButton.setPrefWidth(195);
        collectionButton.setOnAction(e -> MenuOverlays.showCollection(root, store));

        HBox secondaryRow = new HBox(12, howToPlayButton, collectionButton);
        secondaryRow.setAlignment(Pos.CENTER);

        card.getChildren().addAll(
                curvedTitle,
                highScoreBadge,
                modeHeader,
                modeRow,
                startButton,
                secondaryRow
        );

        root.getChildren().addAll(background, card);
    }

    private ToggleButton createModeCard(GameMode mode, ToggleGroup group) {
        Label titleLbl = new Label(mode.getDisplayName());
        titleLbl.setFont(new Font("Georgia", 13));
        titleLbl.setStyle("-fx-text-fill: #4a3b47; -fx-font-weight: bold;");

        Label descLbl = new Label(mode.getSubtitle());
        descLbl.setFont(new Font("Georgia", 10.5));
        descLbl.setWrapText(true);
        descLbl.setTextAlignment(TextAlignment.CENTER);
        descLbl.setStyle("-fx-text-fill: #6e5e6d;");

        VBox box = new VBox(5, titleLbl, descLbl);
        box.setAlignment(Pos.CENTER);

        ToggleButton btn = new ToggleButton();
        btn.setGraphic(box);
        btn.setToggleGroup(group);
        btn.setPrefSize(164, 78);
        btn.setStyle(getModeCardStyle(mode, false));

        btn.selectedProperty().addListener((obs, oldVal, isSelected) -> {
            if (isSelected) {
                settings.setMode(mode);
                btn.setStyle(getModeCardStyle(mode, true));
            } else {
                btn.setStyle(getModeCardStyle(mode, false));
            }
        });

        btn.setOnAction(e -> {
            if (!btn.isSelected()) {
                btn.setSelected(true);
            }
        });

        return btn;
    }

    private String getModeCardStyle(GameMode mode, boolean selected) {
        String accentBg;
        String accentBorder;
        if (mode == GameMode.EASY) {
            accentBg = "#eaf6e3";
            accentBorder = "#8ab382";
        } else if (mode == GameMode.ADVENTURE) {
            accentBg = "#fff3d6";
            accentBorder = "#e6b44c";
        } else {
            accentBg = "#f3e8ff";
            accentBorder = "#b491e0";
        }

        if (selected) {
            return "-fx-background-color: " + accentBg + "; " +
                    "-fx-border-color: " + accentBorder + "; " +
                    "-fx-border-width: 3px; " +
                    "-fx-border-radius: 16px; " +
                    "-fx-background-radius: 16px; " +
                    "-fx-cursor: hand; " +
                    "-fx-effect: dropshadow(gaussian, rgba(90, 80, 100, 0.22), 8, 0, 0, 2);";
        }
        return "-fx-background-color: #ffffff; " +
                "-fx-border-color: #e6dde2; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 16px; " +
                "-fx-background-radius: 16px; " +
                "-fx-cursor: hand;";
    }

    private Canvas createCurvedTitleCanvas(String text, double width, double height) {
        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Font titleFont = Font.font("Georgia", FontWeight.BOLD, 36);
        gc.setFont(titleFont);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        double[] charWidths = new double[text.length()];
        double totalTextWidth = 0;
        for (int i = 0; i < text.length(); i++) {
            Text helper = new Text(String.valueOf(text.charAt(i)));
            helper.setFont(titleFont);
            double cw = helper.getLayoutBounds().getWidth() + 1.5;
            charWidths[i] = cw;
            totalTextWidth += cw;
        }

        double centerX = width / 2.0;
        double peakY = 34.0;
        double curveStrength = 0.00090;
        double cursorX = centerX - totalTextWidth / 2.0;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            double cw = charWidths[i];
            double charCenterX = cursorX + cw / 2.0;
            double dx = charCenterX - centerX;

            double charY = peakY + curveStrength * dx * dx;
            double slope = 2.0 * curveStrength * dx;
            double angleDeg = Math.toDegrees(Math.atan(slope));

            gc.save();
            gc.translate(charCenterX, charY);
            gc.rotate(angleDeg);

            gc.setFill(Color.web("#ffd6e7", 0.95));
            gc.fillText(String.valueOf(ch), 0, 3.0);

            gc.setStroke(Color.web("#fffdf7"));
            gc.setLineWidth(3.0);
            gc.strokeText(String.valueOf(ch), 0, 0);

            gc.setFill(charCenterX < centerX ? Color.web("#4f6b49") : Color.web("#5b4678"));
            gc.fillText(String.valueOf(ch), 0, 0);

            gc.restore();
            cursorX += cw;
        }

        drawMenuSparkle(gc, 20, 66, 11);
        drawMenuSparkle(gc, width - 20, 66, 11);
        return canvas;
    }

    private void drawTitleGardenScene(GraphicsContext gc, double w, double h) {
        double halfW = w / 2.0;

        // Left Half: Sunlit day meadow
        gc.save();
        gc.beginPath();
        gc.rect(0, 0, halfW, h);
        gc.clip();

        LinearGradient daySky = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fdf6f9")),
                new Stop(0.45, Color.web("#f3f9ec")),
                new Stop(1.0, Color.web("#dff0d5"))
        );
        gc.setFill(daySky);
        gc.fillRect(0, 0, halfW, h);

        RadialGradient sunAura = new RadialGradient(
                0, 0, 78, 72, 135,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff3b0", 0.95)),
                new Stop(0.45, Color.web("#ffe699", 0.45)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(sunAura);
        gc.fillOval(-60, -60, 280, 280);

        gc.setFill(Color.web("#ffe066"));
        gc.fillOval(54, 48, 46, 46);

        gc.setFill(Color.web("#cde5c1"));
        gc.fillOval(-80, h - 180, halfW * 1.45, 225);
        gc.setFill(Color.web("#bfe0b2"));
        gc.fillOval(40, h - 145, halfW * 1.35, 200);
        gc.setFill(Color.web("#d8edd0"));
        gc.fillOval(-20, h - 105, halfW * 1.4, 175);

        drawMenuMushroom(gc, 65, h - 98, 44, 30, Color.web("#ffafcc"));
        drawMenuMushroom(gc, 105, h - 80, 28, 20, Color.web("#ffe699"));

        drawMenuFlower(gc, 42, h - 42, 6.5, Color.web("#ffc8dd"));
        drawMenuFlower(gc, 145, h - 55, 6.5, Color.web("#fff1a8"));
        drawMenuFlower(gc, 215, h - 36, 6.5, Color.web("#bde0fe"));

        drawMenuButterfly(gc, 155, 92, 17, Color.web("#ff9ebb"), Color.web("#ffc2d4"));
        drawMenuButterfly(gc, 74, h - 178, 15, Color.web("#ffd166"), Color.web("#ffe699"));
        gc.restore();

        // Right Half: Starlit night garden
        gc.save();
        gc.beginPath();
        gc.rect(halfW, 0, halfW, h);
        gc.clip();

        LinearGradient nightSky = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#182238")),
                new Stop(0.48, Color.web("#23314f")),
                new Stop(1.0, Color.web("#1b2842"))
        );
        gc.setFill(nightSky);
        gc.fillRect(halfW, 0, halfW, h);

        double moonX = w - 88;
        double moonY = 72;
        RadialGradient moonAura = new RadialGradient(
                0, 0, moonX, moonY, 135,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#e0c3fc", 0.55)),
                new Stop(0.5, Color.web("#a3bffa", 0.22)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(moonAura);
        gc.fillOval(moonX - 135, moonY - 135, 270, 270);

        gc.setFill(Color.web("#fff3b0"));
        gc.fillOval(moonX - 22, moonY - 22, 44, 44);
        gc.setFill(Color.web("#1a243b"));
        gc.fillOval(moonX - 10, moonY - 26, 38, 38);

        double[][] nightStars = {
                {halfW + 45, 52}, {halfW + 125, 38}, {halfW + 195, 88},
                {w - 42, 138}, {halfW + 75, 130}, {w - 145, 125},
                {halfW + 32, 220}, {w - 38, 245}
        };
        for (double[] st : nightStars) {
            drawMenuSparkle(gc, st[0], st[1], 11);
        }

        gc.setFill(Color.web("#273859"));
        gc.fillOval(halfW - 60, h - 180, halfW * 1.45, 225);
        gc.setFill(Color.web("#1f2e4a"));
        gc.fillOval(halfW + 20, h - 145, halfW * 1.35, 200);
        gc.setFill(Color.web("#2d4066"));
        gc.fillOval(halfW - 30, h - 105, halfW * 1.4, 175);

        gc.setFill(Color.web("#d8bbff", 0.22));
        gc.fillOval(w - 135, h - 115, 85, 65);
        drawMenuMushroom(gc, w - 115, h - 98, 44, 30, Color.web("#c77dff"));
        drawMenuMushroom(gc, w - 74, h - 78, 28, 20, Color.web("#72efdd"));

        drawMenuFlower(gc, halfW + 48, h - 45, 6.5, Color.web("#e0c3fc"));
        drawMenuFlower(gc, halfW + 130, h - 36, 6.5, Color.web("#90dbf4"));
        drawMenuFlower(gc, w - 148, h - 52, 6.5, Color.web("#ffd6e7"));

        drawMenuButterfly(gc, halfW + 145, 96, 17, Color.web("#4cc9f0"), Color.web("#72efdd"));
        drawMenuButterfly(gc, w - 76, h - 178, 15, Color.web("#c77dff"), Color.web("#e0aaff"));
        gc.restore();

        // Center seam
        LinearGradient seamGlow = new LinearGradient(
                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.TRANSPARENT),
                new Stop(0.5, Color.web("#fff3b0", 0.55)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(seamGlow);
        gc.fillRect(halfW - 14, 0, 28, h);

        gc.setStroke(Color.web("#fff8db", 0.85));
        gc.setLineWidth(2.0);
        gc.setLineDashes(7, 5);
        gc.strokeLine(halfW, 14, halfW, h - 14);
        gc.setLineDashes(null);

        drawMenuSparkle(gc, halfW, 42, 13);
        drawMenuSparkle(gc, halfW, h - 42, 13);

        // Split outer frame
        gc.save();
        gc.beginPath();
        gc.rect(0, 0, halfW, h);
        gc.clip();
        gc.setStroke(Color.web("#7da677"));
        gc.setLineWidth(10);
        gc.strokeRect(5, 5, w - 10, h - 10);
        gc.setStroke(Color.web("#ffd6e0"));
        gc.setLineWidth(3);
        gc.strokeRect(11, 11, w - 22, h - 22);
        gc.restore();

        gc.save();
        gc.beginPath();
        gc.rect(halfW, 0, halfW, h);
        gc.clip();
        gc.setStroke(Color.web("#3b4c73"));
        gc.setLineWidth(10);
        gc.strokeRect(5, 5, w - 10, h - 10);
        gc.setStroke(Color.web("#d8bbff"));
        gc.setLineWidth(3);
        gc.strokeRect(11, 11, w - 22, h - 22);
        gc.restore();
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
}
