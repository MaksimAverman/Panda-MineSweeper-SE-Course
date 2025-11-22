package com.minesweeper;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.GameManager;

/**
 * Main entry point for the Minesweeper application.
 * Initializes the GameManager and GameController following MVC architecture.
 * Implements FR-INIT-001: Application launch with main menu.
 */
public class Main {
    public static void main(String[] args) {
        // Initialize GameManager (Model layer)
        GameManager gameManager = new GameManager();
        
        // Initialize GameController (Controller layer)
        @SuppressWarnings("unused")
        GameController gameController = new GameController(gameManager);
        
        // TODO: Initialize View layer and start application
        System.out.println("Minesweeper Application Initialized");
        System.out.println("GameManager state: " + gameManager.getGameState());
        
        // Example usage (uncommented when ready to test):
        // gameManager.startNewGame(Difficulty.EASY, "Player 1", "Player 2");
        // System.out.println("Game started! Active player: " + gameManager.getActivePlayer().getName());
    }
}

