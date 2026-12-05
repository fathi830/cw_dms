package com.comp2042.model;

import com.comp2042.model.coins.Coin;
import com.comp2042.model.coins.CoinFactory;
import com.comp2042.model.coins.PoisonCoin;
import com.comp2042.model.coins.PoisonField;

import java.util.Objects;
import java.util.Random;

/**
 * Everything that lives on the board: the snake, the coin, the obstacles and the poison.
 * It runs the rules of one game step. It knows nothing about the screen or the sound.
 */
public class GameWorld {
    private final Game game;
    private final Obstacle obstacle;
    private final PoisonField poisonField;
    private final Random random = new Random();
    private Snake snake;
    private Coin coin;

    /** Creates the world of a new game: a snake in the middle, one coin and the start obstacles.
     *
     * @param game the game that this world belongs to
     */
    public GameWorld(Game game) {
        this.game = Objects.requireNonNull(game, "game");
        this.obstacle = new Obstacle(game.getWidth(), game.getHeight(), game.getObstacleRule());
        this.poisonField = new PoisonField(game.getWidth(), game.getHeight(), game.getPoisonRule());
        createSnakeAndCoin();
    }

    /** Creates a world from given parts. The tests use it, so they can place the coin. */
    GameWorld(Game game, Snake snake, Coin coin, Obstacle obstacle, PoisonField poisonField) {
        this.game = Objects.requireNonNull(game, "game");
        this.snake = Objects.requireNonNull(snake, "snake");
        this.coin = Objects.requireNonNull(coin, "coin");
        this.obstacle = Objects.requireNonNull(obstacle, "obstacle");
        this.poisonField = Objects.requireNonNull(poisonField, "poisonField");
    }

    /**
     * Runs one game step.
     *
     * @param direction    where the snake goes
     * @param speedControl is told when the speed changes (a coin can change it)
     * @return what happened in this step
     */
    public StepResult step(Direction direction, SpeedControl speedControl) {
        if (isFinished()) {
            return StepResult.IDLE;
        }

        snake.move(direction);

        if (snake.isDead()) {
            obstacle.reveal();                  // show what killed the snake
            game.setGameOver(true);
            return StepResult.DIED;
        }

        StepResult result;
        if (snake.isOnCoin(coin)) {
            result = eatCoin(speedControl);
            if (result == StepResult.WON) {
                return result;
            }
        } else {
            result = moveWithoutCoin(speedControl);
        }

        poisonField.tick();
        obstacle.tick(snake, coin);
        return result;
    }

    /** Starts a new round: score back to zero, new snake, new coin, start obstacles, no poison. */
    public void reset() {
        game.resetScore();
        obstacle.reset();
        poisonField.clear();
        createSnakeAndCoin();
    }

    /**
     * Tells if the round is over.
     *
     * @return true if the snake is dead or the player has won
     */
    public boolean isFinished() {
        return snake.isDead() || game.gameWon();
    }

    /**
     * Gives the state of the game.
     *
     * @return the game
     */
    public Game getGame() {
        return game;
    }

    /**
     * Gives the snake. It is a new snake after a reset.
     *
     * @return the current snake
     */
    public Snake getSnake() {
        return snake;
    }

    /**
     * Gives the coin on the board.
     *
     * @return the current coin
     */
    public Coin getCoin() {
        return coin;
    }

    /**
     * Gives the obstacles.
     *
     * @return the obstacles
     */
    public Obstacle getObstacle() {
        return obstacle;
    }

    /**
     * Gives the poison on the board.
     *
     * @return the poison field
     */
    public PoisonField getPoisonField() {
        return poisonField;
    }

    /** [private]  Makes a new snake in the middle, a new coin and the start obstacles.*/
    private void createSnakeAndCoin() {
        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
        obstacle.placeStartObstacles(snake, coin);
    }

    /**
     * [private]
     * Handles a step where the snake is on the coin.
     *
     * @param speedControl is told if the speed changes
     * @return WON, ATE_POISON or ATE_COIN
     */
    private StepResult eatCoin(SpeedControl speedControl) {
        boolean harmful = coin.isHarmful();

        game.addCoinsEaten(coin.getCoinCount());
        speedControl.setGameSpeed(game.getSpeed());      // the speed can grow with the coins
        snake.ignoreBorders(false);                      // a blue coin lasts until the next coin
        coin.applyEffect(game, snake, obstacle, speedControl);
        game.addPoints(coin.getPoints());

        if (game.gameWon()) {
            return StepResult.WON;
        }
        coin = newCoin();
        poisonField.maybeSpawn(snake, coin, obstacle, random);

        if (harmful) {
            return StepResult.ATE_POISON;
        }
        return StepResult.ATE_COIN;
    }

    /**
     * [private]
     * Handles a step where the snake is not on the coin:
     * poison or a normal move.
     *
     * @param speedControl is told if the speed changes
     * @return ATE_POISON or MOVED
     */
    private StepResult moveWithoutCoin(SpeedControl speedControl) {
        PoisonCoin poison = poisonField.take(snake.getHead());
        if (poison != null) {
            poison.applyEffect(game, snake, obstacle, speedControl);
            return StepResult.ATE_POISON;
        }

        snake.removeTail();
        ageCoin();
        return StepResult.MOVED;
    }

    /** A coin that is not eaten gets older. If it is too old, a new coin replaces it. */
    private void ageCoin() {
        coin.tick();
        if (coin.isExpired()) {
            coin = newCoin();
        }
    }

    /**
     * [private]
     * Makes the next coin.
     *
     * @return a new coin
     */
    private Coin newCoin() {
        return CoinFactory.createCoin(game, snake, obstacle);
    }
}