package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import java.util.Random;

/** Creates coins, sometimes a special coin when power-ups are on. */
public class CoinFactory {
    private static final Random DEFAULT_RANDOM = new Random();
    private static final int ROLL_RANGE = 13;   // the roll is a number from 0 to 12

    private CoinFactory() {
    }

    /**
     * Makes the next coin: a normal coin, or sometimes a special one when power-ups are on.
     *
     * @param game the game with the size and the rules
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     * @return the new coin
     */
    public static Coin createCoin(Game game, Snake snake, Obstacle obstacle) {
        return createCoin(game, snake, obstacle, DEFAULT_RANDOM);
    }

    /**
     * Same, but with a given random source, so tests can choose the roll.
     *
     * @param game the game with the size and the rules
     * @param snake the snake to avoid
     * @param obstacle the obstacles to avoid
     * @param random the random source
     * @return the new coin
     */
    public static Coin createCoin(Game game, Snake snake, Obstacle obstacle, Random random) {
        int w = game.getWidth();
        int h = game.getHeight();

        if (game.isPowerUp()) {
            boolean poisonAllowed = game.getPoisonRule().allows(!obstacle.isEmpty());
            int ran = random.nextInt(ROLL_RANGE);
            if (ran == 1) {
                return new GoldCoin(w, h, snake, obstacle);
            } else if (ran == 2) {
                return new RainbowCoin(w, h, snake, obstacle);
            } else if (ran == 3) {
                return new BlueCoin(w, h, snake, obstacle);
            } else if (ran == 4 && obstacle.isEmpty()) {
                return new SilverCoin(w, h, snake, obstacle);
            } else if (ran == 5 && poisonAllowed) {
                return new PoisonCoin(w, h, snake, obstacle);
            } else if (ran == 6) {
                return new BonusCoin(w, h, snake, obstacle);
            }
        }
        return new Coin(w, h, snake, obstacle);
    }
}