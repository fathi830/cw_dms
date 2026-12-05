package com.comp2042.view;

import com.comp2042.model.level.CustomLevel;

/** The things the player can ask for in the custom level box. */
public interface CustomLevelActions {

    /**
     * Starts a game with the chosen settings.
     * @param level the chosen level
     */
    void onStartCustom(CustomLevel level);

    /** Closes the box without starting a game. */
    void onBack();
}