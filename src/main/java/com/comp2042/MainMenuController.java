package com.comp2042;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;
    private static final char DIFFICULTY = 'N';

    private static Snake.SnakeSkin selectedSkin = Snake.SnakeSkin.LIGHT_PINK;
    private static boolean nightMode = false;

    private Scene gameScene;

    @FXML
    public void handleStart() {
        ViewManager viewManager = Main.getViewManager();
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        showSkinMenu(gameStage);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    @FXML
    public void handleStart(ActionEvent event) {
        handleStart();
    }

    private void showSkinMenu(Stage gameStage) {
        VBox menuRoot = new VBox(18);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setPadding(new Insets(30));
        menuRoot.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f6f9f0, #fdf2f6); " +
                        "-fx-border-color: #dfebd5; " +
                        "-fx-border-width: 6px;"
        );

        Label titleLabel = new Label("Customize Your Garden Adventure");
        titleLabel.setFont(new Font("Georgia", 26));
        titleLabel.setStyle("-fx-text-fill: #5a6e54; -fx-font-weight: bold;");

        Obstacle dummyObstacle = new Obstacle(X_VALUE, Y_VALUE);
        Snake previewSnake = new Snake(X_VALUE, Y_VALUE, false, dummyObstacle, selectedSkin);
        ImageView previewHead = previewSnake.getImageViewHead();
        previewHead.setFitWidth(54);
        previewHead.setFitHeight(54);
        previewHead.setRotate(0);

        StackPane previewBadge = new StackPane(previewHead);
        previewBadge.setMinSize(82, 82);
        previewBadge.setMaxSize(82, 82);
        updatePreviewBadgeStyle(previewBadge);

        // --- DAY / NIGHT MODE SELECTOR ---
        Label timeLabel = new Label("Garden Time of Day");
        timeLabel.setFont(new Font("Georgia", 15));
        timeLabel.setStyle("-fx-text-fill: #6c5b68; -fx-font-weight: bold;");

        ToggleGroup timeGroup = new ToggleGroup();
        ToggleButton dayButton = new ToggleButton("Day Mode (Sunlit Meadow)");
        ToggleButton nightButton = new ToggleButton("Night Mode (Starlit Garden)");

        dayButton.setToggleGroup(timeGroup);
        nightButton.setToggleGroup(timeGroup);
        dayButton.setFont(new Font("Georgia", 13));
        nightButton.setFont(new Font("Georgia", 13));
        dayButton.setPrefSize(210, 40);
        nightButton.setPrefSize(210, 40);

        if (nightMode) {
            nightButton.setSelected(true);
        } else {
            dayButton.setSelected(true);
        }

        updateModeButtonStyles(dayButton, nightButton);

        dayButton.setOnAction(e -> {
            if (!dayButton.isSelected()) {
                dayButton.setSelected(true);
            }
            nightMode = false;
            updateModeButtonStyles(dayButton, nightButton);
            updatePreviewBadgeStyle(previewBadge);
        });

        nightButton.setOnAction(e -> {
            if (!nightButton.isSelected()) {
                nightButton.setSelected(true);
            }
            nightMode = true;
            updateModeButtonStyles(dayButton, nightButton);
            updatePreviewBadgeStyle(previewBadge);
        });

        HBox timeBox = new HBox(14, dayButton, nightButton);
        timeBox.setAlignment(Pos.CENTER);

        // --- SNAKE SKIN SELECTOR ---
        Label skinLabel = new Label("Choose Your Fairy Snake");
        skinLabel.setFont(new Font("Georgia", 15));
        skinLabel.setStyle("-fx-text-fill: #6c5b68; -fx-font-weight: bold;");

        ToggleGroup skinGroup = new ToggleGroup();
        HBox skinCards = new HBox(14);
        skinCards.setAlignment(Pos.CENTER);

        for (Snake.SnakeSkin skin : Snake.SnakeSkin.values()) {
            ToggleButton card = createSkinCard(skin, skinGroup, previewSnake);
            if (skin == selectedSkin) {
                card.setSelected(true);
            }
            skinCards.getChildren().add(card);
        }

        Button playButton = new Button("Enter the Garden");
        playButton.setFont(new Font("Georgia", 18));
        playButton.setStyle(
                "-fx-background-color: #ffe5ec; " +
                        "-fx-text-fill: #5e4656; " +
                        "-fx-border-color: #e6b8c9; " +
                        "-fx-border-width: 2px; " +
                        "-fx-border-radius: 20px; " +
                        "-fx-background-radius: 20px; " +
                        "-fx-padding: 10 30 10 30; " +
                        "-fx-cursor: hand;"
        );

        playButton.setOnAction(e -> {
            launchSnake(gameStage);
            gameStage.setScene(gameScene);
        });

        menuRoot.getChildren().addAll(
                titleLabel,
                previewBadge,
                timeLabel,
                timeBox,
                skinLabel,
                skinCards,
                playButton
        );

        Scene skinMenuScene = new Scene(menuRoot, 680, 580);
        gameStage.setScene(skinMenuScene);
    }

    private void updatePreviewBadgeStyle(StackPane badge) {
        if (nightMode) {
            badge.setStyle(
                    "-fx-background-color: #24304a; " +
                            "-fx-background-radius: 41px; " +
                            "-fx-border-color: #9bb1e0; " +
                            "-fx-border-width: 2.5px; " +
                            "-fx-border-radius: 41px;"
            );
        } else {
            badge.setStyle(
                    "-fx-background-color: #eaf6e3; " +
                            "-fx-background-radius: 41px; " +
                            "-fx-border-color: #c5dec0; " +
                            "-fx-border-width: 2.5px; " +
                            "-fx-border-radius: 41px;"
            );
        }
    }

    private void updateModeButtonStyles(ToggleButton dayBtn, ToggleButton nightBtn) {
        if (!nightMode) {
            dayBtn.setStyle(
                    "-fx-background-color: #fff9db; " +
                            "-fx-text-fill: #5a6e54; " +
                            "-fx-font-weight: bold; " +
                            "-fx-border-color: #e6c875; " +
                            "-fx-border-width: 2.5px; " +
                            "-fx-border-radius: 16px; " +
                            "-fx-background-radius: 16px; " +
                            "-fx-cursor: hand;"
            );
            nightBtn.setStyle(
                    "-fx-background-color: #ffffff; " +
                            "-fx-text-fill: #7d7482; " +
                            "-fx-border-color: #e6dde2; " +
                            "-fx-border-width: 1.5px; " +
                            "-fx-border-radius: 16px; " +
                            "-fx-background-radius: 16px; " +
                            "-fx-cursor: hand;"
            );
        } else {
            dayBtn.setStyle(
                    "-fx-background-color: #ffffff; " +
                            "-fx-text-fill: #7d7482; " +
                            "-fx-border-color: #e6dde2; " +
                            "-fx-border-width: 1.5px; " +
                            "-fx-border-radius: 16px; " +
                            "-fx-background-radius: 16px; " +
                            "-fx-cursor: hand;"
            );
            nightBtn.setStyle(
                    "-fx-background-color: #2b3552; " +
                            "-fx-text-fill: #f3e8ff; " +
                            "-fx-font-weight: bold; " +
                            "-fx-border-color: #a3b4e0; " +
                            "-fx-border-width: 2.5px; " +
                            "-fx-border-radius: 16px; " +
                            "-fx-background-radius: 16px; " +
                            "-fx-cursor: hand;"
            );
        }
    }

    private ToggleButton createSkinCard(Snake.SnakeSkin skin, ToggleGroup group, Snake previewSnake) {
        Circle swatch = new Circle(20, skin.getHeadColor());
        swatch.setStroke(Color.web("#ffffff"));
        swatch.setStrokeWidth(2.5);

        Label nameLabel = new Label(skin.getDisplayName());
        nameLabel.setFont(new Font("Georgia", 13));
        nameLabel.setWrapText(true);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setStyle("-fx-text-fill: #5c4d58; -fx-font-weight: bold; -fx-text-alignment: center;");

        VBox content = new VBox(10, swatch, nameLabel);
        content.setAlignment(Pos.CENTER);

        ToggleButton button = new ToggleButton();
        button.setGraphic(content);
        button.setToggleGroup(group);
        button.setPrefSize(135, 110);
        button.setStyle(getCardStyle(false));

        button.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                selectedSkin = skin;
                previewSnake.applySkin(skin);
                button.setStyle(getCardStyle(true));
            } else {
                button.setStyle(getCardStyle(false));
            }
        });

        button.setOnAction(e -> {
            if (!button.isSelected()) {
                button.setSelected(true);
            }
        });

        return button;
    }

    private String getCardStyle(boolean selected) {
        if (selected) {
            return "-fx-background-color: #fff8fb; " +
                    "-fx-border-color: #d49eb6; " +
                    "-fx-border-width: 3px; " +
                    "-fx-border-radius: 18px; " +
                    "-fx-background-radius: 18px; " +
                    "-fx-cursor: hand;";
        }
        return "-fx-background-color: #ffffff; " +
                "-fx-border-color: #e6dde2; " +
                "-fx-border-width: 1.5px; " +
                "-fx-border-radius: 18px; " +
                "-fx-background-radius: 18px; " +
                "-fx-cursor: hand;";
    }

    private void launchSnake(Stage gameStage) {
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, DIFFICULTY);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle, selectedSkin);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snek, coin);
        gameView.restartButton.setOnAction(e -> controller.reset());

        gamePane.getChildren().addAll(
                gameView.gridCanvas,
                gameView.gameOverLabel,
                gameView.gameWonLabel,
                gameView.scoreLabel,
                gameView.restartButton
        );
        gamePane.setPadding(new Insets(20));
        if (nightMode) {
            gamePane.setStyle("-fx-background-color: #1a2236;");
        } else {
            gamePane.setStyle("-fx-background-color: #f7ede2;");
        }
        gamePane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.scoreLabel, Pos.BOTTOM_CENTER);
        gamePane.setAlignment(gameView.restartButton, Pos.CENTER);
    }

    public static Snake.SnakeSkin getSelectedSkin() {
        return selectedSkin;
    }

    public static boolean isNightMode() {
        return nightMode;
    }

    public ViewManager getViewManager() {
        return Main.getViewManager();
    }

    public static int getxValue() {
        return X_VALUE;
    }

    public static int getyValue() {
        return Y_VALUE;
    }
}

