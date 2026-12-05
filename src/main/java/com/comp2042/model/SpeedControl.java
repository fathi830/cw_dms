package com.comp2042.model;

/** Let's game objects change the game speed without knowing who controls it. */
public interface SpeedControl {
    /**
     * Sets the animation rate of the game loop.
     *
     * @param speed the new rate, in ticks per second
     */
    void setGameSpeed(double speed);
}