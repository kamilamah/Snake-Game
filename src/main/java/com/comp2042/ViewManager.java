package com.comp2042.view;

import com.comp2042.controller.GameController;
import com.comp2042.model.Game;
import com.comp2042.model.GameSession;
import com.comp2042.model.Obstacle;
import com.comp2042.model.butterfly.ButterflyFactory;
import com.comp2042.persistence.ScoreStore;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.net.URL;


public class ViewManager implements Navigator {

    private static final int BOARD_CELLS = 20;

    private final Stage stage;
    private final ScoreStore store;
    private final GameSettings settings = new GameSettings();
    private final Scene scene;
    private GameController controller;

    /**
     * @param stage the application window
     * @param store saved records
     */
    public ViewManager(Stage stage, ScoreStore store) {
        this.stage = stage;
        this.store = store;
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        this.scene = new Scene(new StackPane(), screen.getWidth() * 0.9, screen.getHeight() * 0.9);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (controller != null) {
                controller.handle(event.getCode());
                event.consume();
            }
        });

        URL logo = getClass().getResource("/images/SnakeLogoWhite.png");
        if (logo != null) {
            stage.getIcons().add(new Image(logo.toExternalForm()));
        }
        stage.setTitle("Fairy Caterpillar - Garden Edition");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setScene(scene);
        stage.setMaximized(true);
    }

    private void show(Parent root) {
        if (controller != null) {
            controller.stop();
            controller = null;
        }
        scene.setRoot(root);
        stage.show();
    }

    @Override
    public void showMainMenu() {
        show(new MainMenuView(this, settings, store).getRoot());
    }

    @Override
    public void showCustomize() {
        show(new CustomizeView(this, settings).getRoot());
    }

    @Override
    public void startGame() {
        Game game = new Game(BOARD_CELLS, BOARD_CELLS, settings.getMode(), store);
        GameSession session = new GameSession(game, new ButterflyFactory(), new Obstacle(BOARD_CELLS, BOARD_CELLS));
        GameView view = new GameView(session, settings);
        GameController next = new GameController(session, view, this);
        show(view.build(next::restart, this::showCustomize, this::showMainMenu));
        controller = next;
        next.start();
    }

    @Override
    public void setFullScreen(boolean fullScreen) {
        stage.setFullScreen(fullScreen);
    }
}
