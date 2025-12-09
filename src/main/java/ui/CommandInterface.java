package com.gomoku.ui;

import com.gomoku.game.GameController;
import com.gomoku.game.GameState;
import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.player.AIPlayer;
import com.gomoku.player.HumanPlayer;
import com.gomoku.database.DatabaseManager;

import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles user interaction via the command line, interpreting commands and
 * delegating actions to the GameController.
 */
public class CommandInterface {
    private static final Logger LOGGER = LoggerFactory.getLogger(CommandInterface.class);
    private final Scanner scanner;
    private GameController controller;
    private final DatabaseManager dbManager;

    private static final int DEFAULT_ROWS = 15;
    private static final int DEFAULT_COLS = 15;

    /**
     * Constructs the CommandInterface, initializing the scanner and database.
     *
     * @param dbManager The initialized DatabaseManager.
     */
    public CommandInterface(DatabaseManager dbManager) {
        this.scanner = new Scanner(System.in);
        this.dbManager = dbManager;
        initializeGame(DEFAULT_ROWS, DEFAULT_COLS);
    }

    /**
     * Initializes the GameController with a new board and default players (Human vs. AI).
     *
     * @param rows The number of rows for the new board.
     * @param cols The number of columns for the new board.
     */
    private void initializeGame(int rows, int cols) {
        Board board = new Board(rows, cols);
        HumanPlayer humanPlayer = new HumanPlayer("Human", CellState.BLACK, scanner);
        AIPlayer aiPlayer = new AIPlayer("AI Random", CellState.WHITE);
        this.controller = new GameController(board, humanPlayer, aiPlayer, dbManager);
        LOGGER.info("Game initialized with a {}x{} board. Human (X) vs AI (O).", rows, cols);
    }

    /**
     * Starts the main command-line interaction loop.
     */
    public void start() {
        printWelcome();
        boolean running = true;
        while (running) {
            System.out.println("\n--- Gomoku Game ---");
            System.out.println("Current Player: " + controller.getCurrentPlayer().getName() + " (" + controller.getCurrentPlayer().getStone() + ")");
            System.out.println(controller.displayBoard());
            System.out.print("Enter command (play, edit, new, save, load, help, quit): ");
            String command = scanner.nextLine().trim().toLowerCase();

            running = processCommand(command);
        }
        System.out.println("Thank you for playing Gomoku!");
    }

    /**
     * Processes a single command entered by the user.
     *
     * @param command The command string.
     * @return true if the program should continue running, false to quit.
     */
    private boolean processCommand(String command) {
        try {
            switch (command.split("\\s+")[0]) {
                case "play" -> handlePlayCommand();
                case "continuous" -> handleContinuousPlayCommand();
                case "edit" -> handleEditCommand();
                case "new" -> handleNewCommand();
                case "save" -> handleSaveCommand();
                case "load" -> handleLoadCommand();
                case "help" -> printHelp();
                case "quit" -> { return false; }
                default -> System.out.println("Unknown command. Type 'help' for available commands.");
            }
        } catch (Exception e) {
            LOGGER.error("An error occurred during command execution: {}", e.getMessage());
            System.out.println("An unexpected error occurred. See log for details.");
        }
        return true;
    }

    /**
     * Handles the 'play' command to advance the game state.
     */
    private void handlePlayCommand() {
        if (controller.getGameState() != GameState.IN_PROGRESS) {
            // Show the specific game over message first
            printGameOverMessage(controller.getGameState());
            System.out.println("Start a 'new' game.");
            return;
        }

        // Human Player's Turn
        GameState state = controller.playTurn();
        System.out.println(controller.displayBoard());

        if (state != GameState.IN_PROGRESS) {
            printGameOverMessage(state);
            return;
        }

        // AI Player's Turn (only if game is still IN_PROGRESS)
        if (controller.getCurrentPlayer() instanceof AIPlayer) {
            System.out.println("AI Random is making a move...");
            state = controller.playTurn();
            System.out.println(controller.displayBoard());

            if (state != GameState.IN_PROGRESS) {
                printGameOverMessage(state);
            }
        }
    }

    /**
     * Handles the 'continuous' command to play until the game is over.
     */
    private void handleContinuousPlayCommand() {
        if (controller.getGameState() != GameState.IN_PROGRESS) {
            // Show the specific game over message first
            printGameOverMessage(controller.getGameState());
            System.out.println("Start a 'new' game.");
            return;
        }

        System.out.println("Entering continuous play mode. Enter moves as row col (e.g., '8 8'). Type 'exit' to return to main menu.");
        
        while (controller.getGameState() == GameState.IN_PROGRESS) {
            // Show current player
            System.out.printf("%s's turn (%s). Enter move (row col) or 'exit': ", 
                controller.getCurrentPlayer().getName(), 
                controller.getCurrentPlayer().getStone().toString());
            
            // Get user input
            String input = scanner.nextLine().trim();
            
            // Check for exit command
            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Exiting continuous play mode.");
                break;
            }
            
            // Parse the move
            try {
                String[] parts = input.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Invalid input format. Please enter two numbers separated by a space (e.g., 5 5).");
                    continue;
                }

                // Convert 1-based input to 0-based coordinates
                int row = Integer.parseInt(parts[0]) - 1;
                int col = Integer.parseInt(parts[1]) - 1;
                
                // Create move
                Move move = new Move(row, col, controller.getCurrentPlayer().getStone());
                
                // Execute the move
                GameState state = controller.playTurn(move);
                System.out.println(controller.displayBoard());
                
                // Check if game is over
                if (state != GameState.IN_PROGRESS) {
                    printGameOverMessage(state);
                    break;
                }
                
                // If it's AI's turn, let AI make a move
                if (controller.getGameState() == GameState.IN_PROGRESS && 
                    controller.getCurrentPlayer() instanceof AIPlayer) {
                    System.out.println("AI Random is making a move...");
                    state = controller.playTurn();
                    System.out.println(controller.displayBoard());
                    
                    if (state != GameState.IN_PROGRESS) {
                        printGameOverMessage(state);
                        break;
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input format. Please enter two numbers separated by a space (e.g., 5 5).");
            } catch (Exception e) {
                System.out.println("An error occurred while processing your move: " + e.getMessage());
            }
        }
    }

    /**
     * Handles the 'edit' command to manually place or remove stones on the board.
     * Format: edit [row] [col] [stone] (stone is X/O/-)
     */
    private void handleEditCommand() {
        System.out.print("Edit: Enter row col stone (X for Black, O for White, - for Empty, e.g., 5 5 X): ");
        String[] parts = scanner.nextLine().trim().toUpperCase().split("\\s+");

        if (parts.length != 3) {
            System.out.println("Invalid edit format. Use: row col stone (X/O/-)");
            return;
        }

        try {
            int row = Integer.parseInt(parts[0]) - 1;
            int col = Integer.parseInt(parts[1]) - 1;
            CellState stone = switch (parts[2]) {
                case "X" -> CellState.BLACK;
                case "O" -> CellState.WHITE;
                case "-" -> CellState.EMPTY;
                default -> throw new IllegalArgumentException("Invalid stone. Use X, O, or -.");
            };

            // Use the Move object for transport, even though it's an "edit"
            Move editMove = new Move(row, col, stone);
            if (controller.editBoard(editMove)) {
                System.out.println("Board updated successfully.");
            } else {
                System.out.println("Invalid coordinates for editing.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Row and column must be numbers.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    /**
     * Handles the 'new' command to start a new game with an optional board size.
     * Format: new [rows] [cols] (e.g., new 19 19)
     */
    private void handleNewCommand() {
        System.out.print("New game: Enter board size (rows cols) or press Enter for default 15 15: ");
        String line = scanner.nextLine().trim();
        int newRows = DEFAULT_ROWS;
        int newCols = DEFAULT_COLS;

        try {
            if (!line.isEmpty()) {
                String[] parts = line.split("\\s+");
                if (parts.length != 2) {
                    System.out.println("Invalid size format. Using default 15 15.");
                } else {
                    newRows = Integer.parseInt(parts[0]);
                    newCols = Integer.parseInt(parts[1]);
                    if (newRows < 5 || newCols < 5) {
                        System.out.println("Board size must be at least 5x5. Using default 15 15.");
                        newRows = DEFAULT_ROWS;
                        newCols = DEFAULT_COLS;
                    }
                }
            }
            initializeGame(newRows, newCols);
            System.out.printf("New game started on a %dx%d board.\n", newRows, newCols);

        } catch (NumberFormatException e) {
            System.out.println("Invalid numbers entered. Starting default 15x15 game.");
            initializeGame(DEFAULT_ROWS, DEFAULT_COLS);
        }
    }

    /**
     * Handles the 'save' command.
     */
    private void handleSaveCommand() {
        System.out.print("Enter a name to save the board under: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Save name cannot be empty.");
            return;
        }

        if (controller.saveBoardState(name)) {
            System.out.printf("Board saved as '%s'.\n", name);
        } else {
            System.out.println("Failed to save board. Check log for database errors.");
        }
    }

    /**
     * Handles the 'load' command.
     */
    private void handleLoadCommand() {
        System.out.print("Enter the name of the board to load: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Load name cannot be empty.");
            return;
        }

        if (controller.loadBoardState(name)) {
            System.out.printf("Board '%s' loaded successfully. Game is IN_PROGRESS.\n", name);
        } else {
            System.out.println("Failed to load board. Check log and ensure the name exists.");
        }
    }

    /**
     * Prints the welcome message.
     */
    private void printWelcome() {
        System.out.println("******************************************");
        System.out.println("* Welcome to Gomoku! (5-in-a-row)        *");
        System.out.println("* Player X (Human) vs Player O (AI)      *");
        System.out.println("******************************************");
        printHelp();
    }

    /**
     * Prints the help message.
     */
    private void printHelp() {
        System.out.println("\nAvailable Commands:");
        System.out.println("  play              : Make a move (Human is prompted for row col).");
        System.out.println("  continuous        : Play continuously until game over (no need to type 'play' repeatedly).");
        System.out.println("  edit [r] [c] [s]  : Edit a cell (r=row, c=col, s=X/O/-). E.g., edit 5 5 X.");
        System.out.println("  new [r] [c]       : Start a new game (optional size, default 15 15).");
        System.out.println("  save [name]       : Save the current board state to the database.");
        System.out.println("  load [name]       : Load a saved board state from the database.");
        System.out.println("  help              : Show this help message.");
        System.out.println("  quit              : Exit the program.");
    }

    /**
     * Prints the game over message based on the final state.
     *
     * @param state The final GameState.
     */
    private void printGameOverMessage(GameState state) {
        System.out.println("\n******************************************");
        switch (state) {
            case BLACK_WINS -> System.out.println("* GAME OVER: Human (X) WINS! *");
            case WHITE_WINS -> System.out.println("* GAME OVER: AI (O) WINS! *");
            case DRAW -> System.out.println("* GAME OVER: DRAW! *");
            default -> { /* Should not happen */ }
        }
        System.out.println("******************************************");
    }
}