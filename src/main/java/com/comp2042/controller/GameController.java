package com.comp2042.controller;

import com.comp2042.model.*;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.coins.CoinFactory;
import com.comp2042.model.coins.PoisonCoin;
import com.comp2042.model.coins.PoisonField;
import com.comp2042.util.GameSound;
import com.comp2042.util.SoundManager;
import com.comp2042.view.GameView;
import com.comp2042.view.PauseActions;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.application.Platform;

import java.util.Random;

public class GameController implements SpeedControl, PauseActions {
    private static final int COUNTDOWN_SECONDS = 3;

    private Snake snake;
    private Coin coin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final ViewManager viewManager;
    private final SoundManager soundManager;
    private final InputHandler inputHandler;
    private final Timeline animation;
    private final PoisonField poisonField;
    private final Random random = new Random();
    private final Countdown countdown = new Countdown(COUNTDOWN_SECONDS);
    private final Timeline countdownTimer;
    private boolean paused = false;

    public GameController(Snake snake, Coin coin, Game game, GameView gameView,
                          Obstacle obstacle, PoisonField poisonField, Stage stage, ViewManager viewManager) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.viewManager = viewManager;
        this.poisonField = poisonField;
        this.soundManager = new SoundManager();
        this.inputHandler = new InputHandler(this);

        this.animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());

        this.countdownTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> countdownStep()));
        countdownTimer.setCycleCount(COUNTDOWN_SECONDS);
        countdownTimer.setOnFinished(event -> finishCountdown());
    }

    /** One step of the game loop. */
    private void tick() {
        if (snake.isDead() || game.gameWon()) {
            return;
        }

        snake.move(inputHandler.getDirection());

        if (!snake.isDead()) {
            if (snake.isOnCoin(coin)) {
                handleCoinEaten();
                if (game.gameWon()) {
                    soundManager.play(GameSound.GAME_WON);
                    gameView.drawGrid(coin, snake, obstacle);
                    return;
                }
                newCoin();
                poisonField.maybeSpawn(snake, coin, obstacle, random);
            } else {
                PoisonCoin poison = poisonField.take(snake.getHead());
                if (poison != null) {
                    poison.applyEffect(game, snake, obstacle, this);
                    soundManager.play(GameSound.POISON_EATEN);
                } else {
                    snake.removeTail();
                    ageCoin();
                }
            }
            poisonField.tick();
            obstacle.tick(snake, coin);
        } else {
            soundManager.play(GameSound.GAME_OVER);
            obstacle.reveal();                                // show what killed the snake
            gameView.drawGrid(coin, snake, obstacle);
        }

        inputHandler.unlockInput();

        if (!snake.isDead() || snake.hitSelf()) {
            gameView.drawGrid(coin, snake, obstacle);
        }

        game.notifyGameOver(snake.isDead());
    }

    private void handleCoinEaten() {
        if (coin.isHarmful()) {
            soundManager.play(GameSound.POISON_EATEN);
        } else {
            soundManager.play(GameSound.COIN_EATEN);
        }
        game.addCoinsEaten(coin.getCoinCount());
        powerCoin();
    }

    public void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        game.resetScore();
        animation.setRate(game.getSpeed());
        inputHandler.resetInput();
        obstacle.reset();
        obstacle.placeStartObstacles(snake, coin);
        poisonField.clear();

        gameView.drawGrid(coin, snake, obstacle);

        paused = false;
        gameView.hidePauseMenu();
        beginCountdown();
    }

    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snake.ignoreBorders(false);
        coin.applyEffect(game, snake, obstacle, this);
        game.addPoints(coin.getPoints());
    }

    private void newCoin() {
        coin = CoinFactory.createCoin(game, snake, obstacle);
    }

    public void setFullscreen(boolean full) {
        gameView.scaleToFullscreen(full, stage, obstacle, snake, coin);
    }

    /** A coin that is not eaten gets older. If it is too old, a new coin replaces it. */
    private void ageCoin() {
        coin.tick();
        if (coin.isExpired()) {
            newCoin();
        }
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    @Override
    public void setGameSpeed(double speed) {
        animation.setRate(speed);
    }

    public void toggleMute() {
        soundManager.toggleMute();
    }

    /** Plays the start sound. It is called once, when the game window opens. */
    public void playStartSound() {
        soundManager.play(GameSound.GAME_START);
    }

    /** Called when the game window opens: plays the start sound and starts the countdown. */
    public void beginGame() {
        soundManager.play(GameSound.GAME_START);
        beginCountdown();
    }

    /** Shows 3, 2, 1. After that the snake starts to move. */
    private void beginCountdown() {
        countdownTimer.stop();
        countdown.restart();
        gameView.showCountdown(countdown.getSecondsLeft());
        countdownTimer.playFromStart();
    }

    private void countdownStep() {
        countdown.tick();
        if (!countdown.isFinished()) {
            gameView.showCountdown(countdown.getSecondsLeft());
        }
    }

    private void finishCountdown() {
        gameView.hideCountdown();
        animation.play();
    }

    /** Opens the pause box, or closes it if it is already open. */
    public void togglePause() {
        if (paused) {
            onResume();
        } else {
            openPauseMenu();
        }
    }

    private void openPauseMenu() {
        animation.stop();
        countdownTimer.stop();      // pausing during the countdown stops the countdown too
        gameView.hideCountdown();
        paused = true;
        gameView.showPauseMenu();
    }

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

        Stage gameStage = viewManager.getGameStage();
        gameStage.setFullScreen(false);                        // leave fullscreen first
        viewManager.getPrimaryStage().setFullScreen(false);    // the menu must never be fullscreen
        viewManager.getPrimaryStage().show();
        gameStage.close();
    }

    @Override
    public void onExit() {
        Platform.exit();
    }
}