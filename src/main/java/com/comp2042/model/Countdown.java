package com.comp2042.model;

/** Counts down whole seconds, for example 3, 2, 1. The caller calls tick() once per second. */
public class Countdown {
    private final int startSeconds;
    private int secondsLeft;

    /**
     * Creates a countdown.
     *
     * @param startSeconds the first number
     * @throws IllegalArgumentException if it is not more than 0
     */
    public Countdown(int startSeconds) {
        if (startSeconds <= 0) {
            throw new IllegalArgumentException("startSeconds must be more than 0");
        }
        this.startSeconds = startSeconds;
        this.secondsLeft = startSeconds;
    }

    /** Goes back to the start number. */
    public void restart() {
        secondsLeft = startSeconds;
    }

    /** One second has passed. The number never goes below 0. */
    public void tick() {
        if (secondsLeft > 0) {
            secondsLeft--;
        }
    }

    /**
     * Gives the number now.
     *
     * @return the seconds left
     */
    public int getSecondsLeft() {
        return secondsLeft;
    }

    /**
     * Tells if the countdown reached 0
     *
     * @return true if finished
     */
    public boolean isFinished() {
        return secondsLeft <= 0;
    }
}