package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

/** A coin worth 15 points. */
public class GoldCoin extends Coin {
    private static final int POINTS = 15;

    /**
     * Creates a blue coin on a random free cell.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     */
    public GoldCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, POINTS, "resources/views/res/goldcoin.png");
    }
}
