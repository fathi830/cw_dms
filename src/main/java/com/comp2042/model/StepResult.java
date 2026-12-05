package com.comp2042.model;

/** What happened in one game step. */
public enum StepResult {
    IDLE,         // nothing happened, because the game was already over
    MOVED,        // the snake moved to an empty cell
    ATE_COIN,     // the snake ate a good coin
    ATE_POISON,   // the snake ate poison
    WON,          // the snake ate the last coin, so the player won
    DIED          // the snake hit a wall, an obstacle or itself
}