package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

import java.awt.*;
import java.util.Random;

public class Coin {
    private static final Random RANDOM = new Random();

    private Point pos;
    protected String imagePath;
    private int points;

    public Coin(int x, int y, Snake snake, Obstacle obstacle, int points, String imagePath) {
        this.points = points;
        this.imagePath = imagePath;

        do {
            int tx = RANDOM.nextInt(x);
            int ty = RANDOM.nextInt(y);
            pos = new Point(tx, ty);
        } while (snake.getHead().equals(pos) || snake.getBody().contains(pos) || obstacle.getObstacles().contains(pos));
    }

    public Coin(int x, int y, Snake snake, Obstacle obstacle) {
        this(x, y, snake, obstacle, 5, "resources/views/res/redcoin.png");
    }

    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
        // Default coin has no special effect
    }

    public int getPoints() {
        return points;
    }
    public String getImagePath() { return imagePath; }
    public Point getPos() {
        return new Point(pos);
    }
}
