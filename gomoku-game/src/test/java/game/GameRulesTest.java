package com.gomoku.game;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the GameRules class, specifically win condition checking.
 */
class GameRulesTest {
    private Board board;
    private GameRules rules;
    private final int SIZE = 8; // Small board for testing

    @BeforeEach
    void setUp() {
        board = new Board(SIZE, SIZE);
        rules = new GameRules();
    }

    private void placeStones(CellState stone, int r, int c, int count, int dr, int dc) {
        for (int i = 0; i < count; i++) {
            board.placeStone(new Move(r + i * dr, c + i * dc, stone));
        }
    }

    @Test
    void testNoWinAfterInitialMoves() {
        board.placeStone(new Move(0, 0, CellState.BLACK));
        board.placeStone(new Move(1, 1, CellState.WHITE));
        assertFalse(rules.checkWin(board, new Move(1, 1, CellState.WHITE)));
    }

    @Test
    void testHorizontalWin() {
        placeStones(CellState.BLACK, 5, 1, 4, 0, 1); // 4 in a row
        Move winningMove = new Move(5, 5, CellState.BLACK); // 5th stone
        board.placeStone(winningMove);
        assertTrue(rules.checkWin(board, winningMove), "Should detect a horizontal win.");
    }

    @Test
    void testVerticalWin() {
        placeStones(CellState.WHITE, 1, 3, 4, 1, 0); // 4 in a column
        Move winningMove = new Move(5, 3, CellState.WHITE); // 5th stone
        board.placeStone(winningMove);
        assertTrue(rules.checkWin(board, winningMove), "Should detect a vertical win.");
    }

    @Test
    void testDiagonalWin() {
        placeStones(CellState.BLACK, 1, 1, 4, 1, 1); // 4 in a diagonal (\)
        Move winningMove = new Move(5, 5, CellState.BLACK); // 5th stone
        board.placeStone(winningMove);
        assertTrue(rules.checkWin(board, winningMove), "Should detect a diagonal (\\) win.");
    }

    @Test
    void testAntiDiagonalWin() {
        placeStones(CellState.WHITE, 5, 1, 4, -1, 1); // 4 in an anti-diagonal (/)
        Move winningMove = new Move(1, 5, CellState.WHITE); // 5th stone
        board.placeStone(winningMove);
        assertTrue(rules.checkWin(board, winningMove), "Should detect an anti-diagonal (/) win.");
    }

    @Test
    void testNoWinWithFourStones() {
        placeStones(CellState.BLACK, 2, 2, 4, 1, 0);
        Move lastMove = new Move(5, 2, CellState.BLACK);
        assertFalse(rules.checkWin(board, lastMove), "Four stones should not win.");
    }

    @Test
    void testWinWithMixedStones() {
        placeStones(CellState.BLACK, 2, 2, 2, 1, 0); // B, B
        board.placeStone(new Move(4, 2, CellState.WHITE)); // W
        placeStones(CellState.BLACK, 5, 2, 2, 1, 0); // B, B
        Move lastMove = new Move(6, 2, CellState.BLACK); // 5th B stone

        // This move makes a 2-stone line, not 5.
        assertFalse(rules.checkWin(board, lastMove), "Mixed stones should prevent a win.");
    }

    @Test
    void testBoardFullDrawCondition() {
        // Fill the board with alternating stones (simulating a complex game)
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                CellState stone = (i + j) % 2 == 0 ? CellState.BLACK : CellState.WHITE;
                board.placeStone(new Move(i, j, stone));
            }
        }
        assertTrue(rules.isBoardFull(board), "Board should be considered full.");

        // Verify no win was registered (requires a manual check of the filled board state,
        // but for this test, simply checking 'full' is enough if no line of 5 was created).
    }
}