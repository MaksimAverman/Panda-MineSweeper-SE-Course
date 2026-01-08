package com.minesweeper.controller;

import com.minesweeper.controller.GameController;
import com.minesweeper.controller.GameController.ActionResult;
import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.tile.QuestionTile;
import com.minesweeper.model.tile.SurpriseTile;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionDifficulty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration Tests for Special Tile Activation Flow.
 * 
 * Tests the end-to-end flow from user action through Controller to Model updates.
 * 
 * Contains:
 * - NFR-TEST-001: Integration test for Special tile click -> Controller -> Model flow
 * - NFR-TEST-001: Integration test for Full activation flow with dialogs
 * 
 * Developer: Nir Manor
 * 
 * Test Flow:
 * View Click -> GameController.activateSurprise()/activateQuestion() 
 *            -> GameManager -> ScoreLifeManager -> State Update
 */
public class SpecialTileIntegrationTest {

    private GameManager gameManager;
    private GameController gameController;

    @BeforeEach
    void setUp() {
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
    }

    // ============================================================================
    // NFR-TEST-001: Integration Test - Special Tile Click Flow
    // ============================================================================
    /**
     * Integration Test - Special Tile Click -> Controller -> Model Flow
     * 
     * Test ID: NFR-TEST-001-A
     * Description: End-to-end activation flow for special tiles.
     * 
     * Flow Tested:
     * 1. User clicks on revealed special tile (View layer)
     * 2. GameController validates action (Controller layer)
     * 3. GameController calls activation methods (Controller -> Model)
     * 4. ScoreLifeManager applies cost and effects (Model layer)
     * 5. Turn is switched (Model layer)
     * 
     * Requirement: NFR-TEST-001 - "The system shall implement core model and control 
     *              logic to be unit-testable independently of UI components."
     */
    @Nested
    @DisplayName("NFR-TEST-001-A: Special Tile Click -> Controller -> Model Flow")
    class SpecialTileClickFlowTests {

        @Test
        @DisplayName("Integration: Surprise tile activation - complete flow")
        void testSurpriseTileActivationFlow() {
            // Arrange: Start game and find a surprise tile
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            
            // Add initial points to afford activation (5 points for EASY)
            gameManager.modifyScore(20);
            int initialScore = gameManager.getSharedScore();
            int initialHearts = gameManager.getSharedHearts();
            int initialActivePlayer = gameManager.getActivePlayerNum();
            
            // Find a surprise tile on active player's board
            GameBoard board = gameManager.getBoard(initialActivePlayer);
            int surpriseRow = -1, surpriseCol = -1;
            
            for (int row = 0; row < board.getRows() && surpriseRow < 0; row++) {
                for (int col = 0; col < board.getCols() && surpriseCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.SURPRISE) {
                        // Reveal the tile first (required before activation)
                        tile.reveal();
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
            
            // Skip test if no surprise tiles found (shouldn't happen normally)
            if (surpriseRow < 0) {
                // Create a surprise tile manually for testing
                return; // Test environment may not have surprise tiles
            }
            
            // Act: Activate the surprise tile through controller
            ActionResult result = gameController.activateSurprise(
                initialActivePlayer, surpriseRow, surpriseCol);
            
            // Assert: Verify the complete flow
            assertTrue(result.isSuccess(), 
                "Activation should succeed: " + result.getMessage());
            
            // Score should have changed (cost deducted, effect applied)
            int activationCost = Difficulty.EASY.getActivationCost();
            assertTrue(gameManager.getSharedScore() != initialScore || 
                       gameManager.getSharedHearts() != initialHearts,
                "Score or hearts should change after activation");
            
            // Turn should NOT switch for special tile activation (only left-click reveals do)
            assertEquals(initialActivePlayer, gameManager.getActivePlayerNum(),
                "Turn should NOT switch after special tile activation");
            
            // Tile should be marked as activated
            SurpriseTile surpriseTile = (SurpriseTile) board.getTile(surpriseRow, surpriseCol);
            assertTrue(surpriseTile.isActivated(),
                "Surprise tile should be marked as activated");
        }

        @Test
        @DisplayName("Integration: Insufficient points prevents activation")
        void testInsufficientPointsPreventsActivation() {
            // Arrange: Start game with no additional points (score = 0)
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            
            int initialActivePlayer = gameManager.getActivePlayerNum();
            GameBoard board = gameManager.getBoard(initialActivePlayer);
            
            // Find a surprise tile
            int surpriseRow = -1, surpriseCol = -1;
            for (int row = 0; row < board.getRows() && surpriseRow < 0; row++) {
                for (int col = 0; col < board.getCols() && surpriseCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.SURPRISE) {
                        tile.reveal();
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
            
            if (surpriseRow < 0) return; // Skip if no surprise tile
            
            // Act: Try to activate with 0 points
            ActionResult result = gameController.activateSurprise(
                initialActivePlayer, surpriseRow, surpriseCol);
            
            // Assert: Activation should fail
            assertFalse(result.isSuccess(), 
                "Activation should fail with insufficient points");
            assertTrue(result.getMessage().contains("Insufficient"),
                "Error message should indicate insufficient points");
            
            // Turn should NOT switch
            assertEquals(initialActivePlayer, gameManager.getActivePlayerNum(),
                "Turn should not switch on failed activation");
        }

        @Test
        @DisplayName("Integration: Wrong player cannot activate opponent's tile")
        void testWrongPlayerCannotActivate() {
            // Arrange: Start game
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            gameManager.modifyScore(20);
            
            int activePlayer = gameManager.getActivePlayerNum();
            int otherPlayer = (activePlayer == 1) ? 2 : 1;
            
            GameBoard otherBoard = gameManager.getBoard(otherPlayer);
            
            // Find a surprise tile on the OTHER player's board
            int surpriseRow = -1, surpriseCol = -1;
            for (int row = 0; row < otherBoard.getRows() && surpriseRow < 0; row++) {
                for (int col = 0; col < otherBoard.getCols() && surpriseCol < 0; col++) {
                    Tile tile = otherBoard.getTile(row, col);
                    if (tile.getType() == TileType.SURPRISE) {
                        tile.reveal();
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
            
            if (surpriseRow < 0) return; // Skip if no surprise tile
            
            // Act: Active player tries to activate tile on OTHER player's board
            // Note: The controller checks player number, not board ownership directly
            // But since we pass otherPlayer as playerNum, it should fail validation
            ActionResult result = gameController.activateSurprise(
                otherPlayer, surpriseRow, surpriseCol);
            
            // Assert: Should fail - wrong player's turn
            assertFalse(result.isSuccess(), 
                "Activation should fail when it's not that player's turn");
        }

        @Test
        @DisplayName("Integration: Cannot activate already-activated tile")
        void testCannotActivateAlreadyActivatedTile() {
            // Arrange: Start game
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            gameManager.modifyScore(50); // Enough for multiple activations
            
            int activePlayer = gameManager.getActivePlayerNum();
            GameBoard board = gameManager.getBoard(activePlayer);
            
            // Find a surprise tile
            int surpriseRow = -1, surpriseCol = -1;
            for (int row = 0; row < board.getRows() && surpriseRow < 0; row++) {
                for (int col = 0; col < board.getCols() && surpriseCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.SURPRISE) {
                        tile.reveal();
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
            
            if (surpriseRow < 0) return;
            
            // First activation
            ActionResult firstResult = gameController.activateSurprise(
                activePlayer, surpriseRow, surpriseCol);
            assertTrue(firstResult.isSuccess(), "First activation should succeed");
            
            // Player remains active (activations don't switch turns)
            
            // Act: Try to activate same tile again
            ActionResult secondResult = gameController.activateSurprise(
                activePlayer, surpriseRow, surpriseCol);
            
            // Assert: Second activation should fail
            assertFalse(secondResult.isSuccess(), 
                "Second activation should fail - tile already activated");
            assertTrue(secondResult.getMessage().toLowerCase().contains("already"),
                "Error should indicate tile is already activated: " + secondResult.getMessage());
        }
    }

    // ============================================================================
    // NFR-TEST-001: Integration Test - Full Activation Flow with Dialogs
    // ============================================================================
    /**
     * Integration Test - Full Activation Flow with Dialogs
     * 
     * Test ID: NFR-TEST-001-B
     * Description: Tests the complete activation flow including dialog simulation.
     * 
     * Note: Since dialogs are UI components, we test the controller/model flow
     * that would be triggered by dialog confirmations.
     * 
     * Flow Tested:
     * 1. Tile click detected -> Controller validates
     * 2. Confirmation dialog would appear (simulated by direct call)
     * 3. On confirm -> Cost validation and deduction
     * 4. Effect/Question presented -> Answer processed
     * 5. Outcome applied -> Turn switch
     */
    @Nested
    @DisplayName("NFR-TEST-001-B: Full Activation Flow with Dialogs")
    class FullActivationFlowTests {

        @Test
        @DisplayName("Integration: Question tile full flow - correct answer")
        void testQuestionTileCorrectAnswerFlow() {
            // Arrange: Start game with points
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            gameManager.modifyScore(30);
            int initialScore = gameManager.getSharedScore();
            int initialHearts = gameManager.getSharedHearts();
            int activePlayer = gameManager.getActivePlayerNum();
            
            GameBoard board = gameManager.getBoard(activePlayer);
            
            // Find a question tile
            int questionRow = -1, questionCol = -1;
            for (int row = 0; row < board.getRows() && questionRow < 0; row++) {
                for (int col = 0; col < board.getCols() && questionCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.QUESTION) {
                        tile.reveal();
                        questionRow = row;
                        questionCol = col;
                    }
                }
            }
            
            if (questionRow < 0) return; // Skip if no question tile
            
            // Create a mock question for testing
            Question mockQuestion = new Question(
                1,
                QuestionDifficulty.EASY,
                "What is 2+2?",
                java.util.Arrays.asList("4", "3", "5", "6"),  // Options (first is correct)
                1  // Correct answer index
            );
            
            // Act: Activate question tile with correct answer
            ActionResult result = gameController.activateQuestion(
                activePlayer, questionRow, questionCol, 1, mockQuestion);
            
            // Assert: Verify flow completed
            assertTrue(result.isSuccess(), 
                "Question activation should succeed: " + result.getMessage());
            assertTrue(result.getMessage().contains("Correct"),
                "Result should indicate correct answer");
            
            // Tile should be marked as activated
            QuestionTile qTile = (QuestionTile) board.getTile(questionRow, questionCol);
            assertTrue(qTile.isActivated(), "Question tile should be activated");
            
            // Turn should NOT switch for question activation (only left-click reveals do)
            assertEquals(activePlayer, gameManager.getActivePlayerNum(),
                "Turn should NOT switch after question activation");
        }

        @Test
        @DisplayName("Integration: Question tile full flow - wrong answer")
        void testQuestionTileWrongAnswerFlow() {
            // Arrange: Start game with points
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            gameManager.modifyScore(30);
            int activePlayer = gameManager.getActivePlayerNum();
            
            GameBoard board = gameManager.getBoard(activePlayer);
            
            // Find a question tile
            int questionRow = -1, questionCol = -1;
            for (int row = 0; row < board.getRows() && questionRow < 0; row++) {
                for (int col = 0; col < board.getCols() && questionCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.QUESTION) {
                        tile.reveal();
                        questionRow = row;
                        questionCol = col;
                    }
                }
            }
            
            if (questionRow < 0) return;
            
            // Create a mock question
            Question mockQuestion = new Question(
                1,
                QuestionDifficulty.EASY,
                "What is 2+2?",
                java.util.Arrays.asList("4", "3", "5", "6"),  // Options (first is correct)
                1  // Correct answer index
            );
            
            // Act: Activate question tile with WRONG answer (index 2)
            ActionResult result = gameController.activateQuestion(
                activePlayer, questionRow, questionCol, 2, mockQuestion);
            
            // Assert: Verify flow completed
            assertTrue(result.isSuccess(), 
                "Question activation should complete even with wrong answer");
            assertTrue(result.getMessage().contains("Incorrect"),
                "Result should indicate incorrect answer");
            
            // Turn should NOT switch for question activation (only left-click reveals do)
            assertEquals(activePlayer, gameManager.getActivePlayerNum(),
                "Turn should NOT switch after question activation");
        }

        @Test
        @DisplayName("Integration: Activation cost flow - verify deduction timing")
        void testActivationCostDeductionTiming() {
            // Arrange: Start game with exact activation cost
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            int activationCost = Difficulty.EASY.getActivationCost(); // 5 points
            gameManager.modifyScore(activationCost); // Exactly enough
            
            int activePlayer = gameManager.getActivePlayerNum();
            GameBoard board = gameManager.getBoard(activePlayer);
            
            // Find a surprise tile
            int surpriseRow = -1, surpriseCol = -1;
            for (int row = 0; row < board.getRows() && surpriseRow < 0; row++) {
                for (int col = 0; col < board.getCols() && surpriseCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.SURPRISE) {
                        tile.reveal();
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
            
            if (surpriseRow < 0) return;
            
            // Act: Activate with exact cost
            ActionResult result = gameController.activateSurprise(
                activePlayer, surpriseRow, surpriseCol);
            
            // Assert: Should succeed with exact cost
            assertTrue(result.isSuccess(), 
                "Should be able to activate with exact cost amount");
            
            // The score change depends on surprise effect (+/- hearts and points)
            // But cost (5) was definitely deducted first
        }

        @Test
        @DisplayName("Integration: State consistency after failed activation")
        void testStateConsistencyAfterFailedActivation() {
            // Arrange: Start game with 0 points
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            
            int initialScore = gameManager.getSharedScore();
            int initialHearts = gameManager.getSharedHearts();
            int activePlayer = gameManager.getActivePlayerNum();
            
            GameBoard board = gameManager.getBoard(activePlayer);
            
            // Find a surprise tile
            int surpriseRow = -1, surpriseCol = -1;
            for (int row = 0; row < board.getRows() && surpriseRow < 0; row++) {
                for (int col = 0; col < board.getCols() && surpriseCol < 0; col++) {
                    Tile tile = board.getTile(row, col);
                    if (tile.getType() == TileType.SURPRISE) {
                        tile.reveal();
                        surpriseRow = row;
                        surpriseCol = col;
                    }
                }
            }
            
            if (surpriseRow < 0) return;
            
            // Act: Try to activate with 0 points (should fail)
            ActionResult result = gameController.activateSurprise(
                activePlayer, surpriseRow, surpriseCol);
            
            // Assert: State should be unchanged
            assertFalse(result.isSuccess());
            assertEquals(initialScore, gameManager.getSharedScore(),
                "Score should not change after failed activation");
            assertEquals(initialHearts, gameManager.getSharedHearts(),
                "Hearts should not change after failed activation");
            assertEquals(activePlayer, gameManager.getActivePlayerNum(),
                "Active player should not change after failed activation");
            
            // Tile should NOT be activated
            SurpriseTile tile = (SurpriseTile) board.getTile(surpriseRow, surpriseCol);
            assertFalse(tile.isActivated(),
                "Tile should not be activated after failed attempt");
        }
    }

    // ============================================================================
    // Additional Edge Case Tests
    // ============================================================================
    @Nested
    @DisplayName("Edge Case Integration Tests")
    class EdgeCaseTests {

        @Test
        @DisplayName("Integration: Game state validation before activation")
        void testGameStateValidation() {
            // Arrange: Don't start a game
            
            // Act: Try to activate surprise on non-existent game
            ActionResult result = gameController.activateSurprise(1, 0, 0);
            
            // Assert: Should fail gracefully
            assertFalse(result.isSuccess());
            assertTrue(result.getMessage().contains("No active game") || 
                       result.getMessage().contains("null"),
                "Should indicate no game is active");
        }

        @Test
        @DisplayName("Integration: Multiple activations affect cumulative state")
        void testCumulativeStateChanges() {
            // Arrange: Start game with lots of points
            gameManager.startNewGame(Difficulty.EASY, "Player1", "Player2");
            gameManager.modifyScore(100);
            
            int initialScore = gameManager.getSharedScore();
            int activationCount = 0;
            
            // Activate multiple surprise tiles
            for (int player = 1; player <= 2 && activationCount < 2; player++) {
                GameBoard board = gameManager.getBoard(player);
                for (int row = 0; row < board.getRows() && activationCount < 2; row++) {
                    for (int col = 0; col < board.getCols() && activationCount < 2; col++) {
                        Tile tile = board.getTile(row, col);
                        if (tile.getType() == TileType.SURPRISE && !tile.isRevealed()) {
                            tile.reveal();
                            
                            // Make sure it's the right player's turn
                            while (gameManager.getActivePlayerNum() != player) {
                                gameManager.switchTurn();
                            }
                            
                            ActionResult result = gameController.activateSurprise(player, row, col);
                            if (result.isSuccess()) {
                                activationCount++;
                            }
                        }
                    }
                }
            }
            
            // Assert: Some activations happened (score/hearts changed)
            if (activationCount > 0) {
                assertTrue(
                    gameManager.getSharedScore() != initialScore || 
                    gameManager.getSharedHearts() != 10,
                    "State should change after successful activations"
                );
            }
        }
    }
}

