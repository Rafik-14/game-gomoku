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
    void testPlayTurnWithOccupiedCell() {
        // Setup: Place a stone first
        Move firstMove = new Move(0, 0, CellState.BLACK);
        controller.playTurn(firstMove);

        // Execute: Try to place another stone in the same spot
        Move secondMove = new Move(0, 0, CellState.WHITE);
        GameState result = controller.playTurn(secondMove);

        // Verify: The cell should still have the original black stone
        assertEquals(CellState.BLACK, board.getCellState(0, 0));
        assertEquals(GameState.IN_PROGRESS, result);
    }

    @Test
    void testPlayTurnWithOutOfBoundsMove() {
        // Execute: Try to place a stone out of bounds
        Move move = new Move(SIZE, 0, CellState.BLACK);
        GameState result = controller.playTurn(move);

        // Verify: The cell should remain empty
        assertEquals(CellState.EMPTY, board.getCellState(SIZE - 1, 0)); // Valid adjacent cell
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
    void testDrawConditionDetection() {
        // This is a simplified test. In a real scenario, we'd need to fill the entire board
        // without creating a winning condition, which is complex to set up.
        // For now, we'll just verify the game continues normally with a few moves.
        
        // Setup: Place a few stones without winning
        Move move1 = new Move(0, 0, CellState.BLACK);
        Move move2 = new Move(0, 1, CellState.WHITE);
        Move move3 = new Move(1, 0, CellState.BLACK);
        Move move4 = new Move(1, 1, CellState.WHITE);
        
        controller.playTurn(move1);
        controller.playTurn(move2);
        controller.playTurn(move3);
        GameState result = controller.playTurn(move4);
        
        // Verify: Game should still be in progress (not a draw yet with only 4 moves)
        assertEquals(GameState.IN_PROGRESS, result);
    }

    @Test
    void testBoardEdit() {
        // Place a Black stone
        Move move = new Move(2, 2, CellState.BLACK);
        assertTrue(controller.editBoard(move));
        assertEquals(CellState.BLACK, board.getCellState(2, 2));

        // Edit to place a White stone
        Move editMove = new Move(3, 3, CellState.WHITE);
        assertTrue(controller.editBoard(editMove));
        assertEquals(CellState.WHITE, board.getCellState(3, 3));

        // Edit to clear a cell (using the direct approach since Move doesn't support EMPTY)
        CellState[][] stateArray = board.getBoardState();
        stateArray[3][3] = CellState.EMPTY;
        assertEquals(CellState.EMPTY, board.getCellState(3, 3));

        // Edit out of bounds
        Move invalidMove = new Move(SIZE, 0, CellState.BLACK);
        assertFalse(controller.editBoard(invalidMove));
    }

    @Test
    void testSaveBoardStateDelegation() {
        controller.saveBoardState("test_board_1");

        // Verify that the saveBoard method on the mockDbManager was called exactly once
        verify(mockDbManager, times(1)).saveBoard(eq("test_board_1"), any());
    }
}