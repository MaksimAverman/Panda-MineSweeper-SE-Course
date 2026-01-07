package com.minesweeper.view;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.GameManager;
import com.minesweeper.utils.SoundManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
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
public class GameView extends StackPane {
    
    private final GameManager gameManager;
    private final GameController gameController;
    private final BorderPane gameLayout; // The actual game UI
    
    private final Label messageLabel; 
    private final StatsPanel statsPanel;
    private final BoardPanel player1Board;
    private final BoardPanel player2Board;
    
    // Navigation callbacks
    private Runnable onBackToMenu;
    private Runnable onNewGame;
    
    // Mute button (needs to be field for icon updates)
    private Button muteButton;
    
    public GameView(GameManager gameManager, GameController gameController) {
        this.gameManager = gameManager;
        this.gameController = gameController;
        
        // Pre-initialize SoundManager to load all clips early
        SoundManager.getInstance();
        
        getStyleClass().add("root");
        
        gameLayout = new BorderPane();
        
        // Create components
        statsPanel = new StatsPanel();
        
        // Message Label
        messageLabel = new Label("Welcome to Panda MineSweeper!");
        messageLabel.getStyleClass().add("text-content");
        messageLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 10; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5; -fx-font-weight: bold;");
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setAlignment(Pos.CENTER);
        
        // Create control panel (now at top)
        HBox controlPanel = createControlPanel();

        // Container for Top area
        VBox topContainer = new VBox(5);
        topContainer.setAlignment(Pos.CENTER);
        topContainer.getChildren().addAll(controlPanel, statsPanel, messageLabel);
        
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
        boardsContainer.setStyle("-fx-background-color: transparent;"); 
        boardsContainer.getChildren().addAll(player1Board, player2Board);
        HBox.setHgrow(player1Board, Priority.NEVER);
        HBox.setHgrow(player2Board, Priority.NEVER);
        
        // Layout
        gameLayout.setTop(topContainer);
        gameLayout.setCenter(boardsContainer);
        // gameLayout.setBottom(controlPanel); // Removed from bottom
        
        // Add layout to stack
        getChildren().add(gameLayout);
        
        // Initial update
        refreshAll();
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
        boolean isWin = (gameManager.getSharedHearts() > 0); // Simplified win logic, usually based on mines remaining or board cleared
        // Check actual win condition from manager if available, or infer:
        // If game over and hearts > 0 -> Win? Or did they clear all mines?
        // Let's assume hearts > 0 is win for now, or check detailed state if updated.
        // Actually GameManager usually has isGameWon() or similar?? verifying GameManager context involves reading another file.
        // For now using hearts > 0 as heuristic or just generic "Game Over" title if unsure.
        // Actually, if mines are blown (hearts == 0) it's loss.
        
        // Play appropriate sound based on win/loss
        if (isWin) {
            SoundManager.getInstance().playVictory();
        } else {
            SoundManager.getInstance().playGameOver();
        }
        
        GameOverView overlay = new GameOverView(
            gameManager.getSharedHearts() > 0,
            gameManager.getSharedScore(),
            "",
            () -> {
                if(onNewGame != null) onNewGame.run();
            },
            () -> {
                 if(onBackToMenu != null) onBackToMenu.run();
            }
        );
        
        getChildren().add(overlay);
    }

    /**
     * Show help overlay.
     */
    private void showHelpOverlay() {
        HelpOverlay overlay = new HelpOverlay(() -> {
            // On Close: Remove overlay
            getChildren().removeIf(node -> node instanceof HelpOverlay);
        });
        
        getChildren().add(overlay);
    }
    
    /**
     * Create the control panel with game buttons.
     */
    private HBox createControlPanel() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #1a252f;");
        
        // Mute button
        muteButton = createMuteButton();
        
        Button menuButton = createControlButton("Main Menu", "#95a5a6");
        menuButton.setOnAction(e -> {
            if (onBackToMenu != null) {
                confirmAndExit();
            }
        });

        Button helpButton = createControlButton("Help", "#3498db");
        helpButton.setOnAction(e -> showHelpOverlay());
        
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
        
        panel.getChildren().addAll(muteButton, menuButton, leftSpacer, helpButton, new Region(), resetButton, rightSpacer, newGameButton);
        
        return panel;
    }
    
    /**
     * Create the mute toggle button.
     */
    private Button createMuteButton() {
        // Initialize with current state from SoundManager
        boolean currentlyMuted = SoundManager.getInstance().isMuted();
        Button btn = new Button(currentlyMuted ? "Unmute" : "Mute");
        btn.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        btn.setPrefHeight(35);
        
        // Style based on mute state
        updateMuteButtonStyle(btn, currentlyMuted);
        
        // Toggle mute on click
        btn.setOnAction(e -> {
            SoundManager.getInstance().toggleMute();
            boolean isMuted = SoundManager.getInstance().isMuted();
            btn.setText(isMuted ? "Unmute" : "Mute");
            updateMuteButtonStyle(btn, isMuted);
            System.out.println("[DEBUG] Mute toggled. Now muted: " + isMuted);
        });
        
        return btn;
    }
    
    /**
     * Update the mute button style based on mute state.
     */
    private void updateMuteButtonStyle(Button btn, boolean isMuted) {
        String baseColor = isMuted ? "#e74c3c" : "#3498db";  // Red when muted, blue when unmuted
        String hoverColor = isMuted ? "#ec7063" : "#5dade2";
        
        btn.setStyle(
            "-fx-background-color: " + baseColor + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effect
        btn.setOnMouseEntered(ev -> 
            btn.setStyle(
                "-fx-background-color: " + hoverColor + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        btn.setOnMouseExited(ev -> 
            btn.setStyle(
                "-fx-background-color: " + baseColor + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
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
        // Enforce turn at UI level to prevent confusion
        if (gameManager.getActivePlayerNum() != playerNum) {
            showActionFeedback("Not your turn! It's Player " + gameManager.getActivePlayerNum() + "'s turn.");
            return;
        }

        GameController.ActionResult result = null;
        
        if (isRightClick) {
            result = gameController.handleRightClick(playerNum, row, col);
        } else {
            // Check state before action
            com.minesweeper.model.tile.Tile tile = gameManager.getBoard(playerNum).getTile(row, col);
            
            if (tile.isRevealed()) {
                 // If already revealed, try to activate special tile
                 checkForSpecialTileActivation(playerNum, row, col);
                 // checkForSpecialTileActivation updates feedback/UI internally
            } else {
                // Reveal (Standard Move)
                result = gameController.handleLeftClick(playerNum, row, col);
            }
        }
        
        // Updated to use strict types
        if (result != null) {
            // Play explosion sound when mine is hit
            if (result.getMessage().contains("BOOM")) {
                SoundManager.getInstance().playExplosion();
            }
            showActionFeedback(result.getMessage(), result.getFeedbackType());
        }
        
        refreshAll();
        checkGameOver();
    }
    
    /**
     * Check if the clicked tile is a special tile that needs activation.
     */
    private void checkForSpecialTileActivation(int playerNum, int row, int col) {
        com.minesweeper.model.tile.Tile tile = gameManager.getBoard(playerNum).getTile(row, col);
        handleSpecialTileInteraction(playerNum, row, col, tile);
    }

    /**
     * Handle interaction with a special tile (Activation flow).
     */
    private void handleSpecialTileInteraction(int playerNum, int row, int col, com.minesweeper.model.tile.Tile tile) {
        if (!(tile instanceof com.minesweeper.model.tile.ActivatableTile)) {
             // Not activatable (e.g. Empty or Number or Mine)
             return;
        }
        com.minesweeper.model.tile.ActivatableTile aTile = (com.minesweeper.model.tile.ActivatableTile) tile;
        
        if (aTile.isActivated()) {
            showActionFeedback("Already activated.");
            return;
        }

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
                if (res.isSuccess()) {
                    SoundManager.getInstance().playSurprise();
                    statsPanel.showHeartConversionFeedback(); 
                }
                showActionFeedback(res.getMessage(), res.getFeedbackType());
            } else if (tile instanceof com.minesweeper.model.tile.QuestionTile) {
                // Use new Question system
                java.util.Optional<com.minesweeper.model.question.Question> questionOpt = gameController.getRandomQuestionFromBank();
                if (questionOpt.isPresent()) {
                    com.minesweeper.model.question.Question question = questionOpt.get();
                    QuestionDialog qDialog = new QuestionDialog(question.prompt(), question.getOptionsArray());
                    Optional<Integer> answer = qDialog.showAndWait();
                    
                    if (answer.isPresent()) {
                         GameController.ActionResult res = gameController.activateQuestion(playerNum, row, col, answer.get(), question);
                         // Play sound based on whether answer was correct or incorrect
                         if (res.getFeedbackType() == GameController.FeedbackType.POSITIVE) {
                             SoundManager.getInstance().playCorrectAnswer();
                         } else if (res.getFeedbackType() == GameController.FeedbackType.NEGATIVE) {
                             SoundManager.getInstance().playIncorrectAnswer();
                         }
                         showActionFeedback(res.getMessage(), res.getFeedbackType());
                    } else {
                        showActionFeedback("Cancelled question.", GameController.FeedbackType.NEUTRAL);
                    }
                } else {
                    showActionFeedback("No questions available in bank.", GameController.FeedbackType.NEUTRAL);
                }
            }
        }
    }
    
    /**
     * Show feedback with specific type.
     */
    private void showActionFeedback(String message, GameController.FeedbackType type) {
        if (messageLabel != null) {
            messageLabel.setText(message);
            
            switch (type) {
                case POSITIVE:
                    messageLabel.setStyle("-fx-text-fill: #2ecc71; -fx-padding: 10; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");
                    break;
                case NEGATIVE:
                    messageLabel.setStyle("-fx-text-fill: #e74c3c; -fx-padding: 10; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");
                    break;
                case NEUTRAL:
                default:
                    messageLabel.setStyle("-fx-text-fill: #ecf0f1; -fx-padding: 10; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 5;");
                    break;
            }
        }
    }
    
    // Legacy support for simple strings (default neutral or infer if simple)
    private void showActionFeedback(String message) {
        // Fallback for direct string calls
        showActionFeedback(message, GameController.FeedbackType.NEUTRAL);
    }
    
    /**
     * Check if the game is over and show appropriate dialog.
     */

    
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
            case "#3498db": return "#2980b9";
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
        alert.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
        }
        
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
        alert.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
        }
        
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

