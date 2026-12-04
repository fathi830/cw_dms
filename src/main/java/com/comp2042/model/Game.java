package com.comp2042.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Game {

    private int width;
    private int height;
    private int coinsEaten;
    private int scorePoints;
    private double speed;
    private boolean powerUp;
    private boolean noBorder;
    private Difficulty difficulty;
    private final HighScore highScore;
    private final List<GameObserver> observers = new ArrayList<>();

    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        this(x, y, powerUp, difficulty, new HighScore());
    }

    public Game(int x, int y, boolean powerUp, Difficulty difficulty, HighScore highScore) {
        this.difficulty = Objects.requireNonNull(difficulty, "difficulty");
        this.highScore = Objects.requireNonNull(highScore, "highScore");
        this.noBorder = difficulty.isNoBorder();
        this.speed = difficulty.getSpeed();
        this.powerUp = powerUp;
        this.width = x;
        this.height = y;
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

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public void addObserver(GameObserver observer) {
        observers.add(observer);
    }

    public boolean gameWon() {
        return coinsEaten >= difficulty.getCoinsToWin();
    }

    public int getCoinsEaten() {
        return coinsEaten;
    }

    public int getCoinsToWin() {
        return difficulty.getCoinsToWin();
    }

    public void resetScore() {
        coinsEaten = 0;
        scorePoints = 0;
        notifyScoreChanged();
        notifyGameWon();
        notifyGameOver(false);
    }

    public void addPoints(int n) {
        scorePoints = Math.max(0, scorePoints + n);
        notifyScoreChanged();
        if (highScore.submit(difficulty, scorePoints)) {
            notifyHighScoreChanged();
        }
    }

    public void incCoinsEaten() {
        coinsEaten++;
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
        return highScore.get(difficulty);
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
        return difficulty.getPoisonRule();
    }
}
