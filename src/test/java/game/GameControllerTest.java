package com.gomoku.game;

import com.gomoku.database.DatabaseManager;
import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.player.AIPlayer;
import com.gomoku.player.HumanPlayer;
import com.gomoku.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the GameController class.
 */
class GameControllerTest {

    private static final int SIZE = 15;
    private Board board;
    private Player blackPlayer;
    private Player whitePlayer;
    private DatabaseManager mockDbManager;
    private GameController controller;

    @BeforeEach
    void setUp() {
        board = new Board(SIZE, SIZE);
        blackPlayer = Mockito.mock(HumanPlayer.class);
        whitePlayer = Mockito.mock(AIPlayer.class);
        mockDbManager = Mockito.mock(DatabaseManager.class);

        // Configure mock players to return appropriate values
        when(blackPlayer.getName()).thenReturn("Black");
        when(whitePlayer.getName()).thenReturn("White");
        when(blackPlayer.getStone()).thenReturn(CellState.BLACK);
        when(whitePlayer.getStone()).thenReturn(CellState.WHITE);
        when(blackPlayer.getBoard()).thenReturn(board);
        when(whitePlayer.getBoard()).thenReturn(board);

        controller = new GameController(board, blackPlayer, whitePlayer, mockDbManager);
    }

    @Test
    void testPlayTurnWithValidMove() {
        // Setup: Ensure the cell is empty
        assertEquals(CellState.EMPTY, board.getCellState(0, 0));

        // Execute: Make a move
        Move move = new Move(0, 0, CellState.BLACK);
        GameState result = controller.playTurn(move);

        // Verify: The cell should now have a black stone
        assertEquals(CellState.BLACK, board.getCellState(0, 0));
        assertEquals(GameState.IN_PROGRESS, result);
    }

    @Test
    void testWinConditionDetection() {
        // Setup: Create a winning pattern manually
        // Place 5 black stones in a horizontal line
        for (int i = 0; i < 5; i++) {
            Move move = new Move(0, i, CellState.BLACK);
            controller.playTurn(move);
        }

        // Execute: Place one more move to trigger win check
        Move extraMove = new Move(1, 0, CellState.WHITE);
        GameState result = controller.playTurn(extraMove);

        // Verify: Game state should be BLACK_WINS
        assertEquals(GameState.BLACK_WINS, result);
    }

    @Test
    void testSaveBoardStateDelegation() {
        controller.saveBoardState("test_board_1");

        // Verify that the saveBoard method on the mockDbManager was called exactly once
        verify(mockDbManager, times(1)).saveBoard(eq("test_board_1"), any());
    }

    // Keeping only 3 essential tests from GameControllerTest
}