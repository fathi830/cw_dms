package com.comp2042.controller;

import com.comp2042.model.Direction;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class InputHandler {
    private Direction direction = Direction.LEFT;
    private boolean keyPressed = false;
    private final GameController gameController;

    public InputHandler(GameController gameController) {
        this.gameController = gameController;
    }

    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();


        Direction requested = toDirection(code);
        if (requested != null && !gameController.isPaused() && !keyPressed && !requested.isOpposite(direction)) {
            direction = requested;
            keyPressed = true;
        }

        if (code == KeyCode.TAB) gameController.reset();
        if (code == KeyCode.PLUS || code == KeyCode.EQUALS) gameController.setFullscreen(true);
        if (code == KeyCode.MINUS) gameController.setFullscreen(false);
        if (code == KeyCode.P || code == KeyCode.ESCAPE) gameController.togglePause();
        if (code == KeyCode.M) gameController.toggleMute();
    }

    private Direction toDirection(KeyCode code) {
        return switch (code) {
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    public void resetInput() {
        direction = Direction.LEFT;
        keyPressed = false;
    }

    public void unlockInput() {
        keyPressed = false;
    }

    public Direction getDirection() {
        return direction;
    }
}