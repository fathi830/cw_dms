package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

import java.util.Random;

public class SilverCoin extends Coin {
    private final Random random = new Random();

    public SilverCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 5, "resources/views/res/silvercoin.png");
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        obstacle.newObstacles(snake, this, random.nextInt(game.getWidth() * game.getHeight()/ 20) +3);
    }
}
