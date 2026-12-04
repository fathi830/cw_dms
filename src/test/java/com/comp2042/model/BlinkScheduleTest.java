package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BlinkScheduleTest {

    @Test
    void schedule_isVisibleThenHiddenAndThenRepeats() {
        BlinkSchedule schedule = new BlinkSchedule(2, 3);
        boolean[] expected = {true, true, false, false, false, true, true, false, false, false};

        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], schedule.isVisible(), "step " + i);
            schedule.tick();
        }
    }

    @Test
    void schedule_withNoHiddenTime_isAlwaysVisible() {
        BlinkSchedule schedule = new BlinkSchedule(3, 0);

        for (int i = 0; i < 20; i++) {
            assertTrue(schedule.isVisible());
            schedule.tick();
        }
    }

    @Test
    void restart_goesBackToTheVisiblePart() {
        BlinkSchedule schedule = new BlinkSchedule(1, 4);
        schedule.tick();
        schedule.tick();
        assertFalse(schedule.isVisible());

        schedule.restart();

        assertTrue(schedule.isVisible());
    }

    @Test
    void constructor_withNegativeTicks_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new BlinkSchedule(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new BlinkSchedule(5, -1));
    }
}