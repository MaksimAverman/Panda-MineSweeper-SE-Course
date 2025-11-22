package com.minesweeper.model;

import com.minesweeper.model.board.GameBoard;

/**
 * GameManager orchestrates the overall game lifecycle and player management.
 * Acts as a facade for game initialization, player setup, and game state coordination.
 * Implements FR-INIT-001, FR-INIT-002: Game initialization logic with player configuration.
 * Follows MVC: This is a Model component that manages game state and business logic.
 */
public class GameManager {
    
    private Game currentGame;
    private Player player1;
    private Player player2;
    private GameState gameState;
    
    /**
     * Enum representing the overall state of the game application.
     */
    public enum GameState {
        /** No game is currently active - showing main menu */
        MENU,
        /** Game setup in progress - collecting player names and difficulty */
        SETUP,
        /** Game is actively being played */
        PLAYING,
        /** Game has ended - showing results */
        GAME_OVER
    }
    
    /**
     * Constructor for GameManager.
     * Initializes the manager in MENU state.
     */
    public GameManager() {
        this.gameState = GameState.MENU;
        this.currentGame = null;
        this.player1 = null;
        this.player2 = null;
    }
    
    /**
     * Start a new game with the specified difficulty and player names.
     * Implements FR-INIT-002: Accept two player names and difficulty selection,
     * then create new game with specified parameters.
     * 
     * @param difficulty The difficulty level for the game
     * @param player1Name The name of player 1
     * @param player2Name The name of player 2
     * @throws IllegalArgumentException if player names are null/empty or difficulty is null
     * @throws IllegalStateException if a game is already in progress
     */
    public void startNewGame(Difficulty difficulty, String player1Name, String player2Name) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }
        if (player1Name == null || player1Name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player 1 name cannot be null or empty");
        }
        if (player2Name == null || player2Name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player 2 name cannot be null or empty");
        }
        
        // Create new game instance (FR-INIT-003, FR-INIT-004)
        this.currentGame = new Game(difficulty, player1Name, player2Name);
        
        // Create player objects with their associated boards (FR-INIT-002)
        GameBoard board1 = currentGame.getBoard(1);
        GameBoard board2 = currentGame.getBoard(2);
        
        this.player1 = new Player(1, player1Name, board1);
        this.player2 = new Player(2, player2Name, board2);
        
        // Set game state to PLAYING (FR-INIT-005, FR-INIT-006)
        this.gameState = GameState.PLAYING;
    }
    
    /**
     * Reset the current game with the same player names and difficulty.
     * Implements FR-INIT-007: Reset Current Game functionality.
     * 
     * @throws IllegalStateException if no game exists to reset
     */
    public void resetCurrentGame() {
        if (currentGame == null) {
            throw new IllegalStateException("No game exists to reset");
        }
        
        Difficulty currentDifficulty = currentGame.getDifficulty();
        String player1Name = currentGame.getPlayer1Name();
        String player2Name = currentGame.getPlayer2Name();
        
        // Start a new game with the same parameters
        startNewGame(currentDifficulty, player1Name, player2Name);
    }
    
    /**
     * End the current game and transition to GAME_OVER state.
     * 
     * @throws IllegalStateException if no game is currently active
     */
    public void endGame() {
        if (currentGame == null) {
            throw new IllegalStateException("No game is currently active");
        }
        
        this.gameState = GameState.GAME_OVER;
    }
    
    /**
     * Return to the main menu, clearing the current game.
     * Implements FR-MENU-001: Main menu navigation.
     */
    public void returnToMenu() {
        this.currentGame = null;
        this.player1 = null;
        this.player2 = null;
        this.gameState = GameState.MENU;
    }
    
    /**
     * Transition to the setup state for configuring a new game.
     * Implements FR-INIT-001A: Display setup dialog.
     */
    public void enterSetup() {
        this.gameState = GameState.SETUP;
    }
    
    /**
     * Get the current game instance.
     * 
     * @return The current Game, or null if no game is active
     */
    public Game getCurrentGame() {
        return currentGame;
    }
    
    /**
     * Get player 1.
     * 
     * @return Player 1, or null if no game is active
     */
    public Player getPlayer1() {
        return player1;
    }
    
    /**
     * Get player 2.
     * 
     * @return Player 2, or null if no game is active
     */
    public Player getPlayer2() {
        return player2;
    }
    
    /**
     * Get a player by their player number.
     * 
     * @param playerNumber The player number (1 or 2)
     * @return The specified Player, or null if no game is active
     * @throws IllegalArgumentException if playerNumber is not 1 or 2
     */
    public Player getPlayer(int playerNumber) {
        if (playerNumber != 1 && playerNumber != 2) {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNumber);
        }
        
        if (playerNumber == 1) {
            return player1;
        } else {
            return player2;
        }
    }
    
    /**
     * Get the active player (whose turn it is).
     * 
     * @return The active Player, or null if no game is active
     */
    public Player getActivePlayer() {
        if (currentGame == null) {
            return null;
        }
        
        int activePlayerNum = currentGame.getActivePlayer();
        return getPlayer(activePlayerNum);
    }
    
    /**
     * Get the current game state.
     * 
     * @return The current GameState
     */
    public GameState getGameState() {
        return gameState;
    }
    
    /**
     * Check if a game is currently active.
     * 
     * @return true if a game is active, false otherwise
     */
    public boolean isGameActive() {
        return currentGame != null && gameState == GameState.PLAYING;
    }
    
    /**
     * Check if the current game is over.
     * Checks both the game state and the Game model's isGameOver() method.
     * 
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
        if (currentGame == null) {
            return false;
        }
        
        return gameState == GameState.GAME_OVER || currentGame.isGameOver();
    }
    
    /**
     * Update game state based on game conditions.
     * Should be called after each action to check if game has ended.
     * Implements FR-END-001, FR-END-002: Game termination detection.
     */
    public void updateGameState() {
        if (currentGame != null && currentGame.isGameOver() && gameState == GameState.PLAYING) {
            this.gameState = GameState.GAME_OVER;
        }
    }
}

