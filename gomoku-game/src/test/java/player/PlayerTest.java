package com.gomoku.player;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests the abstract Player class and its concrete implementations: HumanPlayer and AIPlayer.
 */
class PlayerTest {
    private Board board;
    private final int BOARD_SIZE = 5;

    @BeforeEach
    void setUp() {
        board = new Board(BOARD_SIZE, BOARD_SIZE);
    }

    // --- Abstract Player Class Tests ---

    @Test
    void testPlayerInitialization() {
        // Use a concrete subclass (AIPlayer) to test abstract Player construction
        AIPlayer player = new AIPlayer("TestAI", CellState.WHITE);
        assertEquals("TestAI", player.getName());
        assertEquals(CellState.WHITE, player.getStone());
        assertTrue(player.toString().contains("TestAI (O)"));
    }

    @Test
    void testPlayerInitializationThrowsForEmptyStone() {
        assertThrows(IllegalArgumentException.class, () -> {
            new AIPlayer("Invalid", CellState.EMPTY);
        }, "Player must be initialized with BLACK or WHITE stone.");
    }

    // --- HumanPlayer Tests ---

    @Test
    void testHumanPlayerValidMoveInput() {
        // Mock Scanner to simulate user input "3 4" (which is 2, 3 in 0-based)
        Scanner mockScanner = Mockito.mock(Scanner.class);
        when(mockScanner.nextLine()).thenReturn("3 4");

        HumanPlayer human = new HumanPlayer("P1", CellState.BLACK, mockScanner);
        Move move = human.makeMove(board);

        assertNotNull(move, "Human move should not be null for valid input.");
        assertEquals(2, move.row(), "Row should be 2 (3 - 1).");
        assertEquals(3, move.col(), "Column should be 3 (4 - 1).");
        assertEquals(CellState.BLACK, move.stone());
    }

    @Test
    void testHumanPlayerInvalidFormatInput() {
        // Mock Scanner to simulate bad input (not two numbers)
        Scanner mockScanner = Mockito.mock(Scanner.class);
        when(mockScanner.nextLine()).thenReturn("abc", "1 1"); // Return bad input, then valid input

        HumanPlayer human = new HumanPlayer("P1", CellState.BLACK, mockScanner);

        // The first call should return null due to the input handling in HumanPlayer
        Move move1 = human.makeMove(board);
        assertNull(move1, "Invalid input should return null.");

        // A second call would typically happen in the controller loop, which we can simulate:
        // (Note: The controller should handle looping on null, here we just test the return value)
    }

    @Test
    void testHumanPlayerNonNumericInput() {
        // Mock Scanner to simulate non-numeric input
        Scanner mockScanner = Mockito.mock(Scanner.class);
        when(mockScanner.nextLine()).thenReturn("3 four");

        HumanPlayer human = new HumanPlayer("P1", CellState.BLACK, mockScanner);

        Move move = human.makeMove(board);
        assertNull(move, "Non-numeric input should return null.");
    }

    // --- AIPlayer Tests ---

    @Test
    void testAIPlayerMoveIsWithinBoundsAndEmpty() {
        AIPlayer ai = new AIPlayer("Robot", CellState.WHITE);
        Move move = ai.makeMove(board);

        assertNotNull(move, "AI should always find a move on an empty board.");
        assertTrue(board.isValidCoordinate(move.row(), move.col()), "AI move must be on the board.");
        assertEquals(CellState.EMPTY, board.getCellState(move.row(), move.col()), "AI move must target an empty cell.");
        assertEquals(CellState.WHITE, move.stone());
    }

    @Test
    void testAIPlayerChoosesFromAvailableMoves() {
        // Fill most of the board, leaving only (0, 0) empty
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (r != 0 || c != 0) {
                    board.placeStone(new Move(r, c, CellState.BLACK));
                }
            }
        }

        AIPlayer ai = new AIPlayer("Robot", CellState.WHITE);
        Move move = ai.makeMove(board);

        assertNotNull(move);
        assertEquals(0, move.row(), "AI must choose the only empty cell (0, 0).");
        assertEquals(0, move.col(), "AI must choose the only empty cell (0, 0).");
    }

    @Test
    void testAIPlayerReturnsNullOnFullBoard() {
        // Fill the entire board
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                board.placeStone(new Move(r, c, CellState.BLACK));
            }
        }

        AIPlayer ai = new AIPlayer("Robot", CellState.WHITE);
        Move move = ai.makeMove(board);

        assertNull(move, "AI should return null when no moves are possible.");
    }
}