package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimedCoinTest {

    private static final int GRID_W = 20;
    private static final int GRID_H = 20;

    private Obstacle obstacle;
    private Snake snake;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(GRID_W, GRID_H);
        snake = new Snake(GRID_W, GRID_H, false, obstacle);
    }

    @Test
    void bothCoins_expireExactlyWhenTheLifetimeEnds() {
        assertExpiresExactlyAtTheEnd(new BonusCoin(GRID_W, GRID_H, snake, obstacle));
        assertExpiresExactlyAtTheEnd(new PoisonCoin(GRID_W, GRID_H, snake, obstacle));
    }

    @Test
    void bothCoins_blinkOnlyDuringTheLastTicks() {
        assertBlinksOnlyAtTheEnd(new BonusCoin(GRID_W, GRID_H, snake, obstacle));
        assertBlinksOnlyAtTheEnd(new PoisonCoin(GRID_W, GRID_H, snake, obstacle));
    }

    @Test
    void afterExpiry_coinStaysExpiredAndTheTimeNeverGoesNegative() {
        BonusCoin bonus = new BonusCoin(GRID_W, GRID_H, snake, obstacle);

        for (int i = 0; i < 500; i++) {
            bonus.tick();
        }

        assertTrue(bonus.isExpired());
        assertEquals(0, bonus.getTicksLeft());
    }

    private void assertExpiresExactlyAtTheEnd(TimedCoin coin) {
        int lifetime = coin.getTicksLeft();
        assertFalse(coin.isExpired());

        for (int i = 0; i < lifetime - 1; i++) {
            coin.tick();
        }
        assertFalse(coin.isExpired());      // one step is still left

        coin.tick();
        assertTrue(coin.isExpired());
    }

    private void assertBlinksOnlyAtTheEnd(TimedCoin coin) {
        boolean hiddenEarly = false;
        boolean hiddenLate = false;
        boolean visibleLate = false;

        while (!coin.isExpired()) {
            boolean late = coin.getTicksLeft() <= TimedCoin.BLINK_START_TICKS;
            if (!late && !coin.isVisible()) hiddenEarly = true;
            if (late && !coin.isVisible()) hiddenLate = true;
            if (late && coin.isVisible()) visibleLate = true;
            coin.tick();
        }

        assertFalse(hiddenEarly);       // never hidden at the start of its life
        assertTrue(hiddenLate);         // hidden sometimes at the end
        assertTrue(visibleLate);        // and visible sometimes at the end
    }
}