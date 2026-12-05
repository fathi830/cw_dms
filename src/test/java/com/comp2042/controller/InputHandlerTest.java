package com.comp2042.controller;

import com.comp2042.model.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {

    /** A fake game. It only counts what the keyboard asked for. */
    private static class FakeCommands implements GameCommands {
        int resets = 0;
        int pauses = 0;
        int mutes = 0;
        boolean paused = false;

        @Override
        public void reset() {
            resets++;
        }

        @Override
        public void setFullscreen(boolean full) {
        }

        @Override
        public void togglePause() {
            pauses++;
        }

        @Override
        public void toggleMute() {
            mutes++;
        }

        @Override
        public boolean isPaused() {
            return paused;
        }
    }

    private FakeCommands commands;
    private InputHandler input;

    @BeforeEach
    void setUp() {
        commands = new FakeCommands();
        input = new InputHandler(commands);
    }

    @Test
    void startsFacingLeft() {
        assertEquals(Direction.LEFT, input.getDirection());
    }

    @Test
    void arrowKey_changesTheDirection() {
        input.handleKey(KeyCode.UP);

        assertEquals(Direction.UP, input.getDirection());
    }

    @Test
    void oppositeDirection_isIgnored() {
        input.handleKey(KeyCode.RIGHT);          // the snake faces left

        assertEquals(Direction.LEFT, input.getDirection());
    }

    @Test
    void onlyOneTurnForEachStep() {
        input.handleKey(KeyCode.UP);
        input.handleKey(KeyCode.RIGHT);          // second turn in the same step
        assertEquals(Direction.UP, input.getDirection());

        input.unlockInput();                     // the next step starts
        input.handleKey(KeyCode.RIGHT);
        assertEquals(Direction.RIGHT, input.getDirection());
    }

    @Test
    void turning_isIgnoredWhilePaused() {
        commands.paused = true;

        input.handleKey(KeyCode.UP);

        assertEquals(Direction.LEFT, input.getDirection());
    }

    @Test
    void heldKey_countsOnlyOnceUntilItIsReleased() {
        input.handleKey(KeyCode.P);
        input.handleKey(KeyCode.P);
        input.handleKey(KeyCode.P);              // the key repeats while it is held
        assertEquals(1, commands.pauses);

        input.releaseKey(KeyCode.P);
        input.handleKey(KeyCode.P);
        assertEquals(2, commands.pauses);
    }

    @Test
    void pauseKeys_bothTogglePause() {
        input.handleKey(KeyCode.P);
        input.handleKey(KeyCode.ESCAPE);

        assertEquals(2, commands.pauses);
    }

    @Test
    void tabResets_andMMutes() {
        input.handleKey(KeyCode.TAB);
        input.handleKey(KeyCode.M);

        assertEquals(1, commands.resets);
        assertEquals(1, commands.mutes);
    }

    @Test
    void resetInput_putsTheDirectionBackToLeftAndAllowsATurn() {
        input.handleKey(KeyCode.UP);

        input.resetInput();
        assertEquals(Direction.LEFT, input.getDirection());

        input.handleKey(KeyCode.DOWN);
        assertEquals(Direction.DOWN, input.getDirection());
    }
}