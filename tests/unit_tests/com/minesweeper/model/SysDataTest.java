package com.minesweeper.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * Unit Test for SysData class.
 * Acts as a Driver for verifying CSV loading functionality.
 * 
 * Location: Dedicated unittests folder.
 */
public class SysDataTest {

    @BeforeEach
    public void setUp() {
        // Driver logic: Prepare the environment (Reset Singleton)
        SysData.reset();
    }

    @Test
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
}
