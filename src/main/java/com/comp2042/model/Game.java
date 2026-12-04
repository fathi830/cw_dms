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
    private final List<GameObserver> observers = new ArrayList<>();

    public Game(int x, int y, boolean powerUp, Difficulty difficulty) {
        Objects.requireNonNull(difficulty, "difficulty");
        this.speed = difficulty.getSpeed();
        this.noBorder = difficulty.isNoBorder();
        this.powerUp = powerUp;
        this.difficulty = difficulty;
        width = x;
        height = y;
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

    public void incCoinsEaten() {
        coinsEaten++;
        notifyGameWon();
    }

    public void addPoints(int n) {
        scorePoints = Math.max(0, scorePoints + n);
        notifyScoreChanged();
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

    public PoisonRule getPoisonRule() {
        return difficulty.getPoisonRule();
    }
}
