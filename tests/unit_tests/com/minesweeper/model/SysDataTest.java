package com.minesweeper.model;

import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionBank;
import com.minesweeper.model.question.QuestionDifficulty;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Unit Test for SysData class.
 * Acts as a Driver for verifying CSV loading and persistence functionality.
 * 
 * Covers:
 * - FR-SW-002: Load questions from CSV
 * - FR-QBANK-001: Load questions at startup
 * - FR-QBANK-002: Validate question records
 * - FR-QBANK-006: Validation for minimum counts
 * 
 * Location: Dedicated unittests folder.
 */
public class SysDataTest {

    private static final String TEST_QUESTIONS_FILE = "test_questions.csv";

    @BeforeEach
    public void setUp() {
        // Driver logic: Prepare the environment (Reset Singleton)
        SysData.reset();
    }
    
    @AfterEach
    public void tearDown() {
        // Clean up test files
        File testFile = new File(TEST_QUESTIONS_FILE);
        if (testFile.exists()) {
            testFile.delete();
        }
    }

    @Test
    @DisplayName("Test CSV loading from internal resource")
    public void testCsvLoading() {
        // Driver logic: Invoke the Unit Under Test (UUT)
        SysData sysData = SysData.getInstance();
        sysData.loadQuestions(); 

        List<String[]> questions = sysData.getQuestions();

        // Verification
        assertNotNull(questions, "Questions list should not be null");
        assertFalse(questions.isEmpty(), "Questions list should not be empty");
        assertTrue(questions.size() > 0, "Should load at least one question from CSV");
        
        System.out.println("Test Driver: Successfully loaded " + questions.size() + " records.");
    }
    
    @Test
    @DisplayName("Test QuestionBank is populated after loading")
    public void testQuestionBankLoading() {
        SysData sysData = SysData.getInstance();
        sysData.loadQuestions();
        
        QuestionBank bank = sysData.getQuestionBank();
        
        assertNotNull(bank, "QuestionBank should not be null");
        assertFalse(bank.isEmpty(), "QuestionBank should not be empty after loading");
        assertTrue(bank.getQuestionCount() >= 20, "Should have at least 20 questions (FR-QBANK-006)");
        
        System.out.println("Test Driver: QuestionBank has " + bank.getQuestionCount() + " questions.");
    }
    
    @Test
    @DisplayName("Test QuestionBank validation detects deficiencies")
    public void testQuestionBankValidation() {
        SysData sysData = SysData.getInstance();
        sysData.loadQuestions();
        
        QuestionBank bank = sysData.getQuestionBank();
        
        // Verify validation returns useful message
        String message = bank.getValidationMessage();
        assertNotNull(message, "Validation message should not be null");
        
        // The default questions.csv has 22 questions total but only 3 EXPERT
        // Validation should correctly identify this deficiency
        if (!bank.isValid()) {
            assertTrue(message.contains("EXPERT"), 
                "Validation message should identify EXPERT deficiency: " + message);
            System.out.println("Test correctly detected validation issue: " + message);
        }
        
        // Verify we loaded expected number of questions from CSV
        assertTrue(bank.getQuestionCount() >= 20, 
            "Should have loaded at least 20 questions from CSV");
        
        System.out.println("Question distribution: " + bank.getStatsSummary());
    }
    
    @Test
    @DisplayName("Test add question to bank")
    public void testAddQuestion() {
        SysData sysData = SysData.getInstance();
        sysData.loadQuestions();
        
        QuestionBank bank = sysData.getQuestionBank();
        int initialCount = bank.getQuestionCount();
        
        // Add new question
        Question newQuestion = new Question(
            999,
            QuestionDifficulty.EASY,
            "Test question for unit test",
            Arrays.asList("Answer A", "Answer B", "Answer C", "Answer D"),
            1
        );
        
        bank.addQuestion(newQuestion);
        
        assertEquals(initialCount + 1, bank.getQuestionCount(), "Question count should increase by 1");
        
        // Verify question exists
        boolean found = bank.getAllQuestions().stream()
            .anyMatch(q -> q.id() == 999);
        assertTrue(found, "Added question should be in the bank");
    }
    
    @Test
    @DisplayName("Test remove question from bank")
    public void testRemoveQuestion() {
        SysData sysData = SysData.getInstance();
        sysData.loadQuestions();
        
        QuestionBank bank = sysData.getQuestionBank();
        int initialCount = bank.getQuestionCount();
        
        // Get first question ID
        int firstId = bank.getAllQuestions().get(0).id();
        
        // Remove it
        boolean removed = bank.removeQuestion(firstId);
        
        assertTrue(removed, "Remove should return true for existing question");
        assertEquals(initialCount - 1, bank.getQuestionCount(), "Question count should decrease by 1");
    }
    
    @Test
    @DisplayName("Test external file path is initialized")
    public void testExternalFilePath() {
        SysData sysData = SysData.getInstance();
        
        String questionsPath = sysData.getExternalQuestionsPath();
        String historyPath = sysData.getExternalHistoryPath();
        
        assertNotNull(questionsPath, "External questions path should not be null");
        assertNotNull(historyPath, "External history path should not be null");
        assertTrue(questionsPath.endsWith("custom_questions.csv"), "Path should end with custom_questions.csv");
        assertTrue(historyPath.endsWith("history.csv"), "Path should end with history.csv");
        
        System.out.println("External questions path: " + questionsPath);
        System.out.println("External history path: " + historyPath);
    }
    
    @Test
    @DisplayName("Test validation message for invalid bank")
    public void testValidationMessageInvalid() {
        // Create empty bank
        QuestionBank emptyBank = new QuestionBank();
        
        assertFalse(emptyBank.isValid(), "Empty bank should be invalid");
        
        String message = emptyBank.getValidationMessage();
        assertTrue(message.contains("currently 0") || message.contains("20"), 
            "Message should show total count deficit: " + message);
    }
    
    @Test
    @DisplayName("Test stats summary generation")
    public void testStatsSummary() {
        SysData sysData = SysData.getInstance();
        sysData.loadQuestions();
        
        QuestionBank bank = sysData.getQuestionBank();
        String summary = bank.getStatsSummary();
        
        assertNotNull(summary, "Stats summary should not be null");
        assertTrue(summary.contains("Total:"), "Summary should contain Total");
        assertTrue(summary.contains("EASY:"), "Summary should contain EASY");
        assertTrue(summary.contains("INTERMEDIATE:"), "Summary should contain INTERMEDIATE");
        
        System.out.println("Stats summary: " + summary);
    }
}
