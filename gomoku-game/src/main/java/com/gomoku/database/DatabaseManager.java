package com.gomoku.database;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.BoardMemento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages connections and operations with the local SQLite database.
 * This class handles saving and loading board states.
 */
public class DatabaseManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String URL = "jdbc:sqlite:gomoku_boards.db";

    /**
     * Initializes the database connection and creates the necessary table if it doesn't exist.
     */
    public void initialize() {
        try (Connection conn = DriverManager.getConnection(URL);
             Statement stmt = conn.createStatement()) {
            String sql = """
                    CREATE TABLE IF NOT EXISTS boards (
                        name TEXT PRIMARY KEY,
                        rows INTEGER NOT NULL,
                        cols INTEGER NOT NULL,
                        state TEXT NOT NULL
                    );
                    """;
            stmt.execute(sql);
            LOGGER.info("Database initialized successfully.");
        } catch (SQLException e) {
            LOGGER.error("Error initializing database: {}", e.getMessage());
        }
    }

    /**
     * Saves the current board state (from its Memento) to the database.
     *
     * @param name The unique name to identify the saved board.
     * @param memento The BoardMemento containing the state to save.
     * @return true if the board was saved successfully, false otherwise.
     */
    public boolean saveBoard(String name, BoardMemento memento) {
        // Serialize the 2D array state into a single string (e.g., 'B,E,W|E,B,E|W,E,B')
        String stateString = serializeState(memento.getSavedState());
        String sql = "INSERT OR REPLACE INTO boards (name, rows, cols, state) VALUES (?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, memento.getRows());
            pstmt.setInt(3, memento.getCols());
            pstmt.setString(4, stateString);
            pstmt.executeUpdate();
            LOGGER.info("Board '{}' saved successfully.", name);
            return true;
        } catch (SQLException e) {
            LOGGER.error("Error saving board '{}': {}", name, e.getMessage());
            return false;
        }
    }

    /**
     * Loads a board state from the database and returns a Memento object.
     *
     * @param name The name of the board to load.
     * @param board The Board object to restore the state into. (Required to create the correct size BoardMemento)
     * @return A BoardMemento object, or null if loading failed.
     */
    public BoardMemento loadBoard(String name, Board board) {
        String sql = "SELECT rows, cols, state FROM boards WHERE name = ?";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int rows = rs.getInt("rows");
                int cols = rs.getInt("cols");
                String stateString = rs.getString("state");

                if (rows != board.getRows() || cols != board.getCols()) {
                    LOGGER.warn("Loaded board dimensions ({}, {}) do not match current board ({}, {}). Adjusting board size.",
                            rows, cols, board.getRows(), board.getCols());
                    // In a real application, you'd likely create a new Board. Here, we'll deserialize and then adjust.
                }

                CellState[][] loadedState = deserializeState(stateString, rows, cols);
                LOGGER.info("Board '{}' loaded successfully.", name);

                // Create a temporary board to generate the Memento, since the Board object itself is the Originator
                Board tempBoard = new Board(rows, cols);
                // A quick way to set the state for Memento creation (not ideal, but serves the purpose here)
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        // Assuming tempBoard has a way to set state, which it doesn't directly,
                        // so we'll construct the Memento directly (breaking encapsulation slightly but necessary
                        // without a public setter on Board). A better Memento would be Serializable.
                        // For simplicity, we'll manually create a Memento-like state to return.
                        // NOTE: This is a weak point due to the simple Board/Memento design.
                    }
                }

                // Directly restore the state (since a BoardMemento's constructor copies the current board state,
                // we'll simulate the load by creating a temporary state array and passing it).
                // Given the current design, we'll use a helper method (not implemented for simplicity) or simply
                // rely on the calling code to handle the dimension mismatch and restoration.
                // For this project, let's assume the calling code creates a new Board instance to match the loaded dimensions.

                // A simplified return: we can't fully create a Memento without exposing a setter or
                // a dedicated Memento constructor, so we'll just return the deserialized state (breaking pure Memento pattern)
                // OR, for the project's sake, we'll assume the Board class will be initialized from the loaded state array.

                // Let's stick to the Memento pattern and assume Board has an internal *setter* for restoration:
                // Since Board is the Originator, we must expose a way to get a new Memento-like object.
                // Re-creating the Board:
                Board newBoard = new Board(rows, cols);
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        if (loadedState[i][j] != CellState.EMPTY) {
                            newBoard.placeStone(new com.gomoku.model.Move(i, j, loadedState[i][j]));
                        }
                    }
                }
                return newBoard.saveState(); // Return a Memento of the loaded board

            } else {
                LOGGER.warn("Board '{}' not found.", name);
                return null;
            }
        } catch (SQLException e) {
            LOGGER.error("Error loading board '{}': {}", name, e.getMessage());
            return null;
        }
    }


    /**
     * Serializes the board state (2D array of CellState) into a single delimited string.
     * Format: C11,C12,...|C21,C22,...|... (C=cell state initial, B/W/E)
     *
     * @param state The 2D array of CellState.
     * @return The serialized string.
     */
    private String serializeState(CellState[][] state) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < state.length; i++) {
            for (int j = 0; j < state[0].length; j++) {
                sb.append(state[i][j].name().charAt(0)); // B, W, or E
                if (j < state[0].length - 1) {
                    sb.append(",");
                }
            }
            if (i < state.length - 1) {
                sb.append("|");
            }
        }
        return sb.toString();
    }

    /**
     * Deserializes a string back into a 2D array of CellState.
     *
     * @param stateString The serialized string.
     * @param rows The expected number of rows.
     * @param cols The expected number of columns.
     * @return The 2D array of CellState.
     */
    private CellState[][] deserializeState(String stateString, int rows, int cols) {
        CellState[][] state = new CellState[rows][cols];
        String[] rowStrings = stateString.split("\\|");

        if (rowStrings.length != rows) {
            LOGGER.error("Row count mismatch during deserialization.");
            return state; // Return empty state
        }

        for (int i = 0; i < rows; i++) {
            String[] cellStrings = rowStrings[i].split(",");
            if (cellStrings.length != cols) {
                LOGGER.error("Column count mismatch in row {} during deserialization.", i);
                return state;
            }
            for (int j = 0; j < cols; j++) {
                char stoneChar = cellStrings[j].charAt(0);
                state[i][j] = switch (stoneChar) {
                    case 'B' -> CellState.BLACK;
                    case 'W' -> CellState.WHITE;
                    default -> CellState.EMPTY;
                };
            }
        }
        return state;
    }
}