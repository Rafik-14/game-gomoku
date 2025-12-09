package com.gomoku.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Board class, including state management and Memento functionality.
 */
class BoardTest {
    private Board board;
    private final int ROWS = 10;
    private final int COLS = 10;

    @BeforeEach
    void setUp() {
        board = new Board(ROWS, COLS);
    }

    @Test
    void testInitialBoardStateIsEmpty() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                assertEquals(CellState.EMPTY, board.getCellState(i, j), "Initial state should be EMPTY.");
            }
        }
    }

    @Test
    void testValidStonePlacement() {
        Move move = new Move(5, 5, CellState.BLACK);
        assertTrue(board.placeStone(move), "Should successfully place a stone on an empty cell.");
        assertEquals(CellState.BLACK, board.getCellState(5, 5), "Cell state should be BLACK after placement.");
    }

    @Test
    void testBoardMementoSaveAndRestore() {
        // 1. Make some moves
        board.placeStone(new Move(1, 1, CellState.BLACK));
        board.placeStone(new Move(2, 2, CellState.WHITE));

        // 2. Save state
        BoardMemento memento = board.saveState();

        // 3. Make more changes
        board.placeStone(new Move(3, 3, CellState.BLACK));
        assertEquals(CellState.BLACK, board.getCellState(3, 3));

        // 4. Restore state
        board.restoreState(memento);

        // 5. Verify restored state
        assertEquals(CellState.BLACK, board.getCellState(1, 1), "State at (1,1) should be restored.");
        assertEquals(CellState.WHITE, board.getCellState(2, 2), "State at (2,2) should be restored.");
        assertEquals(CellState.EMPTY, board.getCellState(3, 3), "State at (3,3) should be restored to EMPTY.");
    }

    // Keeping only 3 essential tests from BoardTest
}