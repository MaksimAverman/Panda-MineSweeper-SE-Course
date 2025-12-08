package com.minesweeper.controller;

import com.minesweeper.model.GameManager;
import com.minesweeper.model.Player;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;

import java.util.List;

/**
 * Controller for handling user interactions with the game.
 * Implements the Controller component of the MVC pattern.
 * Validates user actions and updates the model accordingly.
 * Implements FR-TILE-002, FR-TILE-003: Active player validation and board interaction rules.
 * Follows Single Responsibility: handles input validation and model updates only.
 */
public class GameController {
    
    private final GameManager gameManager;
    
    /**
     * Constructor for GameController.
     * 
     * @param gameManager The GameManager this controller manages
     * @throws IllegalArgumentException if gameManager is null
     */
    public GameController(GameManager gameManager) {
        if (gameManager == null) {
            throw new IllegalArgumentException("GameManager cannot be null");
        }
        this.gameManager = gameManager;
    }
    
    /**
     * Validate that a player can perform an action.
     * Implements FR-TILE-002: Reject click attempts on opponent's board.
     * 
     * @param playerNum The player number attempting the action
     * @return ActionResult indicating if the player can act
     */
    public ActionResult validateActivePlayer(int playerNum) {
        // Validate player number
        if (playerNum != 1 && playerNum != 2) {
            return ActionResult.failure("Invalid player number: " + playerNum);
        }
        
        // Check if game is active
        if (!gameManager.isGameActive()) {
            return ActionResult.failure("No active game");
        }
        
        // Check if it's the active player's turn (FR-TILE-002)
        if (playerNum != gameManager.getActivePlayerNum()) {
            return ActionResult.failure(
                "Not your turn! Active player is Player " + gameManager.getActivePlayerNum()
            );
        }
        
        return ActionResult.success("Player validated");
    }
    
    /**
     * Validate that a tile can be interacted with.
     * Implements FR-TILE-003: Prevent revelation of flagged tiles.
     * 
     * @param tile The tile to validate
     * @param action The action type ("reveal" or "flag")
     * @return ActionResult indicating if the tile can be interacted with
     */
    /**
     * Validate that a tile can be interacted with.
     * Implements FR-TILE-003: Prevent revelation of flagged tiles.
     * 
     * @param tile The tile to validate
     * @param action The action type ("reveal" or "flag")
     * @return ActionResult indicating if the tile can be interacted with
     */
    public ActionResult validateTileInteraction(Tile tile, String action) {
        if (tile == null) {
            return ActionResult.failure("Tile cannot be null");
        }
        
        if ("reveal".equalsIgnoreCase(action)) {
            // FR-TILE-003: Prevent revelation of flagged tiles until flag is removed
            if (tile.isFlagged()) {
                return ActionResult.failure(
                    "Cannot reveal a flagged tile. Remove the flag first."
                );
            }
            
            if (tile.isRevealed()) {
                // Allow interaction with ActivatableTiles that are not yet activated
                if (tile instanceof com.minesweeper.model.tile.ActivatableTile && 
                    !((com.minesweeper.model.tile.ActivatableTile) tile).isActivated()) {
                    return ActionResult.success("Activatable tile ready");
                }
                return ActionResult.failure("Tile is already revealed");
            }
        } else if ("flag".equalsIgnoreCase(action)) {
            // Can only flag hidden or flagged tiles (not revealed ones)
            if (tile.isRevealed()) {
                return ActionResult.failure("Cannot flag a revealed tile");
            }
        }
        
        return ActionResult.success("Tile interaction validated");
    }
    
    // ... existing handleLeftClick ... (no change needed if validateTileInteraction returns success)
    
    /**
     * Activate a Surprise Tile.
     * Handles cost deduction and effect application.
     * 
     * @param playerNum Player number
     * @param row Row
     * @param col Col
     * @return ActionResult with outcome message
     */
    public ActionResult activateSurprise(int playerNum, int row, int col) {
        // Validation (Player, Turn, Board) omitted for brevity - assumed checked by UI flow or re-check here
        // Ideally reuse validation methods
         ActionResult val = validateActivePlayer(playerNum);
         if (!val.isSuccess()) return val;
        
        GameBoard board = gameManager.getBoard(playerNum);
        Tile tile = board.getTile(row, col);
        
        if (!(tile instanceof com.minesweeper.model.tile.SurpriseTile)) {
            return ActionResult.failure("Not a surprise tile");
        }
        
        com.minesweeper.model.tile.SurpriseTile sTile = (com.minesweeper.model.tile.SurpriseTile) tile;
        if (sTile.isActivated()) {
            return ActionResult.failure("Already activated");
        }
        
        int cost = gameManager.getDifficulty().getActivationCost();
        if (!gameManager.trySpendPoints(cost)) {
            return ActionResult.failure("Insufficient points (Need " + cost + ")");
        }
        
        sTile.activate();
        String effectMsg = gameManager.handleSurpriseActivation(sTile);
        gameManager.switchTurn();
        
        return ActionResult.success(effectMsg);
    }

    /**
     * Get a random question from the bank.
     * 
     * @return String array representing question
     */
    public String[] getRandomQuestion() {
        List<String[]> questions = gameManager.getSysData().getQuestions();
        if (questions.isEmpty()) return null;
        return questions.get(new java.util.Random().nextInt(questions.size()));
    }
    
    /**
     * Activate a Question Tile with an answer.
     * 
     * @param playerNum Player number
     * @param row Row
     * @param col Col
     * @param answerIndex User's answer index (1-4)
     * @param questionData The question data used
     * @return ActionResult with outcome
     */
    public ActionResult activateQuestion(int playerNum, int row, int col, int answerIndex, String[] questionData) {
         ActionResult val = validateActivePlayer(playerNum);
         if (!val.isSuccess()) return val;
         
        GameBoard board = gameManager.getBoard(playerNum);
        Tile tile = board.getTile(row, col);
        
        if (!(tile instanceof com.minesweeper.model.tile.QuestionTile)) {
            return ActionResult.failure("Not a question tile");
        }
        
        com.minesweeper.model.tile.QuestionTile qTile = (com.minesweeper.model.tile.QuestionTile) tile;
        if (qTile.isActivated()) {
            return ActionResult.failure("Already activated");
        }
        
        int cost = gameManager.getDifficulty().getActivationCost();
        if (!gameManager.trySpendPoints(cost)) {
            return ActionResult.failure("Insufficient points (Need " + cost + ")");
        }
        
        qTile.activate();
        
        // Verify answer
        // Verify answer
        String correctVal = questionData[7].trim().toUpperCase();
        int correctIndex = 0;
        switch (correctVal) {
            case "A": correctIndex = 1; break;
            case "B": correctIndex = 2; break;
            case "C": correctIndex = 3; break;
            case "D": correctIndex = 4; break;
            default:
                try {
                    correctIndex = Integer.parseInt(correctVal);
                } catch (NumberFormatException e) {
                    correctIndex = 1; // Default fallback
                }
        }
        boolean isCorrect = (answerIndex == correctIndex);
        
        int points = gameManager.handleQuestionAnswer(isCorrect);
        gameManager.switchTurn();
        
        if (isCorrect) {
            return ActionResult.success("Correct! Gained " + points + " points.");
        } else {
            return ActionResult.success("Incorrect! Lost " + Math.abs(points) + " points.");
        }
    }
    
    /**
     * Validate board access for a player.
     * Implements FR-TILE-002: Players can only interact with their own board.
     * 
     * @param playerNum The player attempting to access the board
     * @param targetPlayerNum The board's owner (1 or 2)
     * @return ActionResult indicating if the player can access the board
     */
    public ActionResult validateBoardAccess(int playerNum, int targetPlayerNum) {
        // Ensure players only interact with their own board (FR-TILE-002)
        if (playerNum != targetPlayerNum) {
            return ActionResult.failure(
                "You can only interact with your own board! This is Player " + 
                targetPlayerNum + "'s board."
            );
        }
        
        return ActionResult.success("Board access validated");
    }
    
    /**
     * Handle left-click event for revealing a tile.
     * Validates active player and tile state before revealing.
     * Implements FR-TILE-001, FR-TILE-002, FR-TILE-003.
     * 
     * @param playerNum The player attempting to reveal (1 or 2)
     * @param row The row of the tile to reveal
     * @param col The column of the tile to reveal
     * @return ActionResult containing success status and message
     */
    public ActionResult handleLeftClick(int playerNum, int row, int col) {
        // Validate active player (FR-TILE-002)
        ActionResult playerValidation = validateActivePlayer(playerNum);
        if (!playerValidation.isSuccess()) {
            return playerValidation;
        }
        
        // Validate board access (FR-TILE-002)
        ActionResult boardAccessValidation = validateBoardAccess(playerNum, playerNum);
        if (!boardAccessValidation.isSuccess()) {
            return boardAccessValidation;
        }
        
        // Get the player's board
        GameBoard board = gameManager.getBoard(playerNum);
        
        // Validate position
        if (!board.isValidPosition(row, col)) {
            return ActionResult.failure(
                String.format("Invalid position: (%d, %d). Board size: %dx%d", 
                    row, col, board.getRows(), board.getCols())
            );
        }
        
        // Get the tile
        Tile tile = board.getTile(row, col);
        
        // Validate tile interaction (FR-TILE-003)
        ActionResult tileValidation = validateTileInteraction(tile, "reveal");
        if (!tileValidation.isSuccess()) {
            return tileValidation;
        }
        
        boolean revealed;
        int pointsEarned = 0;
        if (tile.getType() == TileType.EMPTY) {
            List<Tile> revealedTiles = board.floodReveal(row, col);
            revealed = !revealedTiles.isEmpty();
            if (revealed) {
                for (Tile revealedTile : revealedTiles) {
                    pointsEarned += revealedTile.getPoints();
                }
            }
        } else if (tile.getType() == TileType.MINE) {
            revealed = tile.reveal();
            if (revealed) {
                pointsEarned -= Math.abs(tile.getPoints());
                board.updateUnrevealedMineCount(-1);
                board.decrementRemainingFlags(); // Decrement flags when mine is revealed/exploded
                gameManager.modifyHearts(-1);
            }
        } else {
            revealed = tile.reveal();
            if (revealed) {
                pointsEarned += tile.getPoints();
                
                // Check if it's a special tile that should trigger flood fill (acts as empty)
                boolean isSpecialZero = (tile.getType() == TileType.SURPRISE || tile.getType() == TileType.QUESTION)
                        && board.countAdjacentMines(row, col) == 0;
                
                if (isSpecialZero) {
                    // Trigger flood reveal
                    List<Tile> revealedTiles = board.floodReveal(row, col);
                    // Note: The tile itself is included in revealedTiles if successful, 
                    // but we already revealed it and counted points.
                    // floodReveal reveals them, so we just need to add points for others.
                    for (Tile revealedTile : revealedTiles) {
                        if (revealedTile != tile) { // Avoid double counting if floodReveal returns start tile
                            pointsEarned += revealedTile.getPoints();
                        }
                    }
                }
            }
        }
        
        if (revealed) {
            String msg = "Tile revealed";
            if (tile.getType() == TileType.MINE) {
                msg = "BOOM! You hit a mine! -1 Life";
            } else if (pointsEarned > 0) {
                msg = "Tile revealed (+" + pointsEarned + " points)";
            }
            
            if (pointsEarned != 0) {
                gameManager.modifyScore(pointsEarned);
            }
            gameManager.switchTurn();
            return ActionResult.success(msg);
        }
        return ActionResult.failure("Unable to reveal tile");
    }
    
    /**
     * Handle right-click event for flagging/unflagging a tile (FR-MINE-002).
     * Validates that:
     * - The position is valid
     * - It's the active player's turn (FR-TILE-002)
     * - The tile is not already revealed (FR-TILE-003)
     * 
     * @param playerNum The player attempting to flag (1 or 2)
     * @param row The row of the tile to flag
     * @param col The column of the tile to flag
     * @return ActionResult containing success status and message
     */
    public ActionResult handleRightClick(int playerNum, int row, int col) {
        // Validate active player (FR-TILE-002)
        ActionResult playerValidation = validateActivePlayer(playerNum);
        if (!playerValidation.isSuccess()) {
            return playerValidation;
        }
        
        // Validate board access (FR-TILE-002)
        ActionResult boardAccessValidation = validateBoardAccess(playerNum, playerNum);
        if (!boardAccessValidation.isSuccess()) {
            return boardAccessValidation;
        }
        
        // Get the player's board
        GameBoard board = gameManager.getBoard(playerNum);
        
        // Validate position
        if (!board.isValidPosition(row, col)) {
            return ActionResult.failure(
                String.format("Invalid position: (%d, %d). Board size: %dx%d", 
                    row, col, board.getRows(), board.getCols())
            );
        }
        
        Tile tile = board.getTile(row, col);
        
        ActionResult tileValidation = validateTileInteraction(tile, "flag");
        if (!tileValidation.isSuccess()) {
            return tileValidation;
        }
        
        if (tile.getType() == TileType.MINE) {
            // Correctly flagged a mine -> Reveal it and give points
            if (tile instanceof com.minesweeper.model.tile.MineTile) {
                ((com.minesweeper.model.tile.MineTile) tile).setDefused(true);
            }
            boolean revealed = tile.reveal();
            if (revealed) {
                // +3 points for correct flag
                gameManager.modifyScore(3);
                // Update board counters
                board.updateUnrevealedMineCount(-1);
                board.decrementRemainingFlags();
                
                gameManager.switchTurn();
                return ActionResult.success("Flagged Mine! (Found it! +3 Points)");
            } else {
                 return ActionResult.failure("Already revealed.");
            }
        } else {
            // Incorrectly flagged something else -> Penalize
            // Toggle flag normally
            boolean toggled = gameManager.toggleFlagForActivePlayer(row, col);
            if (toggled) {
                if (board.getTile(row, col).isFlagged()) {
                    // Applied flag incorrectly
                    gameManager.modifyScore(-3);
                    gameManager.switchTurn();
                    return ActionResult.success("Not a mine! -3 Points");
                } else {
                    // Removed flag - no penalty/reward
                    gameManager.switchTurn();
                    return ActionResult.success("Tile unflagged");
                }
            }
        }
        
        return ActionResult.failure("Unable to toggle flag");
    }
    
    /**
     * Get the game manager.
     * 
     * @return The GameManager instance
     */
    public GameManager getGameManager() {
        return gameManager;
    }
    
    /**
     * Get the active player.
     * 
     * @return The active Player, or null if no game is active
     */
    public Player getActivePlayer() {
        return gameManager.getActivePlayer();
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
