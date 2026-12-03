package com.comp2042.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Game {

    private final int startMaxScore;
    private int width;
    private int height;
    private int score;
    private int maxScore;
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
        maxScore = x * y - 2;
        startMaxScore = maxScore;
    }

    public boolean gameWon() {
        return score == maxScore;
    }

    public void decMaxScore(int num) {
        this.maxScore -= (num - 1);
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

    public void resetScore() {
        score = 0;
        scorePoints = 0;
        maxScore = startMaxScore;
        notifyScoreChanged();
        notifyGameWon();
        notifyGameOver(false);
    }

    public void incScore() {
        score++;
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
