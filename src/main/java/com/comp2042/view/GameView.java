package com.comp2042.view;

import com.comp2042.model.Game;
import com.comp2042.model.GameObserver;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coins.PoisonCoin;
import com.comp2042.model.coins.PoisonField;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class GameView implements GameObserver {
    private static final double GAME_OVER_FONT_SIZE = 30;
    private static final double GAME_WON_FONT_SIZE = 30;
    private static final double SCORE_FONT_SIZE = 14;
    private static final double COUNTDOWN_FONT_SIZE = 60;
    private static final double COINS_FONT_SIZE = 14;
    private static final double HIGH_SCORE_FONT_SIZE = 14;
    private static final Color BACKGROUND_COLOR = Color.web("feffe4");

    private final CoinRenderer coinRenderer = new CoinRenderer();
    private final ObstacleRenderer obstacleRenderer = new ObstacleRenderer();
    private final Map<String, Image> coinImageCache = new HashMap<>();

    private Label coinsEatenLabel;
    private Label highScoreLabel;
    private VBox statsBox;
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
        scoreLabel.setVisible(true);

        countdownLabel = new Label();
        countdownLabel.setId("countdownLabel");
        countdownLabel.getStylesheets().add(css);
        countdownLabel.setVisible(false);
        countdownLabel.setMouseTransparent(true);   // it never blocks the mouse

        coinsEatenLabel = new Label(coinsText(game.getCoinsEaten()));
        coinsEatenLabel.setId("coinsEatenLabel");
        coinsEatenLabel.getStylesheets().add(css);

        highScoreLabel = new Label("Best: " + game.getHighScore());
        highScoreLabel.setId("highScoreLabel");
        highScoreLabel.getStylesheets().add(css);
        highScoreLabel.setMouseTransparent(true);

        // the coins label is above the score label, both in the bottom right corner
        statsBox = new VBox(coinsEatenLabel, scoreLabel);
        statsBox.setAlignment(Pos.CENTER_RIGHT);
        statsBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        statsBox.setMouseTransparent(true);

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
        } else if (!fullScreen) {
            fullScale = 1;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        scaleLabels();
        drawGrid(coin, snake, obstacle);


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

    public void showCountdown(int seconds) {
        countdownLabel.setText(String.valueOf(seconds));
        countdownLabel.setVisible(true);
    }

    private void scaleLabels() {
        gameOverLabel.setStyle(fontSize(GAME_OVER_FONT_SIZE));
        gameWonLabel.setStyle(fontSize(GAME_WON_FONT_SIZE));
        scoreLabel.setStyle(fontSize(SCORE_FONT_SIZE));
        countdownLabel.setStyle(fontSize(COUNTDOWN_FONT_SIZE));
        coinsEatenLabel.setStyle(fontSize(COINS_FONT_SIZE));
        highScoreLabel.setStyle(fontSize(HIGH_SCORE_FONT_SIZE));
    }

    @Override
    public void onCoinsEatenChanged(int coinsEaten) {
        if (coinsEatenLabel != null) {
            coinsEatenLabel.setText(coinsText(coinsEaten));
        }
    }

    @Override
    public void onHighScoreChanged(int highScore) {
        if (highScoreLabel != null) {
            highScoreLabel.setText("Best: " + highScore);
        }
    }


    private String coinsText(int coinsEaten) {
        int goal = game.getCoinsToWin();
        if (goal <= 0) {
            return "Coins: " + coinsEaten;          // no win goal in this level
        }
        return "Coins: " + coinsEaten + "/" + goal;
    }

    public VBox getStatsBox() {
        return statsBox;
    }

    public Label getHighScoreLabel() {
        return highScoreLabel;
    }

    private String fontSize(double baseSize) {
        return "-fx-font-size: " + (baseSize * fullScale) + ";";
    }

    public void showPauseMenu() {
        pauseMenu.setVisible(true);
    }

    public void hidePauseMenu() {
        pauseMenu.setVisible(false);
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
