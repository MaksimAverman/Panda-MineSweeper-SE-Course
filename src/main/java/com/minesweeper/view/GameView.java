package com.minesweeper.view;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.GameManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Optional;

/**
 * GameView is the main game screen displaying both player boards and game statistics.
 * Composes StatsPanel (top), two BoardPanels (center), and control buttons (bottom).
 * 
 * Implements FR-UI-001: Display both game boards with tile states, player names,
 * active turn indicator, shared score/hearts, and unrevealed mine count per board.
 * Implements FR-UI-002: Game control options (new game, reset, exit).
 */
public class GameView extends BorderPane {
    
    private final GameManager gameManager;
    private final GameController gameController;
    private final StatsPanel statsPanel;
    private final BoardPanel player1Board;
    private final BoardPanel player2Board;
    
    // Navigation callbacks
    private Runnable onBackToMenu;
    private Runnable onNewGame;
    
    /**
     * Constructor for GameView.
     * 
     * @param gameManager The GameManager providing game state
     * @param gameController The GameController for handling actions
     */
    public GameView(GameManager gameManager, GameController gameController) {
        this.gameManager = gameManager;
        this.gameController = gameController;
        
        // Create components
        statsPanel = new StatsPanel();
        player1Board = new BoardPanel(1, gameManager.getPlayer1Name());
        player2Board = new BoardPanel(2, gameManager.getPlayer2Name());
        
        // Initialize boards
        player1Board.initializeBoard(gameManager.getBoard(1));
        player2Board.initializeBoard(gameManager.getBoard(2));
        
        // Set up click handlers
        setupClickHandlers();
        
        // Create boards container (center)
        HBox boardsContainer = new HBox(30);
        boardsContainer.setAlignment(Pos.CENTER);
        boardsContainer.setPadding(new Insets(20));
        boardsContainer.getChildren().addAll(player1Board, player2Board);
        HBox.setHgrow(player1Board, Priority.NEVER);
        HBox.setHgrow(player2Board, Priority.NEVER);
        
        // Create control panel (bottom)
        HBox controlPanel = createControlPanel();
        
        // Layout
        setTop(statsPanel);
        setCenter(boardsContainer);
        setBottom(controlPanel);
        
        // Background
        setStyle("-fx-background-color: linear-gradient(to bottom, #2c3e50, #34495e);");
        
        // Initial update
        refreshAll();
    }
    
    /**
     * Set up click handlers for both boards.
     */
    private void setupClickHandlers() {
        // Player 1 board handlers
        player1Board.setOnLeftClick((row, col) -> handleTileClick(1, row, col, false));
        player1Board.setOnRightClick((row, col) -> handleTileClick(1, row, col, true));
        
        // Player 2 board handlers
        player2Board.setOnLeftClick((row, col) -> handleTileClick(2, row, col, false));
        player2Board.setOnRightClick((row, col) -> handleTileClick(2, row, col, true));
    }
    
    /**
     * Handle a tile click event.
     * 
     * @param playerNum The player's board that was clicked
     * @param row The row of the clicked tile
     * @param col The column of the clicked tile
     * @param isRightClick true if right-click (flag), false if left-click (reveal)
     */
    private void handleTileClick(int playerNum, int row, int col, boolean isRightClick) {
        GameController.ActionResult result;
        
        if (isRightClick) {
            result = gameController.handleRightClick(playerNum, row, col);
        } else {
            result = gameController.handleLeftClick(playerNum, row, col);
            
            // Check for special tile activation after reveal
            if (result.isSuccess()) {
                checkForSpecialTileActivation(playerNum, row, col);
            }
        }
        
        if (!result.isSuccess()) {
            // Show feedback for invalid actions
            showActionFeedback(result.getMessage());
        }
        
        // Refresh the display
        refreshAll();
        
        // Check for game over
        checkGameOver();
    }
    
    /**
     * Check if the clicked tile is a special tile that needs activation.
     */
    private void checkForSpecialTileActivation(int playerNum, int row, int col) {
        com.minesweeper.model.tile.Tile tile = gameManager.getBoard(playerNum).getTile(row, col);
        
        if (tile instanceof com.minesweeper.model.tile.ActivatableTile) {
            com.minesweeper.model.tile.ActivatableTile aTile = (com.minesweeper.model.tile.ActivatableTile) tile;
            
            // If revealed but not activated, prompt user
            if (tile.isRevealed() && !aTile.isActivated()) {
                handleSpecialTileInteraction(playerNum, row, col, tile);
            }
        }
    }
    
    /**
     * Handle interaction with a special tile (Activation flow).
     */
    private void handleSpecialTileInteraction(int playerNum, int row, int col, com.minesweeper.model.tile.Tile tile) {
        int cost = gameManager.getDifficulty().getActivationCost();
        int currentScore = gameManager.getSharedScore();
        
        // Check points first
        if (currentScore < cost) {
            ActivationDialog.showInsufficientPoints(cost, currentScore);
            return;
        }
        
        String title = (tile instanceof com.minesweeper.model.tile.SurpriseTile) ? "Surprise Tile" : "Question Tile";
        String desc = "Activate this tile for " + cost + " points?";
        
        if (ActivationDialog.show(title, desc, cost)) {
            // Processing based on type
            if (tile instanceof com.minesweeper.model.tile.SurpriseTile) {
                GameController.ActionResult res = gameController.activateSurprise(playerNum, row, col);
                showActionFeedback(res.getMessage());
                if (res.isSuccess()) {
                    // Update stats feedback if hearts changed (optional, handled by refreshAll usually)
                    // But we can trigger the flash
                    statsPanel.showHeartConversionFeedback(); // Reuse this for generic feedback visual? Or create new?
                }
            } else if (tile instanceof com.minesweeper.model.tile.QuestionTile) {
                String[] question = gameController.getRandomQuestion();
                if (question != null) {
                    QuestionDialog qDialog = new QuestionDialog(question[0], new String[]{question[1], question[2], question[3], question[4]});
                    Optional<Integer> answer = qDialog.showAndWait();
                    
                    if (answer.isPresent()) {
                         GameController.ActionResult res = gameController.activateQuestion(playerNum, row, col, answer.get(), question);
                         showActionFeedback(res.getMessage());
                    } else {
                        showActionFeedback("Cancelled question.");
                    }
                } else {
                    showActionFeedback("No questions available.");
                }
            }
        }
    }
    
    /**
     * Show brief feedback for actions (can be enhanced with toast notifications).
     */
    private void showActionFeedback(String message) {
        // For now, just log. Can be enhanced with toast/snackbar
        System.out.println("Action feedback: " + message);
    }
    
    /**
     * Check if the game is over and show appropriate dialog.
     */
    private void checkGameOver() {
        if (gameManager.isGameOver()) {
            gameManager.endGame();
            showGameOverDialog();
        }
    }
    
    /**
     * Show game over dialog.
     * Implements FR-UI-007: Game Termination Display.
     */
    private void showGameOverDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Game Over");
        alert.setHeaderText("Game Over!");
        
        String message = String.format(
            "Final Score: %d\n" +
            "Remaining Hearts: %d\n\n" +
            "Player 1: %s\n" +
            "Player 2: %s",
            gameManager.getSharedScore(),
            gameManager.getSharedHearts(),
            gameManager.getPlayer1Name(),
            gameManager.getPlayer2Name()
        );
        alert.setContentText(message);
        
        ButtonType newGameBtn = new ButtonType("New Game");
        ButtonType menuBtn = new ButtonType("Main Menu");
        alert.getButtonTypes().setAll(newGameBtn, menuBtn);
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent()) {
            if (result.get() == newGameBtn && onNewGame != null) {
                onNewGame.run();
            } else if (result.get() == menuBtn && onBackToMenu != null) {
                onBackToMenu.run();
            }
        }
    }
    
    /**
     * Create the control panel with game buttons.
     */
    private HBox createControlPanel() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #1a252f;");
        
        Button menuButton = createControlButton("Main Menu", "#95a5a6");
        menuButton.setOnAction(e -> {
            if (onBackToMenu != null) {
                confirmAndExit();
            }
        });
        
        Button resetButton = createControlButton("Reset Game", "#e67e22");
        resetButton.setOnAction(e -> resetGame());
        
        Button newGameButton = createControlButton("New Game", "#27ae60");
        newGameButton.setOnAction(e -> {
            if (onNewGame != null) {
                onNewGame.run();
            }
        });
        
        // Spacers
        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        
        panel.getChildren().addAll(menuButton, leftSpacer, resetButton, rightSpacer, newGameButton);
        
        return panel;
    }
    
    /**
     * Create a styled control button.
     */
    private Button createControlButton(String text, String color) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        button.setPrefHeight(35);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        
        String hoverColor = darkenColor(color);
        button.setOnMouseEntered(e -> 
            button.setStyle(
                "-fx-background-color: " + hoverColor + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        button.setOnMouseExited(e -> 
            button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        
        return button;
    }
    
    /**
     * Darken a color for hover effects.
     */
    private String darkenColor(String color) {
        switch (color) {
            case "#95a5a6": return "#7f8c8d";
            case "#e67e22": return "#d35400";
            case "#27ae60": return "#1e8449";
            default: return color;
        }
    }
    
    /**
     * Confirm before exiting to menu.
     */
    private void confirmAndExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Exit");
        alert.setHeaderText("Return to Main Menu?");
        alert.setContentText("Your current game progress will be lost.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (onBackToMenu != null) {
                onBackToMenu.run();
            }
        }
    }
    
    /**
     * Reset the current game.
     * Implements FR-INIT-007: Reset Current Game.
     */
    private void resetGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reset Game");
        alert.setHeaderText("Reset the current game?");
        alert.setContentText("This will restart with the same players and difficulty.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            gameManager.resetCurrentGame();
            
            // Re-initialize boards
            player1Board.initializeBoard(gameManager.getBoard(1));
            player2Board.initializeBoard(gameManager.getBoard(2));
            
            refreshAll();
        }
    }
    
    /**
     * Refresh all UI components with current game state.
     */
    public void refreshAll() {
        // Update stats panel
        statsPanel.updateStats(
            gameManager.getPlayer1Name(),
            gameManager.getPlayer2Name(),
            gameManager.getSharedScore(),
            gameManager.getSharedHearts(),
            gameManager.getActivePlayerNum()
        );
        
        // Update board active states
        int activePlayer = gameManager.getActivePlayerNum();
        player1Board.setActive(activePlayer == 1);
        player2Board.setActive(activePlayer == 2);
        
        // Refresh board tiles
        player1Board.refreshBoard();
        player2Board.refreshBoard();
    }
    
    /**
     * Set the callback for returning to main menu.
     * 
     * @param callback The callback to invoke
     */
    public void setOnBackToMenu(Runnable callback) {
        this.onBackToMenu = callback;
    }
    
    /**
     * Set the callback for starting a new game.
     * 
     * @param callback The callback to invoke
     */
    public void setOnNewGame(Runnable callback) {
        this.onNewGame = callback;
    }
}

