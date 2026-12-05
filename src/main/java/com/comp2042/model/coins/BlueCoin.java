package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

/** A coin that lets the snake go through  */
public class BlueCoin extends Coin {

    /**
     * Creates a blue coin on a random free cell.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     */
    public BlueCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 5, "resources/views/res/bluecoin.png");
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        snake.ignoreBorders(true);
    }
}
