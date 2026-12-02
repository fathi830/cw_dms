package com.comp2042.model;

import com.comp2042.model.coins.Coin;
import java.util.Objects;
import java.awt.Point;
import java.util.ArrayList;

public class Snake {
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
        body.add(new Point(head));
        direction = dir;
        head.translate(dir.getDx(), dir.getDy());

        if (hasCrashed()) {
            head.translate(-dir.getDx(), -dir.getDy());
            dead = true;
        } else if (shouldWrapBorder()) {
            wrap(dir);
        }

        if (body.size() > 4 && hitSelf() && !body.get(0).equals(head)) {
            dead = true;
        }
    }

    private void wrap(Direction dir) {
        if (dir.getDx() != 0) {
            head.setLocation(dir.getDx() > 0 ? 0 : gx - 1, head.getY());
        } else {
            head.setLocation(head.getX(), dir.getDy() > 0 ? 0 : gy - 1);
        }
    }

    public boolean ateCoin(Coin coin) {
        if (!head.equals(coin.getPos())) {
            body.remove(0);
        }
        return head.equals(coin.getPos());
    }

    private boolean borderControl() {
        return head.getX() < 0 || head.getY() < 0 || head.getX() >= gx || head.getY() >= gy;
    }

    private boolean hasCrashed() {
        return (borderControl() && !ignoreBorders && !noBorder) || obstacle.getObstacles().contains(head);
    }

    private boolean shouldWrapBorder() {
        return borderControl() && (ignoreBorders || noBorder);
    }

    public boolean hitSelf() {
        return body.contains(head);
    }

    public ArrayList<Point> getBody() {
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