package com.comp2042.model;

import com.comp2042.model.level.LevelSettings;

import java.util.HashMap;
import java.util.Map;

/** Remembers the best score of each level. It lives only as long as the program runs. */
public class HighScore {
    private final Map<String, Integer> best = new HashMap<>();

    /** @return the best score of this level, or 0 if nobody played it yet */
    public int get(LevelSettings level) {
        Integer value = best.get(level.getName());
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
    public boolean submit(LevelSettings level, int score) {
        if (score > get(level)) {
            best.put(level.getName(), score);
            return true;
        }
        return false;
    }
}