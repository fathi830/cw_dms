package com.comp2042.view;

/** The things the player can ask for in the pause box. */
public interface PauseActions {

    /** Closes the pause box and continues the game. */
    void onResume();

    /** Starts a new round. */
    void onRestart();

    /** Goes back to the main menu. */
    void onQuitToMenu();

    /** Closes the program. */
    void onExit();
}