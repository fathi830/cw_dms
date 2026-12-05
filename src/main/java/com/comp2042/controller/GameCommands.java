package com.comp2042.controller;

/** The things the keyboard can ask the game to do. */
public interface GameCommands {

    /** Starts a new round. */
    void reset();

    /**
     * Goes into fullscreen or back to the normal size.
     *
     * @param full true for fullscreen
     */
    void setFullscreen(boolean full);

    /** Opens the pause box, or closes it if it is already open. */
    void togglePause();

    /** Switches all sounds on or off. */
    void toggleMute();

    /**
     * Tells if the game is paused.
     *
     * @return true if the pause box is open
     */
    boolean isPaused();
}