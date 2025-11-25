package com.gomoku.game;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.player.Player;
import com.gomoku.database.DatabaseManager;
import com.gomoku.model.BoardMemento;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The central controller for the Gomoku game, managing the board, players, and game flow.
 * Acts as a Facade to the underlying model and rules.
 */
public class GameController {
    private static final Logger LOGGER = LoggerFactory.getLogger(GameController.class);
    private Board board;
    private Player currentPlayer;
    private final Player blackPlayer;
    private final Player whitePlayer;
    private final GameRules rules;
    private GameState state;
    private final DatabaseManager dbManager;

    /**
     * Constructs the GameController.
     *
     * @param board The initial game board.
     * @param blackPlayer The player using BLACK stones.
     * @param whitePlayer The player using WHITE stones.
     * @param dbManager The database manager instance.
     */
    public GameController(Board board, Player blackPlayer, Player whitePlayer, DatabaseManager dbManager) {
        this.board = board;
        this.blackPlayer = blackPlayer;
        this.whitePlayer = whitePlayer;
        this.currentPlayer = blackPlayer;
        this.rules = new GameRules();
        this.state = GameState.IN_PROGRESS;
        this.dbManager = dbManager;
        
        // Set the board for both players
        this.blackPlayer.setBoard(board);
        this.whitePlayer.setBoard(board);
    }

    /**
     * Executes the main game loop for a single move by the current player.
     *
     * @return The resulting GameState after the move.
     */
    public GameState playTurn() {
        if (state != GameState.IN_PROGRESS) {
            LOGGER.warn("Attempted to play a turn when the game is already over: {}", state);
            return state;
        }

        Move move = null;
        boolean validMove = false;

        // Loop until a valid move is received (especially for HumanPlayer)
        while (!validMove) {
            move = currentPlayer.makeMove(board);
            if (move == null) {
                // Input error (HumanPlayer) - continue loop
                continue;
            }

            if (board.placeStone(move)) {
                validMove = true;
                LOGGER.info("Move made: {} at ({}, {})", currentPlayer.getName(), move.row() + 1, move.col() + 1);
            } else {
                LOGGER.warn("Invalid or occupied cell selected: ({}, {})", move.row() + 1, move.col() + 1);
                // Only HumanPlayer needs re-prompting here, AIPlayer should never suggest an invalid move.
                if (currentPlayer.equals(blackPlayer) && blackPlayer.getClass().getSimpleName().equals("HumanPlayer")) {
                    System.out.println("Cell is already occupied or coordinates are out of bounds. Try again.");
                } else if (currentPlayer.equals(whitePlayer) && whitePlayer.getClass().getSimpleName().equals("HumanPlayer")) {
                    System.out.println("Cell is already occupied or coordinates are out of bounds. Try again.");
                } else {
                    // For AI, an invalid move indicates an internal error or a full board check issue.
                    break;
                }
            }
        }

        if (!validMove) {
            // This happens if AI returns null or HumanPlayer breaks the loop abnormally
            LOGGER.error("Turn failed for player: {}", currentPlayer.getName());
            return state; // Game state remains unchanged
        }

        // Check for win condition
        if (rules.checkWin(board, move)) {
            state = GameState.getWinState(currentPlayer.getStone());
            LOGGER.info("Game Over: {} wins!", currentPlayer.getName());
        } else if (rules.isBoardFull(board)) {
            state = GameState.DRAW;
            LOGGER.info("Game Over: Draw.");
        } else {
            // Switch player
            currentPlayer = (currentPlayer == blackPlayer) ? whitePlayer : blackPlayer;
            LOGGER.debug("Player switched to {}", currentPlayer.getName());
        }

        return state;
    }

    /**
     * Executes a specific move for the current player.
     *
     * @param move The move to execute.
     * @return The resulting GameState after the move.
     */
    public GameState playTurn(Move move) {
        if (state != GameState.IN_PROGRESS) {
            LOGGER.warn("Attempted to play a turn when the game is already over: {}", state);
            return state;
        }

        // Place the stone on the board
        if (!board.placeStone(move)) {
            LOGGER.warn("Invalid or occupied cell selected: ({}, {})", move.row() + 1, move.col() + 1);
            return state; // Game state remains unchanged
        }

        LOGGER.info("Move made: {} at ({}, {})", currentPlayer.getName(), move.row() + 1, move.col() + 1);

        // Check for win condition
        if (rules.checkWin(board, move)) {
            state = GameState.getWinState(currentPlayer.getStone());
            LOGGER.info("Game Over: {} wins!", currentPlayer.getName());
        } else if (rules.isBoardFull(board)) {
            state = GameState.DRAW;
            LOGGER.info("Game Over: Draw.");
        } else {
            // Switch player
            currentPlayer = (currentPlayer == blackPlayer) ? whitePlayer : blackPlayer;
            LOGGER.debug("Player switched to {}", currentPlayer.getName());
        }

        return state;
    }

    /**
     * Executes an edit command on the board (e.g., placing/removing a stone manually).
     *
     * @param move The move object specifying the stone and location.
     * @return true if the edit was successful, false otherwise.
     */
    public boolean editBoard(Move move) {
        if (board.isValidCoordinate(move.row(), move.col())) {
            // For editing, we directly set the state, bypassing the validity check for "EMPTY"
            // This allows placing a stone on an empty spot, or using the Move stone to replace
            // an existing stone of a different color (simplified editing).
            CellState[][] stateArray = board.getBoardState();
            stateArray[move.row()][move.col()] = move.stone();
            LOGGER.info("Board edited: Stone {} placed at ({}, {})", move.stone(), move.row() + 1, move.col() + 1);
            return true;
        }
        return false;
    }

    /**
     * Saves the current board state to the database using the Memento pattern.
     *
     * @param name The name to save the board under.
     * @return true if successful, false otherwise.
     */
    public boolean saveBoardState(String name) {
        BoardMemento memento = board.saveState(); // Originator creates Memento
        return dbManager.saveBoard(name, memento); // Caretaker/Controller passes Memento to DB
    }

    /**
     * Loads a board state from the database and restores the game state.
     *
     * @param name The name of the board to load.
     * @return true if successful, false otherwise.
     */
    public boolean loadBoardState(String name) {
        Board tempBoard = new Board(board.getRows(), board.getCols()); // Create a dummy board for dimension check
        BoardMemento memento = dbManager.loadBoard(name, tempBoard); // Load Memento

        if (memento != null) {
            // Check if dimensions changed (i.e., we need a new Board object)
            if (memento.getRows() != board.getRows() || memento.getCols() != board.getCols()) {
                this.board = new Board(memento.getRows(), memento.getCols());
                // Update the board reference for both players
                this.blackPlayer.setBoard(this.board);
                this.whitePlayer.setBoard(this.board);
            }

            board.restoreState(memento);
            state = GameState.IN_PROGRESS; // Reset game state upon loading
            currentPlayer = blackPlayer; // Default to Black starting after load

            LOGGER.info("Board '{}' loaded and game state reset to IN_PROGRESS.", name);
            return true;
        }
        return false;
    }

    /**
     * Renders the board to the console.
     * (Normally UI handles this, but here the Controller provides it for the CLI)
     *
     * @return A string representation of the board.
     */
    public String displayBoard() {
        StringBuilder sb = new StringBuilder();
        int rows = board.getRows();
        int cols = board.getCols();

        // Column headers
        sb.append("   ");
        for (int c = 1; c <= cols; c++) {
            sb.append(String.format("%2d ", c));
        }
        sb.append("\n");

        // Top border
        sb.append("  +");
        sb.append("---".repeat(cols));
        sb.append("+\n");

        // Rows
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d|", r + 1)); // Row header
            for (int c = 0; c < cols; c++) {
                sb.append(String.format(" %s ", board.getCellState(r, c).toString()));
            }
            sb.append("|\n");
        }

        // Bottom border
        sb.append("  +");
        sb.append("---".repeat(cols));
        sb.append("+\n");

        return sb.toString();
    }

    // --- Getters ---

    /**
     * Gets the current game state.
     * @return The GameState.
     */
    public GameState getGameState() {
        return state;
    }

    /**
     * Gets the current player.
     * @return The Player whose turn it is.
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Gets the Black Player.
     * @return The Black Player.
     */
    public Player getBlackPlayer() {
        return blackPlayer;
    }

    /**
     * Gets the White Player.
     * @return The White Player.
     */
    public Player getWhitePlayer() {
        return whitePlayer;
    }
}