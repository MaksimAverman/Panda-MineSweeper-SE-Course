package com.minesweeper.model.question;

/**
 * Enum representing special effects that can occur from answering questions.
 * Based on the Question Response Scoring Table in Project Instructions.
 * 
 * Special effects are triggered by correct answers to certain question types:
 * - REVEAL_MINE: "Mine Square Uncovering" - reveals a random mine on the player's board
 * - REVEAL_3X3_AREA: "Display 3x3 squares randomly" - reveals a random 3x3 area
 */
public enum SpecialEffect {
    
    /**
     * No special effect - just points and/or hearts.
     */
    NONE("No special effect"),
    
    /**
     * Reveal a random mine on the player's board.
     * Triggered by: Easy Game + Intermediate Question + Correct Answer.
     * Note from spec: "If a Mine Square is automatically uncovered by means of 
     * a correct answer to a question, no points are received for the uncovering action itself."
     */
    REVEAL_MINE("Reveals a random mine on your board!"),
    
    /**
     * Reveal a random 3x3 area on the player's board.
     * Triggered by: Easy Game + Hard Question + Correct Answer.
     */
    REVEAL_3X3_AREA("Reveals a random 3x3 area on your board!");
    
    private final String description;
    
    SpecialEffect(String description) {
        this.description = description;
    }
    
    /**
     * Get a human-readable description of the effect.
     * 
     * @return The effect description
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Check if this effect has a visible impact.
     * 
     * @return true if this is not NONE
     */
    public boolean hasEffect() {
        return this != NONE;
    }
}

