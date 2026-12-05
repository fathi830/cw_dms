package com.comp2042.model.level;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomLevelTest {

    @Test
    void getters_returnWhatThePlayerChose() {
        CustomLevel level = new CustomLevel(12, PoisonRule.ALWAYS, true);

        assertEquals(12.0, level.getSpeed());
        assertEquals(PoisonRule.ALWAYS, level.getPoisonRule());
        assertEquals(ObstacleRule.MEMORY, level.getObstacleRule());
    }

    @Test
    void withoutBlinkingObstacles_hasNoObstacleRule() {
        CustomLevel level = new CustomLevel(10, PoisonRule.NONE, false);

        assertEquals(ObstacleRule.NONE, level.getObstacleRule());
    }

    @Test
    void customLevel_hasNoWinNoSpeedStepAndHasWalls() {
        CustomLevel level = new CustomLevel(10, PoisonRule.NONE, false);

        assertEquals(0, level.getCoinsToWin());
        assertEquals(0.0, level.getSpeedStep());
        assertFalse(level.isNoBorder());
    }

    @Test
    void speedLimits_areAccepted() {
        assertEquals(CustomLevel.MIN_SPEED,
                new CustomLevel(CustomLevel.MIN_SPEED, PoisonRule.NONE, false).getSpeed());
        assertEquals(CustomLevel.MAX_SPEED,
                new CustomLevel(CustomLevel.MAX_SPEED, PoisonRule.NONE, false).getSpeed());
    }

    @Test
    void speedOutsideLimits_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> new CustomLevel(CustomLevel.MIN_SPEED - 1, PoisonRule.NONE, false));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomLevel(CustomLevel.MAX_SPEED + 1, PoisonRule.NONE, false));
    }

    @Test
    void nullPoisonRule_throwsException() {
        assertThrows(NullPointerException.class, () -> new CustomLevel(10, null, false));
    }

    @Test
    void name_isTheSameOnlyForTheSameSettings() {
        CustomLevel first = new CustomLevel(10, PoisonRule.NONE, false);
        CustomLevel same = new CustomLevel(10, PoisonRule.NONE, false);
        CustomLevel otherSpeed = new CustomLevel(11, PoisonRule.NONE, false);
        CustomLevel otherPoison = new CustomLevel(10, PoisonRule.ALWAYS, false);
        CustomLevel otherBlinking = new CustomLevel(10, PoisonRule.NONE, true);

        assertEquals(first.getName(), same.getName());
        assertNotEquals(first.getName(), otherSpeed.getName());
        assertNotEquals(first.getName(), otherPoison.getName());
        assertNotEquals(first.getName(), otherBlinking.getName());
    }

    @Test
    void powerUps_areOnByDefaultAndCanBeTurnedOff() {
        assertTrue(new CustomLevel(10, PoisonRule.NONE, false).hasPowerUps());
        assertTrue(new CustomLevel(10, PoisonRule.NONE, false, true).hasPowerUps());
        assertFalse(new CustomLevel(10, PoisonRule.NONE, false, false).hasPowerUps());
    }

    @Test
    void withoutPowerUps_poisonIsOffWhateverWasChosen() {
        CustomLevel level = new CustomLevel(10, PoisonRule.ALWAYS, false, false);

        assertEquals(PoisonRule.NONE, level.getPoisonRule());
    }

    @Test
    void withPowerUps_poisonRuleIsWhatThePlayerChose() {
        CustomLevel level = new CustomLevel(10, PoisonRule.WITH_OBSTACLES, false, true);

        assertEquals(PoisonRule.WITH_OBSTACLES, level.getPoisonRule());
    }

    @Test
    void name_changesWithPowerUps_butIgnoresThePoisonChoiceWhenTheyAreOff() {
        CustomLevel on = new CustomLevel(10, PoisonRule.NONE, false, true);
        CustomLevel off = new CustomLevel(10, PoisonRule.NONE, false, false);
        CustomLevel offOtherPoison = new CustomLevel(10, PoisonRule.ALWAYS, false, false);

        assertNotEquals(on.getName(), off.getName());
        assertEquals(off.getName(), offOtherPoison.getName());   // the same level, so the same high score
    }

    @Test
    void walls_areOnByDefaultAndCanBeTurnedIntoWrapping() {
        assertFalse(new CustomLevel(10, PoisonRule.NONE, false).isNoBorder());
        assertFalse(new CustomLevel(10, PoisonRule.NONE, false, true).isNoBorder());
        assertFalse(new CustomLevel(10, PoisonRule.NONE, false, true, false).isNoBorder());
        assertTrue(new CustomLevel(10, PoisonRule.NONE, false, true, true).isNoBorder());
    }

    @Test
    void name_changesWithWrapping() {
        CustomLevel walls = new CustomLevel(10, PoisonRule.NONE, false, true, false);
        CustomLevel wrap = new CustomLevel(10, PoisonRule.NONE, false, true, true);

        assertNotEquals(walls.getName(), wrap.getName());
    }
}