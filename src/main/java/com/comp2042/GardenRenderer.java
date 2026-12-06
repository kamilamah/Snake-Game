package com.comp2042.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

/** Draws the grass, flowers, border and bushes. */
final class GardenRenderer {

    static final double CELL = 32;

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

    private final Color[] groundFlowerPetals = {
            Color.web("#ffc8dd", 0.55),
            Color.web("#e0c3fc", 0.55),
            Color.web("#fff1a8", 0.55),
            Color.web("#bde0fe", 0.55)
    };
    private final Color[] mushroomCaps = {
            Color.web("#ffafcc", 0.80),
            Color.web("#cdb4db", 0.80),
            Color.web("#f4a261", 0.80)
    };

    private final int columns;
    private final int rows;
    private final boolean night;
    private double fullScale = 1.0;

    /**
     * @param columns board width in cells
     * @param rows    board height in cells
     * @param night   true for the starlit palette
     */
    GardenRenderer(int columns, int rows, boolean night) {
        this.columns = columns;
        this.rows = rows;
        this.night = night;
    }

    /**
     * @return colour used for shadows on the ground
     */
    Color shadowColor() {
        return night ? nightObjectShadow : dayObjectShadow;
    }

    /**
     * @param gc    where to draw
     * @param scale size relative to {@code CELL} pixels per cell
     */
    void drawBackground(GraphicsContext gc, double scale) {
        this.fullScale = scale;
        drawGardenBackground(gc);
    }

    private void drawGardenBackground(GraphicsContext gc) {
        double cellSize = CELL * fullScale;
        int cols = columns;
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

                if (hash < 7) {
                    Color petalColor = groundFlowerPetals[hash % groundFlowerPetals.length];
                    double fx = px + cellSize * 0.50;
                    double fy = py + cellSize * 0.50;
                    double r = cellSize * 0.08;

                    gc.setFill(petalColor);
                    gc.fillOval(fx - r * 1.2, fy - r * 0.35, r * 0.9, r * 0.9);
                    gc.fillOval(fx + r * 0.3, fy - r * 0.35, r * 0.9, r * 0.9);
                    gc.fillOval(fx - r * 0.45, fy - r * 1.15, r * 0.9, r * 0.9);
                    gc.fillOval(fx - r * 0.45, fy + r * 0.45, r * 0.9, r * 0.9);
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
                    gc.fillOval(mx + mw * 0.58, my + mh * 0.20, mw * 0.18, w_scale(mw, 0.18));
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

    private double w_scale(double base, double factor) {
        return base * factor;
    }

    private void drawGardenBorder(GraphicsContext gc, double totalW, double totalH, boolean night) {
        double outerWall = 12 * fullScale;
        double innerTrim = 10 * fullScale;

        gc.setStroke(night ? Color.web("#3b4c73") : Color.web("#6f9968"));
        gc.setLineWidth(outerWall);
        gc.strokeRect(outerWall / 2, outerWall / 2, totalW - outerWall, totalH - outerWall);

        gc.setStroke(night ? Color.web("#141c2e", 0.75) : Color.web("#4c6e46", 0.55));
        gc.setLineWidth(2.5 * fullScale);
        gc.strokeRect(outerWall, outerWall, totalW - outerWall * 2, totalH - outerWall * 2);

        gc.setStroke(night ? Color.web("#e0c3fc") : Color.web("#ffd6e0"));
        gc.setLineWidth(3.0 * fullScale);
        gc.strokeRect(innerTrim * 0.65, innerTrim * 0.65,
                totalW - innerTrim * 1.3, totalH - innerTrim * 1.3);

        gc.setStroke(night ? Color.web("#fff3b0", 0.9) : Color.web("#fffdf7", 0.9));
        gc.setLineWidth(1.3 * fullScale);
        gc.setLineDashes(6 * fullScale, 4 * fullScale);
        gc.strokeRect(innerTrim * 0.65, innerTrim * 0.65,
                totalW - innerTrim * 1.3, totalH - innerTrim * 1.3);
        gc.setLineDashes(null);

        double postSize = 16 * fullScale;
        double[][] postCorners = {
                {0, 0},
                {totalW - postSize, 0},
                {0, totalH - postSize},
                {totalW - postSize, totalH - postSize}
        };

        for (double[] pos : postCorners) {
            gc.setFill(night ? Color.web("#2b3856") : Color.web("#5d8556"));
            gc.fillRoundRect(pos[0], pos[1], postSize, postSize, 6 * fullScale, 6 * fullScale);
            gc.setStroke(night ? Color.web("#b8c0ff") : Color.web("#fff8eb"));
            gc.setLineWidth(1.5 * fullScale);
            gc.strokeRoundRect(pos[0], pos[1], postSize, postSize, 6 * fullScale, 6 * fullScale);

            double cx = pos[0] + postSize / 2;
            double cy = pos[1] + postSize / 2;
            double r = 4.2 * fullScale;

            gc.setFill(night ? Color.web("#d8bbff") : Color.web("#ff9ebb"));
            gc.fillOval(cx - r * 1.25, cy - r * 0.45, r, r);
            gc.fillOval(cx + r * 0.25, cy - r * 0.45, r, r);
            gc.fillOval(cx - r * 0.45, cy - r * 1.25, r, r);
            gc.fillOval(cx - r * 0.45, cy + r * 0.25, r, r);

            gc.setFill(Color.web("#ffe066"));
            gc.fillOval(cx - r * 0.4, cy - r * 0.4, r * 0.8, r * 0.8);
        }
    }

    /**
     * Draws a soft rounded bush: three tones of leaf, a shadow and a few berries.
     *
     * @param gc   where to draw
     * @param x    left of the cell
     * @param y    top of the cell
     * @param cell cell size in pixels
     */
    void drawBush(GraphicsContext gc, double x, double y, double cell) {
        gc.setFill(night ? nightObjectShadow : dayObjectShadow);
        gc.fillOval(x + cell * 0.12, y + cell * 0.62, cell * 0.92, cell * 0.40);

        gc.setFill(night ? Color.web("#2f5f5c") : Color.web("#6fa763"));
        gc.fillOval(x + cell * 0.02, y + cell * 0.30, cell * 0.60, cell * 0.60);
        gc.fillOval(x + cell * 0.38, y + cell * 0.30, cell * 0.60, cell * 0.60);
        gc.fillOval(x + cell * 0.20, y + cell * 0.04, cell * 0.60, cell * 0.60);

        gc.setFill(night ? Color.web("#3d756d") : Color.web("#85bd76"));
        gc.fillOval(x + cell * 0.07, y + cell * 0.32, cell * 0.46, cell * 0.44);
        gc.fillOval(x + cell * 0.43, y + cell * 0.32, cell * 0.46, cell * 0.44);
        gc.fillOval(x + cell * 0.24, y + cell * 0.08, cell * 0.48, cell * 0.46);
        gc.fillOval(x + cell * 0.22, y + cell * 0.38, cell * 0.54, cell * 0.50);

        gc.setFill(night ? Color.web("#5a948a") : Color.web("#aad79a"));
        gc.fillOval(x + cell * 0.30, y + cell * 0.13, cell * 0.24, cell * 0.17);
        gc.fillOval(x + cell * 0.13, y + cell * 0.39, cell * 0.20, cell * 0.14);

        gc.setFill(Color.web("#ff8fa3"));
        gc.fillOval(x + cell * 0.30, y + cell * 0.55, cell * 0.12, cell * 0.12);
        gc.fillOval(x + cell * 0.62, y + cell * 0.42, cell * 0.12, cell * 0.12);
        gc.fillOval(x + cell * 0.56, y + cell * 0.68, cell * 0.11, cell * 0.11);
    }
}
