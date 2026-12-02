package com.comp2042.controller;

import com.comp2042.model.Game;
import com.comp2042.model.SpeedControl;
import com.comp2042.util.SoundManager;
import com.comp2042.view.GameView;
import com.comp2042.model.coins.*;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GameController implements SpeedControl {
    private Snake snake;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private Obstacle obstacle;
    private SoundManager soundManager;
    private InputHandler inputHandler;


    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.soundManager = new SoundManager();
        this.inputHandler = new InputHandler(this);

        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        if (snake.isDead()) {
            return;
        } else {

            snake.move(inputHandler.getDirection());

            if (!snake.isDead()) {
                if (snake.isOnCoin(coin)) {
                    soundManager.playCoinEatenSound();

                    powerCoin();
                    game.incScore();
                    if (game.gameWon()) {
                        gameView.drawGrid(coin, snake, obstacle);
                        return;
                    }
                    newCoin();
                } else {
                    snake.removeTail();
                }
            }

            inputHandler.unlockInput();

            if (!snake.isDead() || snake.hitSelf()) {
                gameView.drawGrid(coin, snake, obstacle);
            }

            game.notifyGameOver(snake.isDead());
        }
    }));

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

    public void setFullscreen(boolean full){
        gameView.scaleToFullscreen(full, stage, obstacle, snake, coin);
    }

    public void exitToMenu(){
        MainMenuController mainMenuController = new MainMenuController();
        mainMenuController.getViewManager().getPrimaryStage().show();
        mainMenuController.getViewManager().getGameStage().close();
        animation.stop();
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    @Override
    public void setGameSpeed(double speed) {
        animation.setRate(speed);
    }

}
