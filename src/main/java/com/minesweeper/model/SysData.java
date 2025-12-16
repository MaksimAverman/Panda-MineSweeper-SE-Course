package com.minesweeper.model;

import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionBank;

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
 * Implements DC-005A: Central data component for questions and history.
 * Implements FR-QBANK-001: Load questions at startup.
 * Implements FR-QBANK-002: Validate question records.
 * Implements FR-INIT-008: Load questions file and display warning if insufficient.
 */
public class SysData {
    
    private static SysData instance;
    private static final Logger LOGGER = Logger.getLogger(SysData.class.getName());
    private static final String QUESTIONS_FILE = "/questions.csv"; // Path in resources
    private static final String HISTORY_FILE = "history.csv"; // External file for persistence
    
    /** Question bank with proper Question objects */
    private QuestionBank questionBank;
    
    /** Raw questions for backward compatibility */
    private List<String[]> rawQuestions;
    
    /** History of games played */
    private List<GameRecord> gameHistory;
    
    private boolean isLoaded;
    
    /** Warning message if questions failed validation */
    private String loadWarning;
    
    /**
     * Private constructor for Singleton.
     */
    private SysData() {
        this.questionBank = new QuestionBank();
        this.rawQuestions = new ArrayList<>();
        this.gameHistory = new ArrayList<>();
        this.isLoaded = false;
        this.loadWarning = null;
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
     * Parses into Question objects and validates per FR-QBANK-002.
     * Implements FR-INIT-008: Display warning if insufficient questions.
     */
    public void loadQuestions() {
        if (isLoaded) {
            return;
        }
        
        try (InputStream is = getClass().getResourceAsStream(QUESTIONS_FILE)) {
            if (is == null) {
                LOGGER.log(Level.WARNING, "Questions file not found: {0}. Using default questions.", QUESTIONS_FILE);
                loadWarning = "Questions file not found. Using default questions.";
                loadDefaultQuestions();
            } else {
                parseQuestionsFromStream(is);
                
                if (questionBank.isEmpty()) {
                    LOGGER.log(Level.WARNING, "Questions file was empty. Using default questions.");
                    loadWarning = "Questions file was empty. Using default questions.";
                    loadDefaultQuestions();
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading questions file", e);
            loadWarning = "Error loading questions: " + e.getMessage();
            loadDefaultQuestions();
        }
        
        // Check minimum requirements per FR-INIT-008
        if (!questionBank.isValid()) {
            String validationMsg = questionBank.getValidationMessage();
            LOGGER.log(Level.WARNING, "Question bank validation failed: {0}", validationMsg);
            if (loadWarning == null) {
                loadWarning = validationMsg;
            }
        }
        
        isLoaded = true;
        LOGGER.info("Loaded " + questionBank.getQuestionCount() + " questions into bank.");
        
        // Load history as well
        loadGameHistory();
    }
    
    /**
     * Parse questions from an input stream.
     * Implements FR-QBANK-002: Validate each record, skip invalid ones.
     * 
     * @param is The input stream to read from
     */
    private void parseQuestionsFromStream(InputStream is) {
        int lineNumber = 0;
        int successCount = 0;
        int failCount = 0;
        
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            boolean isHeader = true;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                
                if (isHeader) {
                    isHeader = false; // Skip header row
                    continue;
                }
                
                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                // Parse CSV line (simple comma split)
                String[] parts = line.split(",");
                
                if (parts.length < 8) {
                    LOGGER.log(Level.WARNING, "Skipping line {0}: insufficient columns ({1})", 
                        new Object[]{lineNumber, parts.length});
                    failCount++;
                    continue;
                }
                
                try {
                    // Create Question object from CSV row
                    Question question = Question.fromCsvRow(parts);
                    questionBank.addQuestion(question);
                    
                    // Keep raw data for backward compatibility
                    rawQuestions.add(parts);
                    successCount++;
                    
                } catch (IllegalArgumentException e) {
                    LOGGER.log(Level.WARNING, "Skipping line {0}: {1}", 
                        new Object[]{lineNumber, e.getMessage()});
                    failCount++;
                }
            }
            
            LOGGER.info(String.format("CSV parsing complete: %d successful, %d failed", 
                successCount, failCount));
                
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error parsing questions CSV", e);
        }
    }
    
    /**
     * Load a default set of questions if CSV loading fails.
     * Implements FR-QBANK-005: Handling empty question bank.
     */
    private void loadDefaultQuestions() {
        questionBank.clear();
        rawQuestions.clear();
        
        // Default question matching schema: ID, Question, Difficulty, A, B, C, D, Correct Answer
        String[] defaultRow = new String[]{
            "1", 
            "What is the primary focus of Agile methodology?", 
            "1", 
            "Documentation", 
            "Contract", 
            "Collaboration", 
            "Plan", 
            "C"
        };
        
        try {
            Question defaultQuestion = Question.fromCsvRow(defaultRow);
            questionBank.addQuestion(defaultQuestion);
            rawQuestions.add(defaultRow);
        } catch (IllegalArgumentException e) {
            LOGGER.log(Level.SEVERE, "Failed to create default question", e);
        }
    }
    
    /**
     * Get the QuestionBank containing properly parsed Question objects.
     * This is the preferred method for accessing questions.
     * 
     * @return The QuestionBank instance
     */
    public QuestionBank getQuestionBank() {
        if (!isLoaded) {
            loadQuestions();
        }
        return questionBank;
    }
    
    /**
     * Get the list of loaded questions as raw arrays.
     * Maintained for backward compatibility with existing code.
     * 
     * @return List of questions as String arrays
     * @deprecated Use {@link #getQuestionBank()} instead for proper Question objects
     */
    @Deprecated
    public List<String[]> getQuestions() {
        if (!isLoaded) {
            loadQuestions();
        }
        return Collections.unmodifiableList(rawQuestions);
    }
    
    /**
     * Check if there was a warning during loading.
     * 
     * @return true if a warning was generated
     */
    public boolean hasLoadWarning() {
        return loadWarning != null;
    }
    
    /**
     * Get the warning message from loading, if any.
     * 
     * @return The warning message, or null if no warning
     */
    public String getLoadWarning() {
        return loadWarning;
    }
    
    /**
     * Check if questions have been loaded.
     * 
     * @return true if questions are loaded
     */
    public boolean isLoaded() {
        return isLoaded;
    }
    
    /**
     * Reset the instance (mainly for testing).
     */
    public static void reset() {
        instance = null;
    }
    
    // ==================== GAME HISTORY MANAGEMENT ====================
    
    /**
     * Load game history from the external CSV file.
     * Implements FR-HIST-005: Load existing records.
     */
    public void loadGameHistory() {
        gameHistory.clear();
        java.io.File file = new java.io.File(HISTORY_FILE);
        
        if (!file.exists()) {
            LOGGER.info("No history file found. Starting with empty history.");
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new java.io.FileReader(file))) {
            String line;
            boolean isHeader = true;
            
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                
                if (line.trim().isEmpty()) continue;
                
                GameRecord record = GameRecord.fromCsvRow(line);
                if (record != null) {
                    gameHistory.add(record);
                }
            }
            LOGGER.info("Loaded " + gameHistory.size() + " game history records.");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading game history", e);
        }
    }
    
    /**
     * Save a game record to history.
     * Appends to file and updates in-memory list.
     * Implements FR-HIST-001, FR-HIST-003.
     * 
     * @param record The game record to save
     */
    public void saveGame(GameRecord record) {
        if (record == null) return;
        
        gameHistory.add(record);
        
        java.io.File file = new java.io.File(HISTORY_FILE);
        boolean fileExists = file.exists();
        
        try (java.io.FileWriter writer = new java.io.FileWriter(file, true)) {
            if (!fileExists) {
                // Write header
                writer.write("Timestamp,Player 1,Player 2,Difficulty,Final Score,Outcome\n");
            }
            writer.write(record.toCsvRow() + "\n");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save game history", e);
            // Non-critical error, we don't crash app (FR-HIST-004)
        }
    }
    
    /**
     * Get all game history records.
     * 
     * @return List of GameRecord objects
     */
    public List<GameRecord> getGameHistory() {
        if (!isLoaded) loadQuestions(); // Ensure everything initial loaded
        // Return defensive copy
        return new ArrayList<>(gameHistory);
    }
}
