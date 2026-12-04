package com.comp2042.controller;

import com.comp2042.model.*;
import com.comp2042.model.coins.PoisonField;
import com.comp2042.view.GameView;
import com.comp2042.Main;
import com.comp2042.view.MenuSnakeAnimation;
import com.comp2042.view.ViewManager;
import com.comp2042.model.coins.Coin;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final double MENU_SNAKE_X = 470.0;
    private static final boolean POWER_UP = true;

    private Scene gameScene;
    private ViewManager viewManager = Main.getViewManager();
    private final HighScore highScore = new HighScore();

    @FXML
    private Label extremeDescLabel;

    @FXML
    private void showExtremeDesc() {
        extremeDescLabel.setVisible(true);
        menuSnake.pause();
    }

    @FXML
    private void hideExtremeDesc() {
        extremeDescLabel.setVisible(false);
        menuSnake.resume();
    }

    public void handleStartExtreme() {
        startGame(Difficulty.EXTREME);
    }

    @FXML
    private AnchorPane rootPane;
    private MenuSnakeAnimation menuSnake;

    @FXML
    private void initialize() {
        menuSnake = new MenuSnakeAnimation(rootPane.getPrefHeight(), MENU_SNAKE_X);
        rootPane.getChildren().add(menuSnake.getNode());
        menuSnake.start();
    }

    @FXML
    private Label easyDescLabel;

    @FXML
    private Label mediumDescLabel;

    @FXML
    private Label hardDescLabel;

    // Hover events for Easy
    @FXML
    private void showEasyDesc() {
        easyDescLabel.setVisible(true);
        menuSnake.pause();
    }

    @FXML
    private void hideEasyDesc() {
        easyDescLabel.setVisible(false);
        menuSnake.resume();
    }

    // Hover events for Medium
    @FXML
    private void showMediumDesc() {
        mediumDescLabel.setVisible(true);
        menuSnake.pause();
    }

    @FXML
    private void hideMediumDesc() {
        mediumDescLabel.setVisible(false);
        menuSnake.resume();
    }

    // Hover events for Hard
    @FXML
    private void showHardDesc() {
        hardDescLabel.setVisible(true);
        menuSnake.pause();
    }

    @FXML
    private void hideHardDesc() {
        hardDescLabel.setVisible(false);
        menuSnake.resume();
    }

    // Exit button event
    @FXML
    private void handleExit() {
        Platform.exit();
    }

    @FXML
    private void pauseMenuSnake() {
        menuSnake.pause();
    }

    @FXML
    private void resumeMenuSnake() {
        menuSnake.resume();
    }

    public void handleStartEasy() {
        startGame(Difficulty.EASY);
    }

    public void handleStartMedium() {
        startGame(Difficulty.NORMAL);
    }

    public void handleStartHard() {
        startGame(Difficulty.HARD);
    }

    private void startGame(Difficulty difficulty) {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        gameStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        gameStage.setFullScreenExitHint("Press - to leave fullscreen");
        launchSnake(gameStage, difficulty);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void launchSnake(Stage gameStage, Difficulty difficulty) {
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, difficulty, highScore);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight(), game.getObstacleRule());
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
        obstacle.placeStartObstacles(snake, coin);     // new line, after the coin exists

        PoisonField poisonField = new PoisonField(game.getWidth(), game.getHeight(), game.getPoisonRule());

        GameView gameView = new GameView(game, poisonField);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, poisonField, gameStage, viewManager);
        gameStage.setOnShown(event -> controller.beginGame());

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane,
                game.getWidth() * gameView.getCellSize(),
                game.getHeight() * gameView.getCellSize()
        );

        gameScene.setOnKeyPressed(controller.getInputHandler()::handle);

        gameView.makeScene(gameScene, snake, coin, controller);

        gamePane.getChildren().addAll(
                gameView.getGridCanvas(),
                gameView.getGameOverLabel(),
                gameView.getGameWonLabel(),
                gameView.getHighScoreLabel(),
                gameView.getStatsBox(),
                gameView.getCountdownLabel(),
                gameView.getPauseMenu()
        );
        gamePane.setPadding(new Insets(20));
        gamePane.setAlignment(gameView.getGameOverLabel(), Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.getGameWonLabel(), Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.getHighScoreLabel(), Pos.BOTTOM_LEFT);
        gamePane.setAlignment(gameView.getStatsBox(), Pos.BOTTOM_RIGHT);
    }

    public ViewManager getViewManager() {
        return viewManager;
    }

    public static int getxValue() {
        return X_VALUE;
    }

    public static int getyValue() {
        return Y_VALUE;
    }
}
