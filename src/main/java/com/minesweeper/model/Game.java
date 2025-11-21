package com.minesweeper.model;

import com.minesweeper.model.board.GameBoard;

/**
 * Central game model representing the entire MineSweeper game state.
 * Manages two independent boards (one per player), player information, shared resources,
 * and game flow. Follows Single Responsibility Principle by focusing on game state management.
 */
public class Game {
    
    private final GameBoard player1Board;
    private final GameBoard player2Board;
    private final String player1Name;
    private final String player2Name;
    private int sharedScore;
    private int sharedHearts;
    private final Difficulty difficulty;
    private int activePlayer; // 1 or 2
    
    /**
     * Constructor for Game.
     * Initializes a new game with two independent boards and specified player names.
     * 
     * @param difficulty The difficulty level for both boards
     * @param player1Name The name of player 1
     * @param player2Name The name of player 2
     * @throws IllegalArgumentException if player names are null or empty
     */
    public Game(Difficulty difficulty, String player1Name, String player2Name) {
        if (player1Name == null || player1Name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player 1 name cannot be null or empty");
        }
        if (player2Name == null || player2Name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player 2 name cannot be null or empty");
        }
        
        this.difficulty = difficulty;
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        
        // Initialize shared resources according to FR-INIT-004
        this.sharedScore = 0;
        this.sharedHearts = difficulty.getStartingHearts();
        
        // Create two independent boards with randomized mine placement (FR-INIT-003)
        this.player1Board = new GameBoard(difficulty);
        this.player2Board = new GameBoard(difficulty);
        
        // Player 1 starts
        this.activePlayer = 1;
    }
    
    /**
     * Get the board for a specific player.
     * 
     * @param playerNum The player number (1 or 2)
     * @return The GameBoard for the specified player
     * @throws IllegalArgumentException if playerNum is not 1 or 2
     */
    public GameBoard getBoard(int playerNum) {
        if (playerNum == 1) {
            return player1Board;
        } else if (playerNum == 2) {
            return player2Board;
        } else {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNum);
        }
    }
    
    /**
     * @return The currently active player (1 or 2)
     */
    public int getActivePlayer() {
        return activePlayer;
    }
    
    /**
     * Switch the turn to the other player.
     */
    public void switchTurn() {
        activePlayer = (activePlayer == 1) ? 2 : 1;
    }
    
    /**
     * @return The current shared score
     */
    public int getSharedScore() {
        return sharedScore;
    }
    
    /**
     * @return The current shared hearts (lives)
     */
    public int getSharedHearts() {
        return sharedHearts;
    }
    
    /**
     * Modify the shared score by a specified amount.
     * Can be positive (adding points) or negative (penalty).
     * 
     * @param points The points to add or subtract
     */
    public void modifyScore(int points) {
        this.sharedScore += points;
    }
    
    /**
     * Modify the shared hearts by a specified amount.
     * Can be positive (gaining lives) or negative (losing lives).
     * 
     * @param hearts The hearts to add or subtract
     */
    public void modifyHearts(int hearts) {
        this.sharedHearts += hearts;
    }
    
    /**
     * @return The name of player 1
     */
    public String getPlayer1Name() {
        return player1Name;
    }
    
    /**
     * @return The name of player 2
     */
    public String getPlayer2Name() {
        return player2Name;
    }
    
    /**
     * Get the name of a specific player.
     * 
     * @param playerNum The player number (1 or 2)
     * @return The name of the specified player
     * @throws IllegalArgumentException if playerNum is not 1 or 2
     */
    public String getPlayerName(int playerNum) {
        if (playerNum == 1) {
            return player1Name;
        } else if (playerNum == 2) {
            return player2Name;
        } else {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNum);
        }
    }
    
    /**
     * @return The difficulty level of this game
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    /**
     * Check if the game is over.
     * Game ends when hearts drop to the game over threshold or all tiles are revealed.
     * 
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
        return sharedHearts <= com.minesweeper.utils.Constants.GAME_OVER_HEARTS;
    }
}

