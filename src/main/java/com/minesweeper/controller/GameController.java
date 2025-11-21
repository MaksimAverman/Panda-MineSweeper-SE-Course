package com.minesweeper.controller;

import com.minesweeper.model.Game;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.tile.Tile;

/**
 * Controller for handling user interactions with the game.
 * Implements the Controller component of the MVC pattern.
 * Validates user actions and updates the model accordingly.
 * Follows Single Responsibility: handles input validation and model updates only.
 */
public class GameController {
    
    private final Game game;
    
    /**
     * Constructor for GameController.
     * 
     * @param game The Game model this controller manages
     * @throws IllegalArgumentException if game is null
     */
    public GameController(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Game cannot be null");
        }
        this.game = game;
    }
    
    /**
     * Handle right-click event for flagging/unflagging a tile (FR-MINE-002).
     * Validates that:
     * - The position is valid
     * - It's the active player's turn
     * - The tile is not already revealed
     * 
     * @param playerNum The player attempting to flag (1 or 2)
     * @param row The row of the tile to flag
     * @param col The column of the tile to flag
     * @return ActionResult containing success status and message
     */
    public ActionResult handleRightClick(int playerNum, int row, int col) {
        // Validate player number
        if (playerNum != 1 && playerNum != 2) {
            return ActionResult.failure("Invalid player number: " + playerNum);
        }
        
        // Check if it's the active player's turn
        if (playerNum != game.getActivePlayer()) {
            return ActionResult.failure("Not your turn! Active player is Player " + game.getActivePlayer());
        }
        
        // Get the player's board
        GameBoard board = game.getBoard(playerNum);
        
        // Validate position
        if (!board.isValidPosition(row, col)) {
            return ActionResult.failure(
                String.format("Invalid position: (%d, %d). Board size: %dx%d", 
                    row, col, board.getRows(), board.getCols())
            );
        }
        
        // Get the tile
        Tile tile = board.getTile(row, col);
        
        // Can only flag hidden or flagged tiles (not revealed ones)
        if (tile.isRevealed()) {
            return ActionResult.failure("Cannot flag a revealed tile");
        }
        
        // Toggle the flag
        boolean flagged = tile.toggleFlag();
        
        if (flagged) {
            String message = tile.isFlagged() ? "Tile flagged" : "Tile unflagged";
            return ActionResult.success(message);
        } else {
            return ActionResult.failure("Unable to toggle flag");
        }
    }
    
    /**
     * Get the current game model.
     * 
     * @return The Game instance
     */
    public Game getGame() {
        return game;
    }
    
    /**
     * Inner class representing the result of a controller action.
     * Encapsulates success/failure status and a descriptive message.
     */
    public static class ActionResult {
        private final boolean success;
        private final String message;
        
        private ActionResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        /**
         * Create a successful action result.
         * 
         * @param message Success message
         * @return ActionResult indicating success
         */
        public static ActionResult success(String message) {
            return new ActionResult(true, message);
        }
        
        /**
         * Create a failed action result.
         * 
         * @param message Failure message
         * @return ActionResult indicating failure
         */
        public static ActionResult failure(String message) {
            return new ActionResult(false, message);
        }
        
        /**
         * @return true if the action was successful, false otherwise
         */
        public boolean isSuccess() {
            return success;
        }
        
        /**
         * @return Descriptive message about the action result
         */
        public String getMessage() {
            return message;
        }
        
        @Override
        public String toString() {
            return (success ? "SUCCESS: " : "FAILURE: ") + message;
        }
    }
}

