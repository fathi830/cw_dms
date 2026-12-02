package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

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

    @Test
    void createCoin_whenPowerUpDisabled_alwaysReturnsBaseCoin() {
        Game noPowerUpGame = new Game(GRID_W, GRID_H, false, 'N');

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
        Game powerUpGame = new Game(GRID_W, GRID_H, true, 'N');

        for (int i = 0; i < 60; i++) {
            Coin coin = CoinFactory.createCoin(powerUpGame, snake, obstacle);

            assertNotNull(coin);
            assertTrue(coin.getPoints() > 0);
            assertNotNull(coin.getImagePath());
            assertFalse(coin.getImagePath().isBlank());
            assertValidPosition(coin);
        }
    }

    @Test
    void createCoin_whenObstaclesExist_neverCreatesSilverCoin() {
        Game powerUpGame = new Game(GRID_W, GRID_H, true, 'N');
        obstacle.getObstacles().add(new Point(1, 1));

        for (int i = 0; i < 100; i++) {
            Coin coin = CoinFactory.createCoin(powerUpGame, snake, obstacle);

            assertFalse(coin instanceof SilverCoin);
            assertValidPosition(coin);
        }
    }

    @Test
    void createCoin_withNullGame_throwsException() {
        assertThrows(NullPointerException.class,
                () -> CoinFactory.createCoin(null, snake, obstacle));
    }

    private void assertValidPosition(Coin coin) {
        Point pos = coin.getPos();
        assertTrue(pos.x >= 0 && pos.x < GRID_W);
        assertTrue(pos.y >= 0 && pos.y < GRID_H);
        assertNotEquals(snake.getHead(), pos);
        assertFalse(snake.getBody().contains(pos));
        assertFalse(obstacle.getObstacles().contains(pos));
    }
}