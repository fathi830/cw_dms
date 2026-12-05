package com.comp2042.model.level;

/** The obstacle settings of a level. */
public enum ObstacleRule {

    /** NONE = no obstacles at the start, they never blink or move */
    NONE(0, 0, 0, 0),

    /** MEMORY = obstacles at the start that blink and move */
    MEMORY(8, 6, 14, 150);

    private final int startAmount;
    private final int visibleTicks;
    private final int hiddenTicks;
    private final int moveEveryTicks;

    ObstacleRule(int startAmount, int visibleTicks, int hiddenTicks, int moveEveryTicks) {
        this.startAmount = startAmount;
        this.visibleTicks = visibleTicks;
        this.hiddenTicks = hiddenTicks;
        this.moveEveryTicks = moveEveryTicks;
    }

    /**
     * Gives the obstacles at the start.
     *
     * @return how many obstacles at start
     */
    public int getStartAmount() {
        return startAmount;
    }

    /**
     * Gives the visible time.
     *
     * @return the steps the obstacles are visible
     */
    public int getVisibleTicks() {
        return visibleTicks;
    }

    /**
     * Gives the hidden time.
     *
     * @return the steps the obstacles are hidden, 0 if they never hide
     */
    public int getHiddenTicks() {
        return hiddenTicks;
    }

    /**
     * Gives the number of steps between two moves of the obstacles.
     *
     * @return after how many steps the obstacles move, or 0 if they never move
     */
    public int getMoveEveryTicks() {
        return moveEveryTicks;
    }
}