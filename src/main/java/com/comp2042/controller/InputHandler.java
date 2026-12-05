package com.comp2042.controller;

import com.comp2042.model.Direction;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashSet;
import java.util.Set;

/** Turns key presses into a direction and into game commands. */
public class InputHandler {
    private final Set<KeyCode> heldKeys = new HashSet<>();
    private final GameCommands commands;
    private Direction direction = Direction.LEFT;
    private boolean turnedThisStep = false;

    /**
     * Creates the handler.
     *
     * @param commands what the keys can ask the game to do
     */
    public InputHandler(GameCommands commands) {
        this.commands = commands;
    }

    /**
     * Handles a key press from the scene.
     *
     * @param event the key event
     */
    public void handle(KeyEvent event) {
        handleKey(event.getCode());
    }

    /**
     * Handles a key release from the scene.
     *
     * @param event the key event
     */
    public void handleRelease(KeyEvent event) {
        releaseKey(event.getCode());
    }

    /**
     * Handles one key press.
     * A key that only repeats because it is held down is ignored, except for turning.
     *
     * @param code the key
     */
    void handleKey(KeyCode code) {
        boolean firstPress = heldKeys.add(code);     // false if the key is only repeating

        Direction requested = toDirection(code);
        if (requested != null && !commands.isPaused() && !turnedThisStep
                && !requested.isOpposite(direction)) {
            direction = requested;
            turnedThisStep = true;
        }

        if (!firstPress) {
            return;       // holding a key must not pause, mute or reset again and again
        }

        if (code == KeyCode.TAB) commands.reset();
        if (code == KeyCode.PLUS || code == KeyCode.EQUALS) commands.setFullscreen(true);
        if (code == KeyCode.MINUS) commands.setFullscreen(false);
        if (code == KeyCode.P || code == KeyCode.ESCAPE) commands.togglePause();
        if (code == KeyCode.M) commands.toggleMute();
    }

    /**
     * [private]  Finds the direction of an arrow key.
     *
     * @param code the key
     *
     * @return the direction, or null if it is not an arrow key
     */
    private Direction toDirection(KeyCode code) {
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    /** Puts the direction back to left and allows a turn. */
    public void resetInput() {
        direction = Direction.LEFT;
        turnedThisStep = false;
    }

    /** Allows the next turn. It is called once for every game step. */
    public void unlockInput() {
        turnedThisStep = false;
    }

    /**
     * Gives the direction of the snake.
     *
     * @return the direction the snake goes now
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Remembers that a key was released, so the next press counts again.
     *
     * @param code the key
     */
    void releaseKey(KeyCode code) {
        heldKeys.remove(code);
    }
}