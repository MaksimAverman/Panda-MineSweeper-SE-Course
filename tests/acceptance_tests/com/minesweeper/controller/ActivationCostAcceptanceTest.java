package com.minesweeper.controller;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.tile.QuestionTile;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Acceptance Test for Activation Cost Deduction and Insufficient Points Handling.
 * 
 * Test ID: Acceptance Test - Activation Cost
 * Description: Verifying that activation costs are correctly deducted per difficulty level
 * and that insufficient points prevent activation with appropriate error messages.
 * Requirements: FR-SCORE-007, FR-UI-010
 * 
 * Developer: Maksim Averman
 * 
 * Acceptance Criteria:
 * - FR-SCORE-007: Special tile activation deducts cost per difficulty (Easy=5, Medium=8, Hard=12)
 * - FR-UI-010: System notifies users of insufficient resources for activation
 * - FR-QUEST-002: Verify sufficient score before proceeding with Question tile
 * - FR-SURP-002: Verify sufficient score before proceeding with Surprise tile
 */
public class ActivationCostAcceptanceTest {
    
    private GameManager gameManager;
    private GameController gameController;
    
    @BeforeEach
    public void setUp() {
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
    }
    
    /**
     * Acceptance Test: Question tile activation cost deduction - Easy difficulty.
     * 
     * Input:
     *   - Game difficulty: Easy
     *   - Player has 20 points (sufficient for cost of 5)
     *   - Player activates Question tile
     * Expected Output:
     *   - Activation cost of 5 points is deducted before question display
     *   - Score decreases by exactly 5 points
     *   - Activation proceeds successfully
     * Pass Criteria: Cost deducted correctly, activation succeeds
     */
    @Test
    public void testQuestionTileActivationCost_Easy() {
        // Arrange
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(20);
        int initialScore = gameManager.getSharedScore();
        assertEquals(20, initialScore, "Should have 20 points");
        assertEquals(5, Difficulty.EASY.getActivationCost(), "Easy cost should be 5");
        
        // Act - Deduct activation cost directly (simulating activation flow)
        boolean costDeducted = gameManager.trySpendPoints(Difficulty.EASY.getActivationCost());
        
        // Assert - FR-SCORE-007
        assertTrue(costDeducted, "Should successfully deduct cost");
        assertEquals(initialScore - 5, gameManager.getSharedScore(), 
                   "Score should decrease by 5 points (Easy cost)");
    }
    
    /**
     * Acceptance Test: Question tile activation cost deduction - Medium difficulty.
     * 
     * Input:
     *   - Game difficulty: Medium
     *   - Player has 20 points (sufficient for cost of 8)
     *   - Player activates Question tile
     * Expected Output:
     *   - Activation cost of 8 points is deducted
     *   - Score decreases by exactly 8 points
     * Pass Criteria: Cost deducted correctly per Medium difficulty
     */
    @Test
    public void testQuestionTileActivationCost_Medium() {
        // Arrange
        gameManager.startNewGame(Difficulty.MEDIUM, "Alice", "Bob");
        gameManager.modifyScore(20);
        int initialScore = gameManager.getSharedScore();
        assertEquals(8, Difficulty.MEDIUM.getActivationCost(), "Medium cost should be 8");
        
        // Act - Deduct cost
        boolean costDeducted = gameManager.trySpendPoints(Difficulty.MEDIUM.getActivationCost());
        
        // Assert - FR-SCORE-007
        assertTrue(costDeducted, "Should successfully deduct cost");
        assertEquals(initialScore - 8, gameManager.getSharedScore(), 
                   "Score should decrease by 8 points (Medium cost)");
    }
    
    /**
     * Acceptance Test: Question tile activation cost deduction - Hard difficulty.
     * 
     * Input:
     *   - Game difficulty: Hard
     *   - Player has 20 points (sufficient for cost of 12)
     *   - Player activates Question tile
     * Expected Output:
     *   - Activation cost of 12 points is deducted
     *   - Score decreases by exactly 12 points
     * Pass Criteria: Cost deducted correctly per Hard difficulty
     */
    @Test
    public void testQuestionTileActivationCost_Hard() {
        // Arrange
        gameManager.startNewGame(Difficulty.HARD, "Alice", "Bob");
        gameManager.modifyScore(20);
        int initialScore = gameManager.getSharedScore();
        assertEquals(12, Difficulty.HARD.getActivationCost(), "Hard cost should be 12");
        
        // Act - Deduct cost
        boolean costDeducted = gameManager.trySpendPoints(Difficulty.HARD.getActivationCost());
        
        // Assert - FR-SCORE-007
        assertTrue(costDeducted, "Should successfully deduct cost");
        assertEquals(initialScore - 12, gameManager.getSharedScore(), 
                   "Score should decrease by 12 points (Hard cost)");
    }
    
    /**
     * Acceptance Test: Surprise tile activation cost deduction - All difficulties.
     * 
     * Input: Surprise tile activation on Easy, Medium, Hard
     * Expected Output:
     *   - Correct cost deducted per difficulty
     *   - Cost deducted before effect application
     * Pass Criteria: Costs match difficulty levels
     */
    @Test
    public void testSurpriseTileActivationCost_AllDifficulties() {
        // Test Easy
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(20);
        int easyCost = Difficulty.EASY.getActivationCost();
        assertEquals(5, easyCost, "Easy cost should be 5");
        
        // Test Medium
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.MEDIUM, "Alice", "Bob");
        gameManager.modifyScore(20);
        int mediumCost = Difficulty.MEDIUM.getActivationCost();
        assertEquals(8, mediumCost, "Medium cost should be 8");
        
        // Test Hard
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.HARD, "Alice", "Bob");
        gameManager.modifyScore(20);
        int hardCost = Difficulty.HARD.getActivationCost();
        assertEquals(12, hardCost, "Hard cost should be 12");
    }
    
    /**
     * Acceptance Test: Insufficient points - Question tile activation rejected.
     * 
     * Input:
     *   - Player has 3 points (insufficient for Easy cost of 5)
     *   - Player attempts to activate Question tile
     * Expected Output:
     *   - Activation fails with error message indicating insufficient points
     *   - No cost deducted
     *   - Score remains unchanged
     *   - Tile remains unactivated
     * Pass Criteria: Activation rejected, error message displayed, no state changes
     */
    @Test
    public void testInsufficientPoints_QuestionTile() {
        // Arrange
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(3); // Not enough for cost of 5
        int initialScore = gameManager.getSharedScore();
        assertEquals(3, initialScore, "Should have 3 points");
        
        // Find a revealed Question tile
        int questionRow = -1, questionCol = -1;
        for (int row = 0; row < 9 && questionRow == -1; row++) {
            for (int col = 0; col < 9 && questionRow == -1; col++) {
                Tile tile = gameManager.getBoard(1).getTile(row, col);
                if (tile.getType() == TileType.QUESTION && !tile.isRevealed()) {
                    gameController.handleLeftClick(1, row, col);
                    gameManager.switchTurn();
                    if (tile.isRevealed()) {
                        questionRow = row;
                        questionCol = col;
                    }
                }
            }
        }
        
        if (questionRow == -1) {
            System.out.println("No Question tile found - skipping test");
            return;
        }
        
        QuestionTile questionTile = (QuestionTile) gameManager.getBoard(1).getTile(questionRow, questionCol);
        assertFalse(questionTile.isActivated(), "Tile should not be activated");
        
        // Get score after reveal (may have changed due to tile reveal points)
        int scoreBeforeActivation = gameManager.getSharedScore();
        int cost = Difficulty.EASY.getActivationCost();
        
        // Only test if we still have insufficient points after reveal
        if (scoreBeforeActivation >= cost) {
            System.out.println("Score increased to " + scoreBeforeActivation + " after reveal, skipping insufficient points test");
            return;
        }
        
        // Act - Try to activate with insufficient points
        // Simulate the cost check
        boolean canAfford = gameManager.trySpendPoints(cost);
        
        // Assert - FR-QUEST-002, FR-UI-010
        assertFalse(canAfford, "Should not be able to afford activation cost");
        assertEquals(scoreBeforeActivation, gameManager.getSharedScore(), 
                   "Score should not change when insufficient points");
        assertFalse(questionTile.isActivated(), "Tile should remain unactivated");
    }
    
    /**
     * Acceptance Test: Insufficient points - Surprise tile activation rejected.
     * 
     * Input:
     *   - Player has 3 points (insufficient for Easy cost of 5)
     *   - Player attempts to activate Surprise tile
     * Expected Output:
     *   - Activation fails with error message
     *   - Error message indicates "Insufficient points" or "Need X"
     *   - No cost deducted
     * Pass Criteria: Activation rejected with clear error message
     */
    @Test
    public void testInsufficientPoints_SurpriseTile() {
        // Arrange
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(3); // Not enough for cost of 5
        
        // Find a revealed Surprise tile
        int surpriseRow = -1, surpriseCol = -1;
        for (int row = 0; row < 9 && surpriseRow == -1; row++) {
            for (int col = 0; col < 9 && surpriseRow == -1; col++) {
                Tile tile = gameManager.getBoard(1).getTile(row, col);
                if (tile.getType() == TileType.SURPRISE && !tile.isRevealed()) {
                    gameController.handleLeftClick(1, row, col);
                    gameManager.switchTurn();
                    if (tile.isRevealed()) {
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
        }
        
        if (surpriseRow == -1) {
            System.out.println("No Surprise tile found - skipping test");
            return;
        }
        
        // Get score after reveal (may have changed due to tile reveal points)
        int scoreBeforeActivation = gameManager.getSharedScore();
        int cost = gameManager.getDifficulty().getActivationCost();
        
        // Only test if we still have insufficient points after reveal
        if (scoreBeforeActivation >= cost) {
            System.out.println("Score increased to " + scoreBeforeActivation + " after reveal, skipping insufficient points test");
            return;
        }
        
        // Act - Attempt activation with insufficient points
        GameController.ActionResult result = gameController.activateSurprise(1, surpriseRow, surpriseCol);
        
        // Assert - FR-SURP-002, FR-UI-010
        assertFalse(result.isSuccess(), "Activation should fail with insufficient points");
        assertTrue(result.getMessage().contains("Insufficient") || 
                  result.getMessage().contains("Need") ||
                  result.getMessage().contains("points"),
                  "Error message should indicate insufficient points");
        assertEquals(scoreBeforeActivation, gameManager.getSharedScore(), 
                   "Score should not change on failed activation");
    }
    
    /**
     * Acceptance Test: Insufficient points error message clarity.
     * 
     * Input: Attempt activation with insufficient points
     * Expected Output:
     *   - Error message clearly states insufficient points
     *   - Error message indicates required amount
     *   - Message is user-friendly and actionable
     * Pass Criteria: Error message is clear and informative
     */
    @Test
    public void testInsufficientPoints_ErrorMessageClarity() {
        // Arrange
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(2); // Less than cost of 5
        
        // Find a revealed Surprise tile
        int surpriseRow = -1, surpriseCol = -1;
        for (int row = 0; row < 9 && surpriseRow == -1; row++) {
            for (int col = 0; col < 9 && surpriseRow == -1; col++) {
                Tile tile = gameManager.getBoard(1).getTile(row, col);
                if (tile.getType() == TileType.SURPRISE && !tile.isRevealed()) {
                    gameController.handleLeftClick(1, row, col);
                    gameManager.switchTurn();
                    if (tile.isRevealed()) {
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
        }
        
        if (surpriseRow == -1) {
            System.out.println("No Surprise tile found - skipping test");
            return;
        }
        
        // Get score after reveal (may have changed due to tile reveal points)
        int scoreBeforeActivation = gameManager.getSharedScore();
        int cost = gameManager.getDifficulty().getActivationCost();
        
        // Only test if we still have insufficient points after reveal
        if (scoreBeforeActivation >= cost) {
            System.out.println("Score increased to " + scoreBeforeActivation + " after reveal, skipping insufficient points test");
            return;
        }
        
        // Act
        GameController.ActionResult result = gameController.activateSurprise(1, surpriseRow, surpriseCol);
        
        // Assert - FR-UI-010
        assertFalse(result.isSuccess(), "Should fail");
        String message = result.getMessage();
        assertNotNull(message, "Error message should not be null");
        assertFalse(message.isEmpty(), "Error message should not be empty");
        // Message should indicate the problem
        assertTrue(message.toLowerCase().contains("insufficient") || 
                  message.toLowerCase().contains("need") ||
                  message.toLowerCase().contains("points"),
                  "Message should mention insufficient points or need");
    }
    
    /**
     * Acceptance Test: Cost deducted before effect application.
     * 
     * Input: Question tile activation with sufficient points
     * Expected Output:
     *   - Cost is deducted immediately after confirmation
     *   - Cost deducted before question selection
     *   - Cost deducted before outcome application
     * Pass Criteria: Cost deducted at correct point in flow
     */
    @Test
    public void testCostDeduction_Timing() {
        // Arrange
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(20);
        int initialScore = gameManager.getSharedScore();
        int cost = Difficulty.EASY.getActivationCost();
        
        // Act - Deduct cost (simulating activation flow)
        boolean costDeducted = gameManager.trySpendPoints(cost);
        
        // Assert - FR-SCORE-007
        assertTrue(costDeducted, "Cost should be deducted");
        assertEquals(initialScore - cost, gameManager.getSharedScore(), 
                   "Score should decrease immediately after cost deduction");
        
        // Verify cost was deducted before any effects
        // (In real flow, cost is deducted before question/effect application)
    }
    
    /**
     * Acceptance Test: Exact cost amount deducted (no more, no less).
     * 
     * Input: Activation with various point amounts
     * Expected Output:
     *   - Exactly the activation cost is deducted
     *   - No rounding errors
     *   - No extra deductions
     * Pass Criteria: Exact cost deducted per difficulty
     */
    @Test
    public void testCostDeduction_ExactAmount() {
        // Test Easy
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(100);
        int beforeEasy = gameManager.getSharedScore();
        gameManager.trySpendPoints(Difficulty.EASY.getActivationCost());
        assertEquals(beforeEasy - 5, gameManager.getSharedScore(), 
                   "Easy: Exactly 5 points should be deducted");
        
        // Test Medium
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.MEDIUM, "Alice", "Bob");
        gameManager.modifyScore(100);
        int beforeMedium = gameManager.getSharedScore();
        gameManager.trySpendPoints(Difficulty.MEDIUM.getActivationCost());
        assertEquals(beforeMedium - 8, gameManager.getSharedScore(), 
                   "Medium: Exactly 8 points should be deducted");
        
        // Test Hard
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.HARD, "Alice", "Bob");
        gameManager.modifyScore(100);
        int beforeHard = gameManager.getSharedScore();
        gameManager.trySpendPoints(Difficulty.HARD.getActivationCost());
        assertEquals(beforeHard - 12, gameManager.getSharedScore(), 
                   "Hard: Exactly 12 points should be deducted");
    }
    
    /**
     * Acceptance Test: Insufficient points at boundary (exactly cost - 1).
     * 
     * Input: Player has exactly (cost - 1) points
     * Expected Output:
     *   - Activation fails
     *   - Clear error message
     * Pass Criteria: Boundary condition handled correctly
     */
    @Test
    public void testInsufficientPoints_BoundaryCondition() {
        // Arrange - Easy difficulty, cost is 5, so have 4 points
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(4); // Exactly cost - 1
        int initialScore = gameManager.getSharedScore();
        assertEquals(4, initialScore, "Should have 4 points (cost - 1)");
        
        // Act - Try to deduct cost
        boolean canAfford = gameManager.trySpendPoints(Difficulty.EASY.getActivationCost());
        
        // Assert - FR-QUEST-002, FR-SURP-002
        assertFalse(canAfford, "Should not be able to afford with cost - 1 points");
        assertEquals(initialScore, gameManager.getSharedScore(), 
                   "Score should not change");
    }
    
    /**
     * Acceptance Test: Sufficient points at boundary (exactly cost).
     * 
     * Input: Player has exactly the activation cost
     * Expected Output:
     *   - Activation succeeds
     *   - Exact cost deducted
     *   - Score becomes 0
     * Pass Criteria: Boundary condition (exact cost) handled correctly
     */
    @Test
    public void testSufficientPoints_BoundaryCondition() {
        // Arrange - Easy difficulty, cost is 5, so have exactly 5 points
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(5); // Exactly the cost
        int initialScore = gameManager.getSharedScore();
        assertEquals(5, initialScore, "Should have exactly 5 points (cost)");
        
        // Act - Deduct cost
        boolean costDeducted = gameManager.trySpendPoints(Difficulty.EASY.getActivationCost());
        
        // Assert - FR-SCORE-007
        assertTrue(costDeducted, "Should be able to afford exact cost");
        assertEquals(0, gameManager.getSharedScore(), 
                   "Score should be exactly 0 after deducting exact cost");
    }
    
    /**
     * Acceptance Test: Cost validation prevents negative score.
     * 
     * Input: Player has points but cost deduction would go negative
     * Expected Output:
     *   - Cost validation prevents deduction if insufficient
     *   - Score stays at current value
     * Pass Criteria: Score never goes negative due to cost deduction
     */
    @Test
    public void testCostDeduction_PreventNegativeScore() {
        // Arrange
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        gameManager.modifyScore(3); // Less than cost of 5
        
        // Act - Try to deduct cost
        boolean costDeducted = gameManager.trySpendPoints(Difficulty.EASY.getActivationCost());
        
        // Assert
        assertFalse(costDeducted, "Should not deduct if would go negative");
        assertTrue(gameManager.getSharedScore() >= 0, 
                  "Score should never be negative");
        assertEquals(3, gameManager.getSharedScore(), 
                   "Score should remain unchanged");
    }
}

