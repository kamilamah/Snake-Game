package com.comp2042;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.ArrayList;

public class Snake {

    public enum SnakeSkin {
        LIGHT_PINK("Blush Rose Caterpillar", Color.web("#ffb3c6"), Color.web("#ffc8dd"), Color.web("#e57a9b")),
        BABY_BLUE("Sky Dewdrop Caterpillar", Color.web("#a2d2ff"), Color.web("#bde0fe"), Color.web("#66a6e8")),
        DUSTY_PASTEL_YELLOW("Buttercup Honey Caterpillar", Color.web("#ffe699"), Color.web("#fff1bd"), Color.web("#d9ad45")),
        LILAC("Wisteria Mist Caterpillar", Color.web("#d8bbff"), Color.web("#e7d4ff"), Color.web("#a678eb"));

        private final String displayName;
        private final Color headColor;
        private final Color bodyColor;
        private final Color accentColor;

        SnakeSkin(String displayName, Color headColor, Color bodyColor, Color accentColor) {
            this.displayName = displayName;
            this.headColor = headColor;
            this.bodyColor = bodyColor;
            this.accentColor = accentColor;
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

        public Color getAccentColor() {
            return accentColor;
        }
    }

    private Point head;
    private ArrayList<Point> body = new ArrayList<>();
    private int width;
    private int height;
    private boolean noBorder;
    private boolean tempNoBorder = false;
    private boolean dead = false;
    private Obstacle obstacle;

    private char direction = 'L';
    private int snakeDir = 270;

    private SnakeSkin currentSkin = SnakeSkin.LIGHT_PINK;
    private ImageView imageViewHead = new ImageView();
    private ImageView imageViewBody = new ImageView();
    private ImageView imageViewTail = new ImageView();
    private ImageView imageViewTurn = new ImageView();

    public Snake(int width, int height, boolean noBorder, Obstacle obstacle) {
        this(width, height, noBorder, obstacle, MainMenuController.getSelectedSkin());
    }

    public Snake(int width, int height, boolean noBorder, Obstacle obstacle, SnakeSkin skin) {
        this.width = width;
        this.height = height;
        this.noBorder = noBorder;
        this.obstacle = obstacle;

        int startX = width / 2;
        int startY = height / 2;
        this.head = new Point(startX, startY);
        this.body.add(new Point(startX + 2, startY));
        this.body.add(new Point(startX + 1, startY));

        applySkin(skin != null ? skin : SnakeSkin.LIGHT_PINK);
    }

    public void applySkin(SnakeSkin skin) {
        this.currentSkin = (skin != null) ? skin : SnakeSkin.LIGHT_PINK;
        imageViewHead.setImage(createHeadSprite(currentSkin));
        imageViewBody.setImage(createBodySprite(currentSkin));
        imageViewTail.setImage(createTailSprite(currentSkin));
        imageViewTurn.setImage(createBodySprite(currentSkin));
    }

    private Image createHeadSprite(SnakeSkin skin) {
        double s = 64;
        Canvas c = new Canvas(s, s);
        GraphicsContext g = c.getGraphicsContext2D();

        // 1. Cute Caterpillar Antennae (facing UP at 0 deg)
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(3.2);
        g.strokeLine(23, 18, 15, 5);
        g.strokeLine(41, 18, 49, 5);

        // Glowing dewdrop tips on antennae
        g.setFill(Color.web("#fff3b0"));
        g.fillOval(10, 2, 9, 9);
        g.fillOval(45, 2, 9, 9);
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(1.5);
        g.strokeOval(10, 2, 9, 9);
        g.strokeOval(45, 2, 9, 9);

        // 2. Chubby Round Caterpillar Head
        g.setFill(skin.getHeadColor());
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(3);
        g.fillOval(8, 12, 48, 46);
        g.strokeOval(8, 12, 48, 46);

        // Soft highlight on top of head
        g.setFill(Color.web("#ffffff", 0.45));
        g.fillOval(18, 16, 28, 12);

        // 3. Rosy Fairy Cheeks
        g.setFill(Color.web("#ff8fa3", 0.65));
        g.fillOval(11, 32, 11, 8);
        g.fillOval(42, 32, 11, 8);

        // 4. Big Cute Eyes
        g.setFill(Color.web("#3b2f38"));
        g.fillOval(17, 22, 9, 10);
        g.fillOval(38, 22, 9, 10);

        // Eye sparkles
        g.setFill(Color.WHITE);
        g.fillOval(19, 23, 4, 4);
        g.fillOval(40, 23, 4, 4);

        // 5. Tiny Smile
        g.setStroke(Color.web("#5c4352"));
        g.setLineWidth(2);
        g.strokeArc(27, 29, 10, 8, 200, 140, javafx.scene.shape.ArcType.OPEN);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return c.snapshot(params, null);
    }

    private Image createBodySprite(SnakeSkin skin) {
        double s = 64;
        Canvas c = new Canvas(s, s);
        GraphicsContext g = c.getGraphicsContext2D();

        // 1. Stubby Caterpillar Feet on Left & Right
        g.setFill(skin.getAccentColor());
        g.fillOval(4, 14, 12, 9);
        g.fillOval(48, 14, 12, 9);
        g.fillOval(4, 40, 12, 9);
        g.fillOval(48, 40, 12, 9);

        // 2. Plump Puffy Caterpillar Segment (split into two overlapping puffs for a segmented look)
        g.setFill(skin.getBodyColor());
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(2.6);

        g.fillOval(9, 2, 46, 34);
        g.strokeOval(9, 2, 46, 34);

        g.fillOval(9, 28, 46, 34);
        g.strokeOval(9, 28, 46, 34);

        // 3. Cute Pastel Dorsal Spots
        g.setFill(Color.web("#ffffff", 0.65));
        g.fillOval(25, 11, 14, 11);
        g.fillOval(25, 37, 14, 11);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return c.snapshot(params, null);
    }

    private Image createTailSprite(SnakeSkin skin) {
        double s = 64;
        Canvas c = new Canvas(s, s);
        GraphicsContext g = c.getGraphicsContext2D();

        // 1. Tiny Hind Feet
        g.setFill(skin.getAccentColor());
        g.fillOval(6, 16, 11, 9);
        g.fillOval(47, 16, 11, 9);

        // 2. Rounded Rear Caterpillar Puff (no sharp snake point)
        g.setFill(skin.getBodyColor());
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(2.6);
        g.fillOval(11, 4, 42, 48);
        g.strokeOval(11, 4, 42, 48);

        // Cute tail spot
        g.setFill(Color.web("#ffffff", 0.65));
        g.fillOval(25, 16, 14, 14);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return c.snapshot(params, null);
    }

    public void move(char dir) {
        if (dead) return;

        this.direction = dir;
        if (dir == 'U') snakeDir = 0;
        else if (dir == 'R') snakeDir = 90;
        else if (dir == 'D') snakeDir = 180;
        else if (dir == 'L') snakeDir = 270;

        Point prevHeadPos = new Point(head);
        Point nextHead = new Point(head);

        if (dir == 'U') nextHead.y -= 1;
        else if (dir == 'D') nextHead.y += 1;
        else if (dir == 'L') nextHead.x -= 1;
        else if (dir == 'R') nextHead.x += 1;

        boolean wrap = noBorder || tempNoBorder;
        if (wrap) {
            if (nextHead.x < 0) nextHead.x = width - 1;
            else if (nextHead.x >= width) nextHead.x = 0;
            if (nextHead.y < 0) nextHead.y = height - 1;
            else if (nextHead.y >= height) nextHead.y = 0;
        } else {
            if (nextHead.x < 0 || nextHead.x >= width || nextHead.y < 0 || nextHead.y >= height) {
                dead = true;
                return;
            }
        }

        if (obstacle != null && obstacle.getObstacles() != null) {
            for (Point obs : obstacle.getObstacles()) {
                if (obs.equals(nextHead)) {
                    dead = true;
                    return;
                }
            }
        }

        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).equals(nextHead)) {
                dead = true;
                return;
            }
        }

        body.add(prevHeadPos);
        body.remove(0);
        head = nextHead;
    }

    public boolean ateCoin(Coin coin) {
        if (coin != null && head.equals(coin.getPos())) {
            Point tailTip = body.isEmpty() ? new Point(head) : new Point(body.get(0));
            body.add(0, tailTip);
            return true;
        }
        return false;
    }

    public Point getHead() {
        return head;
    }

    public ArrayList<Point> getBody() {
        return body;
    }

    public boolean getDead() {
        return dead;
    }

    public void ignoreBorders(boolean ignore) {
        this.tempNoBorder = ignore;
    }

    public int getSnakeDir() {
        return snakeDir;
    }

    public int getBodyDir(int index) {
        if (index < 0 || index >= body.size()) return snakeDir;
        Point curr = body.get(index);
        Point next = (index + 1 < body.size()) ? body.get(index + 1) : head;
        if (curr.y == next.y && curr.x != next.x) return 270;
        return 0;
    }

    public ImageView getImageViewHead() {
        return imageViewHead;
    }

    public ImageView getImageViewBody() {
        return imageViewBody;
    }

    public ImageView getImageViewTail() {
        return imageViewTail;
    }

    public ImageView getImageViewTurn() {
        return imageViewTurn;
    }
}
