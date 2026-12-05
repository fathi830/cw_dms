package com.comp2042.model.level;

/** The rules of a level. A level can be fixed (Difficulty) or chosen by the player (CustomLevel). */
public interface LevelSettings {

    /** @return a name that is the same for the same settings. It is the key of the high score. */
    String getName();

    /** @return the start speed, in steps per second */
    double getSpeed();

    /** @return true if the snake can go through the walls */
    boolean isNoBorder();

    /** @return the extra speed after every few coins (0 means the speed never changes) */
    double getSpeedStep();

    /** @return how many coins the player must eat to win, or 0 if the level has no win */
    int getCoinsToWin();

    PoisonRule getPoisonRule();

    ObstacleRule getObstacleRule();
}