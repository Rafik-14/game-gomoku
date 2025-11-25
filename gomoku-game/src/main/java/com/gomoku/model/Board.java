package com.gomoku.model;

import java.util.Arrays;

/**
 * Represents the Gomoku game board, which is an NxM grid of cells.
 * It acts as the Originator in the Memento design pattern.
 */
public class Board {
    private final int rows;
    private final int cols;
    private final CellState[][] boardState;

    /**
     * Constructs a board with specified dimensions, initializing all cells to EMPTY.
     *
     * @param rows The number of rows (N).
     * @param cols The number of columns (M).
     */
    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.boardState = new CellState[rows][cols];
        for (int i = 0; i < rows; i++) {
            Arrays.fill(boardState[i], CellState.EMPTY);
        }
    }

    /**
     * Places a stone on the board.
     *
     * @param move The Move object containing coordinates and the stone type.
     * @return true if the placement was successful (cell was empty and coordinates are valid), false otherwise.
     */
    public boolean placeStone(Move move) {
        int r = move.row();
        int c = move.col();
        if (isValidCoordinate(r, c) && boardState[r][c] == CellState.EMPTY) {
            boardState[r][c] = move.stone();
            return true;
        }
        return false;
    }

    /**
     * Gets the state of a specific cell.
     *
     * @param row The row index.
     * @param col The column index.
     * @return The CellState at the given coordinates, or EMPTY if invalid coordinates.
     */
    public CellState getCellState(int row, int col) {
        if (isValidCoordinate(row, col)) {
            return boardState[row][col];
        }
        return CellState.EMPTY;
    }

    /**
     * Checks if the given coordinates are within the board bounds.
     *
     * @param row The row index.
     * @param col The column index.
     * @return true if the coordinates are valid, false otherwise.
     */
    public boolean isValidCoordinate(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    /**
     * Creates a Memento representing the current state of the board. (Memento Design Pattern)
     *
     * @return A new BoardMemento object.
     */
    public BoardMemento saveState() {
        return new BoardMemento(this);
    }

    /**
     * Restores the board state from a Memento. (Memento Design Pattern)
     * NOTE: This assumes the Memento has the same dimensions.
     *
     * @param memento The Memento object to restore from.
     */
    public void restoreState(BoardMemento memento) {
        CellState[][] savedState = memento.getSavedState();
        if (memento.getRows() != rows || memento.getCols() != cols) {
            throw new IllegalArgumentException("Memento dimensions do not match current board dimensions.");
        }
        for (int i = 0; i < rows; i++) {
            System.arraycopy(savedState[i], 0, this.boardState[i], 0, cols);
        }
    }

    /**
     * Gets the number of rows.
     * @return The number of rows.
     */
    public int getRows() {
        return rows;
    }

    /**
     * Gets the number of columns.
     * @return The number of columns.
     */
    public int getCols() {
        return cols;
    }

    /**
     * Gets the internal board state array (for deep copy in Memento and checking in GameRules).
     * @return The 2D array of CellStates.
     */
    public CellState[][] getBoardState() {
        return boardState;
    }
}