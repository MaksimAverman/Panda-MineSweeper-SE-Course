package com.minesweeper.controller;

import com.minesweeper.model.GameManager;
import com.minesweeper.model.Player;
import com.minesweeper.model.board.BoardPosition;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionBank;
import com.minesweeper.model.question.QuestionOutcome;
import com.minesweeper.model.question.QuestionScorer;
import com.minesweeper.model.question.SpecialEffect;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Controller for handling user interactions with the game.
 * Implements the Controller component of the MVC pattern.
 * Validates user actions and updates the model accordingly.
 * 
 * Implements FR-TILE-002, FR-TILE-003: Active player validation and board interaction rules.
 * Implements FR-QUEST-005, FR-QUEST-006: Question answer handling and scoring.
 * Follows Single Responsibility: handles input validation and model updates only.
 */
public class GameController {
    
    private final GameManager gameManager;
    private final QuestionScorer questionScorer;
    private final Random random;
    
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
        this.questionScorer = new QuestionScorer();
        this.random = new Random();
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
        // gameManager.switchTurn(); // Turn does not switch on Surprise activation
        
        // Check if effect was negative
        FeedbackType type = FeedbackType.POSITIVE;
        if (effectMsg.toLowerCase().contains("oh no") || effectMsg.toLowerCase().contains("lost")) {
            type = FeedbackType.NEGATIVE;
        }
        
        return ActionResult.success(effectMsg, type);
    }

    // ==================== QUESTION SYSTEM ====================

    /**
     * Get a random question from the QuestionBank.
     * Implements FR-QUEST-003: Randomly select one question from loaded bank.
     * Implements FR-QBANK-004: Avoid immediate repetition.
     * 
     * @return Optional containing a Question, or empty if bank is empty
     */
    public Optional<Question> getRandomQuestionFromBank() {
        QuestionBank bank = gameManager.getSysData().getQuestionBank();
        if (bank.isEmpty()) {
            return Optional.empty();
        }
        return bank.getRandomQuestion();
    }
    
    /**
     * Get a random question from the bank (legacy method for backward compatibility).
     * 
     * @return String array representing question, or null if bank is empty
     * @deprecated Use {@link #getRandomQuestionFromBank()} instead
     */
    @Deprecated
    public String[] getRandomQuestion() {
        List<String[]> questions = gameManager.getSysData().getQuestions();
        if (questions.isEmpty()) return null;
        return questions.get(random.nextInt(questions.size()));
    }
    
    /**
     * Activate a Question Tile with an answer using the new Question system.
     * Implements FR-QUEST-005: Record player's selection.
     * Implements FR-QUEST-006: Apply outcomes per Question Response Scoring Table.
     * 
     * @param playerNum Player number
     * @param row Row of the tile
     * @param col Column of the tile
     * @param answerIndex User's answer index (1-4)
     * @param question The Question object
     * @return ActionResult with outcome details
     */
    public ActionResult activateQuestion(int playerNum, int row, int col, int answerIndex, Question question) {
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
        
        // FR-QUEST-002, FR-QUEST-004: Verify and deduct activation cost
        int cost = gameManager.getDifficulty().getActivationCost();
        if (!gameManager.trySpendPoints(cost)) {
            return ActionResult.failure("Insufficient points (Need " + cost + ")");
        }
        
        // Mark tile as activated
        qTile.activate();
        
        // Check if answer is correct
        boolean isCorrect = question.isCorrect(answerIndex);
        
        // FR-QUEST-006: Calculate outcome using Question Response Scoring Table
        QuestionOutcome outcome = questionScorer.calculateOutcome(
            gameManager.getDifficulty(),
            question.difficulty(),
            isCorrect
        );
        
        // Apply points and hearts changes with "Clamp Logic" to avoid double penalty
        int pDelta = outcome.pointsDelta();
        int hDelta = outcome.heartsDelta();
        
        // Apply result
        
        gameManager.modifyScore(pDelta);
        gameManager.modifyHearts(hDelta);
        
        // Handle special effects
        String specialEffectMessage = "";
        if (outcome.hasSpecialEffect()) {
            specialEffectMessage = applySpecialEffect(outcome.specialEffect(), playerNum);
        }
        
        // Switch turn
        // gameManager.switchTurn(); // Turn does not switch on Question activation
        
        // Build result message
        String resultMessage = buildQuestionResultMessage(isCorrect, outcome, specialEffectMessage);
        
        // Correct = POSITIVE, Incorrect = NEGATIVE
        FeedbackType type = isCorrect ? FeedbackType.POSITIVE : FeedbackType.NEGATIVE;
        return ActionResult.success(resultMessage, type);
    }
    
    /**
     * Activate a Question Tile with an answer (legacy method for backward compatibility).
     * 
     * @param playerNum Player number
     * @param row Row
     * @param col Col
     * @param answerIndex User's answer index (1-4)
     * @param questionData The question data used (raw String array)
     * @return ActionResult with outcome
     * @deprecated Use {@link #activateQuestion(int, int, int, int, Question)} instead
     */
    @Deprecated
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
        
        // Parse and use the new Question system
        try {
            Question question = Question.fromCsvRow(questionData);
            boolean isCorrect = question.isCorrect(answerIndex);
            
            // Use the QuestionScorer for proper outcome calculation
            QuestionOutcome outcome = questionScorer.calculateOutcome(
                gameManager.getDifficulty(),
                question.difficulty(),
                isCorrect
            );
            
            // Apply outcome
            gameManager.modifyScore(outcome.pointsDelta());
            gameManager.modifyHearts(outcome.heartsDelta());
            
            // Handle special effects
            String specialEffectMessage = "";
            if (outcome.hasSpecialEffect()) {
                specialEffectMessage = applySpecialEffect(outcome.specialEffect(), playerNum);
            }
            
            gameManager.switchTurn();
            
            String resultMessage = buildQuestionResultMessage(isCorrect, outcome, specialEffectMessage);
            return ActionResult.success(resultMessage);
            
        } catch (IllegalArgumentException e) {
            // Fallback to old behavior if parsing fails
            String correctVal = questionData[7].trim().toUpperCase();
            int correctIndex = parseCorrectAnswer(correctVal);
            boolean isCorrect = (answerIndex == correctIndex);
            
            int points = gameManager.handleQuestionAnswer(isCorrect);
            gameManager.switchTurn();
            
            if (isCorrect) {
                return ActionResult.success("Correct! Gained " + points + " points.", FeedbackType.POSITIVE);
            } else {
                return ActionResult.success("Incorrect! Lost " + Math.abs(points) + " points.", FeedbackType.NEGATIVE);
            }
        }
    }
    
    /**
     * Parse correct answer from string to index.
     */
    private int parseCorrectAnswer(String value) {
        switch (value) {
            case "A": return 1;
            case "B": return 2;
            case "C": return 3;
            case "D": return 4;
            default:
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    return 1;
                }
        }
    }
    
    /**
     * Build a user-friendly result message for question outcome.
     */
    private String buildQuestionResultMessage(boolean isCorrect, QuestionOutcome outcome, String specialEffectMessage) {
        StringBuilder sb = new StringBuilder();
        
        if (isCorrect) {
            sb.append("✓ Correct! ");
        } else {
            sb.append("✗ Incorrect! ");
        }
        
        sb.append(outcome.getSummary());
        
        if (!specialEffectMessage.isEmpty()) {
            sb.append(" ").append(specialEffectMessage);
        }
        
        return sb.toString();
    }
    
    /**
     * Apply a special effect from question outcome.
     * Implements the special effects from the Question Response Scoring Table:
     * - REVEAL_MINE: Reveals a random unrevealed mine
     * - REVEAL_3X3_AREA: Reveals a random 3x3 area
     * 
     * @param effect The special effect to apply
     * @param playerNum The player number
     * @return A message describing the effect result
     */
    private String applySpecialEffect(SpecialEffect effect, int playerNum) {
        GameBoard board = gameManager.getBoard(playerNum);
        
        switch (effect) {
            case REVEAL_MINE:
                return revealRandomMine(board);
            case REVEAL_3X3_AREA:
                return revealRandom3x3Area(board);
            case NONE:
            default:
                return "";
        }
    }
    
    /**
     * Reveal a random unrevealed mine on the board.
     * Note from spec: "If a Mine Square is automatically uncovered by means of 
     * a correct answer to a question, no points are received for the uncovering action itself."
     * 
     * @param board The game board
     * @return Message describing the result
     */
    private String revealRandomMine(GameBoard board) {
        // Find all unrevealed mines
        List<BoardPosition> unrevealedMines = new ArrayList<>();
        
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = board.getTile(row, col);
                if (tile.getType() == TileType.MINE && !tile.isRevealed()) {
                    unrevealedMines.add(new BoardPosition(row, col));
                }
            }
        }
        
        if (unrevealedMines.isEmpty()) {
            return "(No unrevealed mines to reveal)";
        }
        
        // Pick a random mine
        BoardPosition minePos = unrevealedMines.get(random.nextInt(unrevealedMines.size()));
        Tile mineTile = board.getTile(minePos.row(), minePos.column());
        
        // Mark as defused so it shows up Green 
        if (mineTile instanceof com.minesweeper.model.tile.MineTile) {
            ((com.minesweeper.model.tile.MineTile) mineTile).setDefused(true);
        }

        // Reveal it (no points per spec)
        mineTile.reveal();
        board.updateUnrevealedMineCount(-1);
        board.decrementRemainingFlags();
        
        return String.format("🎯 Revealed mine at (%d, %d)!", minePos.row() + 1, minePos.column() + 1);
    }
    
    /**
     * Reveal a random 3x3 area on the board.
     * Skips mines (doesn't trigger explosion) and already revealed tiles.
     * 
     * @param board The game board
     * @return Message describing the result
     */
    private String revealRandom3x3Area(GameBoard board) {
        // Find valid center positions for 3x3 (not at edges)
        List<BoardPosition> validCenters = new ArrayList<>();
        
        for (int row = 1; row < board.getRows() - 1; row++) {
            for (int col = 1; col < board.getCols() - 1; col++) {
                // Check if the center tile is unrevealed
                Tile centerTile = board.getTile(row, col);
                if (!centerTile.isRevealed() && centerTile.getType() != TileType.MINE) {
                    validCenters.add(new BoardPosition(row, col));
                }
            }
        }
        
        if (validCenters.isEmpty()) {
            // Try any position if no ideal center found
            for (int row = 0; row < board.getRows(); row++) {
                for (int col = 0; col < board.getCols(); col++) {
                    Tile tile = board.getTile(row, col);
                    if (!tile.isRevealed() && tile.getType() != TileType.MINE) {
                        validCenters.add(new BoardPosition(row, col));
                    }
                }
            }
        }
        
        if (validCenters.isEmpty()) {
            return "(No valid area to reveal)";
        }
        
        // Pick a random center
        BoardPosition center = validCenters.get(random.nextInt(validCenters.size()));
        int tilesRevealed = 0;
        int pointsEarned = 0;
        
        // Reveal 3x3 area around center
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                int r = center.row() + dr;
                int c = center.column() + dc;
                
                if (!board.isValidPosition(r, c)) continue;
                
                Tile tile = board.getTile(r, c);
                
                // Skip mines (don't trigger explosion), flagged, and already revealed
                if (tile.getType() == TileType.MINE || tile.isFlagged() || tile.isRevealed()) {
                    continue;
                }
                
                if (tile.reveal()) {
                    tilesRevealed++;
                    pointsEarned += tile.getPoints();
                }
            }
        }
        
        // Award points for revealed tiles
        if (pointsEarned > 0) {
            gameManager.modifyScore(pointsEarned);
        }
        
        return String.format("🔍 Revealed %d tiles in 3x3 area! (+%d pts)", tilesRevealed, pointsEarned);
    }
    
    // ==================== EXISTING METHODS ====================
    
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
                // pointsEarned -= Math.abs(tile.getPoints()); // Removed to prevent double penalty (Score->Heart + Explicit Heart)
                board.updateUnrevealedMineCount(-1);
                board.decrementRemainingFlags();
                gameManager.modifyHearts(-1);
            }
        } else {
            // Check if it's a special tile that should trigger flood fill (acts as empty)
            boolean isSpecialZero = (tile.getType() == TileType.SURPRISE || tile.getType() == TileType.QUESTION) 
                                    && board.countAdjacentMines(row, col) == 0;
            
            if (isSpecialZero) {
                // Trigger flood reveal
                List<Tile> revealedTiles = board.floodReveal(row, col);
                revealed = !revealedTiles.isEmpty();
                if (revealed) {
                    for (Tile revealedTile : revealedTiles) {
                        pointsEarned += revealedTile.getPoints();
                    }
                }
            } else {
                // Standard single reveal
                revealed = tile.reveal();
                if (revealed) {
                    pointsEarned += tile.getPoints();
                }
            }
        }
        
        if (revealed) {
            String msg = "Tile revealed";
            FeedbackType type = FeedbackType.NEUTRAL;

            if (tile.getType() == TileType.MINE) {
                msg = "BOOM! You hit a mine! -1 Life";
                type = FeedbackType.NEGATIVE;
            } else if (pointsEarned > 0) {
                msg = "Tile revealed (+" + pointsEarned + " points)";
                type = FeedbackType.POSITIVE;
            }
            
            if (pointsEarned != 0) {
                gameManager.modifyScore(pointsEarned);
            }
            gameManager.switchTurn();
            return ActionResult.success(msg, type);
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
                
                // gameManager.switchTurn();
                return ActionResult.success("Flagged Mine! (Found it! +3 Points)", FeedbackType.POSITIVE);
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
                    // Penalty is already applied in toggleFlagForActivePlayer (-3)
                    // gameManager.switchTurn();
                    return ActionResult.success("Not a mine! -3 Points", FeedbackType.NEGATIVE);
                } else {
                    // Removed flag - no penalty/reward
                    // gameManager.switchTurn();
                    return ActionResult.success("Tile unflagged", FeedbackType.NEUTRAL);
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
    
    // ==================== RESULT HANDLING ====================
    
    /**
     * Enum corresponding to the visual feedback behavior.
     */
    public enum FeedbackType {
        POSITIVE, // Green
        NEGATIVE, // Red
        NEUTRAL,  // Default/Grey
        INFO      // Blue/Info 
    }

    /**
     * Inner class representing the result of a controller action.
     * Encapsulates success/failure status, a message, and a feedback type.
     */
    public static class ActionResult {
        private final boolean success;
        private final String message;
        private final FeedbackType feedbackType;
        
        private ActionResult(boolean success, String message, FeedbackType feedbackType) {
            this.success = success;
            this.message = message;
            this.feedbackType = feedbackType;
        }
        
        // --- Factory Methods ---

        public static ActionResult success(String message) {
            return new ActionResult(true, message, FeedbackType.POSITIVE);
        }
        
        public static ActionResult success(String message, FeedbackType type) {
            return new ActionResult(true, message, type);
        }
        
        public static ActionResult failure(String message) {
            // Failures are generally negative (errors, invalid moves)
            return new ActionResult(false, message, FeedbackType.NEGATIVE);
        }
        
        // --- Getters ---

        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
        
        public FeedbackType getFeedbackType() {
            return feedbackType;
        }
    }
}
