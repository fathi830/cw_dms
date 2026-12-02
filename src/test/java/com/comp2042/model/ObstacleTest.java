package com.comp2042.model;

import com.comp2042.model.coins.Coin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.*;

class ObstacleTest {

    private static final int GRID_W = 20;
    private static final int GRID_H = 20;

    private Obstacle obstacle;
    private Snake snake;
    private Coin coin;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(GRID_W, GRID_H);
        snake = new Snake(GRID_W, GRID_H, false, obstacle);
        coin = new Coin(GRID_W, GRID_H, snake, obstacle);
    }

    @Test
    void initialState_isEmpty() {
        assertTrue(obstacle.getObstacles().isEmpty());
    }

    @Test
    void newObstacles_addsRequestedCountWithinBoundsAndAvoidsEntities() {
        int amount = 5;
        obstacle.newObstacles(snake, coin, amount);

        assertEquals(amount, obstacle.getObstacles().size());
        for (Point p : obstacle.getObstacles()) {
            assertTrue(p.x >= 0 && p.x < GRID_W);
            assertTrue(p.y >= 0 && p.y < GRID_H);
            assertNotEquals(snake.getHead(), p);
            assertFalse(snake.getBody().contains(p));
            assertNotEquals(coin.getPos(), p);
        }
    }

    @Test
    void newObstacles_whenAboveCap_doesNotAddMoreObstacles() {
        obstacle.newObstacles(snake, coin, 52);
        int countBefore = obstacle.getObstacles().size();
        assertTrue(countBefore > 50);

        obstacle.newObstacles(snake, coin, 5);
        assertEquals(countBefore, obstacle.getObstacles().size());
    }

    @Test
    void newObstacles_withZeroAmount_addsNothing() {
        obstacle.newObstacles(snake, coin, 0);
        assertTrue(obstacle.getObstacles().isEmpty());
    }

    @Test
    void reset_clearsAllObstacles() {
        obstacle.newObstacles(snake, coin, 6);
        assertFalse(obstacle.getObstacles().isEmpty());

        obstacle.reset();
        assertTrue(obstacle.getObstacles().isEmpty());
    }

    @Test
    @Timeout(5)   // if the old infinite loop comes back, the test fails after 5 seconds
    void newObstacles_whenBoardIsAlmostFull_stopsInsteadOfLoopingForever() {
        Obstacle smallObstacle = new Obstacle(3, 3);
        Snake smallSnake = new Snake(3, 3, false, smallObstacle);
        Coin smallCoin = new Coin(3, 3, smallSnake, smallObstacle);

        smallObstacle.newObstacles(smallSnake, smallCoin, 100);   // asks for far too many

        // 9 cells - 1 head - 1 body - 1 coin = 6 free cells
        assertEquals(6, smallObstacle.getObstacles().size());
        for (Point p : smallObstacle.getObstacles()) {
            assertNotEquals(smallSnake.getHead(), p);
            assertFalse(smallSnake.getBody().contains(p));
            assertNotEquals(smallCoin.getPos(), p);
        }
    }
}