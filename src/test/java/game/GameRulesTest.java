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
    void testHorizontalWin() {
        placeStones(CellState.BLACK, 5, 1, 4, 0, 1); // 4 in a row
        Move winningMove = new Move(5, 5, CellState.BLACK); // 5th stone
        board.placeStone(winningMove);
        assertTrue(rules.checkWin(board, winningMove), "Should detect a horizontal win.");
    }

    @Test
    void testNoWinWithFourStones() {
        placeStones(CellState.BLACK, 2, 2, 4, 1, 0);
        Move lastMove = new Move(5, 2, CellState.BLACK);
        assertFalse(rules.checkWin(board, lastMove), "Four stones should not win.");
    }

    // Keeping only 2 essential tests from GameRulesTest
}