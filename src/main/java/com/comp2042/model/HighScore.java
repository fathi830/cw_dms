package com.comp2042.model;

import java.util.EnumMap;
import java.util.Map;

/** Remembers the best score of each level. It lives only as long as the program runs. */
public class HighScore {
    private final Map<Difficulty, Integer> best = new EnumMap<>(Difficulty.class);

    /** @return the best score of this level, or 0 if nobody played it yet */
    public int get(Difficulty difficulty) {
        Integer value = best.get(difficulty);
        if (value == null) {
            return 0;
        }
        return value;
    }

    /**
     * Saves the score if it is better than the old best of this level.
     *
     * @return true if it is a new record
     */
    public boolean submit(Difficulty difficulty, int score) {
        if (score > get(difficulty)) {
            best.put(difficulty, score);
            return true;
        }
        return false;
    }
}