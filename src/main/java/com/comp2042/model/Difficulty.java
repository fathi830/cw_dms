package com.comp2042.model;

/** The levels of the game. Each level has its own speed, border, goal and rules. */
public enum Difficulty implements LevelSettings {
    EASY(7.0, true, 0.0, 15, PoisonRule.NONE, ObstacleRule.NONE),
    NORMAL(8.5, false, 0.0, 25, PoisonRule.WITH_OBSTACLES, ObstacleRule.NONE),   // "Medium" in the menu
    HARD(13.0, false, 0.0, 35, PoisonRule.ALWAYS, ObstacleRule.NONE),
    EXTREME(16.0, false, 0.75, 40, PoisonRule.ALWAYS, ObstacleRule.MEMORY);

    private final double speed;
    private final boolean noBorder;
    private final double speedStep;      // extra speed after every few coins
    private final int coinsToWin;
    private final PoisonRule poisonRule;
    private final ObstacleRule obstacleRule;

    Difficulty(double speed, boolean noBorder, double speedStep, int coinsToWin,
               PoisonRule poisonRule, ObstacleRule obstacleRule) {
        this.speed = speed;
        this.noBorder = noBorder;
        this.speedStep = speedStep;
        this.coinsToWin = coinsToWin;
        this.poisonRule = poisonRule;
        this.obstacleRule = obstacleRule;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isNoBorder() {
        return noBorder;
    }

    public double getSpeedStep() {
        return speedStep;
    }

    public int getCoinsToWin() {
        return coinsToWin;
    }

    public PoisonRule getPoisonRule() {
        return poisonRule;
    }

    public ObstacleRule getObstacleRule() {
        return obstacleRule;
    }

    public String getName() {
        return name();
    }
}