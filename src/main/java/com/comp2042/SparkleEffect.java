package com.comp2042.view;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SparkleEffect {

    /** Stars in one burst. */
    public static final int PARTICLES_PER_BURST = 18;
    /** Seconds a star lasts. */
    public static final double LIFETIME = 0.7;

    private static final class Particle {
        private double x;
        private double y;
        private final double velocityX;
        private final double velocityY;
        private final Color color;
        private double age;

        private Particle(double x, double y, double velocityX, double velocityY, Color color) {
            this.x = x;
            this.y = y;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.color = color;
        }
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    /** Creates an effect with no stars. */
    public SparkleEffect() {
    }

    /**
     * Adds a burst of stars.
     *
     * @param x     centre column, in cells
     * @param y     centre row, in cells
     * @param color main colour; every third star is white
     */
    public void burst(double x, double y, Color color) {
        for (int i = 0; i < PARTICLES_PER_BURST; i++) {
            double angle = Math.PI * 2 * i / PARTICLES_PER_BURST + random.nextDouble() * 0.3;
            double speed = 1.5 + random.nextDouble() * 3.0;
            particles.add(new Particle(x, y, Math.cos(angle) * speed, Math.sin(angle) * speed,
                    i % 3 == 0 ? Color.WHITE : color));
        }
    }

    /**
     * Moves the stars and removes expired ones.
     *
     * @param seconds time since the last update
     */
    public void update(double seconds) {
        for (Particle p : particles) {
            p.age += seconds;
            p.x += p.velocityX * seconds;
            p.y += p.velocityY * seconds;
        }
        particles.removeIf(p -> p.age >= LIFETIME);
    }

    /**
     * Draws each star as two crossed slivers that shrink with age.
     *
     * @param gc       where to draw
     * @param cellSize cell size in pixels
     */
    public void draw(GraphicsContext gc, double cellSize) {
        for (Particle p : particles) {
            double size = cellSize * 0.5 * (1 - p.age / LIFETIME);
            double x = p.x * cellSize;
            double y = p.y * cellSize;
            gc.setFill(p.color);
            gc.fillOval(x - size / 2, y - size / 8, size, size / 4);
            gc.fillOval(x - size / 8, y - size / 2, size / 4, size);
        }
    }

    /** Removes every star. */
    public void clear() {
        particles.clear();
    }

    /**
     * @return number of stars still alive
     */
    public int getActiveCount() {
        return particles.size();
    }
}
