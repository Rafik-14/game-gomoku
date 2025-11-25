package com.gomoku.game;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;

/**
 * Encapsulates the core Gomoku game rules, primarily checking for win conditions.
 */
public class GameRules {
    private static final int WINNING_LENGTH = 5;

    /**
     * Checks if the last move resulted in a win (5 consecutive stones).
     *
     * @param board The current state of the board.
     * @param move The last move made.
     * @return true if the move created a line of 5 or more stones, false otherwise.
     */
    public boolean checkWin(Board board, Move move) {
        int r = move.row();
        int c = move.col();
        CellState stone = move.stone();

        // Check horizontal, vertical, and both diagonals
        return checkDirection(board, r, c, stone, 0, 1) || // Horizontal
                checkDirection(board, r, c, stone, 1, 0) || // Vertical
                checkDirection(board, r, c, stone, 1, 1) || // Diagonal (\)
                checkDirection(board, r, c, stone, 1, -1); // Anti-diagonal (/)
    }

    /**
     * Counts the maximum consecutive stones in a given direction from the starting point.
     *
     * @param board The game board.
     * @param r The starting row index.
     * @param c The starting column index.
     * @param stone The stone color to check for.
     * @param dr The change in row for the direction (+1, 0, -1).
     * @param dc The change in column for the direction (+1, 0, -1).
     * @return true if the count is >= WINNING_LENGTH, false otherwise.
     */
    private boolean checkDirection(Board board, int r, int c, CellState stone, int dr, int dc) {
        // Count stones in the positive direction (dr, dc)
        int count = countConsecutive(board, r, c, stone, dr, dc) + 1; // +1 for the starting stone

        // Count stones in the negative direction (-dr, -dc)
        count += countConsecutive(board, r, c, stone, -dr, -dc);

        return count >= WINNING_LENGTH;
    }

    /**
     * Counts consecutive stones starting *next* to (r, c) in the given direction.
     *
     * @param board The game board.
     * @param r The starting row index.
     * @param c The starting column index.
     * @param stone The stone color to check for.
     * @param dr The change in row.
     * @param dc The change in column.
     * @return The number of consecutive stones found.
     */
    private int countConsecutive(Board board, int r, int c, CellState stone, int dr, int dc) {
        int count = 0;
        int currR = r + dr;
        int currC = c + dc;

        while (board.isValidCoordinate(currR, currC) && board.getCellState(currR, currC) == stone) {
            count++;
            currR += dr;
            currC += dc;
        }
        return count;
    }

    /**
     * Checks if the board is completely full, resulting in a draw.
     *
     * @param board The game board.
     * @return true if no more EMPTY cells exist, false otherwise.
     */
    public boolean isBoardFull(Board board) {
        int rows = board.getRows();
        int cols = board.getCols();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (board.getCellState(i, j) == CellState.EMPTY) {
                    return false;
                }
            }
        }
        return true;
    }
}