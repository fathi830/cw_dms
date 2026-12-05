package com.comp2042.audio;

/** All sounds of the game, and the file of each sound. */
public enum GameSound {
    GAME_START("resources/views/res/gameStart.wav"),
    COIN_EATEN("resources/views/res/coinSound.wav"),
    POISON_EATEN("resources/views/res/poisonSound.wav"),
    GAME_OVER("resources/views/res/gameOver.wav"),
    GAME_WON("resources/views/res/gameWon.wav");

    private final String path;

    GameSound(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}