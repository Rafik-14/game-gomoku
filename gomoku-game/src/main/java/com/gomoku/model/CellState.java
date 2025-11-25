package com.gomoku.model;

/**
 * Represents the state of a single cell on the Gomoku board.
 */
public enum CellState {
    /** An empty cell, no stone placed. */
    EMPTY,
    /** A stone placed by the first player (Black). */
    BLACK,
    /** A stone placed by the second player (White). */
    WHITE;

    /**
     * Toggles the current stone state to the opposite player's stone.
     * Useful for player switching.
     *
     * @return The next CellState (BLACK if current is WHITE, WHITE if current is BLACK).
     */
    public CellState opposite() {
        if (this == BLACK) return WHITE;
        if (this == WHITE) return BLACK;
        return EMPTY; // Should not happen during player switch
    }

    /**
     * Gets a display symbol for the cell state.
     *
     * @return A string representing the cell state (' ', 'X', 'O').
     */
    @Override
    public String toString() {
        return switch (this) {
            case BLACK -> "X";
            case WHITE -> "O";
            case EMPTY -> " ";
        };
    }
}