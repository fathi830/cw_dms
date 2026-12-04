package com.comp2042.model;

/** The levels of the game. Each level has its own speed, border rule, speed ramp and poison rule. */
public enum Difficulty {
    EASY(7.0, true, 15, PoisonRule.NONE),
    NORMAL(8.5, false, 25, PoisonRule.WITH_OBSTACLES),   // shown as "Medium" in the menu
    HARD(13.0, false, 35, PoisonRule.ALWAYS);

    private final double speed;
    private final boolean noBorder;
    private final int coinsToWin;
    private final PoisonRule poisonRule;

    Difficulty(double speed, boolean noBorder, int coinsToWin, PoisonRule poisonRule) {
        this.speed = speed;
        this.noBorder = noBorder;
        this.coinsToWin = coinsToWin;
        this.poisonRule = poisonRule;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public int getCoinsToWin() {
        return coinsToWin;
    }

    public PoisonRule getPoisonRule() {
        return poisonRule;
    }
}