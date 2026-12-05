package com.comp2042.view;

import com.comp2042.model.GameWorld;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

/** The game screen. It puts the board, the labels and the pause box together, and handles fullscreen. */
public class GameView {
    private static final double PADDING = 20;

    private final BoardView boardView;
    private final HudView hudView;
    private PauseMenu pauseMenu;      // made in createScene, because it needs the pause actions

    /**
     * Creates the board and the labels for a world.
     *
     * @param world the world to show
     */
    public GameView(GameWorld world) {
        this.boardView = new BoardView(world);
        this.hudView = new HudView(world.getGame());
    }

    /**
     * Builds the scene of the game.
     *
     * @param pauseActions what the buttons of the pause box do
     * @return the scene for the game window
     */
    public Scene createScene(PauseActions pauseActions) {
        pauseMenu = new PauseMenu(pauseActions);

        StackPane pane = new StackPane();
        pane.setPadding(new Insets(PADDING));
        pane.getChildren().add(boardView.getCanvas());
        hudView.addTo(pane);
        pane.getChildren().add(pauseMenu);          // the last one is on top

        Scene scene = new Scene(pane, boardView.getInitialWidth(), boardView.getInitialHeight());
        boardView.draw();
        return scene;
    }

    /** Draws the board again. */
    public void drawGrid() {
        boardView.draw();
    }

    /**
     * Goes into fullscreen or out of it. The board and the text change size together.
     *
     * @param fullScreen true for fullscreen
     * @param gameStage the game window
     */
    public void scaleToFullscreen(boolean fullScreen, Stage gameStage) {
        gameStage.setFullScreen(fullScreen);

        double scale = 1;
        if (fullScreen) {
            double heightScaling = Screen.getPrimary().getVisualBounds().getHeight() / boardView.getInitialHeight();
            double widthScaling = Screen.getPrimary().getVisualBounds().getWidth() / boardView.getInitialWidth();
            scale = Math.min(heightScaling, widthScaling);
        }
        boardView.setScale(scale);
        hudView.setScale(scale);
        boardView.draw();
    }

    /**
     * Shows a number of the countdown.
     *
     * @param seconds seconds the number to show
     */
    public void showCountdown(int seconds) {
        hudView.showCountdown(seconds);
    }

    /** Hides the countdown number. */
    public void hideCountdown() {
        hudView.hideCountdown();
    }

    /** Shows the pause box. */
    public void showPauseMenu() {
        pauseMenu.setVisible(true);
    }

    /** Hides the pause box. */
    public void hidePauseMenu() {
        pauseMenu.setVisible(false);
    }
}