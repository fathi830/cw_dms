package com.comp2042.view;

/** The things the player can ask for in the pause box. */
public interface PauseActions {
    void onResume();

    void onRestart();

    void onQuitToMenu();

    void onExit();
}