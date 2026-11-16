package com.comp2042;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;

public class Snake {

    public enum SnakeSkin {
        LIGHT_PINK("Light Pink", "#ffb7ce", "#ff9ebb"),
        BABY_BLUE("Baby Blue", "#a2d2ff", "#8ecae6"),
        DUSTY_YELLOW("Dusty Pastel Yellow", "#f3dfa2", "#e9c46a"),
        LILAC("Lilac", "#d8bbff", "#c77dff");

        private final String displayName;
        private final Color headColor;
        private final Color bodyColor;

        SnakeSkin(String displayName, String headHex, String bodyHex) {
            this.displayName = displayName;
            this.headColor = Color.web(headHex);
            this.bodyColor = Color.web(bodyHex);
        }

        public String getDisplayName() {
            return displayName;
        }

        public Color getHeadColor() {
            return headColor;
        }

        public Color getBodyColor() {
            return bodyColor;
        }
    }

    private Color headColor = Color.web("ffb7ce");
    private Color bodyColor = Color.web("ff9ebb");
    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private boolean noBorder;
    private Obstacle obstacle;
    private Image imgInputHead = new Image("resources/views/res/snakehead.png");
    private ImageView imageHead = new ImageView(imgInputHead);
    private Image imgInputBody = new Image("resources/views/res/snakebody.png");
    private ImageView imageBody = new ImageView(imgInputBody);
    private Image imgInputTurn = new Image("resources/views/res/snaketurnleft.png");
    private ImageView imageTurn = new ImageView(imgInputTurn);
    private Image imgInputTail = new Image("resources/views/res/snaketail.png");
    private ImageView imageTail = new ImageView(imgInputTail);
    private int snakeDir = 270;

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this(x, y, noBorder, obstacle, MainMenuController.getSelectedSkin());
    }

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle, SnakeSkin skin) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;

        applySkin(skin);
    }

    public void applySkin(SnakeSkin skin) {
        if (skin == null) {
            skin = SnakeSkin.LIGHT_PINK;
        }
        this.headColor = skin.getHeadColor();
        this.bodyColor = skin.getBodyColor();

        imageHead.setImage(recolorImage(imgInputHead, headColor));
        imageBody.setImage(recolorImage(imgInputBody, bodyColor));
        imageTurn.setImage(recolorImage(imgInputTurn, bodyColor));
        imageTail.setImage(recolorImage(imgInputTail, bodyColor));
    }

    private Image recolorImage(Image source, Color tint) {
        int width = (int) source.getWidth();
        int height = (int) source.getHeight();
        if (width <= 0 || height <= 0) {
            return source;
        }

        WritableImage tinted = new WritableImage(width, height);
        PixelReader reader = source.getPixelReader();
        PixelWriter writer = tinted.getPixelWriter();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color pixel = reader.getColor(x, y);
                double opacity = pixel.getOpacity();

                if (opacity == 0) {
                    writer.setColor(x, y, Color.TRANSPARENT);
                } else {
                    // Keep dark outlines/eyes dark while tinting green/colored pixels to the pastel skin
                    double brightness = pixel.getBrightness();
                    if (brightness < 0.25) {
                        writer.setColor(x, y, pixel);
                    } else {
                        double factor = 0.55 + (brightness * 0.45);
                        double r = Math.min(1.0, tint.getRed() * factor);
                        double g = Math.min(1.0, tint.getGreen() * factor);
                        double b = Math.min(1.0, tint.getBlue() * factor);
                        writer.setColor(x, y, new Color(r, g, b, opacity));
                    }
                }
            }
        }
        return tinted;
    }

    public void move(char dir) {
        body.add(new Point(head));
        switch (dir) {
            case 'U':
                snakeDir = 0;
                head.translate(0, -1);
                if (borderControl() || obstacle.getObstacles().contains(head)) {
                    head.translate(0, 1);
                    dead = true;
                }
                break;

            case 'D':
                snakeDir = 180;
                head.translate(0, 1);
                if (borderControl() || obstacle.getObstacles().contains(head)) {
                    head.translate(0, -1);
                    dead = true;
                }
                break;

            case 'L':
                snakeDir = 270;
                head.translate(-1, 0);
                if (borderControl() || obstacle.getObstacles().contains(head)) {
                    head.translate(1, 0);
                    dead = true;
                }
                break;

            case 'R':
                snakeDir = 90;
                head.translate(1, 0);
                if (borderControl() || obstacle.getObstacles().contains(head)) {
                    head.translate(-1, 0);
                    dead = true;
                }
                break;
        }

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    public int getBodyDir(int bodyCount) {
        if (bodyCount == 0) {
            return 0;
        } else if (body.get(bodyCount).getY() == body.get(bodyCount - 1).getY()) {
            return 270;
        } else {
            return 0;
        }
    }

    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    public boolean hitSelf() {
        return body.contains(head);
    }

    public ArrayList<Point> getBody() {
        return new ArrayList<>(body);
    }

    public Point getHead() {
        return new Point(head);
    }

    public Color getHeadColor() {
        return headColor;
    }

    public Color getBodyColor() {
        return bodyColor;
    }

    public boolean getDead() {
        return dead;
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    public ImageView getImageViewHead() {
        return imageHead;
    }

    public ImageView getImageViewBody() {
        return imageBody;
    }

    public ImageView getImageViewTurn() {
        return imageTurn;
    }

    public int getSnakeDir() {
        return snakeDir;
    }

    public ImageView getImageViewTail() {
        return imageTail;
    }
}
