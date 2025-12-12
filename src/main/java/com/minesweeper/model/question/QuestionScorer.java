package com.minesweeper.model.question;

import com.minesweeper.model.Difficulty;
import java.util.Random;

/**
 * Implements the Question Response Scoring Table from Project Instructions.
 * Calculates the outcome (points, hearts, special effects) based on:
 * - Game difficulty (Easy, Medium, Hard)
 * - Question difficulty (Easy, Intermediate, Hard, Expert)
 * - Whether the answer was correct or incorrect
 * 
 * Implements FR-QUEST-006: Apply outcomes per Question Response Scoring Table.
 * 
 * The scoring table has 24 combinations (3 game difficulties × 4 question levels × 2 outcomes).
 * Some outcomes have OR conditions with 50% probability each.
 */
public class QuestionScorer {
    
    private final Random random;
    
    /**
     * Default constructor with new Random instance.
     */
    public QuestionScorer() {
        this(new Random());
    }
    
    /**
     * Constructor with injectable Random for testing deterministic behavior.
     * 
     * @param random The Random instance to use for 50/50 outcomes
     */
    public QuestionScorer(Random random) {
        this.random = random;
    }
    
    /**
     * Calculate the outcome of answering a question.
     * Implements the full Question Response Scoring Table.
     * 
     * @param gameDifficulty The current game difficulty (Easy, Medium, Hard)
     * @param questionDifficulty The difficulty of the question asked
     * @param isCorrect Whether the player answered correctly
     * @return The calculated outcome with points, hearts, and special effects
     */
    public QuestionOutcome calculateOutcome(
            Difficulty gameDifficulty,
            QuestionDifficulty questionDifficulty,
            boolean isCorrect
    ) {
        if (gameDifficulty == null || questionDifficulty == null) {
            throw new IllegalArgumentException("Difficulty values cannot be null");
        }
        
        switch (gameDifficulty) {
            case EASY:
                return calculateEasyGameOutcome(questionDifficulty, isCorrect);
            case MEDIUM:
                return calculateMediumGameOutcome(questionDifficulty, isCorrect);
            case HARD:
                return calculateHardGameOutcome(questionDifficulty, isCorrect);
            default:
                throw new IllegalArgumentException("Unknown game difficulty: " + gameDifficulty);
        }
    }
    
    // ==================== EASY GAME DIFFICULTY ====================
    
    /**
     * Calculate outcomes for Easy game difficulty.
     * 
     * Easy Game Scoring Table:
     * | Question | Correct | Incorrect |
     * |----------|---------|-----------|
     * | Easy | +3pts, +1 life | -3pts OR nothing (50/50) |
     * | Intermediate | +6pts, reveal mine | -6pts OR nothing (50/50) |
     * | Hard | +10pts, reveal 3x3 | -10pts |
     * | Expert | +15pts, +2 lives | -15pts, -1 life |
     */
    private QuestionOutcome calculateEasyGameOutcome(QuestionDifficulty questionDifficulty, boolean isCorrect) {
        switch (questionDifficulty) {
            case EASY:
                if (isCorrect) {
                    return QuestionOutcome.of(3, 1);  // +3pts, +1 life
                } else {
                    return fiftyFifty(
                        QuestionOutcome.of(-3, 0),    // -3pts OR
                        QuestionOutcome.of(0, 0)      // nothing
                    );
                }
                
            case INTERMEDIATE:
                if (isCorrect) {
                    return QuestionOutcome.of(6, 0, SpecialEffect.REVEAL_MINE);  // +6pts, reveal mine
                } else {
                    return fiftyFifty(
                        QuestionOutcome.of(-6, 0),    // -6pts OR
                        QuestionOutcome.of(0, 0)      // nothing
                    );
                }
                
            case HARD:
                if (isCorrect) {
                    return QuestionOutcome.of(10, 0, SpecialEffect.REVEAL_3X3_AREA);  // +10pts, reveal 3x3
                } else {
                    return QuestionOutcome.of(-10, 0);  // -10pts
                }
                
            case EXPERT:
                if (isCorrect) {
                    return QuestionOutcome.of(15, 2);   // +15pts, +2 lives
                } else {
                    return QuestionOutcome.of(-15, -1); // -15pts, -1 life
                }
                
            default:
                return QuestionOutcome.of(0, 0);
        }
    }
    
    // ==================== MEDIUM GAME DIFFICULTY ====================
    
    /**
     * Calculate outcomes for Medium game difficulty.
     * 
     * Medium Game Scoring Table:
     * | Question | Correct | Incorrect |
     * |----------|---------|-----------|
     * | Easy | +8pts, +1 life | -8pts |
     * | Intermediate | +10pts, +1 life | (-10pts, -1 life) OR nothing (50/50) |
     * | Hard | +15pts, +1 life | -15pts, -1 life |
     * | Expert | +20pts, +2 lives | (-20pts, -1 life) OR (-20pts, -2 lives) (50/50) |
     */
    private QuestionOutcome calculateMediumGameOutcome(QuestionDifficulty questionDifficulty, boolean isCorrect) {
        switch (questionDifficulty) {
            case EASY:
                if (isCorrect) {
                    return QuestionOutcome.of(8, 1);   // +8pts, +1 life
                } else {
                    return QuestionOutcome.of(-8, 0);  // -8pts
                }
                
            case INTERMEDIATE:
                if (isCorrect) {
                    return QuestionOutcome.of(10, 1);  // +10pts, +1 life
                } else {
                    return fiftyFifty(
                        QuestionOutcome.of(-10, -1),   // -10pts, -1 life OR
                        QuestionOutcome.of(0, 0)       // nothing
                    );
                }
                
            case HARD:
                if (isCorrect) {
                    return QuestionOutcome.of(15, 1);   // +15pts, +1 life
                } else {
                    return QuestionOutcome.of(-15, -1); // -15pts, -1 life
                }
                
            case EXPERT:
                if (isCorrect) {
                    return QuestionOutcome.of(20, 2);   // +20pts, +2 lives
                } else {
                    return fiftyFifty(
                        QuestionOutcome.of(-20, -1),    // -20pts, -1 life OR
                        QuestionOutcome.of(-20, -2)     // -20pts, -2 lives
                    );
                }
                
            default:
                return QuestionOutcome.of(0, 0);
        }
    }
    
    // ==================== HARD GAME DIFFICULTY ====================
    
    /**
     * Calculate outcomes for Hard game difficulty.
     * 
     * Hard Game Scoring Table:
     * | Question | Correct | Incorrect |
     * |----------|---------|-----------|
     * | Easy | +10pts, +1 life | -10pts, -1 life |
     * | Intermediate | (+15pts, +1 life) OR (+15pts, +2 lives) (50/50) | (-15pts, -1 life) OR (-15pts, -2 lives) (50/50) |
     * | Hard | +20pts, +2 lives | -20pts, -2 lives |
     * | Expert | +40pts, +3 lives | -40pts, -3 lives |
     */
    private QuestionOutcome calculateHardGameOutcome(QuestionDifficulty questionDifficulty, boolean isCorrect) {
        switch (questionDifficulty) {
            case EASY:
                if (isCorrect) {
                    return QuestionOutcome.of(10, 1);   // +10pts, +1 life
                } else {
                    return QuestionOutcome.of(-10, -1); // -10pts, -1 life
                }
                
            case INTERMEDIATE:
                if (isCorrect) {
                    return fiftyFifty(
                        QuestionOutcome.of(15, 1),      // +15pts, +1 life OR
                        QuestionOutcome.of(15, 2)       // +15pts, +2 lives
                    );
                } else {
                    return fiftyFifty(
                        QuestionOutcome.of(-15, -1),    // -15pts, -1 life OR
                        QuestionOutcome.of(-15, -2)     // -15pts, -2 lives
                    );
                }
                
            case HARD:
                if (isCorrect) {
                    return QuestionOutcome.of(20, 2);   // +20pts, +2 lives
                } else {
                    return QuestionOutcome.of(-20, -2); // -20pts, -2 lives
                }
                
            case EXPERT:
                if (isCorrect) {
                    return QuestionOutcome.of(40, 3);   // +40pts, +3 lives
                } else {
                    return QuestionOutcome.of(-40, -3); // -40pts, -3 lives
                }
                
            default:
                return QuestionOutcome.of(0, 0);
        }
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Select between two outcomes with 50% probability each.
     * Used for OR conditions in the scoring table.
     * 
     * @param outcome1 First possible outcome (50% chance)
     * @param outcome2 Second possible outcome (50% chance)
     * @return One of the two outcomes randomly selected
     */
    private QuestionOutcome fiftyFifty(QuestionOutcome outcome1, QuestionOutcome outcome2) {
        return random.nextBoolean() ? outcome1 : outcome2;
    }
    
    /**
     * Get a summary of the scoring rules for display purposes.
     * 
     * @param gameDifficulty The game difficulty
     * @param questionDifficulty The question difficulty
     * @return A human-readable description of possible outcomes
     */
    public static String getScoringRulesSummary(Difficulty gameDifficulty, QuestionDifficulty questionDifficulty) {
        StringBuilder sb = new StringBuilder();
        sb.append("Game: ").append(gameDifficulty.name());
        sb.append(", Question: ").append(questionDifficulty.name()).append("\n");
        
        // This is a simplified summary - full details are in the scoring table
        sb.append("Answer correctly for points and possibly lives!\n");
        sb.append("Incorrect answers may cost points or lives.");
        
        return sb.toString();
    }
}
