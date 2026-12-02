package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DirectionTest {

    @Test
    void isOpposite_isTrueOnlyForReversedPairs() {
        assertTrue(Direction.UP.isOpposite(Direction.DOWN));
        assertTrue(Direction.DOWN.isOpposite(Direction.UP));
        assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT));
        assertTrue(Direction.RIGHT.isOpposite(Direction.LEFT));

        assertFalse(Direction.UP.isOpposite(Direction.UP));
        assertFalse(Direction.UP.isOpposite(Direction.LEFT));
        assertFalse(Direction.LEFT.isOpposite(Direction.DOWN));
    }

    @Test
    void isOpposite_withNull_returnsFalse() {
        assertFalse(Direction.UP.isOpposite(null));
    }

    @Test
    void fromDelta_returnsMatchingDirection() {
        for (Direction d : Direction.values()) {
            assertEquals(d, Direction.fromDelta(d.getDx(), d.getDy()));
        }
    }

    @Test
    void fromDelta_withInvalidDelta_returnsNull() {
        assertNull(Direction.fromDelta(0, 0));
        assertNull(Direction.fromDelta(1, 1));
        assertNull(Direction.fromDelta(2, 0));
    }

    @Test
    void angles_matchSpriteRotation() {
        assertEquals(0, Direction.UP.getAngle());
        assertEquals(90, Direction.RIGHT.getAngle());
        assertEquals(180, Direction.DOWN.getAngle());
        assertEquals(270, Direction.LEFT.getAngle());
    }
}