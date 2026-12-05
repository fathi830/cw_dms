package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.audio.SoundManager;
import com.comp2042.model.GameWorld;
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

/**
 * Controls the main menu:
 * it starts a game for the chosen level and shows the description of each level.
 */
public class MainMenuController implements CustomLevelActions {

    /** The width of game window */
    private static final int X_VALUE = 20;

    /** The height of game window */
    private static final int Y_VALUE = 40;

    /** The distance between end of window (left) and the main menu snake  */
    private static final double MENU_SNAKE_X = 470.0;

    /** The distance between end of window (left) and the start of custom box */
    private static final double CUSTOM_MENU_X = 185.0;

    /** The distance between top of window and top of custom box */
    private static final double CUSTOM_MENU_Y = 100.0;

    private CustomLevelMenu customMenu;
    private final ViewManager viewManager = Main.getViewManager();
    private final HighScore highScore = new HighScore();
    private final SoundManager soundManager = new SoundManager();

    /** Creates the controller. JavaFX calls this when it loads the FXML file. */
    public MainMenuController() {}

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

    /**
     * Called by JavaFX after the FXML is loaded.
     * Adds the menu snake and the custom level box.
     */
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
    /** Shows the description of easy button and stops the menu snake. */
    @FXML
    private void showEasyDesc() {
        showDescription(easyDescLabel);
    }

    /** Hides the description of easy button and lets the menu snake move again. */
    @FXML
    private void hideEasyDesc() {
        hideDescription(easyDescLabel);
    }

    // Hover events for Medium
    /** Shows the description of medium button and stops the menu snake. */
    @FXML
    private void showMediumDesc() {
        showDescription(mediumDescLabel);
    }

    /** Hides the description of medium button and lets the menu snake move again. */
    @FXML
    private void hideMediumDesc() {
        hideDescription(mediumDescLabel);
    }

    // Hover events for Hard
    /** Shows the description of hard button and stops the menu snake. */
    @FXML
    private void showHardDesc() {
        showDescription(hardDescLabel);
    }

    /** Hides the description of hard button and lets the menu snake move again. */
    @FXML
    private void hideHardDesc() {
        hideDescription(hardDescLabel);
    }

    // Hover events for Extreme
    /** Shows the description of extreme button and stops the menu snake. */
    @FXML
    private void showExtremeDesc() {
        showDescription(extremeDescLabel);
    }

    /** Hides the description of extreme button and lets the menu snake move again. */
    @FXML
    private void hideExtremeDesc() {
        hideDescription(extremeDescLabel);
    }

    // Hover events for Custom
    /** Shows the description of custom button and stops the menu snake. */
    @FXML
    private void showCustomDesc() {
        showDescription(customDescLabel);
    }

    /** Hides the description of custom button and lets the menu snake move again. */
    @FXML
    private void hideCustomDesc() {
        hideDescription(customDescLabel);
    }

    // Hover events for Exit
    /** Shows the description of exit button and stops the menu snake. */
    @FXML
    private void showExitDesc() {
        showDescription(exitDescLabel);
    }

    /** Hides the description of exit button and lets the menu snake move again. */
    @FXML
    private void hideExitDesc() {
        hideDescription(exitDescLabel);
    }

    // Hover Helper
    /**
     * Shows a description and stops the menu snake.
     * @param description the label to show
     */
    private void showDescription(Label description) {
        description.setVisible(true);
        menuSnake.pause();
    }

    /**
     * Hides a description and lets the menu snake move again.
     *
     * @param description the label to hide
     */
    private void hideDescription(Label description) {
        description.setVisible(false);
        menuSnake.resume();
    }

    /** Starts a game in easy level. */
    public void handleStartEasy() {
        startGame(Difficulty.EASY);
    }

    /** Starts a game in medium level. */
    public void handleStartMedium() {
        startGame(Difficulty.NORMAL);
    }

    /** Starts a game in hard level. */
    public void handleStartHard() {
        startGame(Difficulty.HARD);
    }

    /** Starts a game in extreme level. */
    public void handleStartExtreme() {
        startGame(Difficulty.EXTREME);
    }

    /** Opens the box where the player chooses the settings of the custom level. */
    public void handleStartCustom() {
        customMenu.setVisible(true);
    }

    /** Closes the program. */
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

    /**
     * [private]
     * Opens the game window for a level and closes the menu.
     *
     * @param level the rules of the game
     */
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

    /**
     * [private]
     * Creates the game, the controller and the scene.
     *
     * @param gameStage the window of the game
     * @param level the rules of the game
     * @return the scene for the game window
     */
    private Scene buildGameScene(Stage gameStage, LevelSettings level) {
        Game game = new Game(X_VALUE, Y_VALUE, level.hasPowerUps(), level, highScore);
        GameWorld world = new GameWorld(game);
        GameView gameView = new GameView(world);
        GameController controller = new GameController(world, gameView, soundManager, gameStage, viewManager);

        Scene gameScene = gameView.createScene(controller);
        gameScene.setOnKeyPressed(controller.getInputHandler()::handle);
        gameScene.setOnKeyReleased(controller.getInputHandler()::handleRelease);
        gameStage.setOnShown(event -> controller.beginGame());
        return gameScene;
    }
}
