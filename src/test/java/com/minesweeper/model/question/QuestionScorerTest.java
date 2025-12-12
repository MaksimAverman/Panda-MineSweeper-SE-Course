package com.minesweeper.model.question;

import com.minesweeper.model.Difficulty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for QuestionScorer - Testing all 24 combinations
 * of the Question Response Scoring Table.
 * 
 * Test Matrix: 3 Game Difficulties x 4 Question Difficulties x 2 Outcomes = 24 tests
 * 
 * Implements OR-TEST-001: Unit tests for Question Response Scoring Table calculations.
 * 
 * @author Arbel Askayo
 */
public class QuestionScorerTest {
    
    private QuestionScorer scorer;
    private QuestionScorer scorerForFiftyFiftyTrue;
    private QuestionScorer scorerForFiftyFiftyFalse;
    
    @BeforeEach
    public void setUp() {
        // Default scorer with fixed seed for consistent tests
        scorer = new QuestionScorer(new Random(42));
        
        // Scorer that always returns TRUE for 50/50 outcomes
        scorerForFiftyFiftyTrue = new QuestionScorer(new Random() {
            @Override
            public boolean nextBoolean() {
                return true;
            }
        });
        
        // Scorer that always returns FALSE for 50/50 outcomes
        scorerForFiftyFiftyFalse = new QuestionScorer(new Random() {
            @Override
            public boolean nextBoolean() {
                return false;
            }
        });
    }
    
    // ==================== EASY GAME DIFFICULTY ====================
    
    @Test
    @DisplayName("Easy Game + Easy Question + Correct: +3 pts, +1 life")
    public void testEasyGameEasyQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.EASY, 
            true
        );
        
        assertEquals(3, outcome.pointsDelta(), "Should award +3 points");
        assertEquals(1, outcome.heartsDelta(), "Should award +1 life");
        assertEquals(SpecialEffect.NONE, outcome.specialEffect(), "No special effect");
    }
    
    @Test
    @DisplayName("Easy Game + Easy Question + Incorrect: -3 pts OR nothing (50/50)")
    public void testEasyGameEasyQuestionIncorrect() {
        // Test first outcome: -3 points
        QuestionOutcome outcome1 = scorerForFiftyFiftyTrue.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.EASY, 
            false
        );
        assertEquals(-3, outcome1.pointsDelta(), "First 50/50: Should deduct -3 points");
        assertEquals(0, outcome1.heartsDelta(), "First 50/50: No hearts change");
        
        // Test second outcome: nothing
        QuestionOutcome outcome2 = scorerForFiftyFiftyFalse.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.EASY, 
            false
        );
        assertEquals(0, outcome2.pointsDelta(), "Second 50/50: No points change");
        assertEquals(0, outcome2.heartsDelta(), "Second 50/50: No hearts change");
    }
    
    @Test
    @DisplayName("Easy Game + Intermediate Question + Correct: +6 pts, reveal mine")
    public void testEasyGameIntermediateQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.INTERMEDIATE, 
            true
        );
        
        assertEquals(6, outcome.pointsDelta(), "Should award +6 points");
        assertEquals(0, outcome.heartsDelta(), "No hearts change");
        assertEquals(SpecialEffect.REVEAL_MINE, outcome.specialEffect(), 
            "Should trigger mine reveal");
    }
    
    @Test
    @DisplayName("Easy Game + Intermediate Question + Incorrect: -6 pts OR nothing (50/50)")
    public void testEasyGameIntermediateQuestionIncorrect() {
        // Test first outcome: -6 points
        QuestionOutcome outcome1 = scorerForFiftyFiftyTrue.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.INTERMEDIATE, 
            false
        );
        assertEquals(-6, outcome1.pointsDelta(), "First 50/50: Should deduct -6 points");
        
        // Test second outcome: nothing
        QuestionOutcome outcome2 = scorerForFiftyFiftyFalse.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.INTERMEDIATE, 
            false
        );
        assertEquals(0, outcome2.pointsDelta(), "Second 50/50: No points change");
    }
    
    @Test
    @DisplayName("Easy Game + Hard Question + Correct: +10 pts, reveal 3x3 area")
    public void testEasyGameHardQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.HARD, 
            true
        );
        
        assertEquals(10, outcome.pointsDelta(), "Should award +10 points");
        assertEquals(0, outcome.heartsDelta(), "No hearts change");
        assertEquals(SpecialEffect.REVEAL_3X3_AREA, outcome.specialEffect(), 
            "Should trigger 3x3 area reveal");
    }
    
    @Test
    @DisplayName("Easy Game + Hard Question + Incorrect: -10 pts")
    public void testEasyGameHardQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.HARD, 
            false
        );
        
        assertEquals(-10, outcome.pointsDelta(), "Should deduct -10 points");
        assertEquals(0, outcome.heartsDelta(), "No hearts change");
        assertEquals(SpecialEffect.NONE, outcome.specialEffect(), "No special effect");
    }
    
    @Test
    @DisplayName("Easy Game + Expert Question + Correct: +15 pts, +2 lives")
    public void testEasyGameExpertQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.EXPERT, 
            true
        );
        
        assertEquals(15, outcome.pointsDelta(), "Should award +15 points");
        assertEquals(2, outcome.heartsDelta(), "Should award +2 lives");
        assertEquals(SpecialEffect.NONE, outcome.specialEffect(), "No special effect");
    }
    
    @Test
    @DisplayName("Easy Game + Expert Question + Incorrect: -15 pts, -1 life")
    public void testEasyGameExpertQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.EASY, 
            QuestionDifficulty.EXPERT, 
            false
        );
        
        assertEquals(-15, outcome.pointsDelta(), "Should deduct -15 points");
        assertEquals(-1, outcome.heartsDelta(), "Should deduct -1 life");
        assertEquals(SpecialEffect.NONE, outcome.specialEffect(), "No special effect");
    }
    
    // ==================== MEDIUM GAME DIFFICULTY ====================
    
    @Test
    @DisplayName("Medium Game + Easy Question + Correct: +8 pts, +1 life")
    public void testMediumGameEasyQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.EASY, 
            true
        );
        
        assertEquals(8, outcome.pointsDelta(), "Should award +8 points");
        assertEquals(1, outcome.heartsDelta(), "Should award +1 life");
    }
    
    @Test
    @DisplayName("Medium Game + Easy Question + Incorrect: -8 pts")
    public void testMediumGameEasyQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.EASY, 
            false
        );
        
        assertEquals(-8, outcome.pointsDelta(), "Should deduct -8 points");
        assertEquals(0, outcome.heartsDelta(), "No hearts change");
    }
    
    @Test
    @DisplayName("Medium Game + Intermediate Question + Correct: +10 pts, +1 life")
    public void testMediumGameIntermediateQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.INTERMEDIATE, 
            true
        );
        
        assertEquals(10, outcome.pointsDelta(), "Should award +10 points");
        assertEquals(1, outcome.heartsDelta(), "Should award +1 life");
    }
    
    @Test
    @DisplayName("Medium Game + Intermediate Question + Incorrect: (-10 pts, -1 life) OR nothing (50/50)")
    public void testMediumGameIntermediateQuestionIncorrect() {
        // Test first outcome: -10 pts, -1 life
        QuestionOutcome outcome1 = scorerForFiftyFiftyTrue.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.INTERMEDIATE, 
            false
        );
        assertEquals(-10, outcome1.pointsDelta(), "First 50/50: Should deduct -10 points");
        assertEquals(-1, outcome1.heartsDelta(), "First 50/50: Should deduct -1 life");
        
        // Test second outcome: nothing
        QuestionOutcome outcome2 = scorerForFiftyFiftyFalse.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.INTERMEDIATE, 
            false
        );
        assertEquals(0, outcome2.pointsDelta(), "Second 50/50: No points change");
        assertEquals(0, outcome2.heartsDelta(), "Second 50/50: No hearts change");
    }
    
    @Test
    @DisplayName("Medium Game + Hard Question + Correct: +15 pts, +1 life")
    public void testMediumGameHardQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.HARD, 
            true
        );
        
        assertEquals(15, outcome.pointsDelta(), "Should award +15 points");
        assertEquals(1, outcome.heartsDelta(), "Should award +1 life");
    }
    
    @Test
    @DisplayName("Medium Game + Hard Question + Incorrect: -15 pts, -1 life")
    public void testMediumGameHardQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.HARD, 
            false
        );
        
        assertEquals(-15, outcome.pointsDelta(), "Should deduct -15 points");
        assertEquals(-1, outcome.heartsDelta(), "Should deduct -1 life");
    }
    
    @Test
    @DisplayName("Medium Game + Expert Question + Correct: +20 pts, +2 lives")
    public void testMediumGameExpertQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.EXPERT, 
            true
        );
        
        assertEquals(20, outcome.pointsDelta(), "Should award +20 points");
        assertEquals(2, outcome.heartsDelta(), "Should award +2 lives");
    }
    
    @Test
    @DisplayName("Medium Game + Expert Question + Incorrect: (-20 pts, -1 life) OR (-20 pts, -2 lives) (50/50)")
    public void testMediumGameExpertQuestionIncorrect() {
        // Test first outcome: -20 pts, -1 life
        QuestionOutcome outcome1 = scorerForFiftyFiftyTrue.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.EXPERT, 
            false
        );
        assertEquals(-20, outcome1.pointsDelta(), "First 50/50: Should deduct -20 points");
        assertEquals(-1, outcome1.heartsDelta(), "First 50/50: Should deduct -1 life");
        
        // Test second outcome: -20 pts, -2 lives
        QuestionOutcome outcome2 = scorerForFiftyFiftyFalse.calculateOutcome(
            Difficulty.MEDIUM, 
            QuestionDifficulty.EXPERT, 
            false
        );
        assertEquals(-20, outcome2.pointsDelta(), "Second 50/50: Should deduct -20 points");
        assertEquals(-2, outcome2.heartsDelta(), "Second 50/50: Should deduct -2 lives");
    }
    
    // ==================== HARD GAME DIFFICULTY ====================
    
    @Test
    @DisplayName("Hard Game + Easy Question + Correct: +10 pts, +1 life")
    public void testHardGameEasyQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.EASY, 
            true
        );
        
        assertEquals(10, outcome.pointsDelta(), "Should award +10 points");
        assertEquals(1, outcome.heartsDelta(), "Should award +1 life");
    }
    
    @Test
    @DisplayName("Hard Game + Easy Question + Incorrect: -10 pts, -1 life")
    public void testHardGameEasyQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.EASY, 
            false
        );
        
        assertEquals(-10, outcome.pointsDelta(), "Should deduct -10 points");
        assertEquals(-1, outcome.heartsDelta(), "Should deduct -1 life");
    }
    
    @Test
    @DisplayName("Hard Game + Intermediate Question + Correct: (+15 pts, +1 life) OR (+15 pts, +2 lives) (50/50)")
    public void testHardGameIntermediateQuestionCorrect() {
        // Test first outcome: +15 pts, +1 life
        QuestionOutcome outcome1 = scorerForFiftyFiftyTrue.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.INTERMEDIATE, 
            true
        );
        assertEquals(15, outcome1.pointsDelta(), "First 50/50: Should award +15 points");
        assertEquals(1, outcome1.heartsDelta(), "First 50/50: Should award +1 life");
        
        // Test second outcome: +15 pts, +2 lives
        QuestionOutcome outcome2 = scorerForFiftyFiftyFalse.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.INTERMEDIATE, 
            true
        );
        assertEquals(15, outcome2.pointsDelta(), "Second 50/50: Should award +15 points");
        assertEquals(2, outcome2.heartsDelta(), "Second 50/50: Should award +2 lives");
    }
    
    @Test
    @DisplayName("Hard Game + Intermediate Question + Incorrect: (-15 pts, -1 life) OR (-15 pts, -2 lives) (50/50)")
    public void testHardGameIntermediateQuestionIncorrect() {
        // Test first outcome: -15 pts, -1 life
        QuestionOutcome outcome1 = scorerForFiftyFiftyTrue.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.INTERMEDIATE, 
            false
        );
        assertEquals(-15, outcome1.pointsDelta(), "First 50/50: Should deduct -15 points");
        assertEquals(-1, outcome1.heartsDelta(), "First 50/50: Should deduct -1 life");
        
        // Test second outcome: -15 pts, -2 lives
        QuestionOutcome outcome2 = scorerForFiftyFiftyFalse.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.INTERMEDIATE, 
            false
        );
        assertEquals(-15, outcome2.pointsDelta(), "Second 50/50: Should deduct -15 points");
        assertEquals(-2, outcome2.heartsDelta(), "Second 50/50: Should deduct -2 lives");
    }
    
    @Test
    @DisplayName("Hard Game + Hard Question + Correct: +20 pts, +2 lives")
    public void testHardGameHardQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.HARD, 
            true
        );
        
        assertEquals(20, outcome.pointsDelta(), "Should award +20 points");
        assertEquals(2, outcome.heartsDelta(), "Should award +2 lives");
    }
    
    @Test
    @DisplayName("Hard Game + Hard Question + Incorrect: -20 pts, -2 lives")
    public void testHardGameHardQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.HARD, 
            false
        );
        
        assertEquals(-20, outcome.pointsDelta(), "Should deduct -20 points");
        assertEquals(-2, outcome.heartsDelta(), "Should deduct -2 lives");
    }
    
    @Test
    @DisplayName("Hard Game + Expert Question + Correct: +40 pts, +3 lives")
    public void testHardGameExpertQuestionCorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.EXPERT, 
            true
        );
        
        assertEquals(40, outcome.pointsDelta(), "Should award +40 points");
        assertEquals(3, outcome.heartsDelta(), "Should award +3 lives");
    }
    
    @Test
    @DisplayName("Hard Game + Expert Question + Incorrect: -40 pts, -3 lives")
    public void testHardGameExpertQuestionIncorrect() {
        QuestionOutcome outcome = scorer.calculateOutcome(
            Difficulty.HARD, 
            QuestionDifficulty.EXPERT, 
            false
        );
        
        assertEquals(-40, outcome.pointsDelta(), "Should deduct -40 points");
        assertEquals(-3, outcome.heartsDelta(), "Should deduct -3 lives");
    }
    
    // ==================== EDGE CASES ====================
    
    @Test
    @DisplayName("Null game difficulty should throw exception")
    public void testNullGameDifficulty() {
        assertThrows(IllegalArgumentException.class, () -> {
            scorer.calculateOutcome(null, QuestionDifficulty.EASY, true);
        });
    }
    
    @Test
    @DisplayName("Null question difficulty should throw exception")
    public void testNullQuestionDifficulty() {
        assertThrows(IllegalArgumentException.class, () -> {
            scorer.calculateOutcome(Difficulty.EASY, null, true);
        });
    }
}

