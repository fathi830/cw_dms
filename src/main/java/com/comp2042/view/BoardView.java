package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameWorld;
import com.comp2042.model.coins.PoisonCoin;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Draws the board: the background, the poison, the coin, the snake and the obstacles. */
public class BoardView {
    private static final Color BACKGROUND_COLOR = Color.web("feffe4");

    private final GameWorld world;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final double cellSize;
    private final double initialWidth;
    private final double initialHeight;
    private final CoinRenderer coinRenderer = new CoinRenderer();
    private final ObstacleRenderer obstacleRenderer = new ObstacleRenderer();
    private final SnakeRenderer snakeRenderer = new SnakeRenderer();
    private double scale = 1;

    public BoardView(GameWorld world) {
        this.world = world;
        Game game = world.getGame();
        this.cellSize = cellSizeFor(game.getHeight());
        this.initialWidth = game.getWidth() * cellSize;
        this.initialHeight = game.getHeight() * cellSize;
        this.canvas = new Canvas(initialWidth, initialHeight);
        this.gc = canvas.getGraphicsContext2D();
    }

    /** Big grids use smaller cells so the window still fits on the screen. */
    static double cellSizeFor(int gridHeight) {
        if (gridHeight > 50) {
            return 10;
        }
        return 20;
    }

    /** Draws the whole board again, from the state of the world. */
    public void draw() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (PoisonCoin poison : world.getPoisonField().getCoins()) {
            coinRenderer.draw(gc, poison, cellSize, scale);
        }
        coinRenderer.draw(gc, world.getCoin(), cellSize, scale);
        snakeRenderer.draw(gc, world.getSnake(), cellSize, scale);
        obstacleRenderer.draw(gc, world.getObstacle(), cellSize, scale);
    }

    /** Makes the board bigger or smaller. 1 is the normal size. */
    public void setScale(double scale) {
        this.scale = scale;
        canvas.setWidth(initialWidth * scale);
        canvas.setHeight(initialHeight * scale);
    }

    public Canvas getCanvas() {
        return canvas;
    }

    public double getInitialWidth() {
        return initialWidth;
    }

    public double getInitialHeight() {
        return initialHeight;
    }
}