package com.comp2042.model;

/**
 * The four directions of the snake.
 * Each one knows its step on the grid and the angle of the images.
 */
public enum Direction {
    /** go up */
    UP(0, -1, 0),

    /** go down */
    DOWN(0, 1, 180),

    /** go left */
    LEFT(-1, 0, 270),

    /** go right */
    RIGHT(1, 0, 90);

    private final int dx;
    private final int dy;
    private final int angle;

    Direction(int dx, int dy, int angle) {
        this.dx = dx;
        this.dy = dy;
        this.angle = angle;
    }

    /**
     * Gives the step on the x-axis.
     *
     * @return -1, 0 or 1
     */
    public int getDx() { return dx; }

    /**
     * Gives the step on the y-axis.
     *
     * @return -1, 0 or 1
     */
    public int getDy() { return dy; }

    /**
     * Gives the rotation of the images.
     *
     * @return the angle in degrees
     */
    public int getAngle() { return angle; }

    /**
     * Tells if two directions are opposite.
     *
     * @param other the direction to compare
     * @return true if opposite, false if not or if other is null
     */
    public boolean isOpposite(Direction other) {
        return other != null && dx + other.dx == 0 && dy + other.dy == 0;
    }

    /**
     * Finds the direction of a step.
     *
     * @param dx the step on the x-axis
     * @param dy the step on the y-axis
     * @return the direction, or null if there is none
     */
    public static Direction fromDelta(int dx, int dy) {
        for (Direction d : values()) {
            if (d.dx == dx && d.dy == dy) return d;
        }
        return null;
    }
}