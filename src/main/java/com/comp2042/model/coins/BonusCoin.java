package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/** A coin worth many points, but it disappears after a short time. */
public class BonusCoin extends Coin {
    private static final int COIN_COUNT = 2;
    private static final int LIFETIME_TICKS = 40;
    public static final int BLINK_START_TICKS = 15;

    private int ticksLeft = LIFETIME_TICKS;

    public BonusCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 5, "resources/views/res/bonuscoin.png");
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

    public int getTicksLeft() {
        return ticksLeft;
    }

    @Override
    public int getCoinCount() {
        return COIN_COUNT;
    }
}