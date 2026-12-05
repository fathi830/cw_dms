package com.comp2042.model.coins;

import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.SpeedControl;

import java.awt.*;
import java.util.Random;

/** A coin on the board. The base coin gives points. Other coins change this with their own rules. */
public class Coin {
    private static final Random RANDOM = new Random();

    private final Point pos;
    private final String imagePath;
    private final int points;

    /**
     * Creates a coin on a random free cell that is not on the snake or an obstacle.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacle to avoid
     * @param points the points the coin gives
     * @param imagePath the path of the image
     */
    public Coin(int x, int y, Snake snake, Obstacle obstacle, int points, String imagePath) {
        this.points = points;
        this.imagePath = imagePath;

        Point candidate;
        do {
            candidate = new Point(RANDOM.nextInt(x), RANDOM.nextInt(y));
        } while (snake.getHead().equals(candidate)
                || snake.getBody().contains(candidate)
                || obstacle.contains(candidate));
        this.pos = candidate;
    }

    /**
     * Creates a normal red coin worth 5 points.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param snake the snake to avoid
     * @param obstacle the obstacle to avoid
     */
    public Coin(int x, int y, Snake snake, Obstacle obstacle) {
        this(x, y, snake, obstacle, 5, "resources/views/res/redcoin.png");
    }

    /**
     * Applies the special effect of the coin.
     * The base coin has none.
     *
     * @param game the game
     * @param snake the snake
     * @param obstacle the obstacles
     * @param speedControl is told if the speed changes
     */
    public void applyEffect(Game game, Snake snake, Obstacle obstacle, SpeedControl speedControl) {
    }

    /** Called once for every game step while the coin is on the board. Normal coins do nothing. */
    public void tick() {
    }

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

    /**
     * Gives the points of the coin.
     *
     * @return the points
     */
    public int getPoints() {
        return points;
    }

    /**
     * Gives the image of the coin.
     *
     * @return the path of the image
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Gives the place of the coin.
     *
     * @return a copy of the cell
     */
    public Point getPos() {
        return new Point(pos);
    }
}