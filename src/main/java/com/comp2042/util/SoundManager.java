package com.comp2042.util;

import javafx.scene.media.AudioClip;

import java.util.EnumMap;
import java.util.Map;

/** Loads and plays the game sounds. It can be muted. */
public class SoundManager {
    private final Map<GameSound, AudioClip> clips = new EnumMap<>(GameSound.class);
    private boolean muted = false;

    public SoundManager() {
        for (GameSound sound : GameSound.values()) {
            loadClip(sound);
        }
    }

    /** Plays the sound, unless the sound is muted or its file could not be loaded. */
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

    public boolean isMuted() {
        return muted;
    }

    private void loadClip(GameSound sound) {
        try {
            String url = getClass().getResource("/" + sound.getPath()).toExternalForm();
            clips.put(sound, new AudioClip(url));
        } catch (Exception e) {
            System.out.println("Error loading sound " + sound + ": " + e.getMessage());
        }
    }

    private void stopAll() {
        for (AudioClip clip : clips.values()) {
            clip.stop();
        }
    }
}