package com.comp2042.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Game {
    private static final int COINS_PER_SPEED_UP = 5;
    private static final double MAX_SPEED = 25.0;

    private int width;
    private int height;
    private int coinsEaten;
    private int scorePoints;
    private boolean powerUp;
    private boolean noBorder;
    private final LevelSettings level;
    private final HighScore highScore;
    private final List<GameObserver> observers = new ArrayList<>();

    public Game(int x, int y, boolean powerUp, LevelSettings level) {
        this(x, y, powerUp, level, new HighScore());
    }

    public Game(int x, int y, boolean powerUp, LevelSettings level, HighScore highScore) {
        this.level = Objects.requireNonNull(level, "level");
        this.highScore = Objects.requireNonNull(highScore, "highScore");
        this.noBorder = level.isNoBorder();
        this.powerUp = powerUp;
        this.width = x;
        this.height = y;
    }

    /**
     * Returns the current speed. In levels with a speed step it grows with the coins eaten.
     *
     * @return the speed, never more than MAX_SPEED
     */
    public double getSpeed() {
        int speedUps = coinsEaten / COINS_PER_SPEED_UP;      // whole number: 7 / 5 = 1
        double current = level.getSpeed() + speedUps * level.getSpeedStep();
        return Math.min(current, MAX_SPEED);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getScorePoints() {
        return scorePoints;
    }

    public boolean isPowerUp() {
        return powerUp;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public boolean gameWon() {
        int goal = level.getCoinsToWin();
        return goal > 0 && coinsEaten >= goal;     // goal 0 means: this level can never be won
    }

    public int getCoinsEaten() {
        return coinsEaten;
    }

    public int getCoinsToWin() {
        return level.getCoinsToWin();
    }

    public void resetScore() {
        coinsEaten = 0;
        scorePoints = 0;
        notifyScoreChanged();
        notifyCoinsEatenChanged();
        notifyGameWon();
        notifyGameOver(false);
    }

    public void addPoints(int n) {
        scorePoints = Math.max(0, scorePoints + n);
        notifyScoreChanged();
        if (highScore.submit(level, scorePoints)) {
            notifyHighScoreChanged();
        }
    }

    public void incCoinsEaten() {
        addCoinsEaten(1);
    }

    /**
     * Adds eaten coins. In a level with a goal, the number never goes above the goal.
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

    private void notifyScoreChanged() {
        for (GameObserver o : observers) {
            o.onScoreChanged(getScorePoints());
        }
    }

    private void notifyGameWon() {
        for (GameObserver o : observers) {
            o.onGameWon(gameWon());
        }
    }

    public void notifyGameOver(boolean isOver) {
        for (GameObserver o : observers) {
            o.onGameOver(isOver);
        }
    }

    public int getHighScore() {
        return highScore.get(level);
    }

    private void notifyCoinsEatenChanged() {
        for (GameObserver o : observers) {
            o.onCoinsEatenChanged(coinsEaten);
        }
    }

    private void notifyHighScoreChanged() {
        for (GameObserver o : observers) {
            o.onHighScoreChanged(getHighScore());
        }
    }

    public PoisonRule getPoisonRule() {
        return level.getPoisonRule();
    }

    public ObstacleRule getObstacleRule() {
        return level.getObstacleRule();
    }
}
