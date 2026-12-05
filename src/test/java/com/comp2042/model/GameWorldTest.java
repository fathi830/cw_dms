package com.comp2042.model;

import com.comp2042.model.coins.Coin;
import com.comp2042.model.coins.PoisonCoin;
import com.comp2042.model.coins.PoisonField;
import com.comp2042.model.level.CustomLevel;
import com.comp2042.model.level.Difficulty;
import com.comp2042.model.level.PoisonRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.*;

class GameWorldTest {

    private static final int SIZE = 20;
    private static final SpeedControl IGNORE_SPEED = speed -> { };

    private Game game;
    private Obstacle obstacle;
    private Snake snake;

    @BeforeEach
    void setUp() {
        game = new Game(SIZE, SIZE, false, Difficulty.NORMAL);   // power-ups off: new coins are normal coins
        obstacle = new Obstacle(SIZE, SIZE);
        snake = new Snake(SIZE, SIZE, false, obstacle);
    }

    @Test
    void step_onEmptyCell_movesTheSnakeAndKeepsItsLength() {
        GameWorld world = worldWith(coinAt(0, 0));
        Point headBefore = snake.getHead();
        int lengthBefore = snake.getBody().size();

        StepResult result = world.step(Direction.LEFT, IGNORE_SPEED);

        assertEquals(StepResult.MOVED, result);
        assertEquals(new Point(headBefore.x - 1, headBefore.y), snake.getHead());
        assertEquals(lengthBefore, snake.getBody().size());
    }

    @Test
    void step_ontoCoin_growsTheSnakeAddsPointsAndPlacesANewCoin() {
        Coin first = coinAt(SIZE / 2 - 1, SIZE / 2);       // one cell in front of the head
        GameWorld world = worldWith(first);
        int lengthBefore = snake.getBody().size();

        StepResult result = world.step(Direction.LEFT, IGNORE_SPEED);

        assertEquals(StepResult.ATE_COIN, result);
        assertEquals(lengthBefore + 1, snake.getBody().size());
        assertEquals(1, game.getCoinsEaten());
        assertEquals(5, game.getScorePoints());
        assertNotSame(first, world.getCoin());
    }

    @Test
    void step_ontoPoisonCoin_returnsAtePoisonAndDoesNotCountACoin() {
        Coin poison = new PoisonCoin(SIZE, SIZE, snake, obstacle) {
            @Override
            public Point getPos() {
                return new Point(SIZE / 2 - 1, SIZE / 2);
            }
        };
        GameWorld world = worldWith(poison);
        game.addPoints(30);

        StepResult result = world.step(Direction.LEFT, IGNORE_SPEED);

        assertEquals(StepResult.ATE_POISON, result);
        assertEquals(0, game.getCoinsEaten());
        assertEquals(20, game.getScorePoints());
    }

    @Test
    void step_ontoTheLastCoin_returnsWon() {
        GameWorld world = worldWith(coinAt(SIZE / 2 - 1, SIZE / 2));
        game.addCoinsEaten(game.getCoinsToWin() - 1);

        StepResult result = world.step(Direction.LEFT, IGNORE_SPEED);

        assertEquals(StepResult.WON, result);
        assertTrue(game.gameWon());
        assertTrue(world.isFinished());
    }

    @Test
    void step_intoTheWall_returnsDiedAndTellsObservers() {
        GameWorld world = worldWith(coinAt(SIZE - 1, SIZE - 1));
        RecordingObserver observer = new RecordingObserver();
        game.addObserver(observer);
        int stepsToWall = snake.getHead().x;                  // save the number before the loop
        for (int i = 0; i < stepsToWall; i++) {
            assertEquals(StepResult.MOVED, world.step(Direction.LEFT, IGNORE_SPEED));
        }

        StepResult result = world.step(Direction.LEFT, IGNORE_SPEED);

        assertEquals(StepResult.DIED, result);
        assertTrue(world.isFinished());
        assertTrue(game.isGameOver());
        assertTrue(observer.gameOver);
    }

    @Test
    void step_afterTheGameIsOver_doesNothing() {
        GameWorld world = worldWith(coinAt(SIZE - 1, SIZE - 1));
        while (!world.isFinished()) {
            world.step(Direction.LEFT, IGNORE_SPEED);         // walks into the wall
        }
        Point headAfterDeath = snake.getHead();

        StepResult result = world.step(Direction.LEFT, IGNORE_SPEED);

        assertEquals(StepResult.IDLE, result);
        assertEquals(headAfterDeath, snake.getHead());
    }

    @Test
    void reset_putsEverythingBackToTheStart() {
        GameWorld world = new GameWorld(game);
        game.addPoints(40);
        game.addCoinsEaten(3);

        world.reset();

        assertEquals(0, game.getScorePoints());
        assertEquals(0, game.getCoinsEaten());
        assertEquals(new Point(SIZE / 2, SIZE / 2), world.getSnake().getHead());
        assertEquals(1, world.getSnake().getBody().size());
        assertTrue(world.getPoisonField().getCoins().isEmpty());
    }

    @Test
    void reset_afterDeath_makesTheGameAliveAgain() {
        GameWorld world = new GameWorld(game);
        for (int i = 0; i < 50 && !world.isFinished(); i++) {
            world.step(Direction.LEFT, IGNORE_SPEED);         // the wall ends the game
        }
        assertTrue(world.isFinished());

        world.reset();

        assertFalse(world.isFinished());
        assertFalse(game.isGameOver());
    }

    @Test
    void constructor_withNullGame_throwsException() {
        assertThrows(NullPointerException.class, () -> new GameWorld(null));
    }

    private GameWorld worldWith(Coin coin) {
        PoisonField poison = new PoisonField(SIZE, SIZE, PoisonRule.NONE);
        return new GameWorld(game, snake, coin, obstacle, poison);
    }

    private Coin coinAt(int x, int y) {
        return new Coin(SIZE, SIZE, snake, obstacle) {
            @Override
            public Point getPos() {
                return new Point(x, y);
            }
        };
    }

    @Test
    void customLevelWithWrapping_snakeCrossesTheWallAndStaysAlive() {
        CustomLevel wrapLevel = new CustomLevel(10, PoisonRule.NONE, false, false, true);
        Game wrapGame = new Game(SIZE, SIZE, false, wrapLevel);
        GameWorld world = new GameWorld(wrapGame);

        for (int i = 0; i < 3 * SIZE; i++) {         // three times across the board
            world.step(Direction.LEFT, IGNORE_SPEED);
        }

        assertFalse(world.isFinished());             // with walls, the snake would have died
    }
}