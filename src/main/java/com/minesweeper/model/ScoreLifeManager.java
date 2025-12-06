package com.minesweeper.model;

import com.minesweeper.utils.Constants;

/**
 * Centralizes the rules that manage score and life interactions.
 * Guarantees that the score never drops below zero and that the number of lives
 * never exceeds ten by converting values back and forth according to the selected difficulty.
 * 
 * Implements FR-SCORE-008: Score floor enforcement (≥0) with heart conversion.
 * Implements FR-SCORE-009: Hearts cap (≤10) with excess-to-points conversion.
 */
public class ScoreLifeManager {
    
    private final Difficulty difficulty;
    private int score;
    private int hearts;
    
    /**
     * Create a new ScoreLifeManager for the specified difficulty.
     * Initializes hearts to the difficulty's starting value and score to 0.
     * 
     * @param difficulty The game difficulty level
     * @throws IllegalArgumentException if difficulty is null
     */
    public ScoreLifeManager(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }
        this.difficulty = difficulty;
        this.score = 0;
        this.hearts = difficulty.getStartingHearts();
    }
    
    /**
     * Get the current score.
     * 
     * @return The current score (always ≥ 0)
     */
    public int score() {
        return score;
    }
    
    /**
     * Get the current hearts count.
     * 
     * @return The current hearts (0 to MAX_HEARTS)
     */
    public int hearts() {
        return hearts;
    }
    
    /**
     * Get the difficulty level.
     * 
     * @return The difficulty level
     */
    public Difficulty difficulty() {
        return difficulty;
    }
    
    /**
     * Add or subtract points from the score.
     * Implements FR-SCORE-008: When score would go negative, keep it at 0
     * and convert the deficit to heart loss.
     * 
     * @param delta The points to add (positive) or subtract (negative)
     */
    public void addPoints(int delta) {
        if (delta == 0) {
            return;
        }
        
        // Positive points: just add them
        if (delta > 0) {
            score += delta;
            return;
        }
        
        // Negative points: check if we can afford it
        int candidate = score + delta;
        if (candidate >= 0) {
            score = candidate;
            return;
        }
        
        // Score would go negative: convert deficit to heart loss
        int deficit = -candidate; // How many points we're short
        int pointsPerHeart = difficulty.getPointsPerHeart();
        int heartsToSpend = (int) Math.ceil(deficit / (double) pointsPerHeart);
        
        removeHearts(heartsToSpend);
        score = 0; // Score stays at floor
    }
    
    /**
     * Add hearts to the player.
     * Implements FR-SCORE-009: Caps hearts at MAX_HEARTS and converts excess to points.
     * 
     * @param delta The number of hearts to add (must be positive)
     */
    public void addHearts(int delta) {
        if (delta <= 0) {
            return;
        }
        
        hearts += delta;
        handleHeartOverflow();
    }
    
    /**
     * Try to spend a specific amount of points.
     * Used for activation costs - only succeeds if sufficient points available.
     * Implements FR-QUEST-002, FR-SURP-002: Verify sufficient score.
     * 
     * @param amount The amount of points to spend (must be non-negative)
     * @return true if the points were spent, false if insufficient points
     * @throws IllegalArgumentException if amount is negative
     */
    public boolean trySpendPoints(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be non-negative");
        }
        
        if (score < amount) {
            return false; // Not enough points
        }
        
        score -= amount;
        return true;
    }
    
    /**
     * Remove hearts from the player.
     * Hearts cannot go below 0.
     * 
     * @param delta The number of hearts to remove (must be positive)
     */
    public void removeHearts(int delta) {
        if (delta <= 0) {
            return;
        }
        
        hearts -= delta;
        if (hearts < 0) {
            hearts = 0;
        }
    }
    
    /**
     * Get the maximum allowed hearts.
     * 
     * @return The maximum hearts cap (always 10)
     */
    public int maxHearts() {
        return Constants.MAX_HEARTS;
    }
    
    /**
     * Check if the player has run out of hearts (game over condition).
     * Implements FR-SCORE-010, FR-END-002: Game ends when hearts reach 0.
     * 
     * @return true if hearts are 0 or less, false otherwise
     */
    public boolean isOutOfHearts() {
        return hearts <= 0;
    }
    
    /**
     * Handle heart overflow when hearts exceed MAX_HEARTS.
     * Implements FR-SCORE-009: Convert excess hearts to score.
     * Called internally after adding hearts.
     */
    private void handleHeartOverflow() {
        if (hearts <= Constants.MAX_HEARTS) {
            return;
        }
        
        int extra = hearts - Constants.MAX_HEARTS;
        hearts = Constants.MAX_HEARTS;
        score += extra * difficulty.getPointsPerHeart();
    }
}
