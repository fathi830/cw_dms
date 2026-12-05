package com.comp2042.model;

import com.comp2042.model.coins.Coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** The snake: a head, a body and a direction. It dies if it hits a wall, an obstacle or itself. */
public class Snake {
    private static final int MIN_BODY_FOR_SELF_HIT = 4;
    private static final int MIN_BODY_LENGTH = 1;

    private boolean dead = false;
    private final Point head = new Point();
    private final ArrayList<Point> body = new ArrayList<>();
    private final int gx;
    private final int gy;
    private boolean ignoreBorders = false;
    private final boolean noBorder;
    private final Obstacle obstacle;
    private Direction direction = Direction.LEFT;

    /**
     * Creates a snake in the middle of the grid, facing left, with one body piece.
     *
     * @param x the width of the grid
     * @param y the height of the grid
     * @param noBorder true if the snake goes through the walls
     * @param obstacle the obstacles the snake can hit
     */
    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

    /**
     * Moves the snake one cell.
     * The old head becomes a body piece.
     * The snake dies if it hits a wall, an obstacle or itself.
     *
     * @param dir where the snake goes
     * @throws NullPointerException if dir is null
     */
    public void move(Direction dir) {
        Objects.requireNonNull(dir, "dir");
        Point previous = new Point(head);      // remember where we were
        body.add(new Point(head));
        direction = dir;
        head.translate(dir.getDx(), dir.getDy());

        if (borderControl()) {
            if (ignoreBorders || noBorder) {
                wrap(dir);
            } else {
                crash(previous);
            }
        }

        // check the obstacle AFTER the wrap, so the new cell is checked too
        if (!dead && obstacle.contains(head)) {
            crash(previous);
        }

        if (body.size() > MIN_BODY_FOR_SELF_HIT && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    /**
     * [private]
     * Puts the head back on its old cell, removes the piece that move added, and marks the snake dead.
     *
     * @param previous the cell before the move
     */
    private void crash(Point previous) {
        head.setLocation(previous);   // go back to the old cell
        body.remove(body.size() - 1);               // the snake did not move, so remove the piece that move() added
        dead = true;
    }

    /**
     * [private]
     * Moves the head to the other side of the grid.
     *
     * @param dir the direction of the move
     */
    private void wrap(Direction dir) {
        if (dir.getDx() != 0) {
            head.setLocation(dir.getDx() > 0 ? 0 : gx - 1, head.getY());
        } else {
            head.setLocation(head.getX(), dir.getDy() > 0 ? 0 : gy - 1);
        }
    }

    /**
     * Removes pieces from the tail.
     * The snake always keeps at least one body piece.
     *
     * @param amount how many pieces to remove (zero or less changes nothing)
     */
    public void shrink(int amount) {
        int toRemove = Math.min(amount, body.size() - MIN_BODY_LENGTH);
        for (int i = 0; i < toRemove; i++) {
            body.remove(0);
        }
    }

    /**
     * Checks if the head is on the coin. This does not change the snake.
     *
     * @param coin the coin to check
     * @return true if the head is on the same cell as the coin
     */
    public boolean isOnCoin(Coin coin) {
        return head.equals(coin.getPos());
    }

    /** Removes the oldest body segment (the tail). Call it after a move when the snake did not eat. */
    public void removeTail() {
        body.remove(0);
    }

    /**
     * [private]
     * Tells if the head is outside the grid.
     *
     * @return true if outside
     */
    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    /**
     * Tells if the head is on a body piece.
     *
     * @return true if the snake hit itself
     */
    public boolean hitSelf() {
        return body.contains(head);
    }

    /**
     * Gives the body pieces, from the tail to the neck.
     *
     * @return a copy of the body
     */
    public List<Point> getBody() {
        return new ArrayList<>(body);
    }

    /**
     * Gives the place of the head.
     *
     * @return a copy of the head cell
     */
    public Point getHead() {
        return new Point(head);
    }

    /**
     * Tells if the snake died.
     *
     * @return true if dead
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Lets the snake go through the walls (a blue coin does this).
     *
     * @param ign true to go through the walls, false to stop
     */
    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    /**
     * Gives the direction of the last move.
     *
     * @return the direction
     */
    public Direction getDirection() {
        return direction;
    }
}