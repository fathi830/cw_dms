package com.comp2042.model.level;

/** The levels of the game. Each level has its own speed, border, goal and rules. */
public enum Difficulty implements LevelSettings {

    /** EASY = slow, no walls, no poison */
    EASY(7.0, true, 0.0, 15, PoisonRule.NONE, ObstacleRule.NONE),

    /** NORMAL = normal speed, walls (called Medium in the menu) */
    NORMAL(8.5, false, 0.0, 25, PoisonRule.WITH_OBSTACLES, ObstacleRule.NONE),

    /** HARD = fast, walls, poison at any time */
    HARD(13.0, false, 0.0, 35, PoisonRule.ALWAYS, ObstacleRule.NONE),

    /** EXTREME = very fast, speeds up, hidden moving obstacles */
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

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public boolean isNoBorder() {
        return noBorder;
    }

    @Override
    public double getSpeedStep() {
        return speedStep;
    }

    @Override
    public int getCoinsToWin() {
        return coinsToWin;
    }

    @Override
    public PoisonRule getPoisonRule() {
        return poisonRule;
    }

    @Override
    public ObstacleRule getObstacleRule() {
        return obstacleRule;
    }

    @Override
    public String getName() {
        return name();
    }

    @Override
    public boolean hasPowerUps() {
        return true;
    }
}