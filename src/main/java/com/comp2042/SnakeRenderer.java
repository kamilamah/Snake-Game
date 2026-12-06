package com.comp2042.view;

import com.comp2042.model.Snake;
import com.comp2042.model.SnakeSkin;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class SnakeRenderer {

    private final SnakeSkin skin;
    private final Map<String, Image> spriteCache = new HashMap<>();
    private final ImageView head;
    private final ImageView body;
    private final ImageView tail;

    /**
     * @param skin colours to use
     */
    SnakeRenderer(SnakeSkin skin) {
        this.skin = skin;
        this.head = new ImageView(createHeadSprite(skin));
        this.body = new ImageView(createBodySprite(skin));
        this.tail = new ImageView(createTailSprite(skin));
    }

    /**
     * @return the upright head image, for the menu preview
     */
    static Image headImage(SnakeSkin skin) {
        return new SnakeRenderer(skin).head.getImage();
    }

    /**
     * @param gc        where to draw
     * @param snake     the caterpillar
     * @param positions body positions in cells, tail first
     * @param headPos   head position in cells
     * @param cellSize  cell size in pixels
     */
    void draw(GraphicsContext gc, Snake snake, List<double[]> positions, double[] headPos, double cellSize) {
        for (int i = 0; i < positions.size(); i++) {
            drawSegment(gc, snake, i, positions.get(i)[0], positions.get(i)[1], cellSize);
        }
        Image headImage = rotated("head", head, snake.getDirection().degrees());
        gc.drawImage(headImage, headPos[0] * cellSize, headPos[1] * cellSize, cellSize, cellSize);
    }

    private void drawSegment(GraphicsContext gc, Snake snake, int index, double gx, double gy, double cellSize) {
        List<Point> cells = snake.getBody();
        Image image;
        if (index == 0) {
            image = rotated("tail", tail, tailAngle(cells.get(0), cells.get(1)));
        } else {
            Point next = (index + 1 < cells.size()) ? cells.get(index + 1) : snake.getHead();
            image = rotated("body", body, bodyAngle(cells.get(index - 1), cells.get(index), next));
        }
        double pad = 0.6 * cellSize / GardenRenderer.CELL;
        gc.drawImage(image, gx * cellSize - pad, gy * cellSize - pad, cellSize + pad * 2, cellSize + pad * 2);
    }

    private static double tailAngle(Point tip, Point next) {
        if (next.y < tip.y) {
            return 0;
        }
        if (next.y > tip.y) {
            return 180;
        }
        return next.x < tip.x ? 270 : 90;
    }

    private static double bodyAngle(Point previous, Point current, Point next) {
        if (current.y == next.y && current.x != next.x) {
            return 270;
        }
        if (current.x == next.x && current.y != next.y) {
            return 0;
        }
        return previous.y == current.y ? 270 : 0;
    }

    private Image rotated(String partKey, ImageView view, double angle) {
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

    private Image createHeadSprite(SnakeSkin skin) {
        double s = 64;
        Canvas c = new Canvas(s, s);
        GraphicsContext g = c.getGraphicsContext2D();

        g.setStroke(skin.getAccentColor());
        g.setLineWidth(3.2);
        g.strokeLine(23, 18, 15, 5);
        g.strokeLine(41, 18, 49, 5);

        g.setFill(Color.web("#fff3b0"));
        g.fillOval(10, 2, 9, 9);
        g.fillOval(45, 2, 9, 9);
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(1.5);
        g.strokeOval(10, 2, 9, 9);
        g.strokeOval(45, 2, 9, 9);

        g.setFill(skin.getHeadColor());
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(3);
        g.fillOval(8, 12, 48, 46);
        g.strokeOval(8, 12, 48, 46);

        g.setFill(Color.web("#ffffff", 0.45));
        g.fillOval(18, 16, 28, 12);

        g.setFill(Color.web("#ff8fa3", 0.65));
        g.fillOval(11, 32, 11, 8);
        g.fillOval(42, 32, 11, 8);

        g.setFill(Color.web("#3b2f38"));
        g.fillOval(17, 22, 9, 10);
        g.fillOval(38, 22, 9, 10);

        g.setFill(Color.WHITE);
        g.fillOval(19, 23, 4, 4);
        g.fillOval(40, 23, 4, 4);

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

        g.setFill(skin.getAccentColor());
        g.fillOval(4, 14, 12, 9);
        g.fillOval(48, 14, 12, 9);
        g.fillOval(4, 40, 12, 9);
        g.fillOval(48, 40, 12, 9);

        g.setFill(skin.getBodyColor());
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(2.6);

        g.fillOval(9, 2, 46, 34);
        g.strokeOval(9, 2, 46, 34);

        g.fillOval(9, 28, 46, 34);
        g.strokeOval(9, 28, 46, 34);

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

        g.setFill(skin.getAccentColor());
        g.fillOval(6, 16, 11, 9);
        g.fillOval(47, 16, 11, 9);

        g.setFill(skin.getBodyColor());
        g.setStroke(skin.getAccentColor());
        g.setLineWidth(2.6);
        g.fillOval(11, 4, 42, 48);
        g.strokeOval(11, 4, 42, 48);

        g.setFill(Color.web("#ffffff", 0.65));
        g.fillOval(25, 16, 14, 14);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return c.snapshot(params, null);
    }
}
