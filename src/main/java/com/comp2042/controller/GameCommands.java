package com.comp2042.controller;

/** The things the keyboard can ask the game to do. */
public interface GameCommands {
    void reset();

    void setFullscreen(boolean full);

    void togglePause();

    void toggleMute();

    boolean isPaused();
}