package com.minesweeper.model;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SysData manages the loading and storage of game questions from a CSV file.
 * Implements Singleton pattern to ensure only one instance loads the data.
 * 
 * Implements FR-SW-002: Load questions from external CSV file.
 * Implements DC-005A: System data management.
 */
public class SysData {
    
    private static SysData instance;
    private static final Logger LOGGER = Logger.getLogger(SysData.class.getName());
    private static final String QUESTIONS_FILE = "/questions.csv"; // Path in resources
    
    private List<String[]> questions; // Placeholder for question objects
    private boolean isLoaded;
    
    /**
     * Private constructor for Singleton.
     */
    private SysData() {
        this.questions = new ArrayList<>();
        this.isLoaded = false;
    }
    
    /**
     * Get the singleton instance of SysData.
     * 
     * @return The SysData instance
     */
    public static synchronized SysData getInstance() {
        if (instance == null) {
            instance = new SysData();
        }
        return instance;
    }
    
    /**
     * Load questions from the CSV file.
     * Use default questions if file is missing or empty.
     */
    public void loadQuestions() {
        if (isLoaded) {
            return;
        }
        
        try (InputStream is = getClass().getResourceAsStream(QUESTIONS_FILE)) {
            if (is == null) {
                LOGGER.log(Level.WARNING, "Questions file not found: {0}. Using default questions.", QUESTIONS_FILE);
                loadDefaultQuestions();
            } else {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
                    String line;
                    boolean isHeader = true;
                    while ((line = reader.readLine()) != null) {
                        if (isHeader) {
                            isHeader = false; // Skip header
                            continue;
                        }
                        // Simple CSV parsing (split by comma)
                        // In real impl, use a CSV parser library or more robust regex
                        String[] parts = line.split(","); 
                        if (parts.length >= 2) { // minimal validation
                            questions.add(parts);
                        }
                    }
                    
                    if (questions.isEmpty()) {
                        LOGGER.log(Level.WARNING, "Questions file was empty. Using default questions.");
                        loadDefaultQuestions();
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading questions file", e);
            loadDefaultQuestions();
        }
        
        isLoaded = true;
        LOGGER.info("Loaded " + questions.size() + " questions.");
    }
    
    /**
     * Load a default set of questions if CSV loading fails.
     * Implements FR-QBANK-005: Handling empty question bank.
     */
    private void loadDefaultQuestions() {
        questions.clear();
        // Add some dummy default questions
        questions.add(new String[]{"What is the capital of France?", "Paris", "London", "Berlin", "Madrid", "1"});
        questions.add(new String[]{"Which planet is known as the Red Planet?", "Mars", "Venus", "Jupiter", "Saturn", "1"});
    }
    
    /**
     * Get the list of loaded questions.
     * 
     * @return List of questions (raw arrays for now)
     */
    public List<String[]> getQuestions() {
        if (!isLoaded) {
            loadQuestions();
        }
        return Collections.unmodifiableList(questions);
    }
    
    /**
     * Reset the instance (mainly for testing).
     */
    public static void reset() {
        instance = null;
    }
}
