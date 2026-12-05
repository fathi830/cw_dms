package com.comp2042.model.level;

/** Tells when poison coins may appear on the board. */
public enum PoisonRule {

    /** no obstacles at the start, they never blink or move */
    NONE,

    /** Poison may appear only when obstacles exist. */
    WITH_OBSTACLES,

    /** Poison may appear at any time. */
    ALWAYS;

    /**
     * Tells if poison may appear now.
     *
     * @param obstaclesExist true if there is at least one obstacle on the board
     * @return true if the rule allows poison
     */
    public boolean allows(boolean obstaclesExist) {
        if (this == NONE) {
            return false;
        }
        if (this == WITH_OBSTACLES) {
            return obstaclesExist;
        }
        return true;   // ALWAYS
    }
}