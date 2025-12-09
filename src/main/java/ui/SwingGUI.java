package com.gomoku.ui;

import com.gomoku.game.GameController;
import com.gomoku.game.GameState;
import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.player.AIPlayer;
import com.gomoku.player.HumanPlayer;
import com.gomoku.database.DatabaseManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Scanner;

public class SwingGUI extends JFrame {
    private static final int DEFAULT_ROWS = 15;
    private static final int DEFAULT_COLS = 15;
    private static final int CELL_SIZE = 30;
    
    private GameController controller;
    private DatabaseManager dbManager;
    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JButton newGameButton;
    private JButton saveButton;
    private JButton loadButton;
    private JTextField saveNameField;
    private JTextField loadNameField;
    private JComboBox<String> boardSizeCombo;
    
    public SwingGUI(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        initializeGame(DEFAULT_ROWS, DEFAULT_COLS);
        initializeUI();
    }
    
    private void initializeGame(int rows, int cols) {
        Board board = new Board(rows, cols);
        // We need to create a special human player that doesn't rely on command line input
        HumanPlayer humanPlayer = new HumanPlayer("Human", CellState.BLACK, new Scanner(System.in)) {
            @Override
            public Move makeMove(Board board) {
                // In GUI mode, we handle moves directly through mouse clicks
                // This method should never be called in GUI mode
                return null;
            }
        };
        AIPlayer aiPlayer = new AIPlayer("AI Random", CellState.WHITE);
        this.controller = new GameController(board, humanPlayer, aiPlayer, dbManager);
    }
    
    private void initializeUI() {
        setTitle("Gomoku Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        newGameItem.addActionListener(e -> showNewGameDialog());
        exitItem.addActionListener(e -> System.exit(0));
        
        gameMenu.add(newGameItem);
        gameMenu.add(exitItem);
        menuBar.add(gameMenu);
        setJMenuBar(menuBar);
        
        // Create board panel
        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);
        
        // Create control panel
        JPanel controlPanel = new JPanel(new FlowLayout());
        
        newGameButton = new JButton("New Game");
        saveButton = new JButton("Save");
        loadButton = new JButton("Load");
        saveNameField = new JTextField(10);
        loadNameField = new JTextField(10);
        
        String[] boardSizes = {"15x15", "10x10", "19x19"};
        boardSizeCombo = new JComboBox<>(boardSizes);
        boardSizeCombo.setSelectedIndex(0);
        
        newGameButton.addActionListener(e -> showNewGameDialog());
        saveButton.addActionListener(e -> saveGame());
        loadButton.addActionListener(e -> loadGame());
        
        controlPanel.add(new JLabel("Board Size:"));
        controlPanel.add(boardSizeCombo);
        controlPanel.add(newGameButton);
        controlPanel.add(new JLabel("Save as:"));
        controlPanel.add(saveNameField);
        controlPanel.add(saveButton);
        controlPanel.add(new JLabel("Load:"));
        controlPanel.add(loadNameField);
        controlPanel.add(loadButton);
        
        add(controlPanel, BorderLayout.NORTH);
        
        // Create status panel
        statusLabel = new JLabel("Current Player: Human (X)");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void showNewGameDialog() {
        String[] options = {"10x10", "15x15", "19x19"};
        String selected = (String) JOptionPane.showInputDialog(
            this,
            "Select board size:",
            "New Game",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[1]
        );
        
        if (selected != null) {
            int rows, cols;
            switch (selected) {
                case "10x10":
                    rows = cols = 10;
                    break;
                case "15x15":
                    rows = cols = 15;
                    break;
                case "19x19":
                    rows = cols = 19;
                    break;
                default:
                    rows = cols = 15;
            }
            
            initializeGame(rows, cols);
            boardPanel.updateBoard();
            updateStatus();
        }
    }
    
    private void saveGame() {
        String name = saveNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name for the save.");
            return;
        }
        
        if (controller.saveBoardState(name)) {
            JOptionPane.showMessageDialog(this, "Game saved successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save game.");
        }
    }
    
    private void loadGame() {
        String name = loadNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a name to load.");
            return;
        }
        
        if (controller.loadBoardState(name)) {
            boardPanel.updateBoard();
            updateStatus();
            JOptionPane.showMessageDialog(this, "Game loaded successfully!");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to load game. Check if the name exists.");
        }
    }
    
    private void updateStatus() {
        if (controller.getGameState() != GameState.IN_PROGRESS) {
            String message = "";
            switch (controller.getGameState()) {
                case BLACK_WINS:
                    message = "GAME OVER: Human (X) WINS!";
                    break;
                case WHITE_WINS:
                    message = "GAME OVER: AI (O) WINS!";
                    break;
                case DRAW:
                    message = "GAME OVER: DRAW!";
                    break;
            }
            statusLabel.setText(message);
        } else {
            String currentPlayer = controller.getCurrentPlayer().getName();
            String stone = controller.getCurrentPlayer().getStone().toString();
            statusLabel.setText("Current Player: " + currentPlayer + " (" + stone + ")");
        }
    }
    
    private void makeHumanMove(int row, int col) {
        if (controller.getGameState() != GameState.IN_PROGRESS) {
            JOptionPane.showMessageDialog(this, "Game is over. Start a new game.");
            return;
        }
        
        // Create a move for the human player
        Move move = new Move(row, col, CellState.BLACK);
        
        // Let the controller process the move (this will update the board and switch players)
        GameState state = controller.playTurn(move);
        boardPanel.updateBoard();
        updateStatus();
        
        // Check if game ended after human move
        if (state != GameState.IN_PROGRESS) {
            showGameOverMessage(state);
            return;
        }
        
        // Check if it's now the AI's turn
        if (controller.getCurrentPlayer() instanceof AIPlayer) {
            // AI's turn - use SwingUtilities.invokeLater to avoid blocking the UI
            SwingUtilities.invokeLater(() -> {
                statusLabel.setText("AI is thinking...");
                repaint();
                
                // Small delay to show AI is "thinking"
                Timer timer = new Timer(500, e -> {
                    GameState aiState = controller.playTurn();
                    boardPanel.updateBoard();
                    updateStatus();
                    if (aiState != GameState.IN_PROGRESS) {
                        showGameOverMessage(aiState);
                    }
                });
                timer.setRepeats(false);
                timer.start();
            });
        }
    }
    
    private void showGameOverMessage(GameState state) {
        String message = "";
        switch (state) {
            case BLACK_WINS:
                message = "GAME OVER: Human (X) WINS!";
                break;
            case WHITE_WINS:
                message = "GAME OVER: AI (O) WINS!";
                break;
            case DRAW:
                message = "GAME OVER: DRAW!";
                break;
            default:
                return; // Not a game ending state
        }
        JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }
    
    class BoardPanel extends JPanel {
        private static final int MARGIN = 30;
        
        public BoardPanel() {
            setBackground(Color.YELLOW);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    // Calculate cell size based on current board dimensions
                    int rows = controller.getBlackPlayer().getBoard().getRows();
                    int cols = controller.getBlackPlayer().getBoard().getCols();
                    
                    int cellWidth = (getWidth() - 2 * MARGIN) / cols;
                    int cellHeight = (getHeight() - 2 * MARGIN) / rows;
                    int cellSize = Math.min(cellWidth, cellHeight);
                    
                    int boardWidth = cols * cellSize;
                    int boardHeight = rows * cellSize;
                    
                    int offsetX = (getWidth() - boardWidth) / 2;
                    int offsetY = (getHeight() - boardHeight) / 2;
                    
                    // Check if click is within board boundaries
                    if (e.getX() >= offsetX && e.getX() <= offsetX + boardWidth &&
                        e.getY() >= offsetY && e.getY() <= offsetY + boardHeight) {
                        
                        int col = (e.getX() - offsetX) / cellSize;
                        int row = (e.getY() - offsetY) / cellSize;
                        
                        if (row >= 0 && row < rows && col >= 0 && col < cols) {
                            makeHumanMove(row, col);
                        }
                    }
                }
            });
        }
        
        @Override
        public Dimension getPreferredSize() {
            int rows = controller.getBlackPlayer().getBoard().getRows();
            int cols = controller.getBlackPlayer().getBoard().getCols();
            return new Dimension(cols * CELL_SIZE + 2 * MARGIN, rows * CELL_SIZE + 2 * MARGIN);
        }
        
        public void updateBoard() {
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawBoard(g);
        }
        
        private void drawBoard(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int rows = controller.getBlackPlayer().getBoard().getRows();
            int cols = controller.getBlackPlayer().getBoard().getCols();
            
            int width = getWidth();
            int height = getHeight();
            
            int cellWidth = (width - 2 * MARGIN) / cols;
            int cellHeight = (height - 2 * MARGIN) / rows;
            int cellSize = Math.min(cellWidth, cellHeight);
            
            int boardWidth = cols * cellSize;
            int boardHeight = rows * cellSize;
            
            int offsetX = (width - boardWidth) / 2;
            int offsetY = (height - boardHeight) / 2;
            
            // Draw grid lines
            g2d.setColor(Color.BLACK);
            for (int i = 0; i <= rows; i++) {
                int y = offsetY + i * cellSize;
                g2d.drawLine(offsetX, y, offsetX + boardWidth, y);
            }
            
            for (int j = 0; j <= cols; j++) {
                int x = offsetX + j * cellSize;
                g2d.drawLine(x, offsetY, x, offsetY + boardHeight);
            }
            
            // Draw stones
            Board board = controller.getBlackPlayer().getBoard();
            for (int row = 0; row < rows; row++) {
                for (int col = 0; col < cols; col++) {
                    CellState state = board.getCellState(row, col);
                    if (state != CellState.EMPTY) {
                        int x = offsetX + col * cellSize + cellSize / 2;
                        int y = offsetY + row * cellSize + cellSize / 2;
                        int radius = cellSize / 2 - 2;
                        
                        if (state == CellState.BLACK) {
                            g2d.setColor(Color.BLACK);
                        } else {
                            g2d.setColor(Color.WHITE);
                        }
                        
                        g2d.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
                        g2d.setColor(Color.BLACK);
                        g2d.drawOval(x - radius, y - radius, 2 * radius, 2 * radius);
                    }
                }
            }
            
            g2d.dispose();
        }
    }
}