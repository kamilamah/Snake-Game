package com.comp2042;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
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

        // 1. Half Day / Half Night Illustrated Garden Background
        Canvas bgCanvas = new Canvas(width, height);
        drawTitleGardenScene(bgCanvas.getGraphicsContext2D(), width, height);

        // 2. Center Cottagecore Card (slightly translucent so Day/Night split shines through)
        VBox card = new VBox(14);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(490);
        card.setMaxHeight(430);
        card.setPadding(new Insets(22, 32, 26, 32));
        card.setStyle(
                "-fx-background-color: rgba(255, 252, 247, 0.86); " +
                "-fx-background-radius: 30px; " +
                "-fx-border-color: #d8c4f2; " +
                "-fx-border-width: 3px; " +
                "-fx-border-radius: 30px; " +
                "-fx-effect: dropshadow(gaussian, rgba(45, 55, 85, 0.28), 20, 0, 0, 6);"
        );

        // 3. Curved Arched Title Canvas ("Fairy Caterpillar")
        Canvas curvedTitle = createCurvedTitleCanvas("Fairy Caterpillar", 430, 108);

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
                "-fx-background-color: linear-gradient(to right, #ffe5ec, #f3e8ff); " +
                "-fx-text-fill: #543e59; " +
                "-fx-font-weight: bold; " +
                "-fx-border-color: #dfb4d4; " +
                "-fx-border-width: 2.5px; " +
                "-fx-border-radius: 24px; " +
                "-fx-background-radius: 24px; " +
                "-fx-padding: 12 36 12 36; " +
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
                "-fx-padding: 12 36 12 36; " +
                "-fx-cursor: hand; " +
                "-fx-effect: dropshadow(gaussian, rgba(145, 115, 155, 0.42), 14, 0, 0, 5);";

        startButton.setStyle(startBaseStyle);
        startButton.setOnMouseEntered(e -> startButton.setStyle(startHoverStyle));
        startButton.setOnMouseExited(e -> startButton.setStyle(startBaseStyle));
        startButton.setOnAction(e -> {
            MainMenuController controller = new MainMenuController();
            controller.handleStart();
        });

        // How to Play Button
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
                curvedTitle,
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

    /**
     * Draws the game title along a smooth upward arch with rotated characters and pastel glow.
     */
    private Canvas createCurvedTitleCanvas(String text, double width, double height) {
        Canvas canvas = new Canvas(width, height);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Font titleFont = Font.font("Georgia", FontWeight.BOLD, 37);
        gc.setFont(titleFont);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);

        // Measure individual character widths for natural spacing along the curve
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
        double peakY = 36.0;
        // Parabolic arch curvature factor (higher = deeper curve)
        double curveStrength = 0.00095;

        double cursorX = centerX - totalTextWidth / 2.0;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            double cw = charWidths[i];
            double charCenterX = cursorX + cw / 2.0;
            double dx = charCenterX - centerX;

            // Arch height and tangent angle in degrees
            double charY = peakY + curveStrength * dx * dx;
            double slope = 2.0 * curveStrength * dx;
            double angleDeg = Math.toDegrees(Math.atan(slope));

            gc.save();
            gc.translate(charCenterX, charY);
            gc.rotate(angleDeg);

            // Soft pastel glow shadow
            gc.setFill(Color.web("#ffd6e7", 0.95));
            gc.fillText(String.valueOf(ch), 0, 3.0);

            // Crisp cream outline
            gc.setStroke(Color.web("#fffdf7"));
            gc.setLineWidth(3.0);
            gc.strokeText(String.valueOf(ch), 0, 0);

            // Left half forest sage green (Day), right half twilight plum-violet (Night)
            if (charCenterX < centerX) {
                gc.setFill(Color.web("#4f6b49"));
            } else {
                gc.setFill(Color.web("#5b4678"));
            }
            gc.fillText(String.valueOf(ch), 0, 0);

            gc.restore();
            cursorX += cw;
        }

        // Small decorative sparkles flanking the ends of the arch
        drawMenuSparkle(gc, 24, 72, 11);
        drawMenuSparkle(gc, width - 24, 72, 11);

        return canvas;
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
            default:
                return "-fx-background-color: linear-gradient(to right, #ffd6e7, #e0c3fc, #bde0fe); -fx-text-fill: #4a2c6b; -fx-padding: 2 8 2 8; -fx-background-radius: 10px; -fx-font-weight: bold;";
        }
    }

    /**
     * Renders a half-Day (left) and half-Night (right) enchanted cottagecore garden across the full menu.
     */
    private void drawTitleGardenScene(GraphicsContext gc, double w, double h) {
        double halfW = w / 2.0;

        // ==================== LEFT HALF: SUNLIT DAY MEADOW ====================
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

        // Warm morning sun in upper-left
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

        // Rolling sunlit meadow hills
        gc.setFill(Color.web("#cde5c1"));
        gc.fillOval(-80, h - 180, halfW * 1.45, 225);

        gc.setFill(Color.web("#bfe0b2"));
        gc.fillOval(40, h - 145, halfW * 1.35, 200);

        gc.setFill(Color.web("#d8edd0"));
        gc.fillOval(-20, h - 105, halfW * 1.4, 175);

        // Day mushrooms & flowers
        drawMenuMushroom(gc, 65, h - 98, 44, 30, Color.web("#ffafcc"));
        drawMenuMushroom(gc, 105, h - 80, 28, 20, Color.web("#ffe699"));

        drawMenuFlower(gc, 42, h - 42, 6.5, Color.web("#ffc8dd"));
        drawMenuFlower(gc, 145, h - 55, 6.5, Color.web("#fff1a8"));
        drawMenuFlower(gc, 215, h - 36, 6.5, Color.web("#bde0fe"));
        drawMenuFlower(gc, 290, h - 48, 6.5, Color.web("#ffc8dd"));

        // Sunlit butterflies
        drawMenuButterfly(gc, 155, 92, 17, Color.web("#ff9ebb"), Color.web("#ffc2d4"));
        drawMenuButterfly(gc, 74, h - 178, 15, Color.web("#ffd166"), Color.web("#ffe699"));

        gc.restore();

        // ==================== RIGHT HALF: STARLIT NIGHT GARDEN ====================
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

        // Glowing crescent moon in upper-right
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

        // Twinkling night sky stars
        double[][] nightStars = {
                {halfW + 45, 52}, {halfW + 125, 38}, {halfW + 195, 88},
                {w - 42, 138}, {halfW + 75, 130}, {w - 145, 125},
                {halfW + 32, 220}, {w - 38, 245}
        };
        for (double[] st : nightStars) {
            drawMenuSparkle(gc, st[0], st[1], 11);
        }

        // Midnight twilight meadow hills
        gc.setFill(Color.web("#273859"));
        gc.fillOval(halfW - 60, h - 180, halfW * 1.45, 225);

        gc.setFill(Color.web("#1f2e4a"));
        gc.fillOval(halfW + 20, h - 145, halfW * 1.35, 200);

        gc.setFill(Color.web("#2d4066"));
        gc.fillOval(halfW - 30, h - 105, halfW * 1.4, 175);

        // Glowing bioluminescent night mushrooms & flowers
        gc.setFill(Color.web("#d8bbff", 0.22));
        gc.fillOval(w - 135, h - 115, 85, 65);
        drawMenuMushroom(gc, w - 115, h - 98, 44, 30, Color.web("#c77dff"));
        drawMenuMushroom(gc, w - 74, h - 78, 28, 20, Color.web("#72efdd"));

        drawMenuFlower(gc, halfW + 48, h - 45, 6.5, Color.web("#e0c3fc"));
        drawMenuFlower(gc, halfW + 130, h - 36, 6.5, Color.web("#90dbf4"));
        drawMenuFlower(gc, w - 148, h - 52, 6.5, Color.web("#ffd6e7"));
        drawMenuFlower(gc, w - 45, h - 42, 6.5, Color.web("#e0c3fc"));

        // Moonlit butterflies & fireflies
        drawMenuButterfly(gc, halfW + 145, 96, 17, Color.web("#4cc9f0"), Color.web("#72efdd"));
        drawMenuButterfly(gc, w - 76, h - 178, 15, Color.web("#c77dff"), Color.web("#e0aaff"));

        gc.restore();

        // ==================== CENTER ENCHANTED DAY/NIGHT SEAM ====================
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

        // ==================== SPLIT DAY / NIGHT OUTER FRAME ====================
        // Left half frame (Day sage & blush)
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

        // Right half frame (Night slate & lilac)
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
