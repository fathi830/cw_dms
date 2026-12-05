package com.comp2042.model.level;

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

    @Test
    void extreme_isFasterThanHardAndSpeedsUp() {
        assertTrue(Difficulty.EXTREME.getSpeed() > Difficulty.HARD.getSpeed());
        assertTrue(Difficulty.EXTREME.getSpeedStep() > 0);
        assertEquals(0.0, Difficulty.EASY.getSpeedStep());
        assertEquals(0.0, Difficulty.NORMAL.getSpeedStep());
        assertEquals(0.0, Difficulty.HARD.getSpeedStep());
        assertEquals(40, Difficulty.EXTREME.getCoinsToWin());
    }

    @Test
    void onlyExtreme_hasObstaclesFromTheStart() {
        assertEquals(ObstacleRule.MEMORY, Difficulty.EXTREME.getObstacleRule());
        assertEquals(ObstacleRule.NONE, Difficulty.EASY.getObstacleRule());
        assertEquals(ObstacleRule.NONE, Difficulty.NORMAL.getObstacleRule());
        assertEquals(ObstacleRule.NONE, Difficulty.HARD.getObstacleRule());
    }

    @Test
    void eachLevel_hasItsNameAsKey() {
        assertEquals("EASY", Difficulty.EASY.getName());
        assertEquals("EXTREME", Difficulty.EXTREME.getName());
    }

    @Test
    void allFixedLevels_havePowerUps() {
        for (Difficulty level : Difficulty.values()) {
            assertTrue(level.hasPowerUps());
        }
    }
}