package com.gomoku.player;

import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.model.Board;
import java.util.Scanner;

/**
 * Represents a human player who provides input via the command line.
 */
public class HumanPlayer extends Player {
    private final Scanner scanner;

    /**
     * Constructs a HumanPlayer.
     *
     * @param name The player's name.
     * @param stone The stone color (BLACK or WHITE) the player uses.
     * @param scanner The Scanner object for reading user input.
     */
    public HumanPlayer(String name, CellState stone, Scanner scanner) {
        super(name, stone);
        this.scanner = scanner;
    }

    /**
     * Prompts the user for a move (row and col) and returns it as a Move object.
     * Note: Input validation is handled in GameController after receiving the Move.
     *
     * @param board The current state of the board (unused here, but required by abstract method).
     * @return The chosen Move object.
     */
    @Override
    public Move makeMove(Board board) {
        System.out.printf("%s's turn (%s). Enter move (row col, 1-based): ", getName(), getStone().toString());
        String input = scanner.nextLine().trim();

        try {
            String[] parts = input.split("\\s+");
            if (parts.length != 2) throw new IllegalArgumentException();

            // Convert 1-based input to 0-based coordinates
            int row = Integer.parseInt(parts[0]) - 1;
            int col = Integer.parseInt(parts[1]) - 1;

            return new Move(row, col, getStone());
        } catch (Exception e) {
            System.out.println("Invalid input format. Please enter two numbers separated by a space (e.g., 5 5).");
            return null; // Return null to indicate a failed move and prompt again
        }
    }
}