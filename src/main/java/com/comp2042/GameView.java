package com.comp2042;

import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GameView {

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;
    public Label highScoreLabel;
    public Button restartButton;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private int[][] turnArray = new int[MainMenuController.getxValue()][MainMenuController.getyValue()];

    // Sprite rotation cache for silky-smooth 60+ FPS rendering
    private final Map<String, Image> spriteCache = new HashMap<>();
    private Snake cachedSnakeRef = null;

    // Day Mode Palette (Pastel Cottagecore Sunlit Meadow)
    private final Color dayGrassLight = Color.web("#eaf6e3");
    private final Color dayGrassDark = Color.web("#dff0d5");
    private final Color dayMossPatch = Color.web("#cde5c1", 0.50);
    private final Color dayCloverPatch = Color.web("#f3fae9", 0.60);
    private final Color dayGrassBladeDark = Color.web("#a6c99b");
    private final Color dayGrassBladeLight = Color.web("#bddcb3");
    private final Color dayObjectShadow = Color.web("#7a9972", 0.25);

    // Night Mode Palette (Starlit Fairy Twilight Garden)
    private final Color nightGrassLight = Color.web("#23314a");
    private final Color nightGrassDark = Color.web("#1d293f");
    private final Color nightMossPatch = Color.web("#172136", 0.65);
    private final Color nightMoonPatch = Color.web("#33476b", 0.45);
    private final Color nightGrassBladeDark = Color.web("#3b5275");
    private final Color nightGrassBladeLight = Color.web("#516d96");
    private final Color nightObjectShadow = Color.web("#0d1321", 0.45);

    private final Color[] flowerPetals = {
            Color.web("#ffc8dd", 0.72),
            Color.web("#e0c3fc", 0.72),
            Color.web("#fff1a8", 0.72),
            Color.web("#bde0fe", 0.72)
    };
    private final Color[] mushroomCaps = {
            Color.web("#ffafcc", 0.80),
            Color.web("#cdb4db", 0.80),
            Color.web("#f4a261", 0.80)
    };

    public GameView(Game game) {
        this.game = game;
    }

    public void makeScene(Scene scene, Snake snek, Coin coin) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, gc);

        boolean night = MainMenuController.isNightMode();

        DropShadow softTextShadow = new DropShadow();
        softTextShadow.setColor(night ? Color.web("#111827", 0.9) : Color.web("#ffffff", 0.9));
        softTextShadow.setRadius(6);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setEffect(softTextShadow);
        if (night) {
            gameOverLabel.setStyle("-fx-text-fill: #ffd6e7;");
        }
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setEffect(softTextShadow);
        if (night) {
            gameWonLabel.setStyle("-fx-text-fill: #fff3b0;");
        }
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Georgia", 22));
        if (night) {
            scoreLabel.setStyle("-fx-text-fill: #e9d8fd; -fx-font-weight: bold;");
        } else {
            scoreLabel.setStyle("-fx-text-fill: #4f6b49; -fx-font-weight: bold;");
        }
        scoreLabel.setEffect(softTextShadow);
        scoreLabel.setVisible(true);

        highScoreLabel = new Label("High Score: " + game.getHighScore());
        highScoreLabel.setId("highScoreLabel");
        highScoreLabel.getStylesheets().add(css);
        highScoreLabel.setFont(new Font("Georgia", 18));
        if (night) {
            highScoreLabel.setStyle("-fx-text-fill: #fff3b0; -fx-font-weight: bold;");
        } else {
            highScoreLabel.setStyle("-fx-text-fill: #6b4e60; -fx-font-weight: bold;");
        }
        highScoreLabel.setEffect(softTextShadow);
        highScoreLabel.setVisible(true);

        restartButton = new Button("Restart");
        restartButton.setId("restartButton");
        restartButton.getStylesheets().add(css);
        restartButton.setFont(new Font("Georgia", 18));
        if (night) {
            restartButton.setStyle(
                    "-fx-background-color: #2e3b5c; " +
                    "-fx-text-fill: #f8edeb; " +
                    "-fx-border-color: #b8c0ff; " +
                    "-fx-border-width: 2px; " +
                    "-fx-border-radius: 16px; " +
                    "-fx-background-radius: 16px; " +
                    "-fx-padding: 8 22 8 22; " +
                    "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.45), 10, 0, 0, 3);"
            );
        } else {
            restartButton.setStyle(
                    "-fx-background-color: #fff5f8; " +
                    "-fx-text-fill: #6b4e60; " +
                    "-fx-border-color: #e6b8c9; " +
                    "-fx-border-width: 2px; " +
                    "-fx-border-radius: 16px; " +
                    "-fx-background-radius: 16px; " +
                    "-fx-padding: 8 22 8 22; " +
                    "-fx-effect: dropshadow(gaussian, rgba(120, 95, 110, 0.25), 8, 0, 0, 3);"
            );
        }
        restartButton.setFocusTraversable(false);
        restartButton.setVisible(false);
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snek, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            if (xScaling < yScaling) {
                fullScale = xScaling;
            } else {
                fullScale = yScaling;
            }
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Georgia", 28 * fullScale));
        gameWonLabel.setFont(new Font("Georgia", 28 * fullScale));
        highScoreLabel.setFont(new Font("Georgia", 18 * fullScale));
        drawGrid(coin, snek, obstacle, gc, false, 0);
    }

    private Image getRotatedSprite(Snake snek, String partKey, ImageView view, double angle) {
        if (cachedSnakeRef != snek) {
            spriteCache.clear();
            cachedSnakeRef = snek;
        }
        String cacheKey = partKey + "_" + (int) angle;
        Image cached = spriteCache.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        view.setRotate(angle);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotated = view.snapshot(params, null);
        spriteCache.put(cacheKey, rotated);
        return rotated;
    }

    /**
     * Renders the snake smoothly gliding between previous and current grid cells.
     */
    public void drawSmoothGrid(Coin coin, Snake snek, Point prevHead, ArrayList<Point> prevBody, double progress, Obstacle obstacle) {
        drawGardenBackground(gc);
        drawButterflyToken(coin);

        ArrayList<Point> currBody = snek.getBody();
        double cellSize = game.getMultiplier() * fullScale;

        // Draw smooth body segments from tail to neck
        for (int i = 0; i < currBody.size(); i++) {
            Point currPt = currBody.get(i);
            Point prevPt;

            if (prevBody != null && prevBody.size() == currBody.size()) {
                prevPt = prevBody.get(i);
            } else if (prevBody != null && prevBody.size() > 0) {
                int mappedIdx = Math.max(0, i - (currBody.size() - prevBody.size()));
                prevPt = prevBody.get(mappedIdx);
            } else {
                prevPt = currPt;
            }

            double interpX = lerpGridCoord(prevPt.x, currPt.x, progress);
            double interpY = lerpGridCoord(prevPt.y, currPt.y, progress);

            drawSmoothSegment(snek, currBody, i, interpX, interpY, cellSize);
        }

        // Draw smooth head gliding from prevHead -> snek.getHead()
        Point currHead = snek.getHead();
        Point startHead = (prevHead != null) ? prevHead : currHead;
        double headX = lerpGridCoord(startHead.x, currHead.x, progress);
        double headY = lerpGridCoord(startHead.y, currHead.y, progress);

        Image headImg = getRotatedSprite(snek, "head", snek.getImageViewHead(), snek.getSnakeDir());
        gc.drawImage(headImg, headX * cellSize, headY * cellSize, cellSize, cellSize);

        // Draw rounded garden pebbles for obstacles
        boolean night = MainMenuController.isNightMode();
        Color shadowCol = night ? nightObjectShadow : dayObjectShadow;

        for (Point point : obstacle.getObstacles()) {
            double ox = point.x * cellSize;
            double oy = point.y * cellSize;

            gc.setFill(shadowCol);
            gc.fillRoundRect(ox + 2 * fullScale, oy + 3 * fullScale, cellSize - 2 * fullScale, cellSize - 2 * fullScale, 12 * fullScale, 12 * fullScale);

            gc.setFill(night ? Color.web("#6c7a9c") : Color.web("#b5aca0"));
            gc.fillRoundRect(ox + 1 * fullScale, oy + 1 * fullScale, cellSize - 2 * fullScale, cellSize - 2 * fullScale, 12 * fullScale, 12 * fullScale);

            gc.setFill(night ? Color.web("#94a3b8") : Color.web("#cfc7bc"));
            gc.fillOval(ox + cellSize * 0.2, oy + cellSize * 0.18, cellSize * 0.45, cellSize * 0.25);
        }
    }

    private double lerpGridCoord(int from, int to, double t) {
        // Handle edge-wrap cleanly without zipping across the whole screen
        if (Math.abs(to - from) > 1) {
            return to;
        }
        return from + (to - from) * t;
    }

    private void drawSmoothSegment(Snake snek, ArrayList<Point> body, int index, double gx, double gy, double cellSize) {
        Image segmentImg;

        if (body.size() <= 1) {
            segmentImg = getRotatedSprite(snek, "tail", snek.getImageViewTail(), snek.getSnakeDir());
        } else if (index == 0) {
            int rotateTail;
            Point p0 = body.get(0);
            Point p1 = body.get(1);
            if (p1.x == p0.x && p1.y == p0.y - 1) {
                rotateTail = 0;
            } else if (p1.x == p0.x && p1.y == p0.y + 1) {
                rotateTail = 180;
            } else if (p1.x == p0.x - 1 && p1.y == p0.y) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            segmentImg = getRotatedSprite(snek, "tail", snek.getImageViewTail(), rotateTail);
        } else {
            Point prevSeg = body.get(index - 1);
            Point currSeg = body.get(index);
            Point nextSeg = (index + 1 < body.size()) ? body.get(index + 1) : snek.getHead();

            double angle = computeBodySegmentAngle(prevSeg, currSeg, nextSeg);
            segmentImg = getRotatedSprite(snek, "body", snek.getImageViewBody(), angle);
        }

        // Overlap by 1px so adjacent interpolated segments never show a hairline seam
        double pad = 0.6 * fullScale;
        gc.drawImage(segmentImg, gx * cellSize - pad, gy * cellSize - pad, cellSize + pad * 2, cellSize + pad * 2);
    }

    private double computeBodySegmentAngle(Point prev, Point curr, Point next) {
        if (curr.y == next.y && curr.x != next.x) {
            return 270;
        }
        if (curr.x == next.x && curr.y != next.y) {
            return 0;
        }
        if (prev.y == curr.y) {
            return 270;
        }
        return 0;
    }

    private void drawGardenBackground(GraphicsContext gc) {
        boolean night = MainMenuController.isNightMode();
        double cellSize = game.getMultiplier() * fullScale;
        int cols = game.getWidth();
        int rows = game.getHeight();
        double totalW = cols * cellSize;
        double totalH = rows * cellSize;

        Color grassLight = night ? nightGrassLight : dayGrassLight;
        Color grassDark = night ? nightGrassDark : dayGrassDark;
        Color patchA = night ? nightMossPatch : dayMossPatch;
        Color patchB = night ? nightMoonPatch : dayCloverPatch;
        Color bladeDark = night ? nightGrassBladeDark : dayGrassBladeDark;
        Color bladeLight = night ? nightGrassBladeLight : dayGrassBladeLight;
        Color shadowCol = night ? nightObjectShadow : dayObjectShadow;

        for (int gx = 0; gx < cols; gx++) {
            for (int gy = 0; gy < rows; gy++) {
                double px = gx * cellSize;
                double py = gy * cellSize;

                gc.setFill(((gx + gy) % 2 == 0) ? grassLight : grassDark);
                gc.fillRect(px, py, cellSize, cellSize);

                int hash = Math.abs((gx * 73856093) ^ (gy * 19349663)) % 100;

                if (hash < 18) {
                    gc.setFill(patchA);
                    gc.fillOval(px - cellSize * 0.2, py - cellSize * 0.1, cellSize * 1.4, cellSize * 1.2);
                } else if (hash >= 18 && hash < 34) {
                    gc.setFill(patchB);
                    gc.fillOval(px - cellSize * 0.15, py - cellSize * 0.15, cellSize * 1.3, cellSize * 1.3);
                }
            }
        }

        for (int gx = 0; gx < cols; gx++) {
            for (int gy = 0; gy < rows; gy++) {
                double px = gx * cellSize;
                double py = gy * cellSize;
                int hash = Math.abs((gx * 73856093) ^ (gy * 19349663)) % 100;

                if (hash % 2 == 0) {
                    double bx = px + cellSize * 0.25;
                    double by = py + cellSize * 0.80;
                    gc.setStroke(bladeDark);
                    gc.setLineWidth(1.2 * fullScale);
                    gc.strokeLine(bx, by, bx - cellSize * 0.08, by - cellSize * 0.22);

                    gc.setStroke(bladeLight);
                    gc.strokeLine(bx + cellSize * 0.06, by, bx + cellSize * 0.14, by - cellSize * 0.25);
                    gc.strokeLine(bx + cellSize * 0.12, by, bx + cellSize * 0.22, by - cellSize * 0.16);
                }

                if (hash < 10) {
                    Color petalColor = flowerPetals[hash % flowerPetals.length];
                    double fx = px + cellSize * 0.50;
                    double fy = py + cellSize * 0.48;
                    double r = cellSize * 0.12;

                    gc.setFill(shadowCol);
                    gc.fillOval(fx - r * 1.3, fy + r * 0.6, r * 2.6, r * 1.1);

                    gc.setStroke(night ? Color.web("#5b7a78", 0.7) : Color.web("#8fb884", 0.7));
                    gc.setLineWidth(1.3 * fullScale);
                    gc.strokeLine(fx, fy, fx, fy + r * 1.3);

                    gc.setFill(petalColor);
                    gc.fillOval(fx - r * 1.4, fy - r * 0.4, r * 1.1, r * 1.1);
                    gc.fillOval(fx + r * 0.3, fy - r * 0.4, r * 1.1, r * 1.1);
                    gc.fillOval(fx - r * 0.55, fy - r * 1.35, r * 1.1, r * 1.1);
                    gc.fillOval(fx - r * 1.1, fy + r * 0.35, r * 1.0, r * 1.0);
                    gc.fillOval(fx + r * 0.1, fy + r * 0.35, r * 1.0, r * 1.0);

                    gc.setFill(Color.web("#ffd166", 0.8));
                    gc.fillOval(fx - r * 0.45, fy - r * 0.45, r * 0.9, r * 0.9);
                } else if (hash >= 11 && hash < 15) {
                    double mx = px + cellSize * 0.32;
                    double my = py + cellSize * 0.34;
                    double mw = cellSize * 0.36;
                    double mh = cellSize * 0.24;

                    if (night) {
                        gc.setFill(Color.web("#d8bbff", 0.18));
                        gc.fillOval(mx - mw * 0.3, my - mh * 0.3, mw * 1.6, mh * 1.9);
                    }

                    gc.setFill(shadowCol);
                    gc.fillOval(mx + mw * 0.05, my + mh * 1.25, mw * 0.9, mh * 0.45);

                    gc.setFill(Color.web("#fff8eb", 0.85));
                    gc.fillRoundRect(mx + mw * 0.32, my + mh * 0.7, mw * 0.36, mh * 0.75, 4 * fullScale, 4 * fullScale);

                    gc.setFill(mushroomCaps[hash % mushroomCaps.length]);
                    gc.fillArc(mx, my, mw, mh * 1.5, 0, 180, javafx.scene.shape.ArcType.ROUND);

                    gc.setFill(Color.web("#fffdf7", 0.85));
                    gc.fillOval(mx + mw * 0.22, my + mh * 0.25, mw * 0.16, mw * 0.16);
                    gc.fillOval(mx + mw * 0.58, my + mh * 0.20, mw * 0.18, mw * 0.18);
                    gc.fillOval(mx + mw * 0.42, my + mh * 0.48, mw * 0.14, mw * 0.14);
                } else if (hash >= 16 && hash < 24) {
                    double sx = px + cellSize * (0.28 + (hash % 5) * 0.11);
                    double sy = py + cellSize * (0.28 + (hash % 4) * 0.11);
                    double glow = cellSize * (night ? 0.42 : 0.35);
                    double star = cellSize * 0.18;

                    gc.setFill(night ? Color.web("#e0c3fc", 0.25) : Color.web("#fff8c9", 0.35));
                    gc.fillOval(sx - glow / 2, sy - glow / 2, glow, glow);

                    gc.setFill(Color.web("#ffffff", 0.75));
                    gc.fillOval(sx - star / 2, sy - star * 0.13, star, star * 0.26);
                    gc.fillOval(sx - star * 0.13, sy - star / 2, star * 0.26, star);
                } else if (hash == 30 || hash == 31) {
                    double lx = px + cellSize * 0.42;
                    double ly = py + cellSize * 0.42;
                    double lw = cellSize * 0.20;

                    gc.setFill(shadowCol);
                    gc.fillOval(lx, ly + lw * 0.25, lw, lw * 0.85);

                    gc.setFill(Color.web("#ff8fa3", 0.85));
                    gc.fillOval(lx, ly, lw, lw);

                    gc.setFill(Color.web("#594652", 0.85));
                    gc.fillOval(lx + lw * 0.25, ly - lw * 0.18, lw * 0.5, lw * 0.35);
                    gc.fillOval(lx + lw * 0.22, ly + lw * 0.30, lw * 0.2, lw * 0.2);
                    gc.fillOval(lx + lw * 0.58, ly + lw * 0.52, lw * 0.2, lw * 0.2);
                }
            }
        }

        RadialGradient atmosphereVignette;
        if (night) {
            atmosphereVignette = new RadialGradient(
                    0, 0,
                    totalW * 0.5, totalH * 0.5,
                    Math.max(totalW, totalH) * 0.72,
                    false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#a3bffa", 0.16)),
                    new Stop(0.65, Color.web("#1e293b", 0.0)),
                    new Stop(1.0, Color.web("#0f172a", 0.45))
            );
        } else {
            atmosphereVignette = new RadialGradient(
                    0, 0,
                    totalW * 0.5, totalH * 0.5,
                    Math.max(totalW, totalH) * 0.72,
                    false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, Color.web("#fffbe6", 0.22)),
                    new Stop(0.68, Color.web("#ffffff", 0.0)),
                    new Stop(1.0, Color.web("#9ec498", 0.28))
            );
        }
        gc.setFill(atmosphereVignette);
        gc.fillRect(0, 0, totalW, totalH);

        drawGardenBorder(gc, totalW, totalH, night);
    }

    private void drawGardenBorder(GraphicsContext gc, double totalW, double totalH, boolean night) {
        double outerStroke = 8 * fullScale;
        double innerOffset = 6 * fullScale;

        gc.setStroke(night ? Color.web("#4c5c85") : Color.web("#8fb388"));
        gc.setLineWidth(outerStroke);
        gc.strokeRect(outerStroke / 2, outerStroke / 2, totalW - outerStroke, totalH - outerStroke);

        gc.setStroke(night ? Color.web("#cdb4db") : Color.web("#f7cad0"));
        gc.setLineWidth(2.5 * fullScale);
        gc.strokeRect(innerOffset, innerOffset, totalW - innerOffset * 2, totalH - innerOffset * 2);

        gc.setStroke(night ? Color.web("#fff3b0", 0.85) : Color.web("#fffdf7", 0.85));
        gc.setLineWidth(1.2 * fullScale);
        gc.setLineDashes(6 * fullScale, 4 * fullScale);
        gc.strokeRect(innerOffset + 2 * fullScale, innerOffset + 2 * fullScale,
                totalW - (innerOffset + 2 * fullScale) * 2,
                totalH - (innerOffset + 2 * fullScale) * 2);
        gc.setLineDashes(null);

        double[][] corners = {
                {innerOffset + 2 * fullScale, innerOffset + 2 * fullScale},
                {totalW - innerOffset - 2 * fullScale, innerOffset + 2 * fullScale},
                {innerOffset + 2 * fullScale, totalH - innerOffset - 2 * fullScale},
                {totalW - innerOffset - 2 * fullScale, totalH - innerOffset - 2 * fullScale}
        };

        double r = 4.5 * fullScale;
        for (double[] corner : corners) {
            double cx = corner[0];
            double cy = corner[1];

            gc.setFill(night ? Color.web("#d8bbff") : Color.web("#ffb3c6"));
            gc.fillOval(cx - r * 1.3, cy - r * 0.5, r, r);
            gc.fillOval(cx + r * 0.3, cy - r * 0.5, r, r);
            gc.fillOval(cx - r * 0.5, cy - r * 1.3, r, r);
            gc.fillOval(cx - r * 0.5, cy + r * 0.3, r, r);

            gc.setFill(Color.web("#ffe066"));
            gc.fillOval(cx - r * 0.45, cy - r * 0.45, r * 0.9, r * 0.9);
        }
    }

    private void drawButterflyToken(Coin coin) {
        double cellSize = game.getMultiplier() * fullScale;
        double cx = (coin.getPos().x + 0.5) * cellSize;
        double cy = (coin.getPos().y + 0.5) * cellSize;
        double wingW = cellSize * 0.44;
        double wingH = cellSize * 0.36;

        boolean glowing = false;
        Color glowColor = Color.TRANSPARENT;
        Color upperWing = Color.web("#ff7aa2");
        Color lowerWing = Color.web("#ffa6c1");
        Color wingTrim = Color.web("#592e3e");
        Color patternDot = Color.web("#fffdf7");
        int patternType = 0;

        if (coin instanceof GoldCoin) {
            glowing = true;
            glowColor = Color.web("#ffd60a", 0.72);
            upperWing = Color.web("#ffc300");
            lowerWing = Color.web("#ffd60a");
            wingTrim = Color.web("#663d00");
            patternDot = Color.web("#ffffff");
            patternType = 1;
        } else if (coin instanceof RainbowCoin) {
            glowing = true;
            glowColor = Color.web("#f7aef8", 0.78);
            upperWing = Color.web("#ff8fab");
            lowerWing = Color.web("#90dbf4");
            wingTrim = Color.web("#4a2c6b");
            patternDot = Color.web("#fff3b0");
            patternType = 2;
        } else if (coin instanceof BlueCoin) {
            glowing = true;
            glowColor = Color.web("#48cae4", 0.75);
            upperWing = Color.web("#4cc9f0");
            lowerWing = Color.web("#72efdd");
            wingTrim = Color.web("#1d3557");
            patternDot = Color.web("#ffffff");
            patternType = 3;
        } else if (coin instanceof SilverCoin) {
            glowing = true;
            glowColor = Color.web("#d8bbff", 0.65);
            upperWing = Color.web("#c77dff");
            lowerWing = Color.web("#e0aaff");
            wingTrim = Color.web("#3c096c");
            patternDot = Color.web("#ffffff");
            patternType = 4;
        }

        Color aura = glowing ? glowColor : Color.web("#fff8e7", 0.75);
        RadialGradient glowGrad = new RadialGradient(
                0, 0, cx, cy, cellSize * 0.75,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.0, aura),
                new Stop(0.55, aura.deriveColor(0, 1, 1, 0.45)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(glowGrad);
        gc.fillOval(cx - cellSize * 0.75, cy - cellSize * 0.75, cellSize * 1.5, cellSize * 1.5);

        gc.setFill(Color.web("#1e293b", MainMenuController.isNightMode() ? 0.55 : 0.28));
        gc.fillOval(cx - wingW * 0.85, cy + wingH * 0.82, wingW * 1.7, wingH * 0.52);

        double lwW = wingW * 0.84;
        double lwH = wingH * 0.86;

        gc.setStroke(Color.web("#ffffff", 0.92));
        gc.setLineWidth(3.4 * fullScale);
        gc.strokeOval(cx - lwW * 1.05, cy - lwH * 0.05, lwW, lwH);
        gc.strokeOval(cx + lwW * 0.05, cy - lwH * 0.05, lwW, lwH);
        gc.strokeOval(cx - wingW * 1.18, cy - wingH * 0.92, wingW * 1.12, wingH * 0.98);
        gc.strokeOval(cx + wingW * 0.06, cy - wingH * 0.92, wingW * 1.12, wingH * 0.98);

        gc.setFill(lowerWing);
        gc.setStroke(wingTrim);
        gc.setLineWidth(1.6 * fullScale);

        gc.fillOval(cx - lwW * 1.05, cy - lwH * 0.05, lwW, lwH);
        gc.strokeOval(cx - lwW * 1.05, cy - lwH * 0.05, lwW, lwH);

        gc.fillOval(cx + lwW * 0.05, cy - lwH * 0.05, lwW, lwH);
        gc.strokeOval(cx + lwW * 0.05, cy - lwH * 0.05, lwW, lwH);

        if (patternType == 1) {
            gc.setFill(lowerWing);
            gc.fillOval(cx - lwW * 0.75, cy + lwH * 0.65, lwW * 0.26, lwH * 0.48);
            gc.strokeOval(cx - lwW * 0.75, cy + lwH * 0.65, lwW * 0.26, lwH * 0.48);
            gc.fillOval(cx + lwW * 0.49, cy + lwH * 0.65, lwW * 0.26, lwH * 0.48);
            gc.strokeOval(cx + lwW * 0.49, cy + lwH * 0.65, lwW * 0.26, lwH * 0.48);
        }

        gc.setFill(upperWing);
        gc.fillOval(cx - wingW * 1.18, cy - wingH * 0.92, wingW * 1.12, wingH * 0.98);
        gc.strokeOval(cx - wingW * 1.18, cy - wingH * 0.92, wingW * 1.12, wingH * 0.98);

        gc.fillOval(cx + wingW * 0.06, cy - wingH * 0.92, wingW * 1.12, wingH * 0.98);
        gc.strokeOval(cx + wingW * 0.06, cy - wingH * 0.92, wingW * 1.12, wingH * 0.98);

        if (patternType == 0) {
            gc.setFill(patternDot);
            double dot = wingW * 0.18;
            gc.fillOval(cx - wingW * 0.98, cy - wingH * 0.65, dot, dot);
            gc.fillOval(cx + wingW * 0.80, cy - wingH * 0.65, dot, dot);
            gc.fillOval(cx - wingW * 0.88, cy - wingH * 0.35, dot * 0.85, dot * 0.85);
            gc.fillOval(cx + wingW * 0.72, cy - wingH * 0.35, dot * 0.85, dot * 0.85);
            gc.fillOval(cx - lwW * 0.72, cy + lwH * 0.38, dot * 0.85, dot * 0.85);
            gc.fillOval(cx + lwW * 0.54, cy + lwH * 0.38, dot * 0.85, dot * 0.85);
        } else if (patternType == 1) {
            gc.setStroke(Color.web("#8c5200", 0.85));
            gc.setLineWidth(1.4 * fullScale);
            gc.strokeLine(cx - wingW * 0.35, cy - wingH * 0.75, cx - wingW * 0.65, cy - wingH * 0.35);
            gc.strokeLine(cx + wingW * 0.35, cy - wingH * 0.75, cx + wingW * 0.65, cy - wingH * 0.35);
            gc.setFill(patternDot);
            gc.fillOval(cx - wingW * 0.85, cy - wingH * 0.55, wingW * 0.24, wingW * 0.24);
            gc.fillOval(cx + wingW * 0.61, cy - wingH * 0.55, wingW * 0.24, wingW * 0.24);
        } else if (patternType == 2) {
            gc.setFill(Color.web("#c77dff"));
            gc.fillOval(cx - wingW * 0.95, cy - wingH * 0.70, wingW * 0.55, wingH * 0.48);
            gc.setFill(Color.web("#ffe066"));
            gc.fillOval(cx + wingW * 0.40, cy - wingH * 0.70, wingW * 0.55, wingH * 0.48);
            gc.setFill(Color.web("#80ed99"));
            gc.fillOval(cx - lwW * 0.80, cy + lwH * 0.15, lwW * 0.50, lwH * 0.45);
            gc.fillOval(cx + lwW * 0.30, cy + lwH * 0.15, lwW * 0.50, lwH * 0.45);
        } else if (patternType == 3) {
            gc.setFill(Color.web("#caf0f8", 0.92));
            gc.fillOval(cx - wingW * 0.92, cy - wingH * 0.72, wingW * 0.62, wingH * 0.55);
            gc.fillOval(cx + wingW * 0.30, cy - wingH * 0.72, wingW * 0.62, wingH * 0.55);
            gc.setFill(patternDot);
            gc.fillOval(cx - wingW * 0.72, cy - wingH * 0.55, wingW * 0.20, wingW * 0.20);
            gc.fillOval(cx + wingW * 0.52, cy - wingH * 0.55, wingW * 0.20, wingW * 0.20);
        } else if (patternType == 4) {
            gc.setStroke(patternDot);
            gc.setLineWidth(1.5 * fullScale);
            gc.strokeOval(cx - wingW * 0.92, cy - wingH * 0.70, wingW * 0.55, wingH * 0.48);
            gc.strokeOval(cx + wingW * 0.37, cy - wingH * 0.70, wingW * 0.55, wingH * 0.48);
            gc.strokeOval(cx - lwW * 0.75, cy + lwH * 0.18, lwW * 0.45, lwH * 0.40);
            gc.strokeOval(cx + lwW * 0.30, cy + lwH * 0.18, lwW * 0.45, lwH * 0.40);
        }

        gc.setStroke(wingTrim);
        gc.setLineWidth(1.4 * fullScale);
        gc.strokeLine(cx - wingW * 0.06, cy - wingH * 0.55, cx - wingW * 0.30, cy - wingH * 0.98);
        gc.strokeLine(cx + wingW * 0.06, cy - wingH * 0.55, cx + wingW * 0.30, cy - wingH * 0.98);

        gc.setFill(wingTrim);
        gc.fillOval(cx - wingW * 0.14, cy - wingH * 0.65, wingW * 0.28, wingH * 1.30);

        gc.setFill(Color.web("#ffffff", 0.98));
        double sp = cellSize * (glowing ? 0.18 : 0.13);
        double sx1 = cx - wingW * 1.15;
        double sy1 = cy - wingH * 0.95;
        gc.fillOval(sx1 - sp / 2, sy1 - sp * 0.16, sp, sp * 0.32);
        gc.fillOval(sx1 - sp * 0.16, sy1 - sp / 2, sp * 0.32, sp);

        double sx2 = cx + wingW * 1.12;
        double sy2 = cy + wingH * 0.68;
        gc.fillOval(sx2 - sp / 2, sy2 - sp * 0.16, sp, sp * 0.32);
        gc.fillOval(sx2 - sp * 0.16, sy2 - sp / 2, sp * 0.32, sp);
    }

    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle, GraphicsContext gc, boolean a, int b) {
        drawSmoothGrid(coin, snek, snek.getHead(), snek.getBody(), 1.0, obstacle);
    }

    private void drawGrid(Coin coin, Snake snek, GraphicsContext gc) {
        drawSmoothGrid(coin, snek, snek.getHead(), snek.getBody(), 1.0, new Obstacle(game.getWidth(), game.getHeight()));
    }

    public void turnDir(Snake snek) {
        if ((GameController.lastKey == KeyCode.LEFT && GameController.key == KeyCode.UP) || (GameController.lastKey == KeyCode.DOWN && GameController.key == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((GameController.lastKey == KeyCode.LEFT && GameController.key == KeyCode.DOWN) || (GameController.lastKey == KeyCode.UP && GameController.key == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((GameController.lastKey == KeyCode.RIGHT && GameController.key == KeyCode.UP) || (GameController.lastKey == KeyCode.DOWN && GameController.key == KeyCode.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((GameController.lastKey == KeyCode.UP && GameController.key == KeyCode.LEFT) || (GameController.lastKey == KeyCode.RIGHT && GameController.key == KeyCode.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
    }

    public void gameOver(Snake snek) {
        if (snek.getDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
            restartButton.setVisible(true);
        } else if (!snek.getDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            restartButton.setVisible(false);
            gameOverVis = false;
        }
    }

    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
            restartButton.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
            restartButton.setVisible(false);
        }
    }

    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
        highScoreLabel.setText("High Score: " + game.getHighScore());
    }

    public void resetTurns() {
        turnArray = new int[MainMenuController.getxValue()][MainMenuController.getyValue()];
    }
}
