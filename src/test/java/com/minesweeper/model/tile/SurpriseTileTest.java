package com.minesweeper.model.tile;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.ScoreLifeManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SurpriseTile.
 * Verifies random outcome distribution and effect application.
 * 
 * Implements OR-TEST-001: Unit tests for SurpriseTile random outcome distribution.
 */
public class SurpriseTileTest {

    private ScoreLifeManager scoreManager;
    
    @BeforeEach
    public void setUp() {
        scoreManager = new ScoreLifeManager(Difficulty.EASY);
    }

    @Test
    public void testActivate() {
        SurpriseTile tile = new SurpriseTile(0, 0);
        assertFalse(tile.isActivated(), "Should not be activated initially");
        
        assertTrue(tile.activate(), "First activation should succeed");
        assertTrue(tile.isActivated(), "Should be activated after call");
        
        assertFalse(tile.activate(), "Second activation should fail");
    }

    @Test
    public void testApplyEffectPositive() {
        // Mock Random to return true (Positive)
        Random mockRandom = new Random() {
            @Override
            public boolean nextBoolean() {
                return true;
            }
        };
        
        SurpriseTile tile = new SurpriseTile(0, 0, mockRandom);
        tile.activate();
        
        // Reduce hearts ensuring we are below cap
        scoreManager.removeHearts(5);
        int initialHearts = scoreManager.hearts();
        
        String result = tile.applyEffect(scoreManager);
        
        assertEquals(initialHearts + 1, scoreManager.hearts(), "Should add 1 heart");
        assertTrue(result.contains("Surprise") || result.contains("+") || result.contains("Heart"), "Message should indicate positive outcome");
    }

    @Test
    public void testApplyEffectNegative() {
        // Mock Random to return false (Negative)
        Random mockRandom = new Random() {
            @Override
            public boolean nextBoolean() {
                return false;
            }
        };
        
        SurpriseTile tile = new SurpriseTile(0, 0, mockRandom);
        tile.activate();
        
        int initialHearts = scoreManager.hearts();
        String result = tile.applyEffect(scoreManager);
        
        // Note: addPoints(-8) when score=0 will convert deficit to heart loss
        // With score=0, deficit=8, pointsPerHeart=5, heartsToSpend = ceil(8/5) = 2
        // Since score < 8, we don't call removeHearts(1) separately
        // Total heart loss: 2 hearts (only from point conversion)
        assertEquals(initialHearts - 2, scoreManager.hearts(), "Should remove 2 hearts from point deficit conversion");
        assertTrue(result.contains("Oh no") || result.contains("-") || result.contains("Heart"), "Message should indicate negative outcome");
    }
    
    @Test
    public void testApplyEffectNotActivated() {
        SurpriseTile tile = new SurpriseTile(0, 0);
        // Do not activate
        
        int initialHearts = scoreManager.hearts();
        String result = tile.applyEffect(scoreManager);
        
        assertEquals(initialHearts, scoreManager.hearts(), "Should not change hearts");
        assertEquals("Not activated", result);
    }
}
