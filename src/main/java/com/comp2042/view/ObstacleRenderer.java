package com.comp2042.view;

import com.comp2042.model.Obstacle;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.*;

/** Draws the obstacles as black squares. */
public class ObstacleRenderer {
    private static final Color COLOR = Color.BLACK;

    /** Creates the obstacle renderer. */
    public ObstacleRenderer() {}

    /**
     * Draws all obstacles.
     * Nothing is drawn while they are hidden.
     *
     * @param gc the canvas to draw on
     * @param obstacle the obstacles
     * @param cellSize the size of one cell in pixels
     * @param fullScale the size factor, 1 is normal
     */
    public void draw(GraphicsContext gc, Obstacle obstacle, double cellSize, double fullScale) {
        if (!obstacle.isVisible()) return;

        double size = cellSize * fullScale;

        gc.setFill(COLOR);
        for (Point p : obstacle.getObstacles()) {
            gc.fillRect(p.x * size, p.y * size, size, size);
        }
    }
}