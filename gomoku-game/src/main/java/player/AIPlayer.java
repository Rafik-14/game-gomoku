package com.gomoku.player;

import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.model.Board;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a basic machine opponent that chooses a move randomly from all possible empty cells.
 */
public class AIPlayer extends Player {
    private final Random random;

    /**
     * Constructs an AIPlayer.
     *
     * @param name The player's name (e.g., "AI Random").
     * @param stone The stone color (BLACK or WHITE) the player uses.
     */
    public AIPlayer(String name, CellState stone) {
        super(name, stone);
        this.random = new Random();
    }

    /**
     * Finds all available empty cells and randomly selects one to make a move. (Strategy Pattern implementation)
     *
     * @param board The current state of the board.
     * @return The randomly chosen Move object.
     */
    @Override
    public Move makeMove(Board board) {
        List<Move> possibleMoves = new ArrayList<>();
        int rows = board.getRows();
        int cols = board.getCols();
        CellState stone = getStone();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (board.getCellState(r, c) == CellState.EMPTY) {
                    possibleMoves.add(new Move(r, c, stone));
                }
            }
        }

        if (possibleMoves.isEmpty()) {
            return null; // Should indicate a draw state
        }

        // Randomly select one move
        int randomIndex = random.nextInt(possibleMoves.size());
        return possibleMoves.get(randomIndex);
    }
}