package com.comp2042.model.coins;

import com.comp2042.model.Obstacle;
import com.comp2042.model.level.PoisonRule;
import com.comp2042.model.Snake;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PoisonFieldTest {

    private static final int GRID_W = 20;
    private static final int GRID_H = 20;

    private Obstacle obstacle;
    private Snake snake;
    private Coin coin;
    private PoisonField field;

    @BeforeEach
    void setUp() {
        obstacle = new Obstacle(GRID_W, GRID_H);
        snake = new Snake(GRID_W, GRID_H, false, obstacle);
        coin = new Coin(GRID_W, GRID_H, snake, obstacle);
        field = new PoisonField(GRID_W, GRID_H, PoisonRule.WITH_OBSTACLES);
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
    void spawn_putsPoisonOnFreeUniqueCellsInsideGrid() {
        field.spawn(snake, coin, obstacle, 6);

        assertEquals(6, field.getCount());
        Set<Point> seen = new HashSet<>();
        for (PoisonCoin poison : field.getCoins()) {
            Point p = poison.getPos();
            assertTrue(p.x >= 0 && p.x < GRID_W && p.y >= 0 && p.y < GRID_H);
            assertNotEquals(snake.getHead(), p);
            assertFalse(snake.getBody().contains(p));
            assertNotEquals(coin.getPos(), p);
            assertFalse(obstacle.contains(p));
            assertTrue(seen.add(p));      // no two poison coins on the same cell
        }
    }

    @Test
    void poison_disappearsExactlyWhenLifetimeEnds() {
        field.spawn(snake, coin, obstacle, 3);

        for (int i = 0; i < PoisonField.LIFETIME_TICKS - 1; i++) {
            field.tick();
        }
        assertEquals(3, field.getCount());     // one step is still left

        field.tick();
        assertEquals(0, field.getCount());
    }

    @Test
    void take_removesAndReturnsPoisonOnThatCell() {
        field.spawn(snake, coin, obstacle, 3);
        Point target = field.getCoins().get(0).getPos();

        PoisonCoin taken = field.take(target);

        assertNotNull(taken);
        assertFalse(field.isPoisonAt(target));
        assertEquals(2, field.getCount());
    }

    @Test
    void take_onCellWithoutPoison_returnsNull() {
        assertNull(field.take(new Point(-1, -1)));
    }

    @Test
    void maybeSpawn_withUnluckyRoll_spawnsNothing() {
        field.maybeSpawn(snake, coin, obstacle, fixedRoll(1));

        assertEquals(0, field.getCount());
    }

    @Test
    void maybeSpawn_whenPoisonAlreadyOnBoard_doesNotAddMore() {
        obstacle.add(new Point(1, 1));
        field.spawn(snake, coin, obstacle, 3);

        field.maybeSpawn(snake, coin, obstacle, fixedRoll(0));

        assertEquals(3, field.getCount());
    }

    @Test
    void clear_removesAllPoison() {
        field.spawn(snake, coin, obstacle, 4);

        field.clear();

        assertTrue(field.getCoins().isEmpty());
    }

    @Test
    void getCoins_returnsCopy() {
        field.spawn(snake, coin, obstacle, 3);

        field.getCoins().clear();

        assertEquals(3, field.getCount());
    }

    @Test
    void maybeSpawn_withRuleNone_neverSpawns() {
        PoisonField none = new PoisonField(GRID_W, GRID_H, PoisonRule.NONE);
        obstacle.add(new Point(1, 1));

        none.maybeSpawn(snake, coin, obstacle, fixedRoll(0));

        assertEquals(0, none.getCount());
    }

    @Test
    void maybeSpawn_withRuleAlways_spawnsEvenWithoutObstacles() {
        PoisonField always = new PoisonField(GRID_W, GRID_H, PoisonRule.ALWAYS);

        always.maybeSpawn(snake, coin, obstacle, fixedRoll(0));

        assertEquals(PoisonField.MIN_AMOUNT, always.getCount());
    }

    @Test
    void constructor_withNullRule_throwsException() {
        assertThrows(NullPointerException.class, () -> new PoisonField(GRID_W, GRID_H, null));
    }
}