package com.comp2042.model.coins;

import com.comp2042.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.*;

class CoinTest {

    private static final int GRID_W = 20;
    private static final int GRID_H = 20;

    private Obstacle obstacle;
    private Snake snake;
    private Game game;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(GRID_W, GRID_H);
        snake = new Snake(GRID_W, GRID_H, false, obstacle);
        game = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);
    }

    @Test
    void coinSpawn_staysWithinBoundsAndAvoidsSnakeAndObstacles() {
        obstacle.newObstacles(snake, createDummyCoinAt(0, 0), 5);

        for (int i = 0; i < 25; i++) {
            Coin coin = new Coin(GRID_W, GRID_H, snake, obstacle);
            Point pos = coin.getPos();

            assertTrue(pos.x >= 0 && pos.x < GRID_W);
            assertTrue(pos.y >= 0 && pos.y < GRID_H);
            assertNotEquals(snake.getHead(), pos);
            assertFalse(snake.getBody().contains(pos));
            assertFalse(obstacle.contains(pos));
            assertEquals(5, coin.getPoints());
            assertEquals("resources/views/res/redcoin.png", coin.getImagePath());
        }
    }

    @Test
    void goldCoin_has15PointsAndGoldImage() {
        GoldCoin goldCoin = new GoldCoin(GRID_W, GRID_H, snake, obstacle);

        assertEquals(15, goldCoin.getPoints());
        assertEquals("resources/views/res/goldcoin.png", goldCoin.getImagePath());
    }

    @Test
    void blueCoin_applyEffect_enablesIgnoreBordersOnSnake() {
        BlueCoin blueCoin = new BlueCoin(GRID_W, GRID_H, snake, obstacle);

        assertEquals(5, blueCoin.getPoints());
        assertEquals("resources/views/res/bluecoin.png", blueCoin.getImagePath());

        blueCoin.applyEffect(game, snake, obstacle, null);

        // Verify snake can wrap across border after BlueCoin effect is applied
        int stepsToLeftEdge = GRID_W / 2;
        for (int i = 0; i <= stepsToLeftEdge; i++) {
            snake.move(Direction.LEFT);
        }
        assertFalse(snake.isDead());
        assertEquals(GRID_W - 1, snake.getHead().x);
    }

    @Test
    void rainbowCoin_hasExpectedSpeedBonusAndImage() {
        RainbowCoin rainbowCoin = new RainbowCoin(GRID_W, GRID_H, snake, obstacle);

        assertEquals(5, rainbowCoin.getPoints());
        assertEquals(5.0, rainbowCoin.getSpeedBonus());
        assertEquals("resources/views/res/rainbowcoin.png", rainbowCoin.getImagePath());
    }

    @Test
    void rainbowCoin_applyEffect_increasesSpeedByBonus() {
        RainbowCoin coin = new RainbowCoin(GRID_W, GRID_H, snake, obstacle);
        double[] captured = new double[1];

        coin.applyEffect(game, snake, obstacle, speed -> captured[0] = speed);

        assertEquals(game.getSpeed() + coin.getSpeedBonus(), captured[0]);
    }

    @Test
    void silverCoin_applyEffect_addsObstaclesAndDecreasesMaxScore() {
        SilverCoin silverCoin = new SilverCoin(GRID_W, GRID_H, snake, obstacle);
        int initialObstacles = obstacle.getCount();

        assertEquals(5, silverCoin.getPoints());
        assertEquals("resources/views/res/silvercoin.png", silverCoin.getImagePath());

        silverCoin.applyEffect(game, snake, obstacle, null);

        assertTrue(obstacle.getCount() > initialObstacles);
        assertFalse(game.gameWon());
    }

    private Coin createDummyCoinAt(int x, int y) {
        return new Coin(GRID_W, GRID_H, snake, obstacle) {
            @Override
            public Point getPos() {
                return new Point(x, y);
            }
        };
    }

    @Test
    void poisonCoin_applyEffect_removesPointsAndShrinksSnake() {
        PoisonCoin poison = new PoisonCoin(GRID_W, GRID_H, snake, obstacle);
        game.addPoints(30);
        for (int i = 0; i < 5; i++) {
            snake.move(Direction.UP);          // no removeTail, so the snake grows each move
        }
        int lengthBefore = snake.getBody().size();

        poison.applyEffect(game, snake, obstacle, null);

        assertEquals(lengthBefore - 3, snake.getBody().size());
        assertEquals(20, game.getScorePoints());
    }

    @Test
    void poisonCoin_hasNoPointsAndPoisonImage() {
        PoisonCoin poison = new PoisonCoin(GRID_W, GRID_H, snake, obstacle);

        assertEquals(0, poison.getPoints());
        assertEquals("resources/views/res/poisoncoin.png", poison.getImagePath());
    }

    @Test
    void poisonCoin_atZeroScore_keepsScoreAtZero() {
        PoisonCoin poison = new PoisonCoin(GRID_W, GRID_H, snake, obstacle);

        poison.applyEffect(game, snake, obstacle, null);

        assertEquals(0, game.getScorePoints());
    }

    @Test
    void bonusCoin_countsAsTwoCoinsAndHasBonusImage() {
        BonusCoin bonus = new BonusCoin(GRID_W, GRID_H, snake, obstacle);

        assertEquals(2, bonus.getCoinCount());
        assertEquals(5, bonus.getPoints());
        assertEquals("resources/views/res/bonuscoin.png", bonus.getImagePath());
        assertFalse(bonus.isExpired());
    }

    @Test
    void poisonCoin_countsAsZeroCoinsAndHasPoisonImage() {
        PoisonCoin poison = new PoisonCoin(GRID_W, GRID_H, snake, obstacle);

        assertEquals(0, poison.getCoinCount());
        assertEquals(0, poison.getPoints());
        assertEquals("resources/views/res/poisoncoin.png", poison.getImagePath());
        assertFalse(poison.isExpired());
    }

    @Test
    void otherCoins_countAsOneCoin() {
        assertEquals(1, new Coin(GRID_W, GRID_H, snake, obstacle).getCoinCount());
        assertEquals(1, new GoldCoin(GRID_W, GRID_H, snake, obstacle).getCoinCount());
        assertEquals(1, new BlueCoin(GRID_W, GRID_H, snake, obstacle).getCoinCount());
        assertEquals(1, new RainbowCoin(GRID_W, GRID_H, snake, obstacle).getCoinCount());
        assertEquals(1, new SilverCoin(GRID_W, GRID_H, snake, obstacle).getCoinCount());
    }

    @Test
    void bonusCoin_expiresExactlyWhenLifetimeEnds() {
        BonusCoin bonus = new BonusCoin(GRID_W, GRID_H, snake, obstacle);
        int lifetime = bonus.getTicksLeft();

        for (int i = 0; i < lifetime - 1; i++) {
            bonus.tick();
        }
        assertFalse(bonus.isExpired());     // one step is still left

        bonus.tick();
        assertTrue(bonus.isExpired());
    }

    @Test
    void bonusCoin_afterExpiry_staysExpiredAndNeverGoesNegative() {
        BonusCoin bonus = new BonusCoin(GRID_W, GRID_H, snake, obstacle);

        for (int i = 0; i < 500; i++) {
            bonus.tick();
        }

        assertTrue(bonus.isExpired());
        assertEquals(0, bonus.getTicksLeft());
    }

    @Test
    void normalCoin_neverExpires() {
        Coin coin = new Coin(GRID_W, GRID_H, snake, obstacle);

        for (int i = 0; i < 1000; i++) {
            coin.tick();
        }

        assertFalse(coin.isExpired());
    }

    @Test
    void bonusCoin_blinksOnlyDuringLastTicks() {
        BonusCoin bonus = new BonusCoin(GRID_W, GRID_H, snake, obstacle);
        boolean hiddenEarly = false;
        boolean hiddenLate = false;
        boolean visibleLate = false;

        while (!bonus.isExpired()) {
            boolean late = bonus.getTicksLeft() <= BonusCoin.BLINK_START_TICKS;
            if (!late && !bonus.isVisible()) hiddenEarly = true;
            if (late && !bonus.isVisible()) hiddenLate = true;
            if (late && bonus.isVisible()) visibleLate = true;
            bonus.tick();
        }

        assertFalse(hiddenEarly);   // never hidden at the start of its life
        assertTrue(hiddenLate);     // hidden sometimes at the end
        assertTrue(visibleLate);    // and visible sometimes at the end
    }

    @Test
    void poisonCoin_blinksOnlyDuringLastTicks() {
        PoisonCoin bonus = new PoisonCoin(GRID_W, GRID_H, snake, obstacle);
        boolean hiddenEarly = false;
        boolean hiddenLate = false;
        boolean visibleLate = false;

        while (!bonus.isExpired()) {
            boolean late = bonus.getTicksLeft() <= BonusCoin.BLINK_START_TICKS;
            if (!late && !bonus.isVisible()) hiddenEarly = true;
            if (late && !bonus.isVisible()) hiddenLate = true;
            if (late && bonus.isVisible()) visibleLate = true;
            bonus.tick();
        }

        assertFalse(hiddenEarly);   // never hidden at the start of its life
        assertTrue(hiddenLate);     // hidden sometimes at the end
        assertTrue(visibleLate);    // and visible sometimes at the end
    }

    @Test
    void normalCoin_isAlwaysVisible() {
        Coin coin = new Coin(GRID_W, GRID_H, snake, obstacle);

        for (int i = 0; i < 100; i++) {
            coin.tick();
            assertTrue(coin.isVisible());
        }
    }

    @Test
    void onlyPoisonCoin_isHarmful() {
        assertTrue(new PoisonCoin(GRID_W, GRID_H, snake, obstacle).isHarmful());

        assertFalse(new Coin(GRID_W, GRID_H, snake, obstacle).isHarmful());
        assertFalse(new GoldCoin(GRID_W, GRID_H, snake, obstacle).isHarmful());
        assertFalse(new BlueCoin(GRID_W, GRID_H, snake, obstacle).isHarmful());
        assertFalse(new RainbowCoin(GRID_W, GRID_H, snake, obstacle).isHarmful());
        assertFalse(new SilverCoin(GRID_W, GRID_H, snake, obstacle).isHarmful());
        assertFalse(new BonusCoin(GRID_W, GRID_H, snake, obstacle).isHarmful());
    }
}