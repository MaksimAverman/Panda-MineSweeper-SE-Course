package com.minesweeper.model;

import com.minesweeper.utils.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ScoreLifeManager class.
 * 
 * Contains:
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
