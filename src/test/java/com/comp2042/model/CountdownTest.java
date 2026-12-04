package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountdownTest {

    @Test
    void newCountdown_startsAtGivenSecondsAndIsNotFinished() {
        Countdown countdown = new Countdown(3);

        assertEquals(3, countdown.getSecondsLeft());
        assertFalse(countdown.isFinished());
    }

    @Test
    void tick_countsDownAndFinishesAtZero() {
        Countdown countdown = new Countdown(3);

        countdown.tick();
        assertEquals(2, countdown.getSecondsLeft());
        countdown.tick();
        assertEquals(1, countdown.getSecondsLeft());
        assertFalse(countdown.isFinished());

        countdown.tick();
        assertEquals(0, countdown.getSecondsLeft());
        assertTrue(countdown.isFinished());
    }

    @Test
    void tick_afterFinished_staysAtZero() {
        Countdown countdown = new Countdown(1);

        for (int i = 0; i < 10; i++) {
            countdown.tick();
        }

        assertEquals(0, countdown.getSecondsLeft());
        assertTrue(countdown.isFinished());
    }

    @Test
    void restart_goesBackToStartNumber() {
        Countdown countdown = new Countdown(3);
        countdown.tick();
        countdown.tick();

        countdown.restart();

        assertEquals(3, countdown.getSecondsLeft());
        assertFalse(countdown.isFinished());
    }

    @Test
    void constructor_withZeroOrNegative_throwsException() {
        assertThrows(IllegalArgumentException.class, () -> new Countdown(0));
        assertThrows(IllegalArgumentException.class, () -> new Countdown(-2));
    }
}