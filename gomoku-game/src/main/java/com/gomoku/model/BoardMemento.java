package com.gomoku.model;

/**
 * The Memento class. Stores the internal state of the Board object (Originator) at a given time.
 * This implements the Memento design pattern, allowing for Undo/Redo (or just simple saving/loading).
 */
public class BoardMemento {
    private final CellState[][] state;
    private final int rows;
    private final int cols;

    /**
     * Constructs a Memento by deeply copying the current state of the board.
     *
     * @param board The Board object whose state is to be saved.
     */
    public BoardMemento(Board board) {
        this.rows = board.getRows();
        this.cols = board.getCols();
        this.state = new CellState[rows][cols];
        CellState[][] boardState = board.getBoardState();
        for (int i = 0; i < rows; i++) {
            System.arraycopy(boardState[i], 0, this.state[i], 0, cols);
        }
    }

    /**
     * Gets the saved board state.
     *
     * @return The 2D array representing the board cells' state.
     */
    public CellState[][] getSavedState() {
        return state;
    }

    /**
     * Gets the number of rows saved.
     * @return The number of rows.
     */
    public int getRows() {
        return rows;
    }

    /**
     * Gets the number of columns saved.
     * @return The number of columns.
     */
    public int getCols() {
        return cols;
    }
}