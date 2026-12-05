package com.comp2042.model;

import com.comp2042.model.coins.Coin;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    public Snake(int x, int y, boolean noBorder, Obstacle obstacle) {
        this.obstacle = obstacle;
        this.noBorder = noBorder;
        this.head.setLocation(x / 2, y / 2);
        this.body.add(new Point(x / 2 + 1, y / 2));
        this.gx = x;
        this.gy = y;
    }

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

    private void crash(Point previous) {
        head.setLocation(previous);   // go back to the old cell
        body.remove(body.size() - 1);               // the snake did not move, so remove the piece that move() added
        dead = true;
    }

    private void wrap(Direction dir) {
        if (dir.getDx() != 0) {
            head.setLocation(dir.getDx() > 0 ? 0 : gx - 1, head.getY());
        } else {
            head.setLocation(head.getX(), dir.getDy() > 0 ? 0 : gy - 1);
        }
    }

    /**
     * Removes pieces from the tail. The snake always keeps at least one body piece.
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

    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    public boolean hitSelf() {
        return body.contains(head);
    }

    public List<Point> getBody() {
        return new ArrayList<>(body);
    }

    public Point getHead() {
        return new Point(head);
    }

    public boolean isDead() {
        return dead;
    }

    public void ignoreBorders(boolean ign) {
        ignoreBorders = ign;
    }

    public Direction getDirection() {
        return direction;
    }
}