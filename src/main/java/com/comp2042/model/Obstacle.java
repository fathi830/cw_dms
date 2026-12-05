package com.comp2042.model;

import com.comp2042.model.coins.Coin;
import com.comp2042.model.level.ObstacleRule;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Keeps the obstacles on the grid. In some levels they blink and move. */
public class Obstacle {

    /** The maximum number of obstacles in one time */
    private static final int MAX_OBSTACLES = 50;

    /** The smallest distance between the head and a new obstacle. */
    public static final int SAFE_DISTANCE_FROM_HEAD = 5;

    private final List<Point> obstacles = new ArrayList<>();
    private final Random rnd = new Random();
    private final int x;
    private final int y;
    private final ObstacleRule rule;
    private final BlinkSchedule blink;
    private int ticksSinceMove = 0;
    private boolean revealed = false;

    /**
     * Creates obstacles that never blink or move.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     */
    public Obstacle(int x, int y) {
        this(x, y, ObstacleRule.NONE);
    }

    /**
     *  Creates obstacles with the behavior of a level.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param rule when obstacles blink and move
     *
     * @throws NullPointerException if rule is null
     */
    public Obstacle(int x, int y, ObstacleRule rule) {
        this.x = x;
        this.y = y;
        this.rule = Objects.requireNonNull(rule, "rule");
        this.blink = new BlinkSchedule(rule.getVisibleTicks(), rule.getHiddenTicks());
    }

    /**
     * Adds random obstacles. It is used by the silver coin.
     *
     * @param snake the snake to avoid
     * @param coin the coin to avoid
     * @param amount how many obstacles to add
     */
    public void newObstacles(Snake snake, Coin coin, int amount) {
        if (obstacles.size() > MAX_OBSTACLES) {
            return;
        }
        placeRandomly(snake, coin, amount, 0);
    }

    /**
     * Puts the obstacles that the level needs at the start, away from the snake.
     *
     * @param snake the snake to avoid
     * @param coin the coin to avoid
     */
    public void placeStartObstacles(Snake snake, Coin coin) {
        placeRandomly(snake, coin, rule.getStartAmount(), SAFE_DISTANCE_FROM_HEAD);
    }

    /**
     * Moves every obstacle to a new place, away from the snake. They are visible again at once.
     *
     * @param snake the snake to avoid
     * @param coin the coin to avoid
     */
    public void relocateAll(Snake snake, Coin coin) {
        int amount = obstacles.size();
        obstacles.clear();
        placeRandomly(snake, coin, amount, SAFE_DISTANCE_FROM_HEAD);
        blink.restart();
        ticksSinceMove = 0;
    }

    /**
     * Call once for every game step: it updates the blinking and moves the obstacles when it is time.
     *
     * @param snake the snake to avoid
     * @param coin the coin to avoid
     */
    public void tick(Snake snake, Coin coin) {
        blink.tick();
        if (rule.getMoveEveryTicks() > 0) {
            ticksSinceMove++;
            if (ticksSinceMove >= rule.getMoveEveryTicks()) {
                relocateAll(snake, coin);
            }
        }
    }

    /**
     * Hidden obstacles still block the snake.
     *
     * @return true if the obstacles should be drawn now
     */
    public boolean isVisible() {
        return revealed || blink.isVisible();
    }

    /** Shows all obstacles until the next reset. It is used when the game is over. */
    public void reveal() {
        revealed = true;
    }

    /**
     * Adds one obstacle. If the cell already has an obstacle, nothing happens.
     *
     * @param p the cell for the new obstacle
     * @throws IllegalArgumentException if the cell is outside the grid
     */
    public void add(Point p) {
        if (p.x < 0 || p.x >= x || p.y < 0 || p.y >= y) {
            throw new IllegalArgumentException("Obstacle is outside the grid: " + p);
        }
        if (!obstacles.contains(p)) {
            obstacles.add(new Point(p));
        }
    }

    /**
     * Tells if there is an obstacle on a cell.
     *
     * @param p the cell
     * @return true if there is one
     */
    public boolean contains(Point p) {
        return obstacles.contains(p);
    }

    /**
     * Tells if there are no obstacles.
     *
     * @return true if none
     */
    public boolean isEmpty() {
        return obstacles.isEmpty();
    }

    /**
     * Counts the obstacles.
     *
     * @return the number of obstacles
     */
    public int getCount() {
        return obstacles.size();
    }

    /**
     * Gives all obstacles.
     *
     * @return a COPY of the obstacles, so the caller cannot change the real list */
    public List<Point> getObstacles() {
        return new ArrayList<>(obstacles);
    }

    /**
     * Removes all obstacles and starts the blinking again.
     */
    public void reset() {
        obstacles.clear();
        blink.restart();
        ticksSinceMove = 0;
        revealed = false;
    }

    /**
     * [private]
     * Puts obstacles on random free cells.
     *
     * @param snake the snake to avoid
     * @param coin the coin to avoid
     * @param amount how many to place
     * @param safeDistance the smallest distance to the head
     */
    private void placeRandomly(Snake snake, Coin coin, int amount, int safeDistance) {
        for (int i = 0; i < amount; i++) {
            List<Point> freeCells = findFreeCells(snake, coin, safeDistance);
            if (freeCells.isEmpty()) {
                return;   // no space left
            }
            add(freeCells.get(rnd.nextInt(freeCells.size())));
        }
    }

    /** A free cell has no snake, coin or obstacle, and it is not too near the head. */
    private List<Point> findFreeCells(Snake snake, Coin coin, int safeDistance) {
        List<Point> freeCells = new ArrayList<>();
        Point head = snake.getHead();
        List<Point> body = snake.getBody();
        Point coinPos = coin.getPos();

        for (int cellX = 0; cellX < x; cellX++) {
            for (int cellY = 0; cellY < y; cellY++) {
                Point cell = new Point(cellX, cellY);
                int distance = Math.abs(cellX - head.x) + Math.abs(cellY - head.y);
                boolean taken = cell.equals(head)
                        || cell.equals(coinPos)
                        || body.contains(cell)
                        || obstacles.contains(cell);
                if (!taken && distance >= safeDistance) {
                    freeCells.add(cell);
                }
            }
        }
        return freeCells;
    }
}