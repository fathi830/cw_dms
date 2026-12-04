package com.comp2042.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreTest {

    @Test
    void newLevel_startsAtZero() {
        assertEquals(0, new HighScore().get(Difficulty.HARD));
    }

    @Test
    void submit_higherScore_isRecordAndIsKept() {
        HighScore highScore = new HighScore();

        assertTrue(highScore.submit(Difficulty.NORMAL, 30));

        assertEquals(30, highScore.get(Difficulty.NORMAL));
    }

    @Test
    void submit_lowerOrEqualScore_isNotRecord() {
        HighScore highScore = new HighScore();
        highScore.submit(Difficulty.NORMAL, 30);

        assertFalse(highScore.submit(Difficulty.NORMAL, 20));
        assertFalse(highScore.submit(Difficulty.NORMAL, 30));

        assertEquals(30, highScore.get(Difficulty.NORMAL));
    }

    @Test
    void submit_zeroScore_isNeverRecord() {
        assertFalse(new HighScore().submit(Difficulty.EASY, 0));
    }

    @Test
    void levels_haveSeparateRecords() {
        HighScore highScore = new HighScore();
        highScore.submit(Difficulty.EASY, 50);

        assertEquals(0, highScore.get(Difficulty.HARD));
    }
}