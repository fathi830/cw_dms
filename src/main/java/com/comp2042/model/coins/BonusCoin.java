package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/** A coin that counts as two coins for the goal. It disappears after a short time. */
public class BonusCoin extends TimedCoin {
    private static final int POINTS = 5;
    private static final int COIN_COUNT = 2;

    public BonusCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, POINTS, "resources/views/res/bonuscoin.png");
    }

    @Override
    public int getCoinCount() {
        return COIN_COUNT;
    }
}