package com.minesweeper.model.question;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for QuestionBank - Testing question loading, organization by difficulty,
 * and anti-repetition logic.
 * 
 * Implements FR-QBANK-003: Organize questions by four difficulty levels.
 * Implements FR-QBANK-004: Random selection avoiding immediate repetition.
 * Implements FR-QBANK-006: Validation for minimum question counts.
 * 
 * This class also serves as the basis for UT-04 Unit Testing.
 * 
 * @author Arbel Askayo
 */
public class QuestionBankTest {
    
    private QuestionBank bank;
    
    @BeforeEach
    public void setUp() {
        // Create a new QuestionBank with fixed seed for deterministic tests
        bank = new QuestionBank(new Random(42));
    }
    
    // ==================== INITIALIZATION TESTS ====================
    
    @Test
    @DisplayName("New QuestionBank should be empty")
    public void testEmptyBankInitialization() {
        assertTrue(bank.isEmpty(), "New bank should be empty");
        assertEquals(0, bank.getQuestionCount(), "Question count should be 0");
    }
    
    @Test
    @DisplayName("New QuestionBank should have zero questions per difficulty")
    public void testEmptyBankDifficultyCounts() {
        for (QuestionDifficulty difficulty : QuestionDifficulty.values()) {
            assertEquals(0, bank.getQuestionCount(difficulty), 
                "Count for " + difficulty + " should be 0");
        }
    }
    
    // ==================== ADD QUESTION TESTS ====================
    
    @Test
    @DisplayName("Adding a question should increase count")
    public void testAddQuestion() {
        Question question = createTestQuestion(1, QuestionDifficulty.EASY);
        
        bank.addQuestion(question);
        
        assertEquals(1, bank.getQuestionCount(), "Total count should be 1");
        assertEquals(1, bank.getQuestionCount(QuestionDifficulty.EASY), 
            "EASY count should be 1");
        assertFalse(bank.isEmpty(), "Bank should not be empty");
    }
    
    @Test
    @DisplayName("Adding questions organizes them by difficulty")
    public void testQuestionsOrganizedByDifficulty() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(3, QuestionDifficulty.INTERMEDIATE));
        bank.addQuestion(createTestQuestion(4, QuestionDifficulty.HARD));
        bank.addQuestion(createTestQuestion(5, QuestionDifficulty.EXPERT));
        bank.addQuestion(createTestQuestion(6, QuestionDifficulty.EXPERT));
        
        assertEquals(6, bank.getQuestionCount(), "Total should be 6");
        assertEquals(2, bank.getQuestionCount(QuestionDifficulty.EASY), "EASY should be 2");
        assertEquals(1, bank.getQuestionCount(QuestionDifficulty.INTERMEDIATE), "INTERMEDIATE should be 1");
        assertEquals(1, bank.getQuestionCount(QuestionDifficulty.HARD), "HARD should be 1");
        assertEquals(2, bank.getQuestionCount(QuestionDifficulty.EXPERT), "EXPERT should be 2");
    }
    
    @Test
    @DisplayName("Adding null question should throw exception")
    public void testAddNullQuestion() {
        assertThrows(IllegalArgumentException.class, () -> {
            bank.addQuestion(null);
        });
    }
    
    // ==================== REMOVE QUESTION TESTS ====================
    
    @Test
    @DisplayName("Removing existing question should return true")
    public void testRemoveExistingQuestion() {
        Question question = createTestQuestion(1, QuestionDifficulty.EASY);
        bank.addQuestion(question);
        
        boolean removed = bank.removeQuestion(1);
        
        assertTrue(removed, "Remove should return true");
        assertEquals(0, bank.getQuestionCount(), "Count should be 0");
    }
    
    @Test
    @DisplayName("Removing non-existent question should return false")
    public void testRemoveNonExistentQuestion() {
        boolean removed = bank.removeQuestion(999);
        
        assertFalse(removed, "Remove should return false for non-existent ID");
    }
    
    // ==================== RANDOM SELECTION TESTS ====================
    
    @Test
    @DisplayName("Getting random question from empty bank returns empty Optional")
    public void testRandomQuestionFromEmptyBank() {
        Optional<Question> result = bank.getRandomQuestion();
        
        assertTrue(result.isEmpty(), "Should return empty Optional");
    }
    
    @Test
    @DisplayName("Getting random question returns a valid question")
    public void testGetRandomQuestion() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.INTERMEDIATE));
        
        Optional<Question> result = bank.getRandomQuestion();
        
        assertTrue(result.isPresent(), "Should return a question");
        assertTrue(result.get().id() == 1 || result.get().id() == 2, 
            "Should return one of the added questions");
    }
    
    @Test
    @DisplayName("Getting random question by difficulty returns correct difficulty")
    public void testGetRandomQuestionByDifficulty() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.HARD));
        bank.addQuestion(createTestQuestion(3, QuestionDifficulty.HARD));
        
        Optional<Question> result = bank.getRandomQuestion(QuestionDifficulty.HARD);
        
        assertTrue(result.isPresent(), "Should return a question");
        assertEquals(QuestionDifficulty.HARD, result.get().difficulty(), 
            "Should return HARD question");
    }
    
    @Test
    @DisplayName("Getting random question for empty difficulty returns empty Optional")
    public void testGetRandomQuestionEmptyDifficulty() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        
        Optional<Question> result = bank.getRandomQuestion(QuestionDifficulty.EXPERT);
        
        assertTrue(result.isEmpty(), "Should return empty Optional for empty difficulty");
    }
    
    // ==================== ANTI-REPETITION TESTS (FR-QBANK-004) ====================
    
    @Test
    @DisplayName("Anti-repetition: Same question not returned twice in a row")
    public void testAntiRepetition() {
        // Add multiple questions
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(3, QuestionDifficulty.EASY));
        
        // Get first question
        Optional<Question> first = bank.getRandomQuestion();
        assertTrue(first.isPresent(), "First should be present");
        
        // Get second question - should be different
        Optional<Question> second = bank.getRandomQuestion();
        assertTrue(second.isPresent(), "Second should be present");
        
        assertNotEquals(first.get().id(), second.get().id(), 
            "Second question should be different from first (anti-repetition)");
    }
    
    @Test
    @DisplayName("Anti-repetition tracks last asked question")
    public void testLastAskedQuestionTracking() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.EASY));
        
        assertNull(bank.getLastAskedQuestion(), "Initially should be null");
        
        Optional<Question> result = bank.getRandomQuestion();
        
        assertNotNull(bank.getLastAskedQuestion(), "Should track last asked");
        assertEquals(result.get().id(), bank.getLastAskedQuestion().id(), 
            "Last asked should match returned question");
    }
    
    @Test
    @DisplayName("With only one question, anti-repetition still returns it")
    public void testAntiRepetitionWithSingleQuestion() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        
        // Get first
        Optional<Question> first = bank.getRandomQuestion();
        assertTrue(first.isPresent(), "First should be present");
        
        // With only one question, must return it again
        Optional<Question> second = bank.getRandomQuestion();
        assertTrue(second.isPresent(), "Second should be present");
        assertEquals(1, second.get().id(), "Should return same question when only one exists");
    }
    
    // ==================== VALIDATION TESTS (FR-QBANK-006) ====================
    
    @Test
    @DisplayName("Empty bank is not valid")
    public void testEmptyBankNotValid() {
        assertFalse(bank.isValid(), "Empty bank should not be valid");
    }
    
    @Test
    @DisplayName("Bank with < 20 questions is not valid")
    public void testInsufficientTotalQuestions() {
        // Add 19 questions (less than minimum 20)
        for (int i = 1; i <= 19; i++) {
            bank.addQuestion(createTestQuestion(i, QuestionDifficulty.EASY));
        }
        
        assertFalse(bank.isValid(), "Bank with < 20 questions should not be valid");
    }
    
    @Test
    @DisplayName("Bank with < 5 questions per difficulty is not valid")
    public void testInsufficientQuestionsPerDifficulty() {
        // Add 20 questions but all in one difficulty
        for (int i = 1; i <= 20; i++) {
            bank.addQuestion(createTestQuestion(i, QuestionDifficulty.EASY));
        }
        
        assertFalse(bank.isValid(), "Bank should require 5 per difficulty");
    }
    
    @Test
    @DisplayName("Valid bank has 20+ total and 5+ per difficulty")
    public void testValidBank() {
        // Add 5 questions per difficulty = 20 total
        for (int i = 1; i <= 5; i++) {
            bank.addQuestion(createTestQuestion(i, QuestionDifficulty.EASY));
            bank.addQuestion(createTestQuestion(i + 5, QuestionDifficulty.INTERMEDIATE));
            bank.addQuestion(createTestQuestion(i + 10, QuestionDifficulty.HARD));
            bank.addQuestion(createTestQuestion(i + 15, QuestionDifficulty.EXPERT));
        }
        
        assertEquals(20, bank.getQuestionCount(), "Should have 20 questions");
        assertTrue(bank.isValid(), "Bank should be valid with 5 per difficulty");
    }
    
    @Test
    @DisplayName("Validation message provides useful feedback")
    public void testValidationMessage() {
        String message = bank.getValidationMessage();
        
        assertNotNull(message, "Message should not be null");
        assertTrue(message.contains("20") || message.contains("question"), 
            "Message should reference requirements");
    }
    
    // ==================== GET ALL QUESTIONS TESTS ====================
    
    @Test
    @DisplayName("getAllQuestions returns all questions")
    public void testGetAllQuestions() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.HARD));
        
        List<Question> all = bank.getAllQuestions();
        
        assertEquals(2, all.size(), "Should return all questions");
    }
    
    @Test
    @DisplayName("getAllQuestions returns unmodifiable list")
    public void testGetAllQuestionsUnmodifiable() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        
        List<Question> all = bank.getAllQuestions();
        
        assertThrows(UnsupportedOperationException.class, () -> {
            all.add(createTestQuestion(2, QuestionDifficulty.EASY));
        });
    }
    
    @Test
    @DisplayName("getQuestions by difficulty returns correct subset")
    public void testGetQuestionsByDifficulty() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(3, QuestionDifficulty.HARD));
        
        List<Question> easyQuestions = bank.getQuestions(QuestionDifficulty.EASY);
        
        assertEquals(2, easyQuestions.size(), "Should return 2 EASY questions");
        assertTrue(easyQuestions.stream().allMatch(q -> q.difficulty() == QuestionDifficulty.EASY),
            "All returned questions should be EASY");
    }
    
    // ==================== CLEAR TESTS ====================
    
    @Test
    @DisplayName("Clear removes all questions")
    public void testClear() {
        bank.addQuestion(createTestQuestion(1, QuestionDifficulty.EASY));
        bank.addQuestion(createTestQuestion(2, QuestionDifficulty.HARD));
        
        bank.clear();
        
        assertTrue(bank.isEmpty(), "Bank should be empty after clear");
        assertEquals(0, bank.getQuestionCount(), "Count should be 0");
        assertNull(bank.getLastAskedQuestion(), "Last asked should be cleared");
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Creates a test question with given ID and difficulty.
     */
    private Question createTestQuestion(int id, QuestionDifficulty difficulty) {
        return new Question(
            id,
            difficulty,
            "Test Question " + id,
            Arrays.asList("Option A", "Option B", "Option C", "Option D"),
            1 // Correct answer is always A
        );
    }
}

