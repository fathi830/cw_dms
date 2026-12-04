package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DifficultyTest {

    @Test
    void eachLevel_hasExpectedSpeedAndBorderRule() {
        assertEquals(7.0, Difficulty.EASY.getSpeed());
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

    @Test
    void eachLevel_hasExpectedPoisonRule() {
        assertEquals(PoisonRule.NONE, Difficulty.EASY.getPoisonRule());
        assertEquals(PoisonRule.WITH_OBSTACLES, Difficulty.NORMAL.getPoisonRule());
        assertEquals(PoisonRule.ALWAYS, Difficulty.HARD.getPoisonRule());
    }

    @Test
    void eachLevel_hasGrowingCoinGoal() {
        assertEquals(15, Difficulty.EASY.getCoinsToWin());
        assertEquals(25, Difficulty.NORMAL.getCoinsToWin());
        assertEquals(35, Difficulty.HARD.getCoinsToWin());
    }
}