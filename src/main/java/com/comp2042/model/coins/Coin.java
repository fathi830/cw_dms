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

    /** Default coin has no special effect */
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {}

    /** Called once for every game step while the coin is on the board. Normal coins do nothing. */
    public void tick() {}

    /**
     * Tells if the coin should disappear.
     *
     * @return true if the coin is too old. Normal coins never expire.
     */
    public boolean isExpired() {
        return false;
    }

    /**
     * Tells if the coin should be drawn now.
     *
     * @return true if visible. Most coins are always visible.
     */
    public boolean isVisible() {
        return true;
    }

    /**
     * Tells if eating this coin is bad for the player.
     *
     * @return true for bad coins. Most coins are not harmful.
     */
    public boolean isHarmful() {
        return false;
    }

    /**
     * Tells how many coins this coin counts as for the win goal.
     *
     * @return 1 for most coins
     */
    public int getCoinCount() {
        return 1;
    }

    public int getPoints() {
        return points;
    }
    public String getImagePath() { return imagePath; }
    public Point getPos() {
        return new Point(pos);
    }
}
