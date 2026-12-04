package com.comp2042.view;

import com.comp2042.model.Obstacle;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.Point;

/** Draws the obstacles as black squares. */
public class ObstacleRenderer {
    private static final Color COLOR = Color.BLACK;

    public void draw(GraphicsContext gc, Obstacle obstacle, double cellSize, double fullScale) {
        if (!obstacle.isVisible()) return;

        double size = cellSize * fullScale;

        gc.setFill(COLOR);
        for (Point p : obstacle.getObstacles()) {
            gc.fillRect(p.x * size, p.y * size, size, size);
        }
    }
}