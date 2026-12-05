package com.comp2042.model;

/** Something that wants to know when the game changes. */
public interface GameObserver {

    /**
     * Called when the points change.
     *
     * @param newScore the new points
     */
    void onScoreChanged(int newScore);

    /**
     * Called when the win state changes.
     *
     * @param won true if the player has won
     */
    void onGameWon(boolean won);

    /**
     * Called when the game over state changes.
     *
     * @param isOver true if the snake died
     */
    void onGameOver(boolean isOver);

    /**
     * Called when the coins eaten change.
     *
     * @param coinsEaten the new number of coins
     */
    void onCoinsEatenChanged(int coinsEaten);

    /**
     * Called when there is a new best score.
     *
     * @param highScore the new best score
     */
    void onHighScoreChanged(int highScore);
}