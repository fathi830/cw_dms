package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObstacleRuleTest {

    @Test
    void memoryRule_showsObstaclesForShorterTimeThanItHidesThem() {
        assertTrue(ObstacleRule.MEMORY.getVisibleTicks() > 0);
        assertTrue(ObstacleRule.MEMORY.getVisibleTicks() < ObstacleRule.MEMORY.getHiddenTicks());
    }

    @Test
    void memoryRule_startsWithObstaclesAndMovesThem() {
        assertTrue(ObstacleRule.MEMORY.getStartAmount() > 0);
        assertTrue(ObstacleRule.MEMORY.getMoveEveryTicks() > 0);
    }

    @Test
    void noneRule_hasNoObstaclesNoBlinkingAndNoMoving() {
        assertEquals(0, ObstacleRule.NONE.getStartAmount());
        assertEquals(0, ObstacleRule.NONE.getHiddenTicks());
        assertEquals(0, ObstacleRule.NONE.getMoveEveryTicks());
    }
}