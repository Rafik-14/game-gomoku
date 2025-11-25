package com.gomoku.player;

import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.model.Board;

/**
 * Abstract base class for all players in the Gomoku game. (Strategy Pattern - partial)
 */
public abstract class Player {
    private final String name;
    private final CellState stone;
    protected Board board;

    /**
     * Constructs a Player.
     *
     * @param name The player's name.
     * @param stone The stone color (BLACK or WHITE) the player uses.
     */
    public Player(String name, CellState stone) {
        this.name = name;
        if (stone == CellState.EMPTY) {
            throw new IllegalArgumentException("Player stone cannot be EMPTY.");
        }
        this.stone = stone;
    }

    /**
     * Sets the board for this player.
     * @param board The board to set.
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /**
     * Gets the player's name.
     * @return The name.
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's stone color.
     * @return The CellState (BLACK or WHITE).
     */
    public CellState getStone() {
        return stone;
    }

    /**
     * Gets the board associated with this player.
     * @return The board.
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Abstract method for a player to make a move.
     * The implementation differs between HumanPlayer and AIPlayer. (Strategy Pattern)
     *
     * @param board The current state of the board.
     * @return The chosen Move object.
     */
    public abstract Move makeMove(Board board);

    /**
     * Returns a string representation of the player.
     * @return The player's name and stone.
     */
    @Override
    public String toString() {
        return name + " (" + stone + ")";
    }
}