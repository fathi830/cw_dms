package com.comp2042.model;

import com.comp2042.model.level.LevelSettings;
import com.comp2042.model.level.ObstacleRule;
import com.comp2042.model.level.PoisonRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** The state of one game: points, coins eaten, game over and the rules of the level.
 * It tells its observers when something changes.
 */
public class Game {
    private static final int COINS_PER_SPEED_UP = 5;

    private final int width;
    private final int height;
    private final boolean powerUp;
    private final boolean noBorder;
    private final LevelSettings level;
    private final HighScore highScore;
    private final List<GameObserver> observers = new ArrayList<>();
    private int coinsEaten;
    private int scorePoints;
    private boolean gameOver = false;

    /**
     * Creates a game with its own high score table.
     *
     * @param x the width of the grid in cells
     * @param y the height of the grid in cells
     * @param powerUp true if special coins are allowed
     * @param level the rules of the level
     *
     * @throws NullPointerException if level is null
     */
    public Game(int x, int y, boolean powerUp, LevelSettings level) {
        this(x, y, powerUp, level, new HighScore());
    }

    /**
     * Creates a game that uses a given high score table, so many games can share it.
     *
     * @param x the width of the grid in cells
     * @param y the height of the grid in cells
     * @param powerUp true if special coins are allowed
     * @param level the rules of the level
     * @param highScore the table of the best scores
     */
    public Game(int x, int y, boolean powerUp, LevelSettings level, HighScore highScore) {
        this.level = Objects.requireNonNull(level, "level");
        this.highScore = Objects.requireNonNull(highScore, "highScore");
        this.noBorder = level.isNoBorder();
        this.powerUp = powerUp;
        this.width = x;
        this.height = y;
    }

    /**
     * Starts a new round:
     * points and coins go back to 0 and game over and win are cleared.
     * The high score stays.
     */
    public void resetScore() {
        coinsEaten = 0;
        scorePoints = 0;
        notifyScoreChanged();
        notifyCoinsEatenChanged();
        notifyGameWon();
        setGameOver(false);
    }

    /**
     * Adds points.
     * A negative number takes points away, but the points never go below 0.
     * It also updates the high score.
     *
     * @param n the points to add
     */
    public void addPoints(int n) {
        scorePoints = Math.max(0, scorePoints + n);
        notifyScoreChanged();
        if (highScore.submit(level, scorePoints)) {
            notifyHighScoreChanged();
        }
    }

    /** Counts one eaten coin. */
    public void incCoinsEaten() {
        addCoinsEaten(1);
    }

    /**
     * Counts eaten coins.
     * In a level with a goal the number never goes above the goal.
     *
     * @param amount how many coins to add (not negative)
     * @throws IllegalArgumentException if the amount is negative
     */
    public void addCoinsEaten(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount cannot be negative");
        }
        coinsEaten += amount;
        int goal = level.getCoinsToWin();
        if (goal > 0 && coinsEaten > goal) {
            coinsEaten = goal;          // so the screen never shows 26/25
        }
        notifyCoinsEatenChanged();
        notifyGameWon();
    }

    /**
     * Sets the game over state. The observers are told only when it changes.
     *
     * @param isOver true if the snake died
     */
    public void setGameOver(boolean isOver) {
        if (gameOver == isOver) {
            return;
        }
        gameOver = isOver;
        for (GameObserver o : observers) {
            o.onGameOver(isOver);
        }
    }

    /**
     * Tells if the player has won. A level without a goal can never be won.
     *
     * @return true if the coin goal is reached
     */
    public boolean gameWon() {
        int goal = level.getCoinsToWin();
        return goal > 0 && coinsEaten >= goal;     // goal 0 means: this level can never be won
    }

    /**
     * Gives the current speed.
     * In a level with a speed step it grows with the coins eaten.
     *
     * @return the speed in steps per second
     */
    public double getSpeed() {
        int speedUps = coinsEaten / COINS_PER_SPEED_UP;      // whole number: 7 / 5 = 1
        return level.getSpeed() + speedUps * level.getSpeedStep();
    }

    /**
     * Gives the width of the grid.
     *
     * @return the number of cells in a row
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gives the height of the grid.
     *
     * @return the number of cells in a column
     */
    public int getHeight() {
        return height;
    }

    /**
     * Gives the points of the player.
     *
     * @return the points
     */
    public int getScorePoints() {
        return scorePoints;
    }

    /**
     * Tells if special coins are allowed.
     *
     * @return true if power-ups are on
     */
    public boolean isPowerUp() {
        return powerUp;
    }

    /**
     * Tells if the snake can go through the walls in this level.
     *
     * @return true if there are no walls
     */
    public boolean isNoBorder() {
        return noBorder;
    }

    /**
     * Gives the coins eaten in this round.
     *
     * @return the number of coins
     */
    public int getCoinsEaten() {
        return coinsEaten;
    }

    /**
     * Gives the goal of the level.
     *
     * @return the number of coins needed to win, or 0 if there is no goal
     */
    public int getCoinsToWin() {
        return level.getCoinsToWin();
    }

    /**
     * Tells if the snake died.
     *
     * @return if the game is over
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Gives the best score of this level.
     *
     * @return the high score
     */
    public int getHighScore() {
        return highScore.get(level);
    }

    /**
     * Tells when poison may appear in this level.
     *
     * @return the poison rule
     */
    public PoisonRule getPoisonRule() {
        return level.getPoisonRule();
    }

    /**
     * Tells how obstacles behave in this level.
     *
     * @return the obstacle rule
     */
    public ObstacleRule getObstacleRule() {
        return level.getObstacleRule();
    }

    /**
     * Registers someone who wants to know about changes.
     *
     * @param observer the observer to add
     */
    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    /** [private] Tells all observers about coins eaten changes. */
    private void notifyCoinsEatenChanged() {
        for (GameObserver o : observers) {
            o.onCoinsEatenChanged(coinsEaten);
        }
    }

    /** [private] Tells all observers about high score changes. */
    private void notifyHighScoreChanged() {
        for (GameObserver o : observers) {
            o.onHighScoreChanged(getHighScore());
        }
    }

    /** [private] Tells all observers about score changes. */
    private void notifyScoreChanged() {
        for (GameObserver o : observers) {
            o.onScoreChanged(getScorePoints());
        }
    }

    /** [private] Tells all observers about game won. */
    private void notifyGameWon() {
        for (GameObserver o : observers) {
            o.onGameWon(gameWon());
        }
    }
}
