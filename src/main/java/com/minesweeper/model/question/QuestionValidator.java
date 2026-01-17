package com.minesweeper.model.question;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Validator class for Question validation logic.
 * Provides validation for duplicate questions and duplicate answers.
 * Follows MVP pattern by keeping validation logic in the model layer.
 */
public class QuestionValidator {
    
    /**
     * Result of a validation operation.
     * Immutable class encapsulating success status and error messages.
     * Supports multiple error messages to show all validation issues at once.
     */
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errorMessages;
        
        private ValidationResult(boolean valid, List<String> errorMessages) {
            this.valid = valid;
            this.errorMessages = errorMessages;
        }
        
        /**
         * Create a successful validation result.
         * @return ValidationResult indicating success
         */
        public static ValidationResult success() {
            return new ValidationResult(true, new ArrayList<>());
        }
        
        /**
         * Create a failed validation result with a single error message.
         * @param errorMessage The error message describing why validation failed
         * @return ValidationResult indicating failure
         */
        public static ValidationResult failure(String errorMessage) {
            List<String> errors = new ArrayList<>();
            errors.add(errorMessage);
            return new ValidationResult(false, errors);
        }
        
        /**
         * Create a failed validation result with multiple error messages.
         * @param errorMessages List of error messages
         * @return ValidationResult indicating failure
         */
        public static ValidationResult failure(List<String> errorMessages) {
            return new ValidationResult(false, new ArrayList<>(errorMessages));
        }
        
        /**
         * Check if validation was successful.
         * @return true if valid, false otherwise
         */
        public boolean isValid() {
            return valid;
        }
        
        /**
         * Get the error message (null if valid).
         * @return The error message, or null if validation succeeded
         * @deprecated Use getErrorMessages() to get all errors
         */
        @Deprecated
        public String getErrorMessage() {
            if (errorMessages.isEmpty()) {
                return null;
            }
            return String.join("\n\n", errorMessages);
        }
        
        /**
         * Get all error messages.
         * @return List of error messages (empty if valid)
         */
        public List<String> getErrorMessages() {
            return new ArrayList<>(errorMessages);
        }
        
        /**
         * Get a formatted error message combining all errors.
         * @return Formatted error message or null if valid
         */
        public String getFormattedErrorMessage() {
            if (errorMessages.isEmpty()) {
                return null;
            }
            return String.join("\n\n", errorMessages);
        }
    }
    
    /**
     * Validate that a question prompt is unique in the question bank.
     * Comparison is case-insensitive and whitespace is trimmed.
     * 
     * @param prompt The question prompt to validate
     * @param questionBank The question bank to check against
     * @param excludeQuestionId Optional question ID to exclude from check (for edit mode), use null to check all
     * @return ValidationResult indicating success or failure with message
     */
    public static ValidationResult validateUniqueQuestion(String prompt, QuestionBank questionBank, Integer excludeQuestionId) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return ValidationResult.failure("Question prompt cannot be empty");
        }
        
        String normalizedPrompt = prompt.trim().toLowerCase();
        
        // Check all questions in the bank
        for (Question existingQuestion : questionBank.getAllQuestions()) {
            // Skip if this is the question being edited
            if (excludeQuestionId != null && existingQuestion.id() == excludeQuestionId) {
                continue;
            }
            
            String existingPrompt = existingQuestion.prompt().trim().toLowerCase();
            if (existingPrompt.equals(normalizedPrompt)) {
                return ValidationResult.failure(
                    String.format("This question already exists (ID: %d).", existingQuestion.id())
                );
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validate that all answer options are unique within the question.
     * Comparison is case-insensitive and whitespace is trimmed.
     * 
     * @param options The list of answer options (should be 4 options)
     * @return ValidationResult indicating success or failure with message
     */
    public static ValidationResult validateUniqueAnswers(List<String> options) {
        if (options == null || options.size() != 4) {
            return ValidationResult.failure("Question must have exactly 4 answer options");
        }
        
        // Track which options are duplicates
        java.util.Map<String, java.util.List<Integer>> answerToIndices = new java.util.HashMap<>();
        
        for (int i = 0; i < options.size(); i++) {
            String option = options.get(i);
            if (option == null || option.trim().isEmpty()) {
                return ValidationResult.failure(
                    String.format("Option %c cannot be empty", (char)('A' + i))
                );
            }
            
            String normalized = option.trim().toLowerCase();
            answerToIndices.computeIfAbsent(normalized, k -> new java.util.ArrayList<>()).add(i);
        }
        
        // Find duplicates
        java.util.List<String> duplicateOptions = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, java.util.List<Integer>> entry : answerToIndices.entrySet()) {
            if (entry.getValue().size() > 1) {
                // Convert indices to letters (0->A, 1->B, etc.)
                java.util.List<String> letters = new java.util.ArrayList<>();
                for (int idx : entry.getValue()) {
                    letters.add(String.valueOf((char)('A' + idx)));
                }
                duplicateOptions.add(String.join(", ", letters));
            }
        }
        
        if (!duplicateOptions.isEmpty()) {
            return ValidationResult.failure(
                String.format("Duplicate answers found in options: %s", String.join(" and ", duplicateOptions))
            );
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validate both unique answers and unique question in one call.
     * Collects ALL validation errors and returns them together.
     * 
     * @param prompt The question prompt
     * @param options The answer options
     * @param questionBank The question bank to check against
     * @param excludeQuestionId Optional question ID to exclude from check (for edit mode)
     * @return ValidationResult with all validation errors, or success if all pass
     */
    public static ValidationResult validateQuestion(String prompt, List<String> options, 
                                                     QuestionBank questionBank, Integer excludeQuestionId) {
        List<String> allErrors = new ArrayList<>();
        
        // Validate answers are unique
        ValidationResult answersResult = validateUniqueAnswers(options);
        if (!answersResult.isValid()) {
            allErrors.addAll(answersResult.getErrorMessages());
        }
        
        // Validate question is unique
        ValidationResult questionResult = validateUniqueQuestion(prompt, questionBank, excludeQuestionId);
        if (!questionResult.isValid()) {
            allErrors.addAll(questionResult.getErrorMessages());
        }
        
        if (allErrors.isEmpty()) {
            return ValidationResult.success();
        }
        
        return ValidationResult.failure(allErrors);
    }
}
