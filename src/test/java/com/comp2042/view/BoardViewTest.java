package com.comp2042.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoardViewTest {

    @Test
    void cellSizeFor_smallGrid_returnsLargeCells() {
        assertEquals(20.0, BoardView.cellSizeFor(20));
    }

    @Test
    void cellSizeFor_bigGrid_returnsSmallCells() {
        assertEquals(10.0, BoardView.cellSizeFor(60));
    }

    @Test
    void cellSizeFor_atLimit_stillUsesLargeCells() {
        assertEquals(20.0, BoardView.cellSizeFor(50));   // 50 is not bigger than 50
        assertEquals(10.0, BoardView.cellSizeFor(51));
    }


}