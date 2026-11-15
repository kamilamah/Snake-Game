package com.comp2042;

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

    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        showSkinMenu(gameStage);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void showSkinMenu(Stage gameStage) {
        VBox menuRoot = new VBox(22);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setPadding(new Insets(35));
        menuRoot.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f6f9f0, #fdf2f6); " +
                        "-fx-border-color: #dfebd5; " +
                        "-fx-border-width: 6px;"
        );

        Label titleLabel = new Label("Choose Your Fairy Snake");
        titleLabel.setFont(new Font("Georgia", 28));
        titleLabel.setStyle("-fx-text-fill: #5a6e54; -fx-font-weight: bold;");

        Label subtitleLabel = new Label("Pick a pastel garden skin before entering the meadow");
        subtitleLabel.setFont(new Font("Georgia", 14));
        subtitleLabel.setStyle("-fx-text-fill: #847582;");

        // Live preview of the snake sprite in the chosen color
        Obstacle dummyObstacle = new Obstacle(X_VALUE, Y_VALUE);
        Snake previewSnake = new Snake(X_VALUE, Y_VALUE, false, dummyObstacle, selectedSkin);
        ImageView previewHead = previewSnake.getImageViewHead();
        previewHead.setFitWidth(56);
        previewHead.setFitHeight(56);
        previewHead.setRotate(0);

        StackPane previewBadge = new StackPane(previewHead);
        previewBadge.setMinSize(84, 84);
        previewBadge.setMaxSize(84, 84);
        previewBadge.setStyle(
                "-fx-background-color: #eaf6e3; " +
                        "-fx-background-radius: 42px; " +
                        "-fx-border-color: #c5dec0; " +
                        "-fx-border-width: 2.5px; " +
                        "-fx-border-radius: 42px;"
        );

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

        menuRoot.getChildren().addAll(titleLabel, subtitleLabel, previewBadge, skinCards, playButton);

        Scene skinMenuScene = new Scene(menuRoot, 680, 520);
        gameStage.setScene(skinMenuScene);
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
        button.setPrefSize(135, 115);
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

        // Ensure at least one skin stays selected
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
        gamePane.setStyle("-fx-background-color: #f7ede2;");
        gamePane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.scoreLabel, Pos.BOTTOM_CENTER);
        gamePane.setAlignment(gameView.restartButton, Pos.CENTER);
    }

    public static Snake.SnakeSkin getSelectedSkin() {
        return selectedSkin;
    }

    public ViewManager getViewManager() {
        return viewManager;
    }

    public static int getxValue() {
        return X_VALUE;
    }

    public static int getyValue() {
        return Y_VALUE;
    }
}
