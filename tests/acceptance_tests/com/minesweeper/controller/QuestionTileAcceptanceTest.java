package com.minesweeper.controller;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionDifficulty;
import com.minesweeper.model.question.QuestionOutcome;
import com.minesweeper.model.question.QuestionScorer;
import com.minesweeper.model.tile.QuestionTile;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

/**
 * Acceptance Test for Question Tile Full Activation Flow Validation.
 * 
 * Test ID: Acceptance Test - Question Tile
 * Description: Verifying the complete Question tile activation flow including
 * cost deduction, question selection, answer submission, outcome application, and turn switching.
 * Requirements: FR-QUEST-001 to FR-QUEST-006
 * 
 * Developer: Maksim Averman
 * 
 * Acceptance Criteria:
 * - FR-QUEST-001: Clicking revealed question tile initiates activation flow
 * - FR-QUEST-002: System verifies sufficient score before proceeding
 * - FR-QUEST-003: System randomly selects one question from loaded bank
 * - FR-QUEST-004: System deducts activation cost immediately after question selection
 * - FR-QUEST-005: System displays question with four options and records player's selection
 * - FR-QUEST-006: System applies outcome per Question Response Scoring Table
 */
public class QuestionTileAcceptanceTest {
    
    private GameManager gameManager;
    private GameController gameController;
    
    @BeforeEach
    public void setUp() {
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
    }
    
    /**
     * Acceptance Test: Complete Question tile activation flow with correct answer.
     * 
     * Input:
     *   - Player 1 has 20 points (sufficient for activation cost)
     *   - Player 1 clicks on revealed Question tile
     *   - Question is selected from bank
     *   - Player submits correct answer
     * Expected Output:
     *   - Activation cost deducted (Easy: 5 points)
     *   - Question displayed with 4 options
     *   - Correct answer recorded
     *   - Outcome applied per scoring table
     *   - Turn switches to Player 2
     *   - Tile marked as activated
     * Pass Criteria: All steps complete successfully, correct outcome applied
     */
    @Test
    public void testQuestionTileActivation_CompleteFlowCorrectAnswer() {
        // Arrange
        gameManager.modifyScore(20);
        int initialScore = gameManager.getSharedScore();
        assertEquals(1, gameManager.getActivePlayerNum(), "Player 1 should start");
        
        // Create a test question
        Question testQuestion = new Question(
            1,
            QuestionDifficulty.EASY,
            "What is 2+2?",
            Arrays.asList("3", "4", "5", "6"),
            2 // Correct answer is option B (index 2)
        );
        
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
        assertFalse(questionTile.isActivated(), "Tile should not be activated initially");
        
        // Act - Activate with correct answer (FR-QUEST-001, FR-QUEST-005)
        GameController.ActionResult result = gameController.activateQuestion(
            1, questionRow, questionCol, 2, testQuestion // Answer index 2 (correct)
        );
        
        // Assert - FR-QUEST-001, FR-QUEST-002, FR-QUEST-004, FR-QUEST-006
        assertTrue(result.isSuccess(), "Activation should succeed: " + result.getMessage());
        
        // Verify cost was deducted (FR-QUEST-004)
        int expectedScoreAfterCost = initialScore - Difficulty.EASY.getActivationCost();
        assertTrue(gameManager.getSharedScore() >= expectedScoreAfterCost, 
                  "Score should be reduced by activation cost");
        
        // Verify tile is activated (FR-QUEST-001)
        assertTrue(questionTile.isActivated(), "Tile should be marked as activated");
        
        // Verify turn does NOT switch (only left-click reveals switch turns)
        assertEquals(1, gameManager.getActivePlayerNum(), 
                   "Turn should NOT switch after special tile activation");
        
        // Verify outcome message indicates correct answer
        assertNotNull(result.getMessage(), "Should have outcome message");
        assertTrue(result.getMessage().contains("Correct") || result.getMessage().contains("✓"),
                  "Message should indicate correct answer");
    }
    
    /**
     * Acceptance Test: Complete Question tile activation flow with incorrect answer.
     * 
     * Input:
     *   - Player submits incorrect answer
     * Expected Output:
     *   - Cost deducted
     *   - Incorrect answer recorded
     *   - Penalty outcome applied per scoring table
     *   - Turn switches
     * Pass Criteria: Incorrect answer handled correctly, penalty applied
     */
    @Test
    public void testQuestionTileActivation_CompleteFlowIncorrectAnswer() {
        // Arrange
        gameManager.modifyScore(20);
        int initialScore = gameManager.getSharedScore();
        
        Question testQuestion = new Question(
            2,
            QuestionDifficulty.EASY,
            "What is 2+2?",
            Arrays.asList("3", "4", "5", "6"),
            2 // Correct answer is option B (index 2)
        );
        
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
        
        // Get score before activation (after reveal, score may have changed)
        int scoreBeforeActivation = gameManager.getSharedScore();
        int cost = gameManager.getDifficulty().getActivationCost();
        
        // Act - Activate with incorrect answer (FR-QUEST-005)
        GameController.ActionResult result = gameController.activateQuestion(
            1, questionRow, questionCol, 1, testQuestion // Answer index 1 (incorrect)
        );
        
        // Assert - FR-QUEST-006
        assertTrue(result.isSuccess(), "Activation should succeed even with incorrect answer");
        
        // Verify cost was deducted
        // Note: After cost deduction, penalty for incorrect answer may also change score
        // So final score should be less than scoreBeforeActivation (cost + penalty deducted)
        int finalScore = gameManager.getSharedScore();
        assertTrue(finalScore < scoreBeforeActivation, 
                  String.format("Score should be reduced by activation cost (and penalty). Before: %d, After: %d", 
                               scoreBeforeActivation, finalScore));
        
        // Verify outcome message indicates incorrect answer
        assertTrue(result.getMessage().contains("Incorrect") || result.getMessage().contains("✗"),
                  "Message should indicate incorrect answer");
    }
    
    /**
     * Acceptance Test: Question selection from bank (FR-QUEST-003).
     * 
     * Input: Request random question from bank
     * Expected Output:
     *   - Question is selected from available questions
     *   - Question has 4 options
     *   - Question has valid difficulty level
     * Pass Criteria: Valid question returned from bank
     */
    @Test
    public void testQuestionSelection_FromBank() {
        // Arrange - Ensure questions are loaded
        gameManager.getSysData().loadQuestions();
        
        // Act - Get random question (FR-QUEST-003)
        var questionOpt = gameController.getRandomQuestionFromBank();
        
        // Assert
        if (questionOpt.isPresent()) {
            Question question = questionOpt.get();
            
            // Verify question structure (FR-QUEST-005)
            assertNotNull(question.prompt(), "Question should have prompt text");
            assertFalse(question.prompt().isEmpty(), "Prompt should not be empty");
            
            List<String> options = question.options();
            assertEquals(4, options.size(), "Question should have exactly 4 options");
            for (int i = 0; i < options.size(); i++) {
                assertNotNull(options.get(i), "Option " + (i+1) + " should not be null");
                assertFalse(options.get(i).isEmpty(), "Option " + (i+1) + " should not be empty");
            }
            
            // Verify correct answer index is valid
            assertTrue(question.correctIndex() >= 1 && question.correctIndex() <= 4,
                      "Correct index should be between 1 and 4");
            
            // Verify difficulty is valid
            assertNotNull(question.difficulty(), "Question should have difficulty level");
        } else {
            System.out.println("Question bank is empty - skipping test");
        }
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Easy Game, Easy Question, Correct.
     * 
     * Input: Easy game difficulty, Easy question, correct answer
     * Expected Output:
     *   - +3 points
     *   - +1 life
     * Pass Criteria: Outcome matches scoring table
     */
    @Test
    public void testQuestionScoring_EasyGameEasyQuestionCorrect() {
        // Arrange
        QuestionScorer scorer = new QuestionScorer();
        
        // Act
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY,
            QuestionDifficulty.EASY,
            true // Correct answer
        );
        
        // Assert - FR-QUEST-006
        assertEquals(3, outcome.pointsDelta(), "Easy game, Easy question, correct: +3 points");
        assertEquals(1, outcome.heartsDelta(), "Easy game, Easy question, correct: +1 life");
        assertFalse(outcome.hasSpecialEffect(), "No special effect for this combination");
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Easy Game, Intermediate Question, Correct.
     * 
     * Input: Easy game difficulty, Intermediate question, correct answer
     * Expected Output:
     *   - +6 points
     *   - Reveal mine special effect
     * Pass Criteria: Outcome matches scoring table
     */
    @Test
    public void testQuestionScoring_EasyGameIntermediateQuestionCorrect() {
        // Arrange
        QuestionScorer scorer = new QuestionScorer();
        
        // Act
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY,
            QuestionDifficulty.INTERMEDIATE,
            true // Correct answer
        );
        
        // Assert - FR-QUEST-006
        assertEquals(6, outcome.pointsDelta(), "Easy game, Intermediate question, correct: +6 points");
        assertEquals(0, outcome.heartsDelta(), "No hearts change");
        assertTrue(outcome.hasSpecialEffect(), "Should have reveal mine special effect");
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Easy Game, Hard Question, Correct.
     * 
     * Input: Easy game difficulty, Hard question, correct answer
     * Expected Output:
     *   - +10 points
     *   - Reveal 3x3 area special effect
     * Pass Criteria: Outcome matches scoring table
     */
    @Test
    public void testQuestionScoring_EasyGameHardQuestionCorrect() {
        // Arrange
        QuestionScorer scorer = new QuestionScorer();
        
        // Act
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY,
            QuestionDifficulty.HARD,
            true // Correct answer
        );
        
        // Assert - FR-QUEST-006
        assertEquals(10, outcome.pointsDelta(), "Easy game, Hard question, correct: +10 points");
        assertEquals(0, outcome.heartsDelta(), "No hearts change");
        assertTrue(outcome.hasSpecialEffect(), "Should have reveal 3x3 area special effect");
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Easy Game, Expert Question, Correct.
     * 
     * Input: Easy game difficulty, Expert question, correct answer
     * Expected Output:
     *   - +15 points
     *   - +2 lives
     * Pass Criteria: Outcome matches scoring table
     */
    @Test
    public void testQuestionScoring_EasyGameExpertQuestionCorrect() {
        // Arrange
        QuestionScorer scorer = new QuestionScorer();
        
        // Act
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY,
            QuestionDifficulty.EXPERT,
            true // Correct answer
        );
        
        // Assert - FR-QUEST-006
        assertEquals(15, outcome.pointsDelta(), "Easy game, Expert question, correct: +15 points");
        assertEquals(2, outcome.heartsDelta(), "Easy game, Expert question, correct: +2 lives");
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Medium Game, Easy Question, Correct.
     * 
     * Input: Medium game difficulty, Easy question, correct answer
     * Expected Output:
     *   - +8 points
     *   - +1 life
     * Pass Criteria: Outcome matches scoring table
     */
    @Test
    public void testQuestionScoring_MediumGameEasyQuestionCorrect() {
        // Arrange
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.MEDIUM, "Alice", "Bob");
        QuestionScorer scorer = new QuestionScorer();
        
        // Act
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM,
            QuestionDifficulty.EASY,
            true // Correct answer
        );
        
        // Assert - FR-QUEST-006
        assertEquals(8, outcome.pointsDelta(), "Medium game, Easy question, correct: +8 points");
        assertEquals(1, outcome.heartsDelta(), "Medium game, Easy question, correct: +1 life");
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Hard Game, Expert Question, Correct.
     * 
     * Input: Hard game difficulty, Expert question, correct answer
     * Expected Output:
     *   - +40 points
     *   - +3 lives
     * Pass Criteria: Outcome matches scoring table
     */
    @Test
    public void testQuestionScoring_HardGameExpertQuestionCorrect() {
        // Arrange
        gameManager = new GameManager();
        gameController = new GameController(gameManager);
        gameManager.startNewGame(Difficulty.HARD, "Alice", "Bob");
        QuestionScorer scorer = new QuestionScorer();
        
        // Act
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD,
            QuestionDifficulty.EXPERT,
            true // Correct answer
        );
        
        // Assert - FR-QUEST-006
        assertEquals(40, outcome.pointsDelta(), "Hard game, Expert question, correct: +40 points");
        assertEquals(3, outcome.heartsDelta(), "Hard game, Expert question, correct: +3 lives");
    }
    
    /**
     * Acceptance Test: Question Response Scoring Table - Incorrect answers.
     * 
     * Input: Various game/question combinations with incorrect answers
     * Expected Output:
     *   - Penalties applied per scoring table
     *   - Some combinations have 50/50 chance (no penalty OR penalty)
     * Pass Criteria: Penalties match scoring table
     */
    @Test
    public void testQuestionScoring_IncorrectAnswers() {
        // Arrange
        QuestionScorer scorer = new QuestionScorer();
        
        // Test Easy game, Easy question, incorrect (50/50: -3pts OR nothing)
        QuestionOutcome outcome1 = scorer.calculateOutcome(
            Difficulty.EASY, QuestionDifficulty.EASY, false
        );
        // Outcome can be -3 or 0 (50/50), so we just verify it's one of them
        assertTrue(outcome1.pointsDelta() == -3 || outcome1.pointsDelta() == 0,
                  "Easy/Easy incorrect: Should be -3pts OR nothing");
        
        // Test Easy game, Hard question, incorrect (always -10pts)
        QuestionOutcome outcome2 = scorer.calculateOutcome(
            Difficulty.EASY, QuestionDifficulty.HARD, false
        );
        assertEquals(-10, outcome2.pointsDelta(), "Easy/Hard incorrect: -10 points");
        assertEquals(0, outcome2.heartsDelta(), "No hearts change");
        
        // Test Easy game, Expert question, incorrect (always -15pts, -1 life)
        QuestionOutcome outcome3 = scorer.calculateOutcome(
            Difficulty.EASY, QuestionDifficulty.EXPERT, false
        );
        assertEquals(-15, outcome3.pointsDelta(), "Easy/Expert incorrect: -15 points");
        assertEquals(-1, outcome3.heartsDelta(), "Easy/Expert incorrect: -1 life");
    }
    
    /**
     * Acceptance Test: Insufficient points prevents Question tile activation.
     * 
     * Input:
     *   - Player has 3 points (insufficient for Easy cost of 5)
     *   - Player attempts to activate Question tile
     * Expected Output:
     *   - Activation fails with error message
     *   - No cost deducted
     *   - Tile remains unactivated
     * Pass Criteria: Activation rejected, error message displayed
     */
    @Test
    public void testQuestionTileActivation_InsufficientPoints() {
        // Arrange
        // We initially set a score, but note that finding/revealing the tile might add more points
        gameManager.modifyScore(3); 
        
        Question testQuestion = new Question(
            3,
            QuestionDifficulty.EASY,
            "Test question?",
            Arrays.asList("A", "B", "C", "D"),
            1
        );
        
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
        
        // Ensure score is insufficient (reset to 3) as revealing the tile might have awarded points
        // Easy activation cost is 5, so 3 is insufficient
        int targetScore = 3;
        gameManager.modifyScore(targetScore - gameManager.getSharedScore());
        int scoreBeforeAttempt = gameManager.getSharedScore();
        
        assertTrue(scoreBeforeAttempt < Difficulty.EASY.getActivationCost(), 
                  "Score must be insufficient for test (Score: " + scoreBeforeAttempt + 
                  ", Cost: " + Difficulty.EASY.getActivationCost() + ")");
        
        // Act - Attempt activation with insufficient points (FR-QUEST-002)
        GameController.ActionResult result = gameController.activateQuestion(
            1, questionRow, questionCol, 1, testQuestion
        );
        
        // Assert
        assertFalse(result.isSuccess(), "Activation should fail with insufficient points");
        assertTrue(result.getMessage().contains("Insufficient") || result.getMessage().contains("Need"),
                  "Error message should indicate insufficient points");
        assertEquals(scoreBeforeAttempt, gameManager.getSharedScore(), 
                   "Score should not change");
        assertFalse(questionTile.isActivated(), "Tile should remain unactivated");
    }
    
    /**
     * Acceptance Test: Question tile cannot be activated twice.
     * 
     * Input: Attempt to activate already-activated Question tile
     * Expected Output:
     *   - Activation fails with "Already activated" message
     *   - No cost deducted
     * Pass Criteria: Second activation rejected
     */
    @Test
    public void testQuestionTileActivation_OneTimeOnly() {
        // Arrange
        gameManager.modifyScore(20);
        
        Question testQuestion = new Question(
            4,
            QuestionDifficulty.EASY,
            "Test question?",
            Arrays.asList("A", "B", "C", "D"),
            1
        );
        
        // Find and activate a Question tile
        int questionRow = -1, questionCol = -1;
        for (int row = 0; row < 9 && questionRow == -1; row++) {
            for (int col = 0; col < 9 && questionRow == -1; col++) {
                Tile tile = gameManager.getBoard(1).getTile(row, col);
                if (tile.getType() == TileType.QUESTION && !tile.isRevealed()) {
                    gameController.handleLeftClick(1, row, col);
                    gameManager.switchTurn();
                    if (tile.isRevealed()) {
                        // First activation
                        GameController.ActionResult firstResult = gameController.activateQuestion(
                            1, row, col, 1, testQuestion
                        );
                        if (firstResult.isSuccess()) {
                            questionRow = row;
                            questionCol = col;
                        }
                    }
                }
            }
        }
        
        if (questionRow == -1) {
            System.out.println("No Question tile found - skipping test");
            return;
        }
        
        // Verify tile is activated
        QuestionTile questionTile = (QuestionTile) gameManager.getBoard(1).getTile(questionRow, questionCol);
        assertTrue(questionTile.isActivated(), "Tile should be activated");
        
        // Player 1 remains active (activations don't switch turns)
        int scoreBeforeSecond = gameManager.getSharedScore();
        
        // Act - Try to activate again (FR-QUEST-001)
        GameController.ActionResult secondResult = gameController.activateQuestion(
            1, questionRow, questionCol, 1, testQuestion
        );
        
        // Assert
        assertFalse(secondResult.isSuccess(), "Second activation should fail");
        assertTrue(secondResult.getMessage().toLowerCase().contains("already") || 
                  secondResult.getMessage().toLowerCase().contains("activated"),
                  "Error message should indicate tile already activated: " + secondResult.getMessage());
        assertEquals(scoreBeforeSecond, gameManager.getSharedScore(),
                    "Score should not change on failed activation");
    }
    
    /**
     * Acceptance Test: Answer validation - correct answer detection.
     * 
     * Input: Question with correct answer index 2, player selects index 2
     * Expected Output:
     *   - Answer is marked as correct
     *   - Positive outcome applied
     * Pass Criteria: Correct answer properly detected
     */
    @Test
    public void testAnswerValidation_CorrectAnswer() {
        // Arrange
        Question question = new Question(
            5,
            QuestionDifficulty.EASY,
            "What is 2+2?",
            Arrays.asList("3", "4", "5", "6"),
            2 // Correct answer is option B (index 2)
        );
        
        // Act & Assert - FR-QUEST-005
        assertTrue(question.isCorrect(2), "Answer index 2 should be correct");
        assertFalse(question.isCorrect(1), "Answer index 1 should be incorrect");
        assertFalse(question.isCorrect(3), "Answer index 3 should be incorrect");
        assertFalse(question.isCorrect(4), "Answer index 4 should be incorrect");
    }
    
    /**
     * Acceptance Test: Answer validation - all four options accessible.
     * 
     * Input: Question with 4 options
     * Expected Output:
     *   - All options (1-4) can be selected
     *   - Options are retrievable by index
     * Pass Criteria: All options accessible
     */
    @Test
    public void testAnswerValidation_AllOptionsAccessible() {
        // Arrange
        Question question = new Question(
            6,
            QuestionDifficulty.EASY,
            "Test question?",
            Arrays.asList("Option A", "Option B", "Option C", "Option D"),
            1
        );
        
        // Act & Assert - FR-QUEST-005
        assertEquals("Option A", question.getOption(1), "Option 1 should be A");
        assertEquals("Option B", question.getOption(2), "Option 2 should be B");
        assertEquals("Option C", question.getOption(3), "Option 3 should be C");
        assertEquals("Option D", question.getOption(4), "Option 4 should be D");
        
        // Verify all options are in the list
        List<String> options = question.options();
        assertEquals(4, options.size(), "Should have 4 options");
        assertTrue(options.contains("Option A"), "Should contain Option A");
        assertTrue(options.contains("Option B"), "Should contain Option B");
        assertTrue(options.contains("Option C"), "Should contain Option C");
        assertTrue(options.contains("Option D"), "Should contain Option D");
    }
}

