package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameObserver;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coins.PoisonCoin;
import com.comp2042.model.coins.PoisonField;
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
    private final CoinRenderer coinRenderer = new CoinRenderer();
    private final ObstacleRenderer obstacleRenderer = new ObstacleRenderer();
    private final Map<String, Image> coinImageCache = new HashMap<>();

    private static final Color BACKGROUND_COLOR = Color.web("feffe4");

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
    private PoisonField poisonField;
    private PauseMenu pauseMenu;
    private Label countdownLabel;

    public GameView(Game game, PoisonField poisonField) {
        this.game = game;
        this.game.addObserver(this);
        this.poisonField = poisonField;
        this.snakeRenderer = new SnakeRenderer();
        this.cellSize = cellSizeFor(game.getHeight());
    }

    public void makeScene(Scene scene, Snake snake, Coin coin, PauseActions pauseActions) {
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

        countdownLabel = new Label();
        countdownLabel.setId("countdownLabel");
        countdownLabel.getStylesheets().add(css);
        countdownLabel.setVisible(false);
        countdownLabel.setMouseTransparent(true);   // it never blocks the mouse

        pauseMenu = new PauseMenu(pauseActions);
    }

    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double heightScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double widthScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            if (heightScaling < widthScaling) {
                fullScale = heightScaling;
            } else {
                fullScale = widthScaling;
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

        // in the "fullScreen && !fullsize" block:
        countdownLabel.setStyle("-fx-font-size: 120;");

        // in the "else if (!fullScreen)" block:
        countdownLabel.setStyle("-fx-font-size: 60;");
    }

    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle) {
        drawGrid(coin, snake);
        obstacleRenderer.draw(gc, obstacle, cellSize, fullScale);
    }

    private void drawGrid(Coin coin, Snake snake) {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        for (PoisonCoin poison : poisonField.getCoins()) {
            coinRenderer.draw(gc, poison, cellSize, fullScale);
        }

        coinRenderer.draw(gc, coin, cellSize, fullScale);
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

    public void showPauseMenu() {
        pauseMenu.setVisible(true);
    }

    public void hidePauseMenu() {
        pauseMenu.setVisible(false);
    }

    public void showCountdown(int seconds) {
        countdownLabel.setText(String.valueOf(seconds));
        countdownLabel.setVisible(true);
    }

    public void hideCountdown() {
        countdownLabel.setVisible(false);
    }

    public PauseMenu getPauseMenu() {
        return pauseMenu;
    }

    public Label getCountdownLabel() {
        return countdownLabel;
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
