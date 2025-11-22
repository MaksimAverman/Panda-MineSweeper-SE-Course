package com.minesweeper.model;

import com.minesweeper.model.board.GameBoard;

/**
 * Represents a player in the MineSweeper game.
 * Associates a player with their name and board.
 * Implements FR-INIT-002: Player class with name and board association.
 * Follows Single Responsibility Principle: manages player-specific data only.
 */
public class Player {
    
    private final int playerNumber;
    private final String name;
    private final GameBoard board;
    
    /**
     * Constructor for Player.
     * 
     * @param playerNumber The player number (1 or 2)
     * @param name The player's name
     * @param board The game board associated with this player
     * @throws IllegalArgumentException if name is null/empty, playerNumber is invalid, or board is null
     */
    public Player(int playerNumber, String name, GameBoard board) {
        if (playerNumber != 1 && playerNumber != 2) {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNumber);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name cannot be null or empty");
        }
        if (board == null) {
            throw new IllegalArgumentException("Player board cannot be null");
        }
        
        this.playerNumber = playerNumber;
        this.name = name.trim();
        this.board = board;
    }
    
    /**
     * Get the player's number.
     * 
     * @return The player number (1 or 2)
     */
    public int getPlayerNumber() {
        return playerNumber;
    }
    
    /**
     * Get the player's name.
     * 
     * @return The player's name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Get the player's game board.
     * 
     * @return The GameBoard associated with this player
     */
    public GameBoard getBoard() {
        return board;
    }
    
    /**
     * Check if this is player 1.
     * 
     * @return true if this is player 1, false otherwise
     */
    public boolean isPlayer1() {
        return playerNumber == 1;
    }
    
    /**
     * Check if this is player 2.
     * 
     * @return true if this is player 2, false otherwise
     */
    public boolean isPlayer2() {
        return playerNumber == 2;
    }
    
    @Override
    public String toString() {
        return String.format("Player %d: %s", playerNumber, name);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Player player = (Player) obj;
        return playerNumber == player.playerNumber;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(playerNumber);
    }
}

