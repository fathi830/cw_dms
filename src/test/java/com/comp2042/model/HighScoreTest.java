package com.comp2042.model;

import com.comp2042.model.level.CustomLevel;
import com.comp2042.model.level.Difficulty;
import com.comp2042.model.level.PoisonRule;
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

    @Test
    void customLevels_haveOneRecordForEachSetting() {
        HighScore highScore = new HighScore();
        CustomLevel slow = new CustomLevel(6, PoisonRule.NONE, false);
        CustomLevel slowAgain = new CustomLevel(6, PoisonRule.NONE, false);
        CustomLevel fast = new CustomLevel(20, PoisonRule.NONE, false);

        highScore.submit(slow, 40);

        assertEquals(40, highScore.get(slowAgain));
        assertEquals(0, highScore.get(fast));
        assertEquals(0, highScore.get(Difficulty.EASY));
    }
}