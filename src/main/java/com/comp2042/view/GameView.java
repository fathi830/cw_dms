package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameObserver;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class GameView implements GameObserver {

    private static final Color BACKGROUND_COLOR = Color.web("feffe4");
    private static final Color OBSTACLE_COLOR = Color.BLACK;

    private final double cellSize;
    private Canvas gridCanvas;
    private GraphicsContext gc;
    private Label gameOverLabel;
    private Label gameWonLabel;
    private Label scoreLabel;
    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private boolean fullsize = false;
    private SnakeRenderer snakeRenderer;
    private final Map<String, Image> coinImageCache = new HashMap<>();

    public GameView(Game game) {
        this.game = game;
        this.game.addObserver(this);
        this.snakeRenderer = new SnakeRenderer(game.getWidth(), game.getHeight());
        this.cellSize = cellSizeFor(game.getHeight());
    }

    public void makeScene(Scene scene, Snake snake, Coin coin) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snake);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            if (xScaling < yScaling) {
                fullScale = xScaling;
            } else {
                fullScale = yScaling;
            }
            gridCanvas.setWidth(gridCanvas.getWidth() * fullScale);
            gridCanvas.setHeight(gridCanvas.getHeight() * fullScale);
            fullsize = true;
            gameOverLabel.setStyle("-fx-font-size: 50;");
            gameWonLabel.setStyle("-fx-font-size: 50;");
            scoreLabel.setStyle("-fx-font-size: 35;");
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
            gameOverLabel.setStyle("-fx-font-size: 15;");
            gameWonLabel.setStyle("-fx-font-size: 15;");
            scoreLabel.setStyle("-fx-font-size: 15;");
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snake, obstacle);
    }

    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle) {
        drawGrid(coin, snake);

        gc.setFill(OBSTACLE_COLOR);
        for (Point point : obstacle.getObstacles()) {
            gc.fillRect(
                    point.x * cellSize * fullScale,
                    point.y * cellSize * fullScale,
                    cellSize * fullScale,
                    cellSize * fullScale
            );
        }
    }

    private void drawGrid(Coin coin, Snake snake) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        gc.drawImage(
                getCoinImage(coin),
                (coin.getPos().x * cellSize) * fullScale,
                (coin.getPos().y * cellSize) * fullScale,
                cellSize * fullScale - 3 * fullScale,
                cellSize * fullScale - 3 * fullScale
        );

        snakeRenderer.draw(gc, snake, cellSize, fullScale);
    }

    public void onScoreChanged(int newScore){
        if (scoreLabel != null){
            scoreLabel.setText("Score: " + newScore);
        }
    }

    public void onGameWon(boolean won){
        if (gameWonLabel != null){
            gameWonLabel.setVisible(won);
        }
    }

    public void onGameOver(boolean isOver){
        if  (gameOverLabel != null){
            gameOverLabel.setVisible(isOver);
        }
    }

    /** Big grids use smaller cells so the window still fits on the screen. */
    static double cellSizeFor(int gridHeight) {
        if (gridHeight > 50) {
            return 10;
        }
        return 20;
    }

    public double getCellSize() {
        return cellSize;
    }

    public Canvas getGridCanvas() {
        return gridCanvas;
    }

    public Label getGameOverLabel() {
        return gameOverLabel;
    }

    public Label getGameWonLabel() {
        return gameWonLabel;
    }

    public Label getScoreLabel() {
        return scoreLabel;
    }

    private javafx.scene.image.Image getCoinImage(Coin coin) {
        return coinImageCache.computeIfAbsent(coin.getImagePath(), Image::new);
    }

}
