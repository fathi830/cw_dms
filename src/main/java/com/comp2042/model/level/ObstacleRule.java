package com.comp2042.model.level;

/** The obstacle settings of a level. */
public enum ObstacleRule {
    NONE(0, 0, 0, 0),            // no obstacles at the start, they never blink or move
    MEMORY(8, 6, 14, 150);       // 8 at the start, visible 6 steps, hidden 14 steps, move every 150 steps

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

    public int getStartAmount() {
        return startAmount;
    }

    public int getVisibleTicks() {
        return visibleTicks;
    }

    public int getHiddenTicks() {
        return hiddenTicks;
    }

    /** @return after how many steps the obstacles move, or 0 if they never move */
    public int getMoveEveryTicks() {
        return moveEveryTicks;
    }
}