package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.level.CustomLevel;
import com.comp2042.model.level.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.HighScore;
import com.comp2042.model.level.LevelSettings;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.coins.PoisonField;
import com.comp2042.view.CustomLevelActions;
import com.comp2042.view.CustomLevelMenu;
import com.comp2042.view.GameView;
import com.comp2042.view.MenuSnakeAnimation;
import com.comp2042.view.ViewManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainMenuController implements CustomLevelActions {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final double MENU_SNAKE_X = 470.0;
    private static final double CUSTOM_MENU_X = 185.0;
    private static final double CUSTOM_MENU_Y = 110.0;
    private static final boolean POWER_UP = true;

    private CustomLevelMenu customMenu;
    private final ViewManager viewManager = Main.getViewManager();
    private final HighScore highScore = new HighScore();

    @FXML
    private Label easyDescLabel;

    @FXML
    private Label mediumDescLabel;

    @FXML
    private Label hardDescLabel;

    @FXML
    private Label extremeDescLabel;

    @FXML
    private Label customDescLabel;

    @FXML
    private Label exitDescLabel;

    @FXML
    private AnchorPane rootPane;
    private MenuSnakeAnimation menuSnake;

    @FXML
    private void initialize() {
        menuSnake = new MenuSnakeAnimation(rootPane.getPrefHeight(), MENU_SNAKE_X);
        rootPane.getChildren().add(menuSnake.getNode());
        menuSnake.start();
        customMenu = new CustomLevelMenu(this);
        customMenu.setLayoutX(CUSTOM_MENU_X);
        customMenu.setLayoutY(CUSTOM_MENU_Y);
        rootPane.getChildren().add(customMenu);
    }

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

    // Hover events for Extreme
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

    // Hover events for Custom
    @FXML
    private void showCustomDesc() {
        customDescLabel.setVisible(true);
        menuSnake.pause();
    }

    @FXML
    private void hideCustomDesc() {
        customDescLabel.setVisible(false);
        menuSnake.resume();
    }

    // Hover events for Exit
    @FXML
    private void showExitDesc() {
        exitDescLabel.setVisible(true);
        menuSnake.pause();
    }

    @FXML
    private void hideExitDesc() {
        exitDescLabel.setVisible(false);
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

    public void handleStartExtreme() {
        startGame(Difficulty.EXTREME);
    }

    public void handleStartCustom() {
        customMenu.setVisible(true);
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    // Handle button in custom menu
    @Override
    public void onStartCustom(CustomLevel level) {
        customMenu.setVisible(false);
        startGame(level);
    }

    @Override
    public void onBack() {
        customMenu.setVisible(false);
    }

    // Handle snake movement
    @FXML
    private void pauseMenuSnake() {
        menuSnake.pause();
    }

    @FXML
    private void resumeMenuSnake() {
        menuSnake.resume();
    }

    private void startGame(LevelSettings level) {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        gameStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        gameStage.setFullScreenExitHint("Press - to leave fullscreen");
        Scene gameScene = buildGameScene(gameStage, level);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private Scene buildGameScene(Stage gameStage, LevelSettings level) {
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, level, highScore);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight(), game.getObstacleRule());
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
        obstacle.placeStartObstacles(snake, coin);

        PoisonField poisonField = new PoisonField(game.getWidth(), game.getHeight(), game.getPoisonRule());

        GameView gameView = new GameView(game, poisonField);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, poisonField, gameStage, viewManager);
        gameStage.setOnShown(event -> controller.beginGame());

        StackPane gamePane = new StackPane();
        Scene gameScene = new Scene(gamePane,
                game.getWidth() * gameView.getCellSize(),
                game.getHeight() * gameView.getCellSize()
        );

        gameScene.setOnKeyPressed(controller.getInputHandler()::handle);
        gameScene.setOnKeyReleased(controller.getInputHandler()::handleRelease);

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
        return gameScene;
    }
}
