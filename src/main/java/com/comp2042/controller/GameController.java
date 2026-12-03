package com.comp2042.controller;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;
import com.comp2042.model.coins.Coin;
import com.comp2042.model.coins.CoinFactory;
import com.comp2042.util.SoundManager;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.Stage;
import javafx.util.Duration;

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

    public GameController(Snake snake, Coin coin, Game game, GameView gameView,
                          Obstacle obstacle, Stage stage, ViewManager viewManager) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.viewManager = viewManager;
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
                    gameView.drawGrid(coin, snake, obstacle);
                    return;
                }
                newCoin();
            } else {
                snake.removeTail();
                ageCoin();
            }
        }

        inputHandler.unlockInput();

        if (!snake.isDead() || snake.hitSelf()) {
            gameView.drawGrid(coin, snake, obstacle);
        }

        game.notifyGameOver(snake.isDead());
    }

    private void handleCoinEaten() {
        soundManager.playCoinEatenSound();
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

    public void startGame() {
        animation.play();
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
}