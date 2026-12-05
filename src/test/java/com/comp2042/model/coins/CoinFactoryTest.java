package com.comp2042.model.coins;

import com.comp2042.model.level.CustomLevel;
import com.comp2042.model.level.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.level.PoisonRule;
import com.comp2042.model.Snake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class CoinFactoryTest {

    private static final int GRID_W = 20;
    private static final int GRID_H = 20;

    private Obstacle obstacle;
    private Snake snake;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(GRID_W, GRID_H);
        snake = new Snake(GRID_W, GRID_H, false, obstacle);
    }

    private static Random fixedRoll(int value) {
        return new Random() {
            @Override
            public int nextInt(int bound) {
                return value;
            }
        };
    }

    @Test
    void createCoin_withEachPowerUpRoll_returnsMatchingCoin() {
        Game game = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);

        assertInstanceOf(GoldCoin.class, CoinFactory.createCoin(game, snake, obstacle, fixedRoll(1)));
        assertInstanceOf(RainbowCoin.class, CoinFactory.createCoin(game, snake, obstacle, fixedRoll(2)));
        assertInstanceOf(BlueCoin.class, CoinFactory.createCoin(game, snake, obstacle, fixedRoll(3)));
        assertInstanceOf(SilverCoin.class, CoinFactory.createCoin(game, snake, obstacle, fixedRoll(4)));
        assertInstanceOf(PoisonCoin.class, CoinFactory.createCoin(new Game(GRID_W, GRID_H, true, Difficulty.HARD), snake, obstacle, fixedRoll(5)));
        assertInstanceOf(BonusCoin.class, CoinFactory.createCoin(game, snake, obstacle, fixedRoll(6)));
    }

    @Test
    void createCoin_withNonPowerUpRolls_returnsBaseCoin() {
        Game game = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);

        int[] baseRolls = {0, 7, 12};   // 0 and 12 are the edges of the range 0..12
        for (int roll : baseRolls) {
            Coin coin = CoinFactory.createCoin(game, snake, obstacle, fixedRoll(roll));
            assertEquals(Coin.class, coin.getClass());
        }
    }

    @Test
    void createCoin_silverRollWithObstacles_fallsBackToBaseCoin() {
        Game game = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);
        obstacle.add(new Point(1, 1));

        Coin coin = CoinFactory.createCoin(game, snake, obstacle, fixedRoll(4));

        assertEquals(Coin.class, coin.getClass());
    }

    @Test
    void createCoin_whenPowerUpDisabled_ignoresRoll() {
        Game game = new Game(GRID_W, GRID_H, false, Difficulty.NORMAL);

        Coin coin = CoinFactory.createCoin(game, snake, obstacle, fixedRoll(1));

        assertEquals(Coin.class, coin.getClass());
    }

    @Test
    void createCoin_whenPowerUpDisabled_alwaysReturnsBaseCoin() {
        Game noPowerUpGame = new Game(GRID_W, GRID_H, false, Difficulty.NORMAL);

        for (int i = 0; i < 30; i++) {
            Coin coin = CoinFactory.createCoin(noPowerUpGame, snake, obstacle);

            assertNotNull(coin);
            assertEquals(Coin.class, coin.getClass());
            assertEquals(5, coin.getPoints());
            assertEquals("resources/views/res/redcoin.png", coin.getImagePath());
            assertValidPosition(coin);
        }
    }

    @Test
    void createCoin_whenPowerUpEnabled_returnsValidCoinWithinBounds() {
        Game powerUpGame = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);

        for (int i = 0; i < 60; i++) {
            Coin coin = CoinFactory.createCoin(powerUpGame, snake, obstacle);

            assertNotNull(coin);
            assertTrue(coin.getPoints() >= 0);
            assertNotNull(coin.getImagePath());
            assertFalse(coin.getImagePath().isBlank());
            assertValidPosition(coin);
        }
    }

    @Test
    void createCoin_whenObstaclesExist_neverCreatesSilverCoin() {
        Game powerUpGame = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);
        obstacle.add(new Point(1, 1));

        for (int i = 0; i < 100; i++) {
            Coin coin = CoinFactory.createCoin(powerUpGame, snake, obstacle);

            assertFalse(coin instanceof SilverCoin);
            assertValidPosition(coin);
        }
    }

    @Test
    void createCoin_withNullGame_throwsException() {
        assertThrows(NullPointerException.class,
                () -> CoinFactory.createCoin(null, snake, obstacle)
        );
    }

    @Test
    void createCoin_poisonRoll_followsThePoisonRuleOfTheLevel() {
        Game easy = new Game(GRID_W, GRID_H, true, Difficulty.EASY);      // never
        Game medium = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);  // only with obstacles
        Game hard = new Game(GRID_W, GRID_H, true, Difficulty.HARD);      // always

        assertEquals(Coin.class, CoinFactory.createCoin(easy, snake, obstacle, fixedRoll(5)).getClass());
        assertEquals(Coin.class, CoinFactory.createCoin(medium, snake, obstacle, fixedRoll(5)).getClass());
        assertInstanceOf(PoisonCoin.class, CoinFactory.createCoin(hard, snake, obstacle, fixedRoll(5)));

        obstacle.add(new Point(1, 1));       // now an obstacle exists

        assertInstanceOf(PoisonCoin.class, CoinFactory.createCoin(medium, snake, obstacle, fixedRoll(5)));
        assertEquals(Coin.class, CoinFactory.createCoin(easy, snake, obstacle, fixedRoll(5)).getClass());
    }

    @Test
    void createCoin_withCustomLevelWithoutPoison_neverGivesPoisonCoin() {
        Game custom = new Game(GRID_W, GRID_H, true, new CustomLevel(10, PoisonRule.NONE, false));

        Coin coin = CoinFactory.createCoin(custom, snake, obstacle, fixedRoll(5));

        assertEquals(Coin.class, coin.getClass());
    }

    private void assertValidPosition(Coin coin) {
        Point pos = coin.getPos();
        assertTrue(pos.x >= 0 && pos.x < GRID_W);
        assertTrue(pos.y >= 0 && pos.y < GRID_H);
        assertNotEquals(snake.getHead(), pos);
        assertFalse(snake.getBody().contains(pos));
        assertFalse(obstacle.contains(pos));
    }
}