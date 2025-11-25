package com.gomoku.game;

import com.gomoku.model.CellState;

/**
 * Represents the current state of the game.
 */
public enum GameState {
    /** The game is currently in progress, waiting for the next move. */
    IN_PROGRESS,
    /** The board is full and no winner was declared (a draw). */
    DRAW,
    /** The Black player has won the game. */
    BLACK_WINS,
    /** The White player has won the game. */
    WHITE_WINS;

    /**
     * Determines the winning state based on the stone that completed the win.
     *
     * @param winnerStone The stone (BLACK or WHITE) that won.
     * @return The corresponding GameState (BLACK_WINS or WHITE_WINS).
     * @throws IllegalArgumentException if the stone is EMPTY.
     */
    public static GameState getWinState(CellState winnerStone) {
        return switch (winnerStone) {
            case BLACK -> BLACK_WINS;
            case WHITE -> WHITE_WINS;
            case EMPTY -> throw new IllegalArgumentException("Winner stone cannot be EMPTY.");
        };
    }
}