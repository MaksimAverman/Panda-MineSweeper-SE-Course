package com.minesweeper.controller;

import com.minesweeper.model.GameManager;
import com.minesweeper.view.GameSetupView;

/**
 * SetupController handles the game configuration process.
 * Validates input and triggers game start via GameManager.
 * Implements FR-INIT-002: Game creation with parameters.
 * 
 * JavaFX implementation using Runnable callbacks for navigation.
 */
public class SetupController {
    
    private final GameSetupView view;
    private final GameManager gameManager;
    private final Runnable onBack;
    private final Runnable onGameStart;

    /**
     * Constructor for SetupController.
     * 
     * @param view The GameSetupView to control
     * @param gameManager The GameManager for game initialization
     * @param onBack Callback to navigate back to main menu
     * @param onGameStart Callback to navigate to game view after successful start
     */
    public SetupController(GameSetupView view, GameManager gameManager, Runnable onBack, Runnable onGameStart) {
        this.view = view;
        this.gameManager = gameManager;
        this.onBack = onBack;
        this.onGameStart = onGameStart;
        
        initController();
    }

    /**
     * Initialize controller event handlers.
     */
    private void initController() {
        view.setOnBack(onBack);
        view.setOnStart(this::handleStartGame);
    }
    
    /**
     * Handle the Start Game button click.
     * Validates input and initializes the game.
     */
    private void handleStartGame() {
        String p1Name = view.getPlayer1Name();
        String p2Name = view.getPlayer2Name();
        
        // Validate player names
        if (p1Name.isEmpty()) {
            view.displayError("Player 1 name cannot be empty!");
            return;
        }
        
        if (p2Name.isEmpty()) {
            view.displayError("Player 2 name cannot be empty!");
            return;
        }
        
        if (p1Name.equalsIgnoreCase(p2Name)) {
            view.displayError("Player names must be different!");
            return;
        }
        
        try {
            // Start the game
            gameManager.startNewGame(view.getSelectedDifficulty(), p1Name, p2Name);
            
            // Clear fields for next time
            view.clearFields();
            
            // Navigate to game view
            onGameStart.run();
            
        } catch (IllegalArgumentException ex) {
            view.displayError(ex.getMessage());
        }
    }
}
