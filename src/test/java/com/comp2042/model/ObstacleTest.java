package com.comp2042.model;

import com.comp2042.model.coins.Coin;
import com.comp2042.model.level.ObstacleRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.awt.Point;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObstacleTest {

    private static final int GRID_W = 20;
    private static final int GRID_H = 20;

    private Obstacle obstacle;
    private Snake snake;
    private Coin coin;
    private Obstacle memory;
    private Snake memorySnake;
    private Coin memoryCoin;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(GRID_W, GRID_H);
        snake = new Snake(GRID_W, GRID_H, false, obstacle);
        coin = new Coin(GRID_W, GRID_H, snake, obstacle);

        memory = new Obstacle(GRID_W, GRID_H, ObstacleRule.MEMORY);
        memorySnake = new Snake(GRID_W, GRID_H, false, memory);
        memoryCoin = new Coin(GRID_W, GRID_H, memorySnake, memory);
    }

    @Test
    void initialState_isEmpty() {
        assertTrue(obstacle.isEmpty());
    }

    @Test
    void newObstacles_addsRequestedCountWithinBoundsAndAvoidsEntities() {
        int amount = 5;
        obstacle.newObstacles(snake, coin, amount);

        assertEquals(amount, obstacle.getCount());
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
        int countBefore = obstacle.getCount();
        assertTrue(countBefore > 50);

        obstacle.newObstacles(snake, coin, 5);
        assertEquals(countBefore, obstacle.getCount());
    }

    @Test
    void newObstacles_withZeroAmount_addsNothing() {
        obstacle.newObstacles(snake, coin, 0);
        assertTrue(obstacle.isEmpty());
    }

    @Test
    void reset_clearsAllObstacles() {
        obstacle.newObstacles(snake, coin, 6);
        assertFalse(obstacle.isEmpty());

        obstacle.reset();
        assertTrue(obstacle.isEmpty());
    }

    @Test
    @Timeout(5)   // if the old infinite loop comes back, the test fails after 5 seconds
    void newObstacles_whenBoardIsAlmostFull_stopsInsteadOfLoopingForever() {
        Obstacle smallObstacle = new Obstacle(3, 3);
        Snake smallSnake = new Snake(3, 3, false, smallObstacle);
        Coin smallCoin = new Coin(3, 3, smallSnake, smallObstacle);

        smallObstacle.newObstacles(smallSnake, smallCoin, 100);   // asks for far too many

        // 9 cells - 1 head - 1 body - 1 coin = 6 free cells
        assertEquals(6, smallObstacle.getCount());
        for (Point p : smallObstacle.getObstacles()) {
            assertNotEquals(smallSnake.getHead(), p);
            assertFalse(smallSnake.getBody().contains(p));
            assertNotEquals(smallCoin.getPos(), p);
        }
    }

    @Test
    void getObstacles_returnsCopy_soOutsideChangesDoNotAffectObstacle() {
        obstacle.add(new Point(1, 1));

        obstacle.getObstacles().clear();

        assertEquals(1, obstacle.getCount());
    }

    @Test
    void add_sameCellTwice_storesItOnce() {
        obstacle.add(new Point(2, 2));
        obstacle.add(new Point(2, 2));

        assertEquals(1, obstacle.getCount());
        assertTrue(obstacle.contains(new Point(2, 2)));
    }

    @Test
    void add_outsideGrid_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> obstacle.add(new Point(-1, 0)));
        assertThrows(IllegalArgumentException.class, () -> obstacle.add(new Point(GRID_W, 0)));
        assertThrows(IllegalArgumentException.class, () -> obstacle.add(new Point(0, GRID_H)));
    }

    @Test
    void contains_andIsEmpty_reflectTheCurrentObstacles() {
        assertTrue(obstacle.isEmpty());
        assertFalse(obstacle.contains(new Point(3, 3)));

        obstacle.add(new Point(3, 3));

        assertFalse(obstacle.isEmpty());
        assertTrue(obstacle.contains(new Point(3, 3)));
    }

    @Test
    void placeStartObstacles_withMemoryRule_placesTheStartAmountAwayFromHead() {
        memory.placeStartObstacles(memorySnake, memoryCoin);

        assertEquals(ObstacleRule.MEMORY.getStartAmount(), memory.getCount());
        Point head = memorySnake.getHead();
        for (Point p : memory.getObstacles()) {
            int distance = Math.abs(p.x - head.x) + Math.abs(p.y - head.y);
            assertTrue(distance >= Obstacle.SAFE_DISTANCE_FROM_HEAD);
            assertNotEquals(memoryCoin.getPos(), p);
            assertFalse(memorySnake.getBody().contains(p));
        }
    }

    @Test
    void placeStartObstacles_withNoneRule_placesNothing() {
        obstacle.placeStartObstacles(snake, coin);     // uses the NONE rule

        assertTrue(obstacle.isEmpty());
    }

    @Test
    void tick_hidesObstaclesAfterVisibleTime_butTheyStillBlock() {
        memory.placeStartObstacles(memorySnake, memoryCoin);
        Point first = memory.getObstacles().get(0);
        assertTrue(memory.isVisible());

        for (int i = 0; i < ObstacleRule.MEMORY.getVisibleTicks(); i++) {
            memory.tick(memorySnake, memoryCoin);
        }

        assertFalse(memory.isVisible());
        assertTrue(memory.contains(first));            // hidden, but still there

        for (int i = 0; i < ObstacleRule.MEMORY.getHiddenTicks(); i++) {
            memory.tick(memorySnake, memoryCoin);
        }
        assertTrue(memory.isVisible());                // the pattern starts again
    }

    @Test
    void tick_afterMoveInterval_movesObstaclesAndKeepsTheCount() {
        memory.placeStartObstacles(memorySnake, memoryCoin);
        List<Point> before = memory.getObstacles();

        for (int i = 0; i < ObstacleRule.MEMORY.getMoveEveryTicks(); i++) {
            memory.tick(memorySnake, memoryCoin);
        }

        assertEquals(before.size(), memory.getCount());
        assertNotEquals(before, memory.getObstacles());
        assertTrue(memory.isVisible());                // the new places are shown at once
    }

    @Test
    void reveal_showsHiddenObstaclesUntilReset() {
        memory.placeStartObstacles(memorySnake, memoryCoin);
        for (int i = 0; i < ObstacleRule.MEMORY.getVisibleTicks(); i++) {
            memory.tick(memorySnake, memoryCoin);
        }
        assertFalse(memory.isVisible());

        memory.reveal();
        assertTrue(memory.isVisible());

        memory.reset();
        assertTrue(memory.isEmpty());
        assertTrue(memory.isVisible());                // a new game starts with the visible part
    }

    @Test
    void constructor_withNullRule_throwsException() {
        assertThrows(NullPointerException.class, () -> new Obstacle(GRID_W, GRID_H, null));
    }
}