package com.comp2042;

import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.ColorInput;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

        tintSprite(imageHead, imgInputHead, headColor);
        tintSprite(imageBody, imgInputBody, bodyColor);
        tintSprite(imageTurn, imgInputTurn, bodyColor);
        tintSprite(imageTail, imgInputTail, bodyColor);
    }

    private void tintSprite(ImageView view, Image img, Color tint) {
        // Desaturate original green sprite to soft grayscale so the pastel color applies cleanly
        ColorAdjust desaturate = new ColorAdjust();
        desaturate.setSaturation(-1.0);
        desaturate.setBrightness(0.25);

        ColorInput colorOverlay = new ColorInput(0, 0, img.getWidth(), img.getHeight(), tint);

        Blend multiply = new Blend(BlendMode.MULTIPLY, desaturate, colorOverlay);
        Blend srcAtop = new Blend(BlendMode.SRC_ATOP, multiply, null);

        // Preserve original transparent background around the snake sprite
        Blend keepAlpha = new Blend(BlendMode.SRC_ATOP);
        keepAlpha.setBottomInput(new ImageView(img).getEffect());
        keepAlpha.setTopInput(multiply);

        view.setClip(new ImageView(img));
        view.setEffect(multiply);
    }

    public void move(char dir) {
        body.add(new Point(head));
        switch (dir) {
            case 'U':
                snakeDir = 0;
                head.translate(0, -1);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(0, 1);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(head.getX(), gy - 1);
                }
                break;

            case 'D':
                snakeDir = 180;
                head.translate(0, 1);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(0, -1);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(head.getX(), 0);
                }
                break;

            case 'L':
                snakeDir = 270;
                head.translate(-1, 0);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(1, 0);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(gx - 1, head.getY());
                }
                break;

            case 'R':
                snakeDir = 90;
                head.translate(1, 0);
                if (borderControl() && (!ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head)) {
                    head.translate(-1, 0);
                    dead = true;
                } else if (borderControl() && (ignoreBorders || noBorder)) {
                    head.setLocation(0, head.getY());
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
