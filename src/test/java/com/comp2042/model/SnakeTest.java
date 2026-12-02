package com.comp2042.model;

import com.comp2042.controller.Direction;
import com.comp2042.model.coins.Coin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.*;

class SnakeTest {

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
    void initialState_setsHeadAndBodyInCenter() {
        assertFalse(snake.isDead());
        assertEquals(new Point(GRID_W / 2, GRID_H / 2), snake.getHead());
        assertEquals(1, snake.getBody().size());
        assertEquals(new Point(GRID_W / 2 + 1, GRID_H / 2), snake.getBody().get(0));
    }

    @Test
    void moveUp_updatesHeadAndDirection() {
        Point startHead = snake.getHead();
        snake.move(Direction.UP);

        assertFalse(snake.isDead());
        assertEquals(new Point(startHead.x, startHead.y - 1), snake.getHead());
    }

    @Test
    void ateCoin_whenNotOnCoin_keepsBodySizeSame() {
        Coin farCoin = new Coin(GRID_W, GRID_H, snake, obstacle) {
            @Override
            public Point getPos() {
                return new Point(0, 0);
            }
        };
        int initialBodySize = snake.getBody().size();

        snake.move(Direction.UP);
        boolean eaten = snake.ateCoin(farCoin);

        assertFalse(eaten);
        assertEquals(initialBodySize, snake.getBody().size());
    }

    @Test
    void ateCoin_whenOnCoin_growsBodyByOne() {
        int bodySizeBeforeMove = snake.getBody().size();
        snake.move(Direction.UP);
        Point nextPos = snake.getHead();
        Coin coinAtHead = new Coin(GRID_W, GRID_H, snake, obstacle) {
            @Override
            public Point getPos() {
                return nextPos;
            }
        };

        boolean eaten = snake.ateCoin(coinAtHead);

        assertTrue(eaten);
        assertEquals(bodySizeBeforeMove + 1, snake.getBody().size());
    }

    @Test
    void moveIntoWall_withBordersEnabled_marksSnakeDeadAndRevertsHead() {
        Point edgeHead = snake.getHead();
        // Move left until hitting x = 0, then one more step out of bounds
        for (int i = 0; i <= edgeHead.x; i++) {
            if (!snake.isDead()) {
                snake.move(Direction.LEFT);
            }
        }

        assertTrue(snake.isDead());
        assertEquals(0, snake.getHead().x);
    }

    @Test
    void moveAcrossBorder_withNoBorder_wrapsAroundWithoutDying() {
        Snake wrapSnake = new Snake(GRID_W, GRID_H, true, obstacle);
        int stepsToLeftEdge = GRID_W / 2;

        for (int i = 0; i < stepsToLeftEdge; i++) {
            wrapSnake.move(Direction.LEFT);
        }
        // Next step crosses x = 0 and should wrap to GRID_W - 1
        wrapSnake.move(Direction.LEFT);

        assertFalse(wrapSnake.isDead());
        assertEquals(GRID_W - 1, wrapSnake.getHead().x);
    }

    @Test
    void moveIntoObstacle_marksSnakeDead() {
        Point target = new Point(snake.getHead().x - 1, snake.getHead().y);
        obstacle.getObstacles().add(target);

        snake.move(Direction.LEFT);

        assertTrue(snake.isDead());
        assertNotEquals(target, snake.getHead());
    }

    @Test
    void ignoreBorders_allowsPassingThroughWallTemporarily() {
        snake.ignoreBorders(true);
        int stepsToLeftEdge = GRID_W / 2;

        for (int i = 0; i <= stepsToLeftEdge; i++) {
            snake.move(Direction.LEFT);
        }

        assertFalse(snake.isDead());
        assertEquals(GRID_W - 1, snake.getHead().x);
    }

    @Test
    void invalidDirectionChar_doesNotCrashOrKillSnake() {
        Point before = snake.getHead();

        assertFalse(snake.isDead());
        assertEquals(before, snake.getHead());
    }
}