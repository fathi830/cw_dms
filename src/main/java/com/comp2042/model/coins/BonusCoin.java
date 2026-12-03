package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/** A coin worth many points, but it disappears after a short time. */
public class BonusCoin extends Coin {
    private static final int POINTS = 25;
    private static final int LIFETIME_TICKS = 40;

    private int ticksLeft = LIFETIME_TICKS;

    public BonusCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, POINTS, "resources/views/res/bonuscoin.png");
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

    public int getTicksLeft() {
        return ticksLeft;
    }
}