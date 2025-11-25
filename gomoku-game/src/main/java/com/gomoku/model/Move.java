package com.gomoku.model;

/**
 * Represents a single move made on the board, defined by coordinates and the player's stone.
 */
public record Move(int row, int col, CellState stone) {
    /**
     * Constructs a new Move record.
     *
     * @param row The 0-based row index of the move.
     * @param col The 0-based column index of the move.
     * @param stone The stone (BLACK or WHITE) being placed.
     */
    public Move {
        if (stone == CellState.EMPTY) {
            throw new IllegalArgumentException("Move must be for BLACK or WHITE stone.");
        }
    }

    /**
     * Gets the row index.
     * @return the row index
     */
    @Override
    public int row() {
        return row;
    }

    /**
     * Gets the column index.
     * @return the column index
     */
    @Override
    public int col() {
        return col;
    }

    /**
     * Gets the stone placed (BLACK or WHITE).
     * @return the stone state
     */
    @Override
    public CellState stone() {
        return stone;
    }
}