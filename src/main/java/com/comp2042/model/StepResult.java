package com.comp2042.model;

/** What happened in one game step. */
public enum StepResult {
    /** nothing happened, because the game was already over */
    IDLE,

    /** the snake moved to an empty cell */
    MOVED,

    /** the snake ate a good coin */
    ATE_COIN,

    /** the snake ate poison */
    ATE_POISON,

    /** the snake ate the last coin, so the player won */
    WON,

    /** the snake hit a wall, an obstacle or itself */
    DIED
}