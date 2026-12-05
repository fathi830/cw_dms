package com.comp2042.audio;

/** All sounds of the game, and the file of each sound. */
public enum GameSound {

    /** start of a game */
    GAME_START("resources/views/res/gameStart.wav"),

    /** eating a good coin */
    COIN_EATEN("resources/views/res/coinSound.wav"),

    /** eating poison */
    POISON_EATEN("resources/views/res/poisonSound.wav"),

    /** the snake died */
    GAME_OVER("resources/views/res/gameOver.wav"),

    /** the player won */
    GAME_WON("resources/views/res/gameWon.wav");

    private final String path;

    /**
     * Take the path and Saves
     *
     * @param path the path of the sound
     */
    GameSound(String path) {
        this.path = path;
    }

    /**
     * Gives the sound file.
     *
     * @return he path of the file in the resources
     */
    public String getPath() {
        return path;
    }
}