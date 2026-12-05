package com.comp2042.model;

/** A test helper. It remembers what the game told its observers. */
class RecordingObserver implements GameObserver {
    int lastScore = -1;
    int lastCoins = -1;
    int lastHighScore = -1;
    boolean won = false;
    boolean gameOver = false;
    int gameOverCalls = 0;

    @Override
    public void onScoreChanged(int newScore) {
        lastScore = newScore;
    }

    @Override
    public void onGameWon(boolean won) {
        this.won = won;
    }

    @Override
    public void onGameOver(boolean isOver) {
        gameOver = isOver;
        gameOverCalls++;
    }

    @Override
    public void onCoinsEatenChanged(int coinsEaten) {
        lastCoins = coinsEaten;
    }

    @Override
    public void onHighScoreChanged(int highScore) {
        lastHighScore = highScore;
    }
}