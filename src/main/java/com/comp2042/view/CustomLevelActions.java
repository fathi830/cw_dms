package com.comp2042.view;

import com.comp2042.model.level.CustomLevel;

/** The things the player can ask for in the custom level box. */
public interface CustomLevelActions {
    void onStartCustom(CustomLevel level);

    void onBack();
}