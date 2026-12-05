package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

/** A bad coin. It takes away points and makes the snake shorter. It does not count as a coin. */
public class PoisonCoin extends TimedCoin {
    private static final int POINT_PENALTY = 10;
    private static final int SHRINK_AMOUNT = 3;

    /**
     * Creates a blue coin on a random free cell.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     */
    public PoisonCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 0, "resources/views/res/poisoncoin.png");
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        game.addPoints(-POINT_PENALTY);
        snake.shrink(SHRINK_AMOUNT);
    }

    @Override
    public boolean isHarmful() {
        return true;
    }

    @Override
    public int getCoinCount() {
        return 0;
    }
}