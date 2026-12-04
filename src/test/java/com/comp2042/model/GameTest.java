package com.comp2042.model;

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
    }

    @Test
    void easyAndHardDifficulty_configureBordersAndSpeed() {
        Game easyGame = new Game(GRID_W, GRID_H, false, Difficulty.EASY);
        Game hardGame = new Game(GRID_W, GRID_H, true, Difficulty.HARD);

        assertTrue(easyGame.isNoBorder());
        assertEquals(7.0, easyGame.getSpeed());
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

            @Override
            public void onCoinsEatenChanged(int coinsEaten) {

            }

            @Override
            public void onHighScoreChanged(int highScore) {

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
        int goal = Difficulty.NORMAL.getCoinsToWin();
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

            @Override
            public void onCoinsEatenChanged(int coinsEaten) {

            }

            @Override
            public void onHighScoreChanged(int highScore) {

            }
        });

        for (int i = 0; i < goal; i++) {
            game.incCoinsEaten();
        }

        assertTrue(game.gameWon());
        assertTrue(wonFlag.get());
    }

    @Test
    void addPoints_withNegativeAmount_neverGoesBelowZero() {
        game.addPoints(5);

        game.addPoints(-10);

        assertEquals(0, game.getScorePoints());
    }

    @Test
    void getPoisonRule_comesFromTheLevel() {
        Game hardGame = new Game(GRID_W, GRID_H, true, Difficulty.HARD);

        assertEquals(PoisonRule.ALWAYS, hardGame.getPoisonRule());
        assertEquals(PoisonRule.WITH_OBSTACLES, game.getPoisonRule());   // setUp uses NORMAL
    }

    @Test
    void gameWon_onlyWhenCoinsEatenReachTheGoal() {
        int goal = Difficulty.NORMAL.getCoinsToWin();     // setUp uses NORMAL
        for (int i = 0; i < goal - 1; i++) {
            game.incCoinsEaten();
        }
        assertFalse(game.gameWon());

        game.incCoinsEaten();
        assertTrue(game.gameWon());
    }

    @Test
    void gameWon_doesNotDependOnPoints() {
        game.addPoints(100000);

        assertFalse(game.gameWon());
    }

    @Test
    void resetScore_clearsCoinsEatenAndWin() {
        for (int i = 0; i < game.getCoinsToWin(); i++) {
            game.incCoinsEaten();
        }
        assertTrue(game.gameWon());

        game.resetScore();

        assertEquals(0, game.getCoinsEaten());
        assertFalse(game.gameWon());
    }

    @Test
    void highScore_growsWithPointsAndSurvivesReset() {
        game.addPoints(15);
        assertEquals(15, game.getHighScore());

        game.resetScore();

        assertEquals(0, game.getScorePoints());
        assertEquals(15, game.getHighScore());
    }

    @Test
    void highScore_doesNotGoDownWhenPointsDrop() {
        game.addPoints(30);

        game.addPoints(-10);

        assertEquals(20, game.getScorePoints());
        assertEquals(30, game.getHighScore());
    }

    @Test
    void highScore_isSharedBetweenGamesOfTheSameLevelOnly() {
        HighScore shared = new HighScore();
        Game first = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL, shared);
        first.addPoints(40);

        Game second = new Game(GRID_W, GRID_H, true, Difficulty.NORMAL, shared);
        Game hardGame = new Game(GRID_W, GRID_H, true, Difficulty.HARD, shared);

        assertEquals(40, second.getHighScore());
        assertEquals(0, hardGame.getHighScore());
    }

    @Test
    void incCoinsEaten_notifiesObserver() {
        AtomicInteger latestCoins = new AtomicInteger(-1);
        game.addObserver(new GameObserver() {
            @Override public void onScoreChanged(int newScore) { }
            @Override public void onGameWon(boolean won) { }
            @Override public void onGameOver(boolean isOver) { }
            @Override public void onHighScoreChanged(int highScore) { }
            @Override
            public void onCoinsEatenChanged(int coinsEaten) {
                latestCoins.set(coinsEaten);
            }
        });

        game.incCoinsEaten();
        game.incCoinsEaten();

        assertEquals(2, latestCoins.get());
    }
}