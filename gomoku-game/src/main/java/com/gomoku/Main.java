package com.gomoku;

import com.gomoku.database.DatabaseManager;
import com.gomoku.ui.CommandInterface;
import com.gomoku.ui.SwingGUI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * The main entry point for the Gomoku application.
 * Initializes the database and starts the command-line interface.
 */
public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    /**
     * Main method to run the Gomoku game.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        LOGGER.info("Gomoku application starting...");

        // 1. Initialize Database
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initialize();

        // 2. Check if we should start GUI or command line interface
        if (args.length > 0 && args[0].equalsIgnoreCase("gui")) {
            // Start GUI
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception e) {
                    LOGGER.warn("Could not set system look and feel: {}", e.getMessage());
                }
                // Create and show the GUI
                new SwingGUI(dbManager);
            });
        } else {
            // Start command line interface (default)
            CommandInterface ui = new CommandInterface(dbManager);
            ui.start();
        }
    }
}