package com.comp2042.controller;

public enum Direction {
    UP(0, -1, 0),
    DOWN(0, 1, 180),
    LEFT(-1, 0, 270),
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int angle;

    Direction(int dx, int dy, int angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    public int getDx() { return dx; }
    public int getDy() { return dy; }
    public int getAngle() { return angle; }

    public boolean isOpposite(Direction other) {
        return other != null && dx + other.dx == 0 && dy + other.dy == 0;
    }

    public static Direction fromDelta(int dx, int dy) {
        for (Direction d : values()) {
            if (d.dx == dx && d.dy == dy) return d;
        }
        return null;
    }
}