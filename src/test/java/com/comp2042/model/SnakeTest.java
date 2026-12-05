package com.comp2042.model;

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
    void initialState_setsHeadAndBodyInCenterFacingLeft() {
        assertFalse(snake.isDead());
        assertEquals(new Point(GRID_W / 2, GRID_H / 2), snake.getHead());
        assertEquals(1, snake.getBody().size());
        assertEquals(new Point(GRID_W / 2 + 1, GRID_H / 2), snake.getBody().get(0));
        assertEquals(Direction.LEFT, snake.getDirection());
    }

    @Test
    void move_updatesHeadAndDirectionForEachDirection() {
        for (Direction dir : Direction.values()) {
            Snake s = new Snake(GRID_W, GRID_H, false, obstacle);
            Point start = s.getHead();

            s.move(dir);

            assertFalse(s.isDead());
            assertEquals(new Point(start.x + dir.getDx(), start.y + dir.getDy()), s.getHead());
            assertEquals(dir, s.getDirection());
        }
    }

    @Test
    void move_withNullDirection_throwsAndLeavesSnakeUnchanged() {
        Point headBefore = snake.getHead();
        int bodyBefore = snake.getBody().size();

        assertThrows(NullPointerException.class, () -> snake.move(null));

        assertEquals(headBefore, snake.getHead());
        assertEquals(bodyBefore, snake.getBody().size());
        assertFalse(snake.isDead());
    }

    @Test
    void moveIntoWall_withBordersEnabled_marksSnakeDeadAndRevertsHead() {
        int stepsToEdge = snake.getHead().x;

        for (int i = 0; i < stepsToEdge; i++) {
            snake.move(Direction.LEFT);
        }
        assertFalse(snake.isDead());
        assertEquals(0, snake.getHead().x);

        snake.move(Direction.LEFT); // one step out of bounds

        assertTrue(snake.isDead());
        assertEquals(0, snake.getHead().x);
    }

    @Test
    void moveAcrossBorder_withNoBorder_wrapsAroundInAllDirections() {
        Snake left = new Snake(GRID_W, GRID_H, true, obstacle);
        for (int i = 0; i <= GRID_W / 2; i++) left.move(Direction.LEFT);
        assertFalse(left.isDead());
        assertEquals(GRID_W - 1, left.getHead().x);

        Snake up = new Snake(GRID_W, GRID_H, true, obstacle);
        for (int i = 0; i <= GRID_H / 2; i++) up.move(Direction.UP);
        assertFalse(up.isDead());
        assertEquals(GRID_H - 1, up.getHead().y);

        Snake down = new Snake(GRID_W, GRID_H, true, obstacle);
        int stepsToBottomEdge = GRID_H - 1 - GRID_H / 2;   // 9 steps: y = 10 -> 19
        for (int i = 0; i < stepsToBottomEdge; i++) down.move(Direction.DOWN);
        assertEquals(GRID_H - 1, down.getHead().y);
        down.move(Direction.DOWN);                          // crosses y = 19, wraps to 0
        assertFalse(down.isDead());
        assertEquals(0, down.getHead().y);
    }

    @Test
    void moveIntoObstacle_marksSnakeDeadAndRevertsHead() {
        Point startHead = snake.getHead();
        obstacle.add(new Point(startHead.x - 1, startHead.y));

        snake.move(Direction.LEFT);

        assertTrue(snake.isDead());
        assertEquals(startHead, snake.getHead());
    }

    @Test
    void ignoreBorders_allowsPassingThroughWallTemporarily() {
        snake.ignoreBorders(true);

        for (int i = 0; i <= GRID_W / 2; i++) {
            snake.move(Direction.LEFT);
        }

        assertFalse(snake.isDead());
        assertEquals(GRID_W - 1, snake.getHead().x);
    }

    @Test
    void movingIntoOwnBody_whenLongEnough_marksSnakeDead() {
        // Grow on every step so the tail never moves out of the way
        grow(Direction.LEFT);
        grow(Direction.LEFT);
        grow(Direction.UP);
        grow(Direction.RIGHT);
        assertFalse(snake.isDead());
        assertTrue(snake.getBody().size() > 4);

        snake.move(Direction.DOWN); // lands on a middle body segment

        assertTrue(snake.isDead());
        assertTrue(snake.hitSelf());
    }

    @Test
    void shortSnake_turningBackOnItself_doesNotDie() {
        // Body is only 4 long here, below the self-collision threshold
        grow(Direction.UP);
        grow(Direction.RIGHT);
        snake.move(Direction.DOWN);

        assertFalse(snake.isDead());
    }

    @Test
    void getBodyAndGetHead_returnDefensiveCopies() {
        snake.getBody().clear();
        snake.getHead().setLocation(0, 0);

        assertEquals(1, snake.getBody().size());
        assertEquals(new Point(GRID_W / 2, GRID_H / 2), snake.getHead());
    }

    @Test
    void isOnCoin_whenHeadIsOnCoin_returnsTrueAndDoesNotChangeBody() {
        snake.move(Direction.UP);
        int bodySize = snake.getBody().size();

        assertTrue(snake.isOnCoin(coinAt(snake.getHead().x, snake.getHead().y)));
        assertEquals(bodySize, snake.getBody().size());
    }

    @Test
    void isOnCoin_whenHeadIsNotOnCoin_returnsFalse() {
        snake.move(Direction.UP);

        assertFalse(snake.isOnCoin(coinAt(0, 0)));
    }

    @Test
    void move_withoutRemoveTail_growsBodyByOne() {
        int sizeBefore = snake.getBody().size();

        snake.move(Direction.UP);

        assertEquals(sizeBefore + 1, snake.getBody().size());
    }

    @Test
    void moveThenRemoveTail_keepsSameLength() {
        int sizeBefore = snake.getBody().size();

        snake.move(Direction.UP);
        snake.removeTail();

        assertEquals(sizeBefore, snake.getBody().size());
    }

    @Test
    void removeTail_removesTheOldestSegment() {
        Point oldHead = snake.getHead();
        snake.move(Direction.UP);          // body is now: [first body segment, oldHead]

        snake.removeTail();                // the first body segment goes away

        assertEquals(oldHead, snake.getBody().get(0));
    }

    @Test
    void moveAcrossBorder_ontoObstacle_marksSnakeDead() {
        Snake wrapSnake = new Snake(GRID_W, GRID_H, true, obstacle);
        for (int i = 0; i < GRID_W / 2; i++) {
            wrapSnake.move(Direction.LEFT);                 // head is now at x = 0
        }
        obstacle.add(new Point(GRID_W - 1, wrapSnake.getHead().y));

        wrapSnake.move(Direction.LEFT);                     // would wrap onto the obstacle

        assertTrue(wrapSnake.isDead());
        assertEquals(0, wrapSnake.getHead().x);
    }

    @Test
    void shrink_removesOldestPiecesFromTail() {
        grow(Direction.UP);
        grow(Direction.UP);          // body has 3 pieces now

        snake.shrink(2);

        assertEquals(1, snake.getBody().size());
    }

    @Test
    void shrink_neverRemovesTheLastBodyPiece() {
        snake.shrink(10);

        assertEquals(1, snake.getBody().size());
    }

    @Test
    void shrink_withZeroOrNegativeAmount_changesNothing() {
        grow(Direction.UP);
        int size = snake.getBody().size();

        snake.shrink(0);
        snake.shrink(-3);

        assertEquals(size, snake.getBody().size());
    }

    @Test
    void moveIntoWall_doesNotLeaveAnExtraBodyPiece() {
        int stepsToEdge = snake.getHead().x;
        for (int i = 0; i < stepsToEdge; i++) {
            snake.move(Direction.LEFT);
        }
        int bodyBefore = snake.getBody().size();

        snake.move(Direction.LEFT);

        assertTrue(snake.isDead());
        assertEquals(bodyBefore, snake.getBody().size());
    }

    @Test
    void moveIntoObstacle_doesNotLeaveAnExtraBodyPiece() {
        Point head = snake.getHead();
        obstacle.add(new Point(head.x - 1, head.y));
        int bodyBefore = snake.getBody().size();

        snake.move(Direction.LEFT);

        assertTrue(snake.isDead());
        assertEquals(bodyBefore, snake.getBody().size());
    }

    private void grow(Direction dir) {
        snake.move(dir);
    }

    private Coin coinAt(int x, int y) {
        return new Coin(GRID_W, GRID_H, snake, obstacle) {
            @Override
            public Point getPos() {
                return new Point(x, y);
            }
        };
    }
}