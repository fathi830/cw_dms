package com.comp2042.audio;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

/** Loads and plays the game sounds. It can be muted. */
public class SoundManager {
    private final Map<GameSound, AudioClip> clips = new EnumMap<>(GameSound.class);
    private boolean muted = false;

    /** Loads all sounds. A sound whose file is missing is skipped. */
    public SoundManager() {
        for (GameSound sound : GameSound.values()) {
            loadClip(sound);
        }
    }

    /**
     * Plays the sound, unless the sound is muted or its file could not be loaded.
     *
     * @param sound the sound to play
     */
    public void play(GameSound sound) {
        AudioClip clip = clips.get(sound);
        if (clip != null && !muted) {
            clip.play();
        }
    }

    /** Switches mute on or off. Switching mute on also stops every sound that is playing. */
    public void toggleMute() {
        muted = !muted;
        if (muted) {
            stopAll();
        }
    }

    /**
     * [private]
     * Loads one sound file.
     *
     * @param sound the sound to load
     */
    private void loadClip(GameSound sound) {
        URL url = getClass().getResource("/" + sound.getPath());
        if (url == null) {
            System.out.println("Sound file not found: " + sound.getPath());
            return;
        }
        try {
            clips.put(sound, new AudioClip(url.toExternalForm()));
        } catch (RuntimeException e) {
            System.out.println("Cannot play sound " + sound + ": " + e.getMessage());
        }
    }

    /** [private]  Stops every sound that is playing. */
    private void stopAll() {
        for (AudioClip clip : clips.values()) {
            clip.stop();
        }
    }
}