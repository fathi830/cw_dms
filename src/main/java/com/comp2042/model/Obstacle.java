package com.comp2042.model;

import com.comp2042.model.coins.Coin;

import java.awt.*;
import java.util.ArrayList;
import java.util.Random;

public class Obstacle {
    private static final int MAX_OBSTACLES = 50;

    private final Random rnd = new Random();
    private ArrayList<Point> obstacles = new ArrayList<>();
    private int x;
    private int y;

    public Obstacle(int x, int y) {
       this.x = x;
       this.y = y;
    }

    public void newObstacles(Snake snake, Coin coin, int amount) {
        if (obstacles.size() > MAX_OBSTACLES) {
            return;
        }
        for (int i = 0; i < amount; i++) {
            ArrayList<Point> freeCells = findFreeCells(snake, coin);
            if (freeCells.isEmpty()) {
                return;   // no space left, stop instead of looping forever
            }
            Point chosen = freeCells.get(rnd.nextInt(freeCells.size()));
            obstacles.add(chosen);
        }
    }

    /** Returns every cell that has no snake, coin or obstacle on it. */
    private ArrayList<Point> findFreeCells(Snake snake, Coin coin) {
        ArrayList<Point> freeCells = new ArrayList<>();
        Point head = snake.getHead();
        ArrayList<Point> body = snake.getBody();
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

    public ArrayList<Point> getObstacles() {
        return obstacles;
    }

    public void reset() {
        obstacles.clear();
    }
}
