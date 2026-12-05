package com.comp2042.model.level;

/** The rules of a level. A level can be fixed (Difficulty) or chosen by the player (CustomLevel). */
public interface LevelSettings {

    /**
     * Gives the name of the level.
     *
     * @return a name that is the same for the same settings, It is the key of the high score.
     */
    String getName();

    /**
     * Gives the speed at the start of the level.
     *
     * @return the start speed, in steps per second
     */
    double getSpeed();

    /**
     * Tells if the snake can go through the walls.
     *
     * @return true if the snake can go through the walls
     */
    boolean isNoBorder();

    /**
     * Gives the speed that is added after every few coins.
     *
     * @return the extra speed after every few coins (0 means the speed never changes)
     */
    double getSpeedStep();

    /**
     * Gives the number of coins the player must eat to win.
     *
     * @return how many coins the player must eat to win, or 0 if the level has no win
     */
    int getCoinsToWin();

    /**
     * Tells when poison may appear.
     *
     * @return the poison rule
     */
    PoisonRule getPoisonRule();

    /**
     * Tells how obstacles behave.
     *
     * @return the obstacle rule
     */
    ObstacleRule getObstacleRule();

    /**
     * Tells if special coins can appear.
     *
     * @return true if power-ups are on, false if there is only the red coin
     */
    boolean hasPowerUps();
}