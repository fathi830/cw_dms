package com.comp2042.model;

/** Says if something is visible or hidden, for a repeating pattern of game steps. */
public class BlinkSchedule {
    private final int visibleTicks;
    private final int hiddenTicks;
    private int position = 0;

    /**
     * Creates a pattern of visible steps and hidden steps.
     *
     * @param visibleTicks how many steps it is visible
     * @param hiddenTicks  how many steps it is hidden (0 means it is always visible)
     */
    public BlinkSchedule(int visibleTicks, int hiddenTicks) {
        if (visibleTicks < 0 || hiddenTicks < 0) {
            throw new IllegalArgumentException("ticks cannot be negative");
        }
        this.visibleTicks = visibleTicks;
        this.hiddenTicks = hiddenTicks;
    }

    /** One game step has passed. */
    public void tick() {
        if (hiddenTicks == 0) {
            return;
        }
        position = (position + 1) % (visibleTicks + hiddenTicks);
    }

    /**
     * Tells if the thing is visible now.
     *
     * @return true if visible
     */
    public boolean isVisible() {
        return hiddenTicks == 0 || position < visibleTicks;
    }

    /** Goes back to the start of the pattern, which is the visible part. */
    public void restart() {
        position = 0;
    }
}