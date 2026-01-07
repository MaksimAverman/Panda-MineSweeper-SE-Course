package com.minesweeper.model.question;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Immutable class representing a question in the question bank.
 * Implements FR-QUEST-003: Question data structure with ID, difficulty, prompt, options, and correct answer.
 * 
 * CSV Schema: ID, Question, Difficulty, A, B, C, D, Correct Answer
 */
public final class Question {
    
    private final int id;
    private final QuestionDifficulty difficulty;
    private final String prompt;
    private final List<String> options;
    private final int correctIndex;
    
    /**
     * Constructor for Question.
     * 
     * @param id The question ID
     * @param difficulty The question difficulty level
     * @param prompt The question text
     * @param options The four answer options
     * @param correctIndex The index of the correct answer (1-4)
     */
    public Question(int id, QuestionDifficulty difficulty, String prompt, List<String> options, int correctIndex) {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new IllegalArgumentException("Question prompt cannot be null or empty");
        }
        if (options == null || options.size() != 4) {
            throw new IllegalArgumentException("Question must have exactly 4 options");
        }
        if (correctIndex < 1 || correctIndex > 4) {
            throw new IllegalArgumentException("Correct index must be between 1 and 4, got: " + correctIndex);
        }
        if (difficulty == null) {
            throw new IllegalArgumentException("Question difficulty cannot be null");
        }
        
        this.id = id;
        this.difficulty = difficulty;
        this.prompt = prompt;
        this.options = Collections.unmodifiableList(options);
        this.correctIndex = correctIndex;
    }
    
    /**
     * Get the question ID.
     * @return The question ID
     */
    public int id() {
        return id;
    }
    
    /**
     * Get the question difficulty.
     * @return The difficulty level
     */
    public QuestionDifficulty difficulty() {
        return difficulty;
    }
    
    /**
     * Get the question prompt text.
     * @return The prompt text
     */
    public String prompt() {
        return prompt;
    }
    
    /**
     * Get the answer options.
     * @return Unmodifiable list of options
     */
    public List<String> options() {
        return options;
    }
    
    /**
     * Get the correct answer index.
     * @return The correct answer index (1-4)
     */
    public int correctIndex() {
        return correctIndex;
    }
    
    /**
     * Check if the given answer index is correct.
     * 
     * @param answerIndex The player's answer (1-4, 1-based)
     * @return true if the answer is correct, false otherwise
     */
    public boolean isCorrect(int answerIndex) {
        return answerIndex == correctIndex;
    }
    
    /**
     * Get a specific option by index (1-based).
     * 
     * @param index The option index (1-4)
     * @return The option text
     * @throws IndexOutOfBoundsException if index is not 1-4
     */
    public String getOption(int index) {
        if (index < 1 || index > 4) {
            throw new IndexOutOfBoundsException("Option index must be 1-4, got: " + index);
        }
        return options.get(index - 1);
    }
    
    /**
     * Get options as an array (for compatibility with QuestionDialog).
     * 
     * @return String array of the 4 options
     */
    public String[] getOptionsArray() {
        return options.toArray(new String[0]);
    }
    
    /**
     * Factory method to create a Question from a CSV row.
     * Parses the course-defined CSV schema: ID, Question, Difficulty, A, B, C, D, Correct Answer
     * 
     * Implements FR-SW-002: Parse questions from CSV with fixed schema.
     * Implements FR-QBANK-002: Validate question records for required fields.
     * 
     * @param row The CSV row as a String array (must have at least 8 elements)
     * @return A new Question object
     * @throws IllegalArgumentException if the row is invalid or missing required fields
     */
    public static Question fromCsvRow(String[] row) {
        if (row == null || row.length < 8) {
            throw new IllegalArgumentException(
                "Invalid CSV row: must have at least 8 columns (ID, Question, Difficulty, A, B, C, D, Correct Answer)"
            );
        }
        
        // Parse ID
        int id;
        try {
            id = Integer.parseInt(row[0].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid question ID: " + row[0]);
        }
        
        // Parse prompt (Question text)
        String prompt = row[1].trim();
        if (prompt.isEmpty()) {
            throw new IllegalArgumentException("Question prompt cannot be empty for ID: " + id);
        }
        
        // Parse difficulty
        QuestionDifficulty difficulty = QuestionDifficulty.fromCsvValue(row[2]);
        
        // Parse options (A, B, C, D)
        List<String> options = Arrays.asList(
            row[3].trim(),  // Option A
            row[4].trim(),  // Option B
            row[5].trim(),  // Option C
            row[6].trim()   // Option D
        );
        
        // Validate options are not empty
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).isEmpty()) {
                throw new IllegalArgumentException(
                    "Option " + (char)('A' + i) + " cannot be empty for question ID: " + id
                );
            }
        }
        
        // Parse correct answer (A, B, C, D or 1, 2, 3, 4)
        int correctIndex = parseCorrectAnswer(row[7].trim(), id);
        
        return new Question(id, difficulty, prompt, options, correctIndex);
    }
    
    /**
     * Parse the correct answer from CSV format.
     * Supports both letter format (A, B, C, D) and numeric format (1, 2, 3, 4).
     * 
     * @param value The correct answer value from CSV
     * @param questionId The question ID (for error messages)
     * @return The correct answer index (1-4)
     */
    private static int parseCorrectAnswer(String value, int questionId) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Correct answer cannot be empty for question ID: " + questionId);
        }
        
        String upperValue = value.toUpperCase();
        
        // Try letter format first (A, B, C, D)
        switch (upperValue) {
            case "A": return 1;
            case "B": return 2;
            case "C": return 3;
            case "D": return 4;
        }
        
        // Try numeric format (1, 2, 3, 4)
        try {
            int numericValue = Integer.parseInt(value);
            if (numericValue >= 1 && numericValue <= 4) {
                return numericValue;
            }
        } catch (NumberFormatException ignored) {
            // Fall through to error
        }
        
        throw new IllegalArgumentException(
            "Invalid correct answer '" + value + "' for question ID: " + questionId + 
            ". Must be A, B, C, D or 1, 2, 3, 4."
        );
    }
    
    /**
     * Convert this question to a CSV row string.
     * Format: ID, Question, Difficulty, A, B, C, D, Correct Answer
     * 
     * @return The CSV row string
     */
    public String toCsvRow() {
        // Correct answer is stored as index 1-4, convert back to string (we can stick to 1-4 for simplicity/consistency)
        return String.format("%d,%s,%d,%s,%s,%s,%s,%d",
            id,
            escapeCsv(prompt),
            difficulty.getCsvValue(),  // Use numeric value (1-4) instead of text name
            escapeCsv(options.get(0)),
            escapeCsv(options.get(1)),
            escapeCsv(options.get(2)),
            escapeCsv(options.get(3)),
            correctIndex
        );
    }
    
    /**
     * Helper to escape CSV fields if they contain commas.
     * Minimal implementation: if contains comma, wrap in quotes.
     */
    private String escapeCsv(String field) {
        if (field.contains(",")) {
            return "\"" + field + "\"";
        }
        return field;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return id == question.id;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("Question[id=%d, difficulty=%s, prompt='%s...']", 
            id, difficulty, prompt.length() > 30 ? prompt.substring(0, 30) : prompt);
    }
}
