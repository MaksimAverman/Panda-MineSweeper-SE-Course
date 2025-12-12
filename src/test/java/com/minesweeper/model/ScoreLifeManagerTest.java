package com.minesweeper.model;

import com.minesweeper.utils.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for ScoreLifeManager class.
 * 
 * Contains:
 * - WB-02: White-Box test for addPoints() method (Statement Coverage)
 * - BB-02: Black-Box test for Score Updates (Equivalence Class Partitioning)
 * - UT-02: Unit tests for ScoreLifeManager class
 * 
 * Developer: Nir Manor
 * 
 * @see ScoreLifeManager
 */
public class ScoreLifeManagerTest {

    private ScoreLifeManager easyManager;
    private ScoreLifeManager mediumManager;
    private ScoreLifeManager hardManager;

    @BeforeEach
    void setUp() {
        easyManager = new ScoreLifeManager(Difficulty.EASY);
        mediumManager = new ScoreLifeManager(Difficulty.MEDIUM);
        hardManager = new ScoreLifeManager(Difficulty.HARD);
    }

    // ============================================================================
    // WB-02: White-Box Test for ScoreLifeManager.addPoints()
    // ============================================================================
    /**
     * WB-02: White-Box Testing - ScoreLifeManager.addPoints()
     * 
     * Test ID: WB-02
     * Description: Verifying the score floor enforcement logic in ScoreLifeManager.addPoints()
     *              when a negative score would result in heart deduction.
     * Target Method: ScoreLifeManager.addPoints(int delta)
     * 
     * Code Snippet (Logic Representation):
     * <pre>
     * public void addPoints(int delta) {
     *     if (delta == 0) { return; }                    // Node 1 (Decision)
     *     if (delta > 0) { score += delta; return; }     // Node 2 (Positive Path)
     *     int candidate = score + delta;                 // Node 3 (Calculate)
     *     if (candidate >= 0) { score = candidate; return; } // Node 4 (Sufficient Score)
     *     int deficit = -candidate;                      // Node 5 (Heart Conversion)
     *     int heartsToSpend = ceil(deficit / pointsPerHeart);
     *     removeHearts(heartsToSpend);
     *     score = 0;                                     // Node 6 (End)
     * }
     * </pre>
     * 
     * Control Flow Graph (CFG):
     * <pre>
     *                 [Node 1: Start / Check delta == 0]
     *                         |
     *            Yes (return) |  No
     *                 +-------+-------+
     *                 |               |
     *            [End]           [Node 2: delta > 0?]
     *                                 |
     *                    Yes (+delta) |  No
     *                         +-------+-------+
     *                         |               |
     *                    [End]           [Node 3: candidate = score + delta]
     *                                         |
     *                                    [Node 4: candidate >= 0?]
     *                                         |
     *                            Yes          |  No
     *                         +-------+-------+-------+
     *                         |                       |
     *                    [End]                   [Node 5: Calculate deficit]
     *                                                 |
     *                                            [Node 6: Remove hearts, score=0]
     *                                                 |
     *                                            [End]
     * </pre>
     * 
     * Coverage Type: Statement Coverage
     * Transitions Covered:
     * - Node 1 -> Node 2 (delta != 0)
     * - Node 2 -> Node 3 (delta < 0, negative path)
     * - Node 3 -> Node 4
     * - Node 4 -> Node 5 (candidate < 0, insufficient score)
     * - Node 5 -> Node 6 -> End
     * 
     * Test Case Definition:
     * - Input: EASY difficulty (5 pts/heart), initial score=0, addPoints(-8)
     * - Expected Output: score=0 (floor), hearts decreased by ceil(8/5)=2 hearts
     *                    (from 10 to 8)
     * - Path in Graph: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> End
     */
    @Nested
    @DisplayName("WB-02: White-Box Tests for addPoints()")
    class WhiteBoxAddPointsTests {

        @Test
        @DisplayName("WB-02-A: Negative score triggers heart deduction (Statement Coverage)")
        void testNegativeScoreTriggersHeartDeduction() {
            // Arrange: EASY difficulty with 5 points per heart, 10 starting hearts
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            int initialHearts = manager.hearts(); // 10 hearts
            int initialScore = manager.score();   // 0 points
            
            // Act: Subtract 8 points when score is 0
            // This should trigger: deficit = 8, heartsToSpend = ceil(8/5) = 2
            manager.addPoints(-8);
            
            // Assert: Score stays at 0 (floor), hearts decreased by 2
            assertEquals(0, manager.score(), 
                "Score should remain at floor (0) when going negative");
            assertEquals(initialHearts - 2, manager.hearts(), 
                "Hearts should decrease by ceil(8/5)=2 when score would go -8");
        }

        @Test
        @DisplayName("WB-02-B: Path coverage - delta == 0 returns immediately")
        void testDeltaZeroReturnsImmediately() {
            // Path: Node 1 -> End (delta == 0 branch)
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            int initialScore = manager.score();
            int initialHearts = manager.hearts();
            
            manager.addPoints(0);
            
            assertEquals(initialScore, manager.score(), "Score should not change for delta=0");
            assertEquals(initialHearts, manager.hearts(), "Hearts should not change for delta=0");
        }

        @Test
        @DisplayName("WB-02-C: Path coverage - positive delta adds to score")
        void testPositiveDeltaAddsToScore() {
            // Path: Node 1 -> Node 2 -> End (positive delta branch)
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            int initialHearts = manager.hearts();
            
            manager.addPoints(15);
            
            assertEquals(15, manager.score(), "Score should increase by delta");
            assertEquals(initialHearts, manager.hearts(), "Hearts should not change");
        }

        @Test
        @DisplayName("WB-02-D: Path coverage - sufficient score handles negative delta")
        void testSufficientScoreHandlesNegativeDelta() {
            // Path: Node 1 -> Node 2 -> Node 3 -> Node 4 -> End (sufficient score)
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            manager.addPoints(20); // Start with 20 points
            int initialHearts = manager.hearts();
            
            manager.addPoints(-10); // Subtract 10, should have 10 remaining
            
            assertEquals(10, manager.score(), "Score should decrease to 10");
            assertEquals(initialHearts, manager.hearts(), "Hearts should not change");
        }

        @Test
        @DisplayName("WB-02-E: Different difficulties have different conversion rates")
        void testDifferentDifficultyConversionRates() {
            // MEDIUM: 8 pts/heart, deficit of 10 -> ceil(10/8) = 2 hearts
            ScoreLifeManager mediumMgr = new ScoreLifeManager(Difficulty.MEDIUM);
            int mediumInitialHearts = mediumMgr.hearts(); // 8 hearts
            mediumMgr.addPoints(-10);
            assertEquals(mediumInitialHearts - 2, mediumMgr.hearts(),
                "MEDIUM: ceil(10/8)=2 hearts should be deducted");
            
            // HARD: 12 pts/heart, deficit of 10 -> ceil(10/12) = 1 heart
            ScoreLifeManager hardMgr = new ScoreLifeManager(Difficulty.HARD);
            int hardInitialHearts = hardMgr.hearts(); // 6 hearts
            hardMgr.addPoints(-10);
            assertEquals(hardInitialHearts - 1, hardMgr.hearts(),
                "HARD: ceil(10/12)=1 heart should be deducted");
        }
    }

    // ============================================================================
    // BB-02: Black-Box Test for Score Updates
    // ============================================================================
    /**
     * BB-02: Black-Box Testing - Score Updates
     * 
     * Test ID: BB-02
     * Feature: Score Updates
     * Goal: Verify that score updates correctly reflect point additions and subtractions.
     * 
     * Requirement (FR-SCORE-001):
     * "The system shall maintain single shared score for both players, starting at 0."
     * 
     * Equivalence Class Partitioning (ECP):
     * We partition the score update inputs into the following classes:
     * 
     * | Class ID | Description                         | Type    | Representative Input |
     * |----------|-------------------------------------|---------|---------------------|
     * | EC-1     | Add positive points                 | Valid   | +10 points          |
     * | EC-2     | Subtract points (sufficient score)  | Valid   | -5 pts (score >= 5) |
     * | EC-3     | Subtract points (insufficient)      | Boundary| -10 pts (score = 0) |
     * | EC-4     | Add zero points                     | Valid   | 0 points            |
     * 
     * Test Case Definition (EC-1):
     * - Selected Class: EC-1 (Valid positive addition)
     * - Input: score=0, add +10 points
     * - Expected Output: score=10, hearts unchanged
     * - Pass Criteria: Score increases by the exact amount added
     */
    @Nested
    @DisplayName("BB-02: Black-Box Tests for Score Updates")
    class BlackBoxScoreUpdateTests {

        @Test
        @DisplayName("BB-02-EC1: Add positive points increases score")
        void testAddPositivePointsIncreasesScore() {
            // EC-1: Add positive points
            // Input: score=0, add +10 points
            // Expected: score=10, hearts unchanged
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            int initialHearts = manager.hearts();
            
            manager.addPoints(10);
            
            assertEquals(10, manager.score(), 
                "EC-1: Score should be 10 after adding 10 points");
            assertEquals(initialHearts, manager.hearts(), 
                "EC-1: Hearts should remain unchanged when adding points");
        }

        @Test
        @DisplayName("BB-02-EC2: Subtract points with sufficient score")
        void testSubtractPointsWithSufficientScore() {
            // EC-2: Subtract points when score is sufficient
            // Setup: score=15
            // Input: subtract 5 points
            // Expected: score=10, hearts unchanged
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            manager.addPoints(15);
            int initialHearts = manager.hearts();
            
            manager.addPoints(-5);
            
            assertEquals(10, manager.score(), 
                "EC-2: Score should be 10 after subtracting 5 from 15");
            assertEquals(initialHearts, manager.hearts(), 
                "EC-2: Hearts should remain unchanged when score is sufficient");
        }

        @Test
        @DisplayName("BB-02-EC3: Subtract points with insufficient score (boundary)")
        void testSubtractPointsWithInsufficientScore() {
            // EC-3: Subtract points when score is insufficient (boundary case)
            // Input: score=0, subtract 10 points
            // Expected: score=0 (floor), hearts decreased
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            int initialHearts = manager.hearts();
            
            manager.addPoints(-10);
            
            assertEquals(0, manager.score(), 
                "EC-3: Score should remain at 0 (floor) when going negative");
            assertTrue(manager.hearts() < initialHearts, 
                "EC-3: Hearts should decrease when score goes negative");
        }

        @Test
        @DisplayName("BB-02-EC4: Add zero points has no effect")
        void testAddZeroPointsNoEffect() {
            // EC-4: Add zero points
            // Input: score=5, add 0 points
            // Expected: score=5, hearts unchanged
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            manager.addPoints(5);
            int initialScore = manager.score();
            int initialHearts = manager.hearts();
            
            manager.addPoints(0);
            
            assertEquals(initialScore, manager.score(), 
                "EC-4: Score should remain unchanged when adding 0");
            assertEquals(initialHearts, manager.hearts(), 
                "EC-4: Hearts should remain unchanged when adding 0");
        }

        @Test
        @DisplayName("BB-02-Boundary: Score at exact zero boundary")
        void testScoreExactZeroBoundary() {
            // Boundary: Subtract exact score amount
            // Input: score=10, subtract 10 points
            // Expected: score=0 exactly, hearts unchanged
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            manager.addPoints(10);
            int initialHearts = manager.hearts();
            
            manager.addPoints(-10);
            
            assertEquals(0, manager.score(), 
                "Boundary: Score should be exactly 0 when subtracting exact amount");
            assertEquals(initialHearts, manager.hearts(), 
                "Boundary: Hearts should remain unchanged at exact zero");
        }
    }

    // ============================================================================
    // UT-02: Unit Tests for ScoreLifeManager Class
    // ============================================================================
    /**
     * UT-02: Unit Testing - ScoreLifeManager Class
     * 
     * Test ID: UT-02
     * Description: Unit tests for the ScoreLifeManager class functionality.
     * 
     * Test Methods:
     * 1. testScoreFloorLogic() - Verify score never goes below 0
     * 2. testHeartsCap() - Verify hearts capped at 10, excess converts to points
     * 3. testTrySpendPoints() - Verify returns false when insufficient points
     * 4. testPointsToHeartsConversion() - Verify deficit correctly converts to heart loss
     * 
     * Developer: Nir Manor
     */
    @Nested
    @DisplayName("UT-02: Unit Tests for ScoreLifeManager")
    class UnitTestsScoreLifeManager {

        @Test
        @DisplayName("UT-02-A: testScoreFloorLogic - Score never goes below 0")
        void testScoreFloorLogic() {
            // Test: Verify score floor at 0
            // Input: Various negative point values
            // Expected: Score always >= 0
            
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            
            // Test 1: Large negative value
            manager.addPoints(-100);
            assertTrue(manager.score() >= 0, 
                "Score should never go below 0 (tested with -100)");
            
            // Reset for next test
            manager = new ScoreLifeManager(Difficulty.EASY);
            
            // Test 2: Exact negative of starting (should still be 0)
            manager.addPoints(-1);
            assertEquals(0, manager.score(), 
                "Score should be 0 when subtracting from 0");
            
            // Test 3: Multiple subtractions
            manager = new ScoreLifeManager(Difficulty.EASY);
            manager.addPoints(5);
            manager.addPoints(-10);
            assertEquals(0, manager.score(), 
                "Score should be 0 after subtracting more than available");
        }

        @Test
        @DisplayName("UT-02-B: testHeartsCap - Hearts capped at 10, excess converts to points")
        void testHeartsCap() {
            // Test: Verify FR-SCORE-009 - hearts cap with excess conversion
            // Input: Add hearts beyond max (10)
            // Expected: Hearts = 10, excess converted to points
            
            // EASY: 10 starting hearts, 5 pts/heart
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            assertEquals(10, manager.hearts(), "Starting hearts should be 10 for EASY");
            
            // Try to add 3 more hearts (would make 13)
            manager.addHearts(3);
            
            assertEquals(Constants.MAX_HEARTS, manager.hearts(), 
                "Hearts should be capped at MAX_HEARTS (10)");
            assertEquals(3 * Difficulty.EASY.getPointsPerHeart(), manager.score(), 
                "Excess 3 hearts should convert to 15 points (3 * 5)");
        }

        @Test
        @DisplayName("UT-02-C: testTrySpendPoints - Returns false when insufficient")
        void testTrySpendPoints() {
            // Test: Verify FR-QUEST-002, FR-SURP-002 - point spending validation
            // Input: Try to spend more points than available
            // Expected: Return false, no state change
            
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            assertEquals(0, manager.score(), "Starting score should be 0");
            
            // Try to spend 10 points when we have 0
            boolean result = manager.trySpendPoints(10);
            
            assertFalse(result, "trySpendPoints should return false when insufficient");
            assertEquals(0, manager.score(), 
                "Score should remain 0 after failed spend attempt");
            
            // Now add points and try again
            manager.addPoints(15);
            result = manager.trySpendPoints(10);
            
            assertTrue(result, "trySpendPoints should return true when sufficient");
            assertEquals(5, manager.score(), 
                "Score should be 5 after spending 10 from 15");
        }

        @Test
        @DisplayName("UT-02-D: testPointsToHeartsConversion - Deficit converts to heart loss")
        void testPointsToHeartsConversion() {
            // Test: Verify FR-SCORE-008 - deficit to heart conversion
            // Different difficulties have different conversion rates
            
            // EASY: 5 pts/heart, 10 starting hearts
            ScoreLifeManager easyMgr = new ScoreLifeManager(Difficulty.EASY);
            easyMgr.addPoints(-7); // Deficit 7, ceil(7/5) = 2 hearts
            assertEquals(0, easyMgr.score());
            assertEquals(8, easyMgr.hearts(), 
                "EASY: 7 point deficit should cost ceil(7/5)=2 hearts");
            
            // MEDIUM: 8 pts/heart, 8 starting hearts
            ScoreLifeManager medMgr = new ScoreLifeManager(Difficulty.MEDIUM);
            medMgr.addPoints(-16); // Deficit 16, ceil(16/8) = 2 hearts
            assertEquals(0, medMgr.score());
            assertEquals(6, medMgr.hearts(), 
                "MEDIUM: 16 point deficit should cost ceil(16/8)=2 hearts");
            
            // HARD: 12 pts/heart, 6 starting hearts
            ScoreLifeManager hardMgr = new ScoreLifeManager(Difficulty.HARD);
            hardMgr.addPoints(-25); // Deficit 25, ceil(25/12) = 3 hearts
            assertEquals(0, hardMgr.score());
            assertEquals(3, hardMgr.hearts(), 
                "HARD: 25 point deficit should cost ceil(25/12)=3 hearts");
        }

        @Test
        @DisplayName("UT-02-E: testIsOutOfHearts - Game over detection")
        void testIsOutOfHearts() {
            // Test: Verify FR-SCORE-010, FR-END-002 - game over when hearts = 0
            
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.HARD);
            // HARD starts with 6 hearts, 12 pts/heart
            
            assertFalse(manager.isOutOfHearts(), "Should not be out of hearts initially");
            
            // Remove all hearts gradually
            manager.removeHearts(6);
            
            assertTrue(manager.isOutOfHearts(), 
                "isOutOfHearts should return true when hearts reach 0");
        }

        @Test
        @DisplayName("UT-02-F: testRemoveHeartsFloor - Hearts cannot go below 0")
        void testRemoveHeartsFloor() {
            // Test: Hearts should never go negative
            
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            
            manager.removeHearts(100); // Try to remove way more than available
            
            assertEquals(0, manager.hearts(), 
                "Hearts should be 0, not negative, after excessive removal");
        }

        @Test
        @DisplayName("UT-02-G: testConstructorValidation - Null difficulty throws exception")
        void testConstructorValidation() {
            // Test: Constructor should validate input
            
            assertThrows(IllegalArgumentException.class, 
                () -> new ScoreLifeManager(null),
                "Constructor should throw exception for null difficulty");
        }

        @Test
        @DisplayName("UT-02-H: testTrySpendPointsNegativeAmount - Throws exception")
        void testTrySpendPointsNegativeAmount() {
            // Test: trySpendPoints should reject negative amounts
            
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            
            assertThrows(IllegalArgumentException.class, 
                () -> manager.trySpendPoints(-5),
                "trySpendPoints should throw exception for negative amount");
        }
    }

    // ============================================================================
    // Additional Integration-Ready Tests
    // ============================================================================
    @Nested
    @DisplayName("Integration-Ready Tests")
    class IntegrationReadyTests {

        @Test
        @DisplayName("testActivationCostDeduction - Simulates activation flow")
        void testActivationCostDeduction() {
            // Simulates the activation cost flow for special tiles
            ScoreLifeManager manager = new ScoreLifeManager(Difficulty.EASY);
            manager.addPoints(20); // Start with some points
            
            int activationCost = Difficulty.EASY.getActivationCost(); // 5 points
            
            // Verify we can afford activation
            assertTrue(manager.trySpendPoints(activationCost), 
                "Should be able to spend activation cost");
            assertEquals(15, manager.score(), 
                "Score should be 15 after spending 5 from 20");
        }
    }
}
