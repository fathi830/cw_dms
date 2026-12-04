package com.comp2042.model;

/** Counts down whole seconds, for example 3, 2, 1. The caller calls tick() once per second. */
public class Countdown {
    private final int startSeconds;
    private int secondsLeft;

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

    public int getSecondsLeft() {
        return secondsLeft;
    }

    public boolean isFinished() {
        return secondsLeft <= 0;
    }
}