package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DifficultyTest {

    @Test
    void eachLevel_hasExpectedSpeedAndBorderRule() {
        assertEquals(8.5, Difficulty.EASY.getSpeed());
        assertTrue(Difficulty.EASY.isNoBorder());

        assertEquals(8.5, Difficulty.NORMAL.getSpeed());
        assertFalse(Difficulty.NORMAL.isNoBorder());

        assertEquals(13.0, Difficulty.HARD.getSpeed());
        assertFalse(Difficulty.HARD.isNoBorder());
    }

    @Test
    void hardIsFasterThanNormal() {
        assertTrue(Difficulty.HARD.getSpeed() > Difficulty.NORMAL.getSpeed());
    }
}