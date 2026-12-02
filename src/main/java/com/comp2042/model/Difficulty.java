package com.comp2042.model;

/** The difficulty levels of the game. Each level has its own speed and border rule. */
public enum Difficulty {
    EASY(8.5, true),      // no border: the snake goes through the wall
    NORMAL(8.5, false),
    HARD(13.0, false);

    private final double speed;
    private final boolean noBorder;

    Difficulty(double speed, boolean noBorder) {
        this.speed = speed;
        this.noBorder = noBorder;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }
}