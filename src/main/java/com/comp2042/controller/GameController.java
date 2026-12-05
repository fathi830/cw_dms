package com.comp2042.controller;

import com.comp2042.audio.GameSound;
import com.comp2042.audio.SoundManager;
import com.comp2042.model.Countdown;
import com.comp2042.model.GameWorld;
import com.comp2042.model.SpeedControl;
import com.comp2042.model.StepResult;
import com.comp2042.view.GameView;
import com.comp2042.view.PauseActions;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Connects the keyboard, the game loop, the sounds and the screen to the game world. */
public class GameController implements SpeedControl, PauseActions, GameCommands {
    private static final int COUNTDOWN_SECONDS = 3;

    private final GameWorld world;
    private final GameView gameView;
    private final SoundManager soundManager;
    private final Stage stage;
    private final ViewManager viewManager;
    private final InputHandler inputHandler;
    private final Timeline animation;
    private final Countdown countdown = new Countdown(COUNTDOWN_SECONDS);
    private final Timeline countdownTimer;
    private boolean paused = false;

    /**
     * Creates the controller with the game loop and the countdown timer.
     *
     * @param world the objects and rules of the game
     * @param gameView the screen of the game
     * @param soundManager plays the sounds
     * @param stage the game window
     * @param viewManager keeps the two windows
     */
    public GameController(GameWorld world, GameView gameView, SoundManager soundManager, Stage stage, ViewManager viewManager) {
        this.world = world;
        this.gameView = gameView;
        this.soundManager = soundManager;
        this.stage = stage;
        this.viewManager = viewManager;
        this.inputHandler = new InputHandler(this);

        this.animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(world.getGame().getSpeed());

        this.countdownTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> countdownStep()));
        countdownTimer.setCycleCount(COUNTDOWN_SECONDS);
        countdownTimer.setOnFinished(event -> finishCountdown());
    }

    /**
     * [private]
     * Runs one game step: the world applies the rules, then the sound is played and the board is drawn.
     */
    private void tick() {
        if (world.isFinished()) {
            return;
        }

        StepResult result = world.step(inputHandler.getDirection(), this);
        playSoundFor(result);

        inputHandler.unlockInput();
        gameView.drawGrid();
    }

    /**
     * [private]
     * Plays the sound that fits what happened.
     *
     * @param result what happened in the step
     */
    private void playSoundFor(StepResult result) {
        if (result == StepResult.ATE_COIN) {
            soundManager.play(GameSound.COIN_EATEN);
        } else if (result == StepResult.ATE_POISON) {
            soundManager.play(GameSound.POISON_EATEN);
        } else if (result == StepResult.WON) {
            soundManager.play(GameSound.GAME_WON);
        } else if (result == StepResult.DIED) {
            soundManager.play(GameSound.GAME_OVER);
        }
    }

    /** Plays the start sound, draws the whole board and starts the countdown. It is called when the game window opens. */
    public void beginGame() {
        soundManager.play(GameSound.GAME_START);
        gameView.drawGrid();
        beginCountdown();
    }

    /**
     * [private]
     * Shows 3, 2, 1. After that the snake starts to move.
     */
    private void beginCountdown() {
        countdownTimer.stop();
        countdown.restart();
        gameView.showCountdown(countdown.getSecondsLeft());
        countdownTimer.playFromStart();
    }

    /**
     * [private]
     * One second of the countdown has passed: counts down and shows the new number.
     */
    private void countdownStep() {
        countdown.tick();
        if (!countdown.isFinished()) {
            gameView.showCountdown(countdown.getSecondsLeft());
        }
    }

    /**
     * [private]
     * Hides the number and starts the snake.
     */
    private void finishCountdown() {
        gameView.hideCountdown();
        animation.play();
    }

    /** Opens the pause box, or closes it if it is already open. */
    @Override
    public void togglePause() {
        if (paused) {
            onResume();
        } else {
            openPauseMenu();
        }
    }

    /**
     * [private]
     * Stops the game and the countdown and shows the pause box.
     */
    private void openPauseMenu() {
        animation.stop();
        countdownTimer.stop();      // pausing during the countdown stops the countdown too
        gameView.hideCountdown();
        paused = true;
        gameView.showPauseMenu();
    }

    /**
     * Gives the handler of the keyboard.
     *
     * @return the handler that turns key presses into directions and commands
     */
    public InputHandler getInputHandler() {
        return inputHandler;
    }

    @Override
    public void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        world.reset();
        animation.setRate(world.getGame().getSpeed());
        inputHandler.resetInput();

        gameView.drawGrid();
        paused = false;
        gameView.hidePauseMenu();
        beginCountdown();
    }

    @Override
    public boolean isPaused() {
        return paused;
    }

    @Override
    public void onResume() {
        paused = false;
        gameView.hidePauseMenu();
        beginCountdown();
    }

    @Override
    public void onRestart() {
        reset();
    }

    @Override
    public void onQuitToMenu() {
        animation.stop();
        countdownTimer.stop();

        stage.setFullScreen(false);                            // leave fullscreen first
        viewManager.getPrimaryStage().setFullScreen(false);    // the menu must never be fullscreen
        viewManager.getPrimaryStage().show();
        stage.close();
    }

    @Override
    public void onExit() {
        Platform.exit();
    }

    @Override
    public void setFullscreen(boolean full) {
        gameView.scaleToFullscreen(full, stage);
    }

    @Override
    public void toggleMute() {
        soundManager.toggleMute();
    }

    @Override
    public void setGameSpeed(double speed) {
        animation.setRate(speed);
    }
}