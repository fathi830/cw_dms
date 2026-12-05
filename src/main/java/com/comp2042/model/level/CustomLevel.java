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

    /**
     * Creates a level with the chosen settings.
     *
     * @param speed             steps per second, from MIN_SPEED to MAX_SPEED
     * @param poisonRule        when poison may appear
     * @param blinkingObstacles true for hidden, blinking and moving obstacles
     * @throws IllegalArgumentException if the speed is outside the allowed range
     */
    public CustomLevel(double speed, PoisonRule poisonRule, boolean blinkingObstacles) {
        if (speed < MIN_SPEED || speed > MAX_SPEED) {
            throw new IllegalArgumentException(
                    "speed must be from " + MIN_SPEED + " to " + MAX_SPEED + " but was " + speed);
        }
        this.speed = speed;
        this.poisonRule = Objects.requireNonNull(poisonRule, "poisonRule");
        this.blinkingObstacles = blinkingObstacles;
    }

    @Override
    public String getName() {
        return "CUSTOM speed=" + speed + " poison=" + poisonRule + " blinking=" + blinkingObstacles;
    }

    @Override
    public double getSpeed() {
        return speed;
    }

    @Override
    public boolean isNoBorder() {
        return false;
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
        return poisonRule;
    }

    @Override
    public ObstacleRule getObstacleRule() {
        if (blinkingObstacles) {
            return ObstacleRule.MEMORY;
        }
        return ObstacleRule.NONE;
    }
}