package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/** A coin that disappears after some steps. It blinks before it disappears. */
public abstract class TimedCoin extends Coin {

    /** The steps before the end when the coin starts to blink. */
    public static final int BLINK_START_TICKS = 15;

    /** The steps before the coins disappears */
    private static final int LIFETIME_TICKS = 40;

    private int ticksLeft = LIFETIME_TICKS;

    /**
     * Creates a coin that disappears after some steps.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacle to avoid
     * @param points the points the coin gives
     * @param imagePath the path of the image
     */
    protected TimedCoin(int x, int y, Snake snake, Obstacle obstacle, int points, String imagePath) {
        super(x, y, snake, obstacle, points, imagePath);
    }

    @Override
    public void tick() {
        if (ticksLeft > 0) {
            ticksLeft--;
        }
    }

    @Override
    public boolean isExpired() {
        return ticksLeft <= 0;
    }

    @Override
    public boolean isVisible() {
        if (ticksLeft > BLINK_START_TICKS) {
            return true;                       // not near the end: always visible
        }
        return (ticksLeft / 2) % 2 == 0;       // near the end: visible 2 steps, hidden 2 steps
    }

    /**
     * Gives the time left.
     *
     * @return the steps before the coin disappears
     */
    public int getTicksLeft() {
        return ticksLeft;
    }
}