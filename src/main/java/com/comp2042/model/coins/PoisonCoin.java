package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

/** A bad coin. It takes away points and makes the snake shorter. */
public class PoisonCoin extends Coin {
    private static final int POINT_PENALTY = 10;
    private static final int SHRINK_AMOUNT = 3;
    private static final int LIFETIME_TICKS = 40;
    public static final int BLINK_START_TICKS = 15;

    private int ticksLeft = LIFETIME_TICKS;

    public PoisonCoin(int x, int y, Snake snake, Obstacle obstacle) {
        super(x, y, snake, obstacle, 0, "resources/views/res/poisoncoin.png");
    }

    @Override
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        game.addPoints(-POINT_PENALTY);
        snake.shrink(SHRINK_AMOUNT);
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
    public boolean isHarmful() {
        return true;
    }

    @Override
    public int getCoinCount() {
        return 0;
    }
}