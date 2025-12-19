package com.minesweeper.model.tile;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.ScoreLifeManager;
import java.util.Random;

/**
 * Represents a surprise/hint tile that reveals content of a chosen tile.
 * Outcomes are 50/50 positive or negative.
 * 
 * Implements FR-SURP-003: 50/50 random outcome logic.
 * Implements FR-SURP-004: Apply surprise effect (+/- life and points).
 */
public class SurpriseTile extends Tile implements ActivatableTile {
    
    private boolean activated;
    private final Random random;
    // For testing determinism, we can inject a Random, but for now we use default.
    // In a real dependency injection scenario, we'd pass it in constructor.
    
    /**
     * Constructor for SurpriseTile.
     * 
     * @param row The row position of the tile
     * @param col The column position of the tile
     */
    public SurpriseTile(int row, int col) {
        this(row, col, new Random());
    }
    
    /**
     * Constructor with Random for testing.
     * 
     * @param row The row position
     * @param col The column position
     * @param random Random instance
     */
    public SurpriseTile(int row, int col, Random random) {
        super(row, col, TileType.SURPRISE);
        this.activated = false;
        this.random = random;
    }
    
    /**
     * Activate the surprise tile.
     * Marks the tile as activated.
     * 
     * @return true if activation was successful (was not already activated)
     */
    @Override
    public boolean activate() {
        if (!activated) {
            activated = true;
            return true;
        }
        return false;
    }
    
    /**
     * Apply the surprise effect to the score manager.
     * Outcome is 50% Positive (Add Heart) and 50% Negative (Remove Heart).
     * Points adjustments are handled by ScoreLifeManager rules or here if needed.
     * According to requirements:
     * - Positive: +1 Life
     * - Negative: -1 Life
     * (Points might also be involved based on Difficulty config, but primary effect is Life).
     * 
     * @param scoreManager The score manager to apply effects to
     * @return The message describing the outcome
     */
    public String applyEffect(ScoreLifeManager scoreManager) {
        if (!activated) {
            return "Not activated";
        }
        
        boolean isPositive = random.nextBoolean();
        Difficulty difficulty = scoreManager.difficulty();
        
        // This logic assumes specific rules for points/hearts modification
        // For iteration 2, let's assume simple +/- 1 heart
        
        int points = 0;
        switch (difficulty) {
            case EASY: points = com.minesweeper.utils.Constants.EASY_SURPRISE_POINTS; break;
            case MEDIUM: points = com.minesweeper.utils.Constants.MEDIUM_SURPRISE_POINTS; break;
            case HARD: points = com.minesweeper.utils.Constants.HARD_SURPRISE_POINTS; break;
        }
        
        if (isPositive) {
            scoreManager.addHearts(1);
            scoreManager.addPoints(points);
            return "Surprise! +1 Heart \u2764, +" + points + " Points!";
        } else {
            // For negative effect: check if we have enough points
            // If yes: remove 1 heart and subtract points
            // If no: addPoints will convert deficit to heart loss, so don't remove heart separately
            int currentScore = scoreManager.score();
            if (currentScore >= points) {
                // Enough points: remove 1 heart and subtract points
                scoreManager.removeHearts(1);
                scoreManager.addPoints(-points);
            } else {
                // Not enough points: addPoints will convert deficit to heart loss
                // Don't remove heart separately to avoid double penalty
                scoreManager.addPoints(-points);
            }
            return "Oh no! -1 Heart \uD83D\uDC94, -" + points + " Points!";
        }
    }
    
    /**
     * Check if this tile has been activated.
     * 
     * @return true if activated, false otherwise
     */
    @Override
    public boolean isActivated() {
        return activated;
    }
    
    /**
     * Get points for this tile.
     * 
     * @return Points for this tile
     */
    @Override
    public int getPoints() {
        return 0; // Surprise tile gives rewards via effect, not direct points
    }
}

