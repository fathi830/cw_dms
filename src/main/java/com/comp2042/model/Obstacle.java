package com.comp2042.model;

import com.comp2042.model.coins.Coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Obstacle {
    private static final int MAX_OBSTACLES = 50;

    private final List<Point> obstacles = new ArrayList<>();
    private final Random rnd = new Random();
    private final int x;
    private final int y;

    public Obstacle(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void newObstacles(Snake snake, Coin coin, int amount) {
        if (obstacles.size() > MAX_OBSTACLES) {
            return;
        }
        for (int i = 0; i < amount; i++) {
            List<Point> freeCells = findFreeCells(snake, coin);
            if (freeCells.isEmpty()) {
                return;   // no space left
            }
            add(freeCells.get(rnd.nextInt(freeCells.size())));
        }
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

    /** @return true if there is an obstacle on this cell */
    public boolean contains(Point p) {
        return obstacles.contains(p);
    }

    /** @return true if there are no obstacles */
    public boolean isEmpty() {
        return obstacles.isEmpty();
    }

    /** @return how many obstacles there are */
    public int getCount() {
        return obstacles.size();
    }

    /** @return a COPY of the obstacles, so the caller cannot change the real list */
    public List<Point> getObstacles() {
        return new ArrayList<>(obstacles);
    }

    public void reset() {
        obstacles.clear();
    }

    private List<Point> findFreeCells(Snake snake, Coin coin) {
        List<Point> freeCells = new ArrayList<>();
        Point head = snake.getHead();
        List<Point> body = snake.getBody();
        Point coinPos = coin.getPos();

        for (int cellX = 0; cellX < x; cellX++) {
            for (int cellY = 0; cellY < y; cellY++) {
                Point cell = new Point(cellX, cellY);
                boolean taken = cell.equals(head)
                        || cell.equals(coinPos)
                        || body.contains(cell)
                        || obstacles.contains(cell);
                if (!taken) {
                    freeCells.add(cell);
                }
            }
        }
        return freeCells;
    }
}