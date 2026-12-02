package com.comp2042.model;

import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private static final int GRID_W = 10;
    private static final int GRID_H = 10;

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL);
    }

    @Test
    void normalDifficulty_setsExpectedDefaults() {
        assertEquals(GRID_W, game.getWidth());
        assertEquals(GRID_H, game.getHeight());
        assertEquals(0, game.getScorePoints());
        assertFalse(game.gameWon());
        assertFalse(game.isNoBorder());
        assertTrue(game.isPowerUp());
        assertEquals(8.5, game.getSpeed());
        assertEquals(20.0, game.getMultiplier());
        assertEquals(Color.web("feffe4"), game.getColor());
    }

    @Test
    void easyAndHardDifficulty_configureBordersAndSpeed() {
        Game easyGame = new Game(GRID_W, GRID_H, false, Difficulty.EASY);
        Game hardGame = new Game(GRID_W, GRID_H, true, Difficulty.HARD);

        assertTrue(easyGame.isNoBorder());
        assertEquals(8.5, easyGame.getSpeed());
        assertFalse(easyGame.isPowerUp());

        assertFalse(hardGame.isNoBorder());
        assertEquals(13.0, hardGame.getSpeed());
    }

    @Test
    void constructor_withNullDifficulty_throwsException() {
        assertThrows(NullPointerException.class,
                () -> new Game(GRID_W, GRID_H, true, null));
    }

    @Test
    void largeGridHeight_usesSmallerMultiplier() {
        Game tallGame = new Game(60, 60, false, Difficulty.NORMAL);
        assertEquals(10.0, tallGame.getMultiplier());
    }

    @Test
    void addPointsAndResetScore_updatesPointsAndNotifiesObserver() {
        AtomicInteger latestScore = new AtomicInteger(-1);
        game.addObserver(new GameObserver() {
            @Override
            public void onScoreChanged(int newScore) {
                latestScore.set(newScore);
            }

            @Override
            public void onGameWon(boolean won) {
            }

            @Override
            public void onGameOver(boolean isOver) {
            }
        });

        game.addPoints(15);
        assertEquals(15, game.getScorePoints());
        assertEquals(15, latestScore.get());

        game.resetScore();
        assertEquals(0, game.getScorePoints());
        assertEquals(0, latestScore.get());
    }

    @Test
    void gameWon_triggersWhenScoreReachesMaxScore() {
        int maxScore = GRID_W * GRID_H - 2;
        AtomicBoolean wonFlag = new AtomicBoolean(false);
        game.addObserver(new GameObserver() {
            @Override
            public void onScoreChanged(int newScore) {
            }

            @Override
            public void onGameWon(boolean won) {
                wonFlag.set(won);
            }

            @Override
            public void onGameOver(boolean isOver) {
            }
        });

        for (int i = 0; i < maxScore; i++) {
            game.incScore();
        }

        assertTrue(game.gameWon());
        assertTrue(wonFlag.get());
    }

    @Test
    void decMaxScore_preventsPrematureWinWhenObstaclesIncrease() {
        int maxScore = GRID_W * GRID_H - 2; // 98
        game.decMaxScore(4); // maxScore becomes 98 - (4 - 1) = 95

        for (int i = 0; i < maxScore - 4; i++) { // 94 increments (< 95)
            game.incScore();
        }
        assertFalse(game.gameWon());

        game.incScore(); // 95th increment reaches updated maxScore
        assertTrue(game.gameWon());
    }
}