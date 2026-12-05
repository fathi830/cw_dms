package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

import java.util.Random;

/** A coin that puts random obstacles on the board when it is eaten. */
public class SilverCoin extends Coin {
    private final Random random = new Random();

    /**
     * Creates a blue coin on a random free cell.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     */
    public SilverCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 5, "resources/views/res/silvercoin.png");
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        obstacle.newObstacles(snake, this, random.nextInt(game.getWidth() * game.getHeight()/ 20) +3);
    }
}
