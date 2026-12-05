package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

/** A coin that makes the game faster for a short time. */
public class RainbowCoin extends Coin {
    private static final double SPEED_BONUS = 5.0;

    /**
     * Creates a blue coin on a random free cell.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     */
    public RainbowCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 5, "resources/views/res/rainbowcoin.png");
    }

    /**
     * Gives the extra speed.
     *
     * @return the speed that is added
     */
    public double getSpeedBonus() {
        return SPEED_BONUS;
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        speedControl.setGameSpeed(game.getSpeed() + getSpeedBonus());
    }
}
