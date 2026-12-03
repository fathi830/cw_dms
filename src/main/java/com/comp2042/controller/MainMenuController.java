package com.comp2042.controller;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.coins.PoisonField;
import com.comp2042.view.GameView;
import com.comp2042.Main;
import com.comp2042.view.ViewManager;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;

    private Scene gameScene;

    private ViewManager viewManager = Main.getViewManager();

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
    }

    @FXML
    private void hideEasyDesc() {
        easyDescLabel.setVisible(false);
    }

    // Hover events for Medium
    @FXML
    private void showMediumDesc() {
        mediumDescLabel.setVisible(true);
    }

    @FXML
    private void hideMediumDesc() {
        mediumDescLabel.setVisible(false);
    }

    // Hover events for Hard
    @FXML
    private void showHardDesc() {
        hardDescLabel.setVisible(true);
    }

    @FXML
    private void hideHardDesc() {
        hardDescLabel.setVisible(false);
    }

    // Exit button event
    @FXML
    private void handleExit() {
        Platform.exit();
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
        launchSnake(gameStage, difficulty);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void launchSnake(Stage gameStage, Difficulty difficulty) {
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, difficulty);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        PoisonField poisonField = new PoisonField(game.getWidth(), game.getHeight(), game.getPoisonRule());

        GameView gameView = new GameView(game, poisonField);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, poisonField, gameStage, viewManager);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane,
                game.getWidth() * gameView.getCellSize(),
                game.getHeight() * gameView.getCellSize()
        );

        gameScene.setOnKeyPressed(controller.getInputHandler()::handle);

        gameView.makeScene(gameScene, snake, coin);
        gamePane.getChildren().addAll(gameView.getGridCanvas(), gameView.getGameOverLabel(), gameView.getGameWonLabel(), gameView.getScoreLabel());
        gamePane.setPadding(new Insets(20));
        gamePane.setAlignment(gameView.getGameOverLabel(), Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.getGameWonLabel(), Pos.TOP_CENTER);
        gamePane.setAlignment(gameView.getScoreLabel(), Pos.BOTTOM_CENTER);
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
