package com.minesweeper.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SysData.
 * 
 * Implements OR-TEST-002: Unit tests for SysData Class.
 */
public class SysDataTest {

    @AfterEach
    public void tearDown() {
        SysData.reset();
    }

    @Test
    public void testSingleton() {
        SysData instance1 = SysData.getInstance();
        SysData instance2 = SysData.getInstance();
        assertSame(instance1, instance2, "Should return same instance");
    }

    @Test
    public void testLoadQuestions() {
        SysData sysData = SysData.getInstance();
        List<String[]> questions = sysData.getQuestions();
        
        assertNotNull(questions, "Questions list should not be null");
        assertFalse(questions.isEmpty(), "Questions list should not be empty (should load default if file missing)");
        
        // Check structure of a question (assuming default questions are loaded)
        String[] q = questions.get(0);
        assertTrue(q.length >= 8, "Question should have 8 columns (ID, Question, Difficulty, Options, Answer)");
    }
}
