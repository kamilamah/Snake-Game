package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.butterfly.ButterflyType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/** The results card shown when a run ends. */
final class SummaryCard {

    private final Game game;
    private final boolean night;
    private final StackPane overlay = new StackPane();
    private final Button restartButton;
    private final Button customizeButton;
    private final Button menuButton;
    private Label summaryTitleLabel;
    private Label summaryNewBestBadge;
    private Label summaryScoreValue;
    private Label summaryBestValue;
    private Label summaryCaughtValue;
    private VBox summaryButterflyList;

    /**
     * @param game    run to report on
     * @param night   true for the dark colours
     * @param restart action for "Play Again"
     * @param custom  action for "Customize"
     * @param menu    action for "Main Menu"
     */
    SummaryCard(Game game, boolean night, Runnable restart, Runnable custom, Runnable menu) {
        this.game = game;
        this.night = night;
        restartButton = UiStyles.pillButton("Play Again", night ? "#3b4c73" : "#ffe5ec",
                night ? "#b8c0ff" : "#e6b8c9", night ? "#f8edeb" : "#5c4352");
        customizeButton = UiStyles.pillButton("Customize", night ? "#2b3856" : "#f3f9ec",
                night ? "#9bb1e0" : "#c5dec0", night ? "#e0e7ff" : "#4f6b49");
        menuButton = UiStyles.pillButton("Main Menu", night ? "#362b4d" : "#f6eeff",
                night ? "#d8bbff" : "#d8c4f2", night ? "#f3e8ff" : "#5e467a");
        restartButton.setOnAction(e -> restart.run());
        customizeButton.setOnAction(e -> custom.run());
        menuButton.setOnAction(e -> menu.run());
        build(night);
    }

    /**
     * @return the node to place over the board
     */
    StackPane getNode() {
        return overlay;
    }

    /** Hides the card. */
    void hide() {
        overlay.setVisible(false);
    }

    /**
     * Fills in the results and shows the card.
     *
     * @param won true if the run was won
     */
    void show(boolean won) {
        boolean isNewBest = game.isNewRecord() && game.getPoints() > 0;
        summaryNewBestBadge.setVisible(isNewBest);
        summaryNewBestBadge.setManaged(isNewBest);

        summaryTitleLabel.setText(won ? "Garden Mastered!" : "Garden Run Over");
        summaryScoreValue.setText(String.valueOf(game.getPoints()));
        summaryBestValue.setText(String.valueOf(game.getHighScore()));
        summaryCaughtValue.setText(String.valueOf(game.getTotalCatches()));

        summaryButterflyList.getChildren().clear();
        for (ButterflyType type : ButterflyType.values()) {
            int count = game.getRunCount(type);
            summaryButterflyList.getChildren().add(createSummaryButterflyRow(type, count, night));
        }

        overlay.setVisible(true);
    }

    private HBox createSummaryButterflyRow(ButterflyType type, int count, boolean night) {
        Canvas miniCanvas = new Canvas(26, 22);
        GraphicsContext mg = miniCanvas.getGraphicsContext2D();
        Color upper = (count > 0) ? type.getUpperWingColor() : Color.web("#9ca3af", 0.5);
        Color lower = (count > 0) ? type.getLowerWingColor() : Color.web("#d1d5db", 0.5);
        ButterflyRenderer.drawMiniButterflyIcon(mg, 13, 11, 7.5, upper, lower);

        Label nameLbl = new Label(type.getDisplayName() + " (" + type.getRarity() + ")");
        nameLbl.setFont(new Font("Georgia", 12));
        nameLbl.setStyle(night
                ? (count > 0 ? "-fx-text-fill: #f1f5f9;" : "-fx-text-fill: #64748b;")
                : (count > 0 ? "-fx-text-fill: #4a3b47;" : "-fx-text-fill: #9ca3af;"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label countLbl = new Label("× " + count);
        countLbl.setFont(new Font("Georgia", 12));
        countLbl.setStyle(night
                ? (count > 0 ? "-fx-text-fill: #fff3b0; -fx-font-weight: bold;" : "-fx-text-fill: #64748b;")
                : (count > 0 ? "-fx-text-fill: #4f6b49; -fx-font-weight: bold;" : "-fx-text-fill: #9ca3af;"));

        HBox row = new HBox(8, miniCanvas, nameLbl, spacer, countLbl);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(3, 10, 3, 10));
        row.setStyle(night
                ? "-fx-background-color: rgba(38, 52, 84, 0.75); -fx-background-radius: 10px;"
                : "-fx-background-color: #ffffff; -fx-border-color: #ede6ec; -fx-border-width: 1px; -fx-background-radius: 10px; -fx-border-radius: 10px;");
        return row;
    }

    private void build(boolean night) {
        overlay.setStyle(night
                ? "-fx-background-color: rgba(13, 19, 33, 0.58);"
                : "-fx-background-color: rgba(58, 48, 56, 0.38);");
        overlay.setVisible(false);

        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(450);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setPadding(new Insets(22, 26, 22, 26));
        card.setStyle(night
                ? "-fx-background-color: rgba(31, 42, 68, 0.96); " +
                  "-fx-background-radius: 26px; " +
                  "-fx-border-color: #b8c0ff; " +
                  "-fx-border-width: 3px; " +
                  "-fx-border-radius: 26px; " +
                  "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.55), 22, 0, 0, 8);"
                : "-fx-background-color: rgba(255, 252, 247, 0.96); " +
                  "-fx-background-radius: 26px; " +
                  "-fx-border-color: #e6b8c9; " +
                  "-fx-border-width: 3px; " +
                  "-fx-border-radius: 26px; " +
                  "-fx-effect: dropshadow(gaussian, rgba(95, 80, 95, 0.32), 20, 0, 0, 6);");

        summaryTitleLabel = new Label("Garden Run Summary");
        summaryTitleLabel.setFont(new Font("Georgia", 26));
        summaryTitleLabel.setStyle(night
                ? "-fx-text-fill: #ffd6e7; -fx-font-weight: bold;"
                : "-fx-text-fill: #5c4352; -fx-font-weight: bold;");

        summaryNewBestBadge = new Label("★  NEW BEST RECORD!  ★");
        summaryNewBestBadge.setFont(new Font("Georgia", 12));
        summaryNewBestBadge.setStyle(
                "-fx-background-color: #fff3bf; " +
                        "-fx-text-fill: #7a5c14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-border-color: #ebd38c; " +
                        "-fx-border-width: 1.5px; " +
                        "-fx-border-radius: 14px; " +
                        "-fx-background-radius: 14px; " +
                        "-fx-padding: 4 14 4 14;"
        );
        summaryNewBestBadge.setVisible(false);
        summaryNewBestBadge.setManaged(false);

        summaryScoreValue = new Label("0");
        summaryBestValue = new Label("0");
        summaryCaughtValue = new Label("0");

        HBox statsRow = new HBox(10,
                createStatTile("Final Score", summaryScoreValue, night),
                createStatTile("Best Score", summaryBestValue, night),
                createStatTile("Butterflies", summaryCaughtValue, night)
        );
        statsRow.setAlignment(Pos.CENTER);

        Label breakdownHeader = new Label("Butterflies Caught This Run");
        breakdownHeader.setFont(new Font("Georgia", 13));
        breakdownHeader.setStyle(night
                ? "-fx-text-fill: #d8bbff; -fx-font-weight: bold;"
                : "-fx-text-fill: #6c5b68; -fx-font-weight: bold;");

        summaryButterflyList = new VBox(5);
        summaryButterflyList.setAlignment(Pos.CENTER);

        HBox buttonRow = new HBox(10, restartButton, customizeButton, menuButton);
        buttonRow.setAlignment(Pos.CENTER);
        buttonRow.setPadding(new Insets(4, 0, 0, 0));

        card.getChildren().addAll(
                summaryTitleLabel,
                summaryNewBestBadge,
                statsRow,
                breakdownHeader,
                summaryButterflyList,
                buttonRow
        );

        overlay.getChildren().add(card);
    }

    private VBox createStatTile(String caption, Label valueLabel, boolean night) {
        valueLabel.setFont(new Font("Georgia", 20));
        valueLabel.setStyle(night
                ? "-fx-text-fill: #fff3b0; -fx-font-weight: bold;"
                : "-fx-text-fill: #4f6b49; -fx-font-weight: bold;");

        Label capLabel = new Label(caption);
        capLabel.setFont(new Font("Georgia", 11));
        capLabel.setStyle(night ? "-fx-text-fill: #cbd5e1;" : "-fx-text-fill: #7d6b78;");

        VBox tile = new VBox(2, valueLabel, capLabel);
        tile.setAlignment(Pos.CENTER);
        tile.setPrefWidth(122);
        tile.setPadding(new Insets(8, 10, 8, 10));
        tile.setStyle(night
                ? "-fx-background-color: #263454; -fx-border-color: #4c5c85; -fx-border-width: 1.5px; -fx-border-radius: 14px; -fx-background-radius: 14px;"
                : "-fx-background-color: #f7faf3; -fx-border-color: #d8e6cf; -fx-border-width: 1.5px; -fx-border-radius: 14px; -fx-background-radius: 14px;");
        return tile;
    }
}
