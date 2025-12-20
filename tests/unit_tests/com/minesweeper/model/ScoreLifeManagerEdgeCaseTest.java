package com.minesweeper.model;

import com.minesweeper.utils.Constants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Edge Case Tests for ScoreLifeManager.
 * 
 * Test ID: OR-TEST-002
 * Description: Testing boundary conditions and edge cases for score and hearts management
 * Target Class: ScoreLifeManager
 * 
 * Developer: Maksim Averman
 * 
 * Tests cover:
 * - 0 hearts game over condition
 * - 10 hearts cap enforcement
 * - Score floor (≥0) with heart conversion
 * - Hearts overflow conversion to points
 * - Boundary conditions for all difficulty levels
 */
public class ScoreLifeManagerEdgeCaseTest {
    
    private ScoreLifeManager easyManager;
    private ScoreLifeManager mediumManager;
    private ScoreLifeManager hardManager;
    
    @BeforeEach
    public void setUp() {
        easyManager = new ScoreLifeManager(Difficulty.EASY);
        mediumManager = new ScoreLifeManager(Difficulty.MEDIUM);
        hardManager = new ScoreLifeManager(Difficulty.HARD);
    }
    
    /**
     * Test: 0 hearts triggers game over condition.
     * 
     * Input: Remove all hearts until reaching 0
     * Expected Output: isOutOfHearts() returns true
     */
    @Test
    public void testZeroHearts_GameOver() {
        // Arrange
        assertEquals(10, easyManager.hearts(), "Should start with 10 hearts (Easy)");
        
        // Act - Remove all hearts
        easyManager.removeHearts(10);
        
        // Assert
        assertEquals(0, easyManager.hearts(), "Hearts should be 0");
        assertTrue(easyManager.isOutOfHearts(), "Should be out of hearts (game over)");
    }
    
    /**
     * Test: Hearts cannot go below 0.
     * 
     * Input: Attempt to remove more hearts than available
     * Expected Output: Hearts stay at 0, no negative values
     */
    @Test
    public void testHeartsFloor_ZeroMinimum() {
        // Arrange
        easyManager.removeHearts(5); // Remove some hearts
        assertEquals(5, easyManager.hearts());
        
        // Act - Try to remove more than available
        easyManager.removeHearts(10); // Try to remove 10 when only 5 available
        
        // Assert
        assertEquals(0, easyManager.hearts(), "Hearts should not go below 0");
        assertTrue(easyManager.isOutOfHearts(), "Should be out of hearts");
    }
    
    /**
     * Test: 10 hearts cap enforcement.
     * 
     * Input: Add hearts that would exceed MAX_HEARTS (10)
     * Expected Output: Hearts capped at 10, excess converted to points
     */
    @Test
    public void testHeartsCap_TenMaximum() {
        // Arrange
        assertEquals(10, easyManager.hearts(), "Should start at 10 hearts (Easy)");
        int initialScore = easyManager.score();
        
        // Act - Try to add more hearts
        easyManager.addHearts(5); // Would be 15, but should cap at 10
        
        // Assert
        assertEquals(Constants.MAX_HEARTS, easyManager.hearts(), 
                   "Hearts should be capped at " + Constants.MAX_HEARTS);
        // Excess 5 hearts should convert to points: 5 * 5 (Easy rate) = 25 points
        assertEquals(initialScore + 25, easyManager.score(), 
                   "Excess hearts should convert to points");
    }
    
    /**
     * Test: Hearts cap with different difficulty conversion rates.
     */
    @Test
    public void testHeartsCap_AllDifficulties() {
        // Test Easy (5 pts/heart)
        easyManager.addHearts(3); // 10 + 3 = 13, excess 3
        assertEquals(10, easyManager.hearts(), "Easy: Hearts capped at 10");
        assertEquals(15, easyManager.score(), "Easy: 3 excess * 5 = 15 points");
        
        // Reset and test Medium (8 pts/heart)
        mediumManager = new ScoreLifeManager(Difficulty.MEDIUM);
        mediumManager.addHearts(3); // 8 + 3 = 11, excess 1 (since starts at 8)
        assertEquals(10, mediumManager.hearts(), "Medium: Hearts capped at 10");
        assertEquals(8, mediumManager.score(), "Medium: 1 excess * 8 = 8 points");
        
        // Reset and test Hard (12 pts/heart)
        hardManager = new ScoreLifeManager(Difficulty.HARD);
        hardManager.addHearts(5); // 6 + 5 = 11, excess 1
        assertEquals(10, hardManager.hearts(), "Hard: Hearts capped at 10");
        assertEquals(12, hardManager.score(), "Hard: 1 excess * 12 = 12 points");
    }
    
    /**
     * Test: Score floor (≥0) enforcement.
     * 
     * Input: Attempt to reduce score below 0
     * Expected Output: Score stays at 0, deficit converts to heart loss
     */
    @Test
    public void testScoreFloor_ZeroMinimum() {
        // Arrange
        easyManager.addPoints(10); // Give some points
        assertEquals(10, easyManager.score());
        assertEquals(10, easyManager.hearts());
        
        // Act - Try to spend more than available (would go negative)
        easyManager.addPoints(-15); // 10 - 15 = -5
        
        // Assert
        assertEquals(0, easyManager.score(), "Score should not go below 0");
        // Deficit of 5 points at Easy rate (5 pts/heart) = 1 heart lost
        assertEquals(9, easyManager.hearts(), "Should lose 1 heart from deficit conversion");
    }
    
    /**
     * Test: Score floor with different difficulty conversion rates.
     */
    @Test
    public void testScoreFloor_AllDifficulties() {
        // Test Easy (5 pts/heart)
        easyManager.addPoints(10);
        easyManager.addPoints(-12); // Deficit of 2 points
        assertEquals(0, easyManager.score(), "Easy: Score at floor");
        // ceil(2/5) = 1 heart lost
        assertEquals(9, easyManager.hearts(), "Easy: Should lose 1 heart");
        
        // Reset and test Medium (8 pts/heart)
        mediumManager = new ScoreLifeManager(Difficulty.MEDIUM);
        mediumManager.addPoints(10);
        mediumManager.addPoints(-12); // Deficit of 2 points
        assertEquals(0, mediumManager.score(), "Medium: Score at floor");
        // ceil(2/8) = 1 heart lost
        assertEquals(7, mediumManager.hearts(), "Medium: Should lose 1 heart");
        
        // Reset and test Hard (12 pts/heart)
        hardManager = new ScoreLifeManager(Difficulty.HARD);
        hardManager.addPoints(10);
        hardManager.addPoints(-15); // Deficit of 5 points
        assertEquals(0, hardManager.score(), "Hard: Score at floor");
        // ceil(5/12) = 1 heart lost
        assertEquals(5, hardManager.hearts(), "Hard: Should lose 1 heart");
    }
    
    /**
     * Test: Large deficit conversion (multiple hearts lost).
     */
    @Test
    public void testScoreFloor_LargeDeficit() {
        // Arrange
        easyManager.addPoints(10);
        assertEquals(10, easyManager.score());
        assertEquals(10, easyManager.hearts());
        
        // Act - Large deficit
        easyManager.addPoints(-30); // Deficit of 20 points
        
        // Assert
        assertEquals(0, easyManager.score(), "Score should be at floor");
        // ceil(20/5) = 4 hearts lost
        assertEquals(6, easyManager.hearts(), "Should lose 4 hearts (10 - 4 = 6)");
    }
    
    /**
     * Test: Hearts can reach exactly 0 without going negative.
     */
    @Test
    public void testHeartsBoundary_ExactlyZero() {
        // Arrange
        assertEquals(10, easyManager.hearts());
        
        // Act - Remove exactly all hearts
        easyManager.removeHearts(10);
        
        // Assert
        assertEquals(0, easyManager.hearts(), "Hearts should be exactly 0");
        assertTrue(easyManager.isOutOfHearts(), "Should be out of hearts");
        
        // Try to remove more
        easyManager.removeHearts(5);
        assertEquals(0, easyManager.hearts(), "Hearts should stay at 0");
    }
    
    /**
     * Test: Hearts can reach exactly 10 (MAX_HEARTS) without exceeding.
     */
    @Test
    public void testHeartsBoundary_ExactlyTen() {
        // Arrange
        mediumManager.removeHearts(1); // Reduce to 7
        assertEquals(7, mediumManager.hearts());
        
        // Act - Add exactly to reach 10
        mediumManager.addHearts(3);
        
        // Assert
        assertEquals(10, mediumManager.hearts(), "Hearts should be exactly 10");
        assertEquals(0, mediumManager.score(), "No excess, so no points added");
    }
    
    /**
     * Test: Score stays at 0 when already at floor and more negative points added.
     */
    @Test
    public void testScoreFloor_AlreadyAtZero() {
        // Arrange
        assertEquals(0, easyManager.score(), "Score starts at 0");
        assertEquals(10, easyManager.hearts());
        
        // Act - Try to go more negative
        easyManager.addPoints(-10);
        
        // Assert
        assertEquals(0, easyManager.score(), "Score should stay at 0");
        // Deficit of 10 at Easy rate (5 pts/heart) = 2 hearts lost
        assertEquals(8, easyManager.hearts(), "Should lose 2 hearts");
    }
    
    /**
     * Test: Multiple overflow conversions in sequence.
     */
    @Test
    public void testHeartsCap_MultipleOverflows() {
        // Arrange
        assertEquals(10, easyManager.hearts());
        
        // Act - Add hearts multiple times
        easyManager.addHearts(2); // 10 + 2 = 12, excess 2 -> 10 points
        assertEquals(10, easyManager.hearts());
        assertEquals(10, easyManager.score());
        
        easyManager.addHearts(1); // 10 + 1 = 11, excess 1 -> 5 points
        assertEquals(10, easyManager.hearts());
        assertEquals(15, easyManager.score());
    }
    
    /**
     * Test: Edge case - removing 0 hearts (no change).
     */
    @Test
    public void testRemoveHearts_ZeroAmount() {
        // Arrange
        int initialHearts = easyManager.hearts();
        
        // Act
        easyManager.removeHearts(0);
        
        // Assert
        assertEquals(initialHearts, easyManager.hearts(), "Hearts should not change");
    }
    
    /**
     * Test: Edge case - adding 0 hearts (no change).
     */
    @Test
    public void testAddHearts_ZeroAmount() {
        // Arrange
        int initialHearts = easyManager.hearts();
        int initialScore = easyManager.score();
        
        // Act
        easyManager.addHearts(0);
        
        // Assert
        assertEquals(initialHearts, easyManager.hearts(), "Hearts should not change");
        assertEquals(initialScore, easyManager.score(), "Score should not change");
    }
    
    /**
     * Test: Edge case - adding 0 points (no change).
     */
    @Test
    public void testAddPoints_ZeroAmount() {
        // Arrange
        int initialScore = easyManager.score();
        int initialHearts = easyManager.hearts();
        
        // Act
        easyManager.addPoints(0);
        
        // Assert
        assertEquals(initialScore, easyManager.score(), "Score should not change");
        assertEquals(initialHearts, easyManager.hearts(), "Hearts should not change");
    }
}

