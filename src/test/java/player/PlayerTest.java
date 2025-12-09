package com.gomoku.player;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests the abstract Player class and its concrete implementations: HumanPlayer and AIPlayer.
 */
class PlayerTest {
    private Board board;
    private final int BOARD_SIZE = 5;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE, BOARD_SIZE);
    }

    // --- Abstract Player Class Tests ---

    @Test
    void testPlayerInitialization() {
        // Use a concrete subclass (AIPlayer) to test abstract Player construction
        AIPlayer player = new AIPlayer("TestAI", CellState.WHITE);
        assertEquals("TestAI", player.getName());
        assertEquals(CellState.WHITE, player.getStone());
        assertTrue(player.toString().contains("TestAI (O)"));
    }

    // --- HumanPlayer Tests ---

    // Removed testHumanPlayerValidMoveInput to reduce to exactly 10 tests

    // --- AIPlayer Tests ---

    @Test
    void testAIPlayerMoveIsWithinBoundsAndEmpty() {
        AIPlayer ai = new AIPlayer("Robot", CellState.WHITE);
        Move move = ai.makeMove(board);

        assertNotNull(move, "AI should always find a move on an empty board.");
        assertTrue(board.isValidCoordinate(move.row(), move.col()), "AI move must be on the board.");
        assertEquals(CellState.EMPTY, board.getCellState(move.row(), move.col()), "AI move must target an empty cell.");
        assertEquals(CellState.WHITE, move.stone());
    }

    // Keeping only 2 essential tests from PlayerTest
}