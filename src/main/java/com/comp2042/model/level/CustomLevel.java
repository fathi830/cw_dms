package com.comp2042.model.level;

import java.util.Objects;

/** A level where the player chooses the settings. It has no win goal. */
public class CustomLevel implements LevelSettings {
    /** The slowest speed the player can choose. */
    public static final int MIN_SPEED = 4;

    /** The fastest speed the player can choose. */
    public static final int MAX_SPEED = 25;

    private final double speed;
    private final PoisonRule poisonRule;
    private final boolean blinkingObstacles;
    private final boolean powerUps;
    private final boolean noBorder;


    /**
     * Creates a level with power-ups on and walls on.
     *
     * @param speed             steps per second, from MIN_SPEED to MAX_SPEED
     * @param poisonRule        when poison may appear
     * @param blinkingObstacles true for hidden, blinking and moving obstacles
     */
    public CustomLevel(double speed, PoisonRule poisonRule, boolean blinkingObstacles) {
        this(speed, poisonRule, blinkingObstacles, true);
    }

    /**
     * Creates a level with walls on.
     *
     * @param speed             steps per second, from MIN_SPEED to MAX_SPEED
     * @param poisonRule        when poison may appear (ignored if power-ups are off)
     * @param blinkingObstacles true for hidden, blinking and moving obstacles
     * @param powerUps          true if special coins can appear, false for red coins only
     */
    public CustomLevel(double speed, PoisonRule poisonRule, boolean blinkingObstacles, boolean powerUps) {
        this(speed, poisonRule, blinkingObstacles, powerUps, false);
    }

    /**
     * Creates a level with the chosen settings.
     *
     * @param speed             steps per second, from MIN_SPEED to MAX_SPEED
     * @param poisonRule        when poison may appear (ignored if power-ups are off)
     * @param blinkingObstacles true for hidden, blinking and moving obstacles
     * @param powerUps          true if special coins can appear, false for red coins only
     * @param noBorder          true if the snake goes through the walls and comes out on the other side
     * @throws IllegalArgumentException if the speed is outside the allowed range
     */
    public CustomLevel(double speed, PoisonRule poisonRule, boolean blinkingObstacles,
                       boolean powerUps, boolean noBorder) {
        if (speed < MIN_SPEED || speed > MAX_SPEED) {
            throw new IllegalArgumentException(
                    "speed must be from " + MIN_SPEED + " to " + MAX_SPEED + " but was " + speed);
        }
        this.speed = speed;
        this.poisonRule = Objects.requireNonNull(poisonRule, "poisonRule");
        this.blinkingObstacles = blinkingObstacles;
        this.powerUps = powerUps;
        this.noBorder = noBorder;
    }

    @Override
    public String getName() {
        return "CUSTOM speed=" + speed + " power-ups=" + powerUps
                + " poison=" + getPoisonRule() + " blinking=" + blinkingObstacles
                + " wrap=" + noBorder;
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
        return 0.0;
    }

    @Override
    public int getCoinsToWin() {
        return 0;          // 0 means: no win, the game goes on until the snake dies
    }

    @Override
    public PoisonRule getPoisonRule() {
        if (!powerUps) {
            return PoisonRule.NONE;      // no special coins, so no poison either
        }
        return poisonRule;
    }

    @Override
    public ObstacleRule getObstacleRule() {
        if (blinkingObstacles) {
            return ObstacleRule.MEMORY;
        }
        return ObstacleRule.NONE;
    }

    @Override
    public boolean hasPowerUps() {
        return powerUps;
    }
}