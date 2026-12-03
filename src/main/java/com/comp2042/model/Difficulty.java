package com.comp2042.model;

/** The levels of the game. Each level has its own speed, border rule, speed ramp and poison rule. */
public enum Difficulty {
    EASY(7.0, true, PoisonRule.NONE),
    NORMAL(8.5, false, PoisonRule.WITH_OBSTACLES),   // shown as "Medium" in the menu
    HARD(13.0, false, PoisonRule.ALWAYS);

    private final double speed;
    private final boolean noBorder;
    private final PoisonRule poisonRule;

    Difficulty(double speed, boolean noBorder, PoisonRule poisonRule) {
        this.speed = speed;
        this.noBorder = noBorder;
        this.poisonRule = poisonRule;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public PoisonRule getPoisonRule() {
        return poisonRule;
    }
}