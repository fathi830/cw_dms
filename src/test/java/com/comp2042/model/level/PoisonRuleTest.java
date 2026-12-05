package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PoisonRuleTest {

    @Test
    void none_neverAllowsPoison() {
        assertFalse(PoisonRule.NONE.allows(false));
        assertFalse(PoisonRule.NONE.allows(true));
    }

    @Test
    void withObstacles_allowsPoisonOnlyWhenObstaclesExist() {
        assertFalse(PoisonRule.WITH_OBSTACLES.allows(false));
        assertTrue(PoisonRule.WITH_OBSTACLES.allows(true));
    }

    @Test
    void always_alwaysAllowsPoison() {
        assertTrue(PoisonRule.ALWAYS.allows(false));
        assertTrue(PoisonRule.ALWAYS.allows(true));
    }
}