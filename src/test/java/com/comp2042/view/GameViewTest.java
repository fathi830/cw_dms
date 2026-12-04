package com.comp2042.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameViewTest {

    @Test
    void cellSizeFor_smallGrid_returnsLargeCells() {
        assertEquals(20.0, GameView.cellSizeFor(20));
    }

    @Test
    void cellSizeFor_bigGrid_returnsSmallCells() {
        assertEquals(10.0, GameView.cellSizeFor(60));
    }

    @Test
    void cellSizeFor_atLimit_stillUsesLargeCells() {
        assertEquals(20.0, GameView.cellSizeFor(50));   // 50 is not bigger than 50
        assertEquals(10.0, GameView.cellSizeFor(51));
    }


}