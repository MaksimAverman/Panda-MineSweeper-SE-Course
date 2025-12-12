package com.minesweeper.model.question;

/**
 * Enum representing the difficulty level of a question.
 * Implements FR-QBANK-003: Four question difficulty levels.
 * 
 * Note: This is different from game difficulty (Easy/Medium/Hard).
 * Questions have their own difficulty scale used for the scoring matrix.
 */
public enum QuestionDifficulty {
    
    /**
     * Easy questions - simplest questions with basic rewards/penalties.
     */
    EASY(1),
    
    /**
     * Intermediate questions - moderate difficulty.
     */
    INTERMEDIATE(2),
    
    /**
     * Hard questions - challenging questions with higher stakes.
     */
    HARD(3),
    
    /**
     * Expert questions - most difficult with maximum rewards/risks.
     */
    EXPERT(4);
    
    private final int csvValue;
    
    /**
     * Constructor for QuestionDifficulty.
     * 
     * @param csvValue The numeric value used in the CSV file (1-4)
     */
    QuestionDifficulty(int csvValue) {
        this.csvValue = csvValue;
    }
    
    /**
     * Get the CSV numeric value for this difficulty.
     * 
     * @return The CSV value (1-4)
     */
    public int getCsvValue() {
        return csvValue;
    }
    
    /**
     * Convert a CSV value string to a QuestionDifficulty enum.
     * Implements parsing from the questions.csv format.
     * 
     * @param value The CSV value as a string (e.g., "1", "2", "3", "4")
     * @return The corresponding QuestionDifficulty
     * @throws IllegalArgumentException if the value is not a valid difficulty
     */
    public static QuestionDifficulty fromCsvValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Question difficulty value cannot be null or empty");
        }
        
        try {
            int numericValue = Integer.parseInt(value.trim());
            return fromCsvValue(numericValue);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid question difficulty value: " + value);
        }
    }
    
    /**
     * Convert a numeric CSV value to a QuestionDifficulty enum.
     * 
     * @param value The numeric CSV value (1-4)
     * @return The corresponding QuestionDifficulty
     * @throws IllegalArgumentException if the value is not 1-4
     */
    public static QuestionDifficulty fromCsvValue(int value) {
        for (QuestionDifficulty difficulty : values()) {
            if (difficulty.csvValue == value) {
                return difficulty;
            }
        }
        throw new IllegalArgumentException("Invalid question difficulty value: " + value + ". Must be 1-4.");
    }
}

