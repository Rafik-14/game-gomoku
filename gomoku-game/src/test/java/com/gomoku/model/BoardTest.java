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
    void testInvalidStonePlacementOnOccupiedCell() {
        Move move1 = new Move(5, 5, CellState.BLACK);
        board.placeStone(move1);
        Move move2 = new Move(5, 5, CellState.WHITE);
        assertFalse(board.placeStone(move2), "Should fail to place a stone on an occupied cell.");
        assertEquals(CellState.BLACK, board.getCellState(5, 5), "Cell state should remain BLACK.");
    }

    @Test
    void testInvalidCoordinate() {
        Move move = new Move(ROWS, COLS, CellState.BLACK);
        assertFalse(board.placeStone(move), "Should fail to place a stone out of bounds.");
        assertEquals(CellState.EMPTY, board.getCellState(ROWS - 1, COLS - 1)); // Check boundary is still empty
        assertFalse(board.isValidCoordinate(-1, 5));
        assertFalse(board.isValidCoordinate(5, COLS));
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

    @Test
    void testMementoDeepCopy() {
        board.placeStone(new Move(5, 5, CellState.BLACK));
        BoardMemento memento = board.saveState();

        // Change the original board after saving
        board.placeStone(new Move(5, 6, CellState.WHITE));

        // The memento's saved state should be unaffected
        assertEquals(CellState.BLACK, memento.getSavedState()[5][5], "Memento state at (5,5) should be BLACK.");
        assertEquals(CellState.EMPTY, memento.getSavedState()[5][6], "Memento state at (5,6) should be EMPTY.");
    }
}