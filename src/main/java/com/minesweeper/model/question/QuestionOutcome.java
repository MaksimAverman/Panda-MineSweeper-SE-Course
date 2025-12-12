package com.minesweeper.model.question;

import java.util.Objects;

/**
 * Immutable class representing the outcome of answering a question.
 * Contains the points change, hearts change, and any special effect.
 * 
 * Used by QuestionScorer to encapsulate the result of the Question Response Scoring Table.
 */
public final class QuestionOutcome {
    
    private final int pointsDelta;
    private final int heartsDelta;
    private final SpecialEffect specialEffect;
    
    /**
     * Constructor for QuestionOutcome.
     * 
     * @param pointsDelta Points to add (positive) or subtract (negative)
     * @param heartsDelta Hearts to add (positive) or subtract (negative)
     * @param specialEffect The special effect to apply (may be null, treated as NONE)
     */
    public QuestionOutcome(int pointsDelta, int heartsDelta, SpecialEffect specialEffect) {
        this.pointsDelta = pointsDelta;
        this.heartsDelta = heartsDelta;
        this.specialEffect = (specialEffect != null) ? specialEffect : SpecialEffect.NONE;
    }
    
    /**
     * Get the points delta.
     * @return Points to add or subtract
     */
    public int pointsDelta() {
        return pointsDelta;
    }
    
    /**
     * Get the hearts delta.
     * @return Hearts to add or subtract
     */
    public int heartsDelta() {
        return heartsDelta;
    }
    
    /**
     * Get the special effect.
     * @return The special effect (never null)
     */
    public SpecialEffect specialEffect() {
        return specialEffect;
    }
    
    /**
     * Create an outcome with no special effect.
     * 
     * @param pointsDelta Points to add (positive) or subtract (negative)
     * @param heartsDelta Hearts to add (positive) or subtract (negative)
     * @return A new QuestionOutcome with NONE special effect
     */
    public static QuestionOutcome of(int pointsDelta, int heartsDelta) {
        return new QuestionOutcome(pointsDelta, heartsDelta, SpecialEffect.NONE);
    }
    
    /**
     * Create an outcome with a special effect.
     * 
     * @param pointsDelta Points to add (positive) or subtract (negative)
     * @param heartsDelta Hearts to add (positive) or subtract (negative)
     * @param specialEffect The special effect to apply
     * @return A new QuestionOutcome
     */
    public static QuestionOutcome of(int pointsDelta, int heartsDelta, SpecialEffect specialEffect) {
        return new QuestionOutcome(pointsDelta, heartsDelta, specialEffect);
    }
    
    /**
     * Check if this outcome is positive (net gain).
     * 
     * @return true if points or hearts are gained (or both non-negative)
     */
    public boolean isPositive() {
        return pointsDelta > 0 || heartsDelta > 0;
    }
    
    /**
     * Check if this outcome is negative (net loss).
     * 
     * @return true if points or hearts are lost
     */
    public boolean isNegative() {
        return pointsDelta < 0 || heartsDelta < 0;
    }
    
    /**
     * Check if this outcome has a special effect.
     * 
     * @return true if special effect is not NONE
     */
    public boolean hasSpecialEffect() {
        return specialEffect != null && specialEffect.hasEffect();
    }
    
    /**
     * Get a human-readable summary of this outcome.
     * 
     * @return A description of the outcome
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        
        // Points
        if (pointsDelta > 0) {
            sb.append("+").append(pointsDelta).append(" points");
        } else if (pointsDelta < 0) {
            sb.append(pointsDelta).append(" points");
        }
        
        // Hearts
        if (heartsDelta != 0) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            if (heartsDelta > 0) {
                sb.append("+").append(heartsDelta).append(" ").append(heartsDelta == 1 ? "life" : "lives");
            } else {
                sb.append(heartsDelta).append(" ").append(heartsDelta == -1 ? "life" : "lives");
            }
        }
        
        // Special effect
        if (hasSpecialEffect()) {
            if (sb.length() > 0) {
                sb.append(". ");
            }
            sb.append(specialEffect.getDescription());
        }
        
        return sb.length() > 0 ? sb.toString() : "No change";
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuestionOutcome that = (QuestionOutcome) o;
        return pointsDelta == that.pointsDelta && 
               heartsDelta == that.heartsDelta && 
               specialEffect == that.specialEffect;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(pointsDelta, heartsDelta, specialEffect);
    }
    
    @Override
    public String toString() {
        return String.format("QuestionOutcome[points=%+d, hearts=%+d, effect=%s]",
            pointsDelta, heartsDelta, specialEffect);
    }
}
