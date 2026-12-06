package com.comp2042.view;

import com.comp2042.model.butterfly.Butterfly;
import com.comp2042.model.butterfly.ButterflyType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/** Draws butterflies on the board and in menus. */
final class ButterflyRenderer {

    private ButterflyRenderer() {
    }

    /**
     * Draws a butterfly sitting on its cell.
     *
     * @param gc        where to draw
     * @param butterfly butterfly to draw
     * @param cellSize  cell size in pixels
     * @param night     true for the darker shadow
     */
    static void drawToken(GraphicsContext gc, Butterfly butterfly, double cellSize, boolean night) {
        double fullScale = cellSize / GardenRenderer.CELL;
        double cx = (butterfly.getPosition().x + 0.5) * cellSize;
        double cy = (butterfly.getPosition().y + 0.5) * cellSize;
        double size = cellSize * 0.46;

        ButterflyType type = butterfly.getType();
        Color upperWing = type.getUpperWingColor();
        Color lowerWing = type.getLowerWingColor();
        Color bodyColor = type.getBodyColor();
        boolean isSpecial = (type != ButterflyType.ROSEWOOD_MONARCH);

        Color auraColor = isSpecial
                ? upperWing.deriveColor(0, 1, 1.15, 0.82)
                : Color.web("#fff8e7", 0.85);

        RadialGradient aura = new RadialGradient(
                0, 0, cx, cy, cellSize * 0.82,
                false, CycleMethod.NO_CYCLE,
                new Stop(0.0, auraColor),
                new Stop(0.55, auraColor.deriveColor(0, 1, 1, 0.42)),
                new Stop(1.0, Color.TRANSPARENT)
        );
        gc.setFill(aura);
        gc.fillOval(cx - cellSize * 0.82, cy - cellSize * 0.82, cellSize * 1.64, cellSize * 1.64);

        gc.setFill(Color.web("#1e293b", night ? 0.55 : 0.30));
        gc.fillOval(cx - size * 0.85, cy + size * 0.55, size * 1.7, size * 0.48);

        gc.setFill(lowerWing);
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5 * fullScale);
        gc.fillOval(cx - size * 0.95, cy - size * 0.05, size * 0.90, size * 0.86);
        gc.strokeOval(cx - size * 0.95, cy - size * 0.05, size * 0.90, size * 0.86);
        gc.fillOval(cx + size * 0.05, cy - size * 0.05, size * 0.90, size * 0.86);
        gc.strokeOval(cx + size * 0.05, cy - size * 0.05, size * 0.90, size * 0.86);

        gc.setFill(upperWing);
        gc.fillOval(cx - size * 1.22, cy - size * 0.95, size * 1.15, size * 1.02);
        gc.strokeOval(cx - size * 1.22, cy - size * 0.95, size * 1.15, size * 1.02);
        gc.fillOval(cx + size * 0.07, cy - size * 0.95, size * 1.15, size * 1.02);
        gc.strokeOval(cx + size * 0.07, cy - size * 0.95, size * 1.15, size * 1.02);

        gc.setFill(Color.web("#ffffff", 0.85));
        gc.fillOval(cx - size * 0.82, cy - size * 0.65, size * 0.36, size * 0.30);
        gc.fillOval(cx + size * 0.46, cy - size * 0.65, size * 0.36, size * 0.30);

        gc.setStroke(bodyColor);
        gc.setLineWidth(1.5 * fullScale);
        gc.strokeLine(cx - size * 0.08, cy - size * 0.55, cx - size * 0.35, cy - size * 0.98);
        gc.strokeLine(cx + size * 0.08, cy - size * 0.55, cx + size * 0.35, cy - size * 0.98);

        gc.setFill(bodyColor);
        gc.fillOval(cx - size * 0.14, cy - size * 0.60, size * 0.28, size * 1.25);

        gc.setFill(Color.web("#ffffff", 0.96));
        double sp = cellSize * (isSpecial ? 0.20 : 0.15);
        double sx = cx - size * 0.88;
        double sy = cy - size * 0.82;
        gc.fillOval(sx - sp / 2, sy - sp * 0.16, sp, sp * 0.32);
        gc.fillOval(sx - sp * 0.16, sy - sp / 2, sp * 0.32, sp);
    }

    /**
     * Draws the small icon used in lists.
     *
     * @param g     where to draw
     * @param cx    centre x
     * @param cy    centre y
     * @param size  icon size
     * @param upper upper wing colour
     * @param lower lower wing colour
     */
    static void drawMiniButterflyIcon(GraphicsContext g, double cx, double cy, double size, Color upper, Color lower) {
        g.setFill(lower);
        g.fillOval(cx - size * 0.85, cy - size * 0.05, size * 0.8, size * 0.75);
        g.fillOval(cx + size * 0.05, cy - size * 0.05, size * 0.8, size * 0.75);
        g.setFill(upper);
        g.fillOval(cx - size * 1.1, cy - size * 0.85, size, size * 0.88);
        g.fillOval(cx + size * 0.1, cy - size * 0.85, size, size * 0.88);
        g.setFill(Color.web("#594652"));
        g.fillOval(cx - size * 0.11, cy - size * 0.55, size * 0.22, size * 1.1);
    }
}
