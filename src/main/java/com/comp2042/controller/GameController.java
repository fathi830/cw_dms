package com.comp2042.controller;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.coins.CoinFactory;
import com.comp2042.model.coins.PoisonCoin;
import com.comp2042.model.coins.PoisonField;
import com.comp2042.util.GameSound;
import com.comp2042.util.SoundManager;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

public class GameController implements SpeedControl {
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
    private boolean startSoundPlayed = false;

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
        } else {
            soundManager.play(GameSound.GAME_OVER);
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
        powerCoin();
        game.incScore();
    }

    public void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        animation.setRate(game.getSpeed());
        inputHandler.resetInput();
        game.resetScore();
        obstacle.reset();
        poisonField.clear();

        gameView.drawGrid(coin, snake, obstacle);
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

    public void pauseGame() {
        animation.stop();
    }

    public void setFullscreen(boolean full) {
        gameView.scaleToFullscreen(full, stage, obstacle, snake, coin);
    }

    public void exitToMenu() {
        animation.stop();
        viewManager.getPrimaryStage().show();
        viewManager.getGameStage().close();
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

    public void startGame() {
        if (!startSoundPlayed) {
            soundManager.play(GameSound.GAME_START);
            startSoundPlayed = true;
        }
        animation.play();
    }

    public void toggleMute() {
        soundManager.toggleMute();
    }
}