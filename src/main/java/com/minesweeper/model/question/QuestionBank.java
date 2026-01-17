package com.minesweeper.model.question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Repository class for managing the question bank.
 * Organizes questions by difficulty level and provides random selection with anti-repetition.
 * 
 * Implements FR-QBANK-003: Organize questions by four difficulty levels.
 * Implements FR-QBANK-004: Random selection avoiding immediate repetition.
 * Implements FR-QBANK-006: Validation for minimum question counts.
 */
public class QuestionBank {
    
    private static final Logger LOGGER = Logger.getLogger(QuestionBank.class.getName());
    
    /** Minimum total questions required per FR-QBANK-006 */
    public static final int MIN_TOTAL_QUESTIONS = 20;
    
    /** Minimum questions per difficulty level per FR-QBANK-006 */
    public static final int MIN_QUESTIONS_PER_DIFFICULTY = 5;
    
    /** Questions organized by difficulty level */
    private final Map<QuestionDifficulty, List<Question>> questionsByDifficulty;
    
    /** Last asked question for anti-repetition (FR-QBANK-004) */
    private Question lastAskedQuestion;
    
    /** Questions asked in current game session - prevents any repetition within a game */
    private final Set<Integer> askedQuestionIds;
    
    /** Random number generator for selection */
    private final Random random;
    
    /**
     * Default constructor with new Random instance.
     */
    public QuestionBank() {
        this(new Random());
    }
    
    /**
     * Constructor with injectable Random for testing.
     * 
     * @param random The Random instance to use for selection
     */
    public QuestionBank(Random random) {
        this.questionsByDifficulty = new EnumMap<>(QuestionDifficulty.class);
        for (QuestionDifficulty difficulty : QuestionDifficulty.values()) {
            questionsByDifficulty.put(difficulty, new ArrayList<>());
        }
        this.lastAskedQuestion = null;
        this.askedQuestionIds = new HashSet<>();
        this.random = random;
    }
    
    /**
     * Add a question to the bank.
     * The question is automatically organized by its difficulty level.
     * 
     * @param question The question to add
     * @throws IllegalArgumentException if question is null
     */
    public void addQuestion(Question question) {
        if (question == null) {
            throw new IllegalArgumentException("Question cannot be null");
        }
        questionsByDifficulty.get(question.difficulty()).add(question);
    }
    
    /**
     * Remove a question from the bank by ID.
     * 
     * @param questionId The ID of the question to remove
     * @return true if a question was removed, false otherwise
     */
    public boolean removeQuestion(int questionId) {
        for (List<Question> questions : questionsByDifficulty.values()) {
            if (questions.removeIf(q -> q.id() == questionId)) {
                // Clear lastAskedQuestion if it was removed
                if (lastAskedQuestion != null && lastAskedQuestion.id() == questionId) {
                    lastAskedQuestion = null;
                }
                return true;
            }
        }
        return false;
    }
    
    /**
     * Get a random question from the entire bank.
     * Implements FR-QBANK-004: Avoids immediate repetition.
     * 
     * @return Optional containing a random question, or empty if bank is empty
     */
    public Optional<Question> getRandomQuestion() {
        List<Question> allQuestions = getAllQuestions();
        if (allQuestions.isEmpty()) {
            return Optional.empty();
        }
        
        return selectRandomAvoidingRepetition(allQuestions);
    }
    
    /**
     * Get a random question of a specific difficulty level.
     * Implements FR-QBANK-004: Avoids immediate repetition within the difficulty.
     * 
     * @param difficulty The desired question difficulty
     * @return Optional containing a random question of that difficulty, or empty if none available
     */
    public Optional<Question> getRandomQuestion(QuestionDifficulty difficulty) {
        if (difficulty == null) {
            return getRandomQuestion();
        }
        
        List<Question> questions = questionsByDifficulty.get(difficulty);
        if (questions.isEmpty()) {
            LOGGER.warning("No questions available for difficulty: " + difficulty);
            return Optional.empty();
        }
        
        return selectRandomAvoidingRepetition(questions);
    }
    
    /**
     * Select a random question from a list, avoiding all previously asked questions in session.
     * Implements FR-QBANK-004: Avoids repetition within the entire game session.
     * 
     * @param questions The list to select from
     * @return Optional containing the selected question
     */
    private Optional<Question> selectRandomAvoidingRepetition(List<Question> questions) {
        if (questions.isEmpty()) {
            return Optional.empty();
        }
        
        // Filter out all previously asked questions in this session
        List<Question> candidates = new ArrayList<>(questions);
        candidates.removeIf(q -> askedQuestionIds.contains(q.id()));
        
        // If all questions have been asked, reset and use full list (fallback for edge case)
        if (candidates.isEmpty()) {
            LOGGER.info("All questions have been asked this session, resetting session history");
            askedQuestionIds.clear();
            candidates = new ArrayList<>(questions);
        }
        
        Question selected = candidates.get(random.nextInt(candidates.size()));
        lastAskedQuestion = selected;
        askedQuestionIds.add(selected.id());
        return Optional.of(selected);
    }
    
    /**
     * Get all questions in the bank.
     * 
     * @return Unmodifiable list of all questions
     */
    public List<Question> getAllQuestions() {
        List<Question> allQuestions = new ArrayList<>();
        for (List<Question> questions : questionsByDifficulty.values()) {
            allQuestions.addAll(questions);
        }
        return Collections.unmodifiableList(allQuestions);
    }
    
    /**
     * Get all questions of a specific difficulty.
     * 
     * @param difficulty The difficulty level
     * @return Unmodifiable list of questions at that difficulty
     */
    public List<Question> getQuestions(QuestionDifficulty difficulty) {
        return Collections.unmodifiableList(questionsByDifficulty.get(difficulty));
    }
    
    /**
     * Get total question count in the bank.
     * 
     * @return Total number of questions
     */
    public int getQuestionCount() {
        int count = 0;
        for (List<Question> questions : questionsByDifficulty.values()) {
            count += questions.size();
        }
        return count;
    }
    
    /**
     * Get question count for a specific difficulty.
     * 
     * @param difficulty The difficulty level
     * @return Number of questions at that difficulty
     */
    public int getQuestionCount(QuestionDifficulty difficulty) {
        return questionsByDifficulty.get(difficulty).size();
    }
    
    /**
     * Check if the bank is empty.
     * 
     * @return true if no questions are in the bank
     */
    public boolean isEmpty() {
        return getQuestionCount() == 0;
    }
    
    /**
     * Validate that the bank meets minimum requirements.
     * Implements FR-QBANK-006: At least 20 total questions with 5 per difficulty level.
     * All difficulty levels (EASY, INTERMEDIATE, HARD, EXPERT) must have at least 5 questions.
     * 
     * @return true if the bank is valid, false otherwise
     */
    public boolean isValid() {
        // Check total count
        if (getQuestionCount() < MIN_TOTAL_QUESTIONS) {
            return false;
        }
        
        // Check each difficulty has minimum (including EXPERT)
        for (QuestionDifficulty difficulty : QuestionDifficulty.values()) {
            if (getQuestionCount(difficulty) < MIN_QUESTIONS_PER_DIFFICULTY) {
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Get validation status message.
     * Useful for displaying warnings to users.
     * Shows detailed breakdown of all deficiencies with explanations.
     * All difficulty levels must have at least 5 questions.
     * 
     * @return A message describing validation status with explanations
     */
    public String getValidationMessage() {
        int total = getQuestionCount();
        StringBuilder issues = new StringBuilder();
        
        // Check total count
        if (total < MIN_TOTAL_QUESTIONS) {
            issues.append(String.format("• Need %d more questions to reach minimum of %d total (currently %d)\n", 
                MIN_TOTAL_QUESTIONS - total, MIN_TOTAL_QUESTIONS, total));
        }
        
        // Check each difficulty (including EXPERT)
        for (QuestionDifficulty difficulty : QuestionDifficulty.values()) {
            int count = getQuestionCount(difficulty);
            if (count < MIN_QUESTIONS_PER_DIFFICULTY) {
                issues.append(String.format("• %s difficulty needs %d more question%s (currently %d, minimum %d required)\n", 
                    difficulty.name(), 
                    MIN_QUESTIONS_PER_DIFFICULTY - count,
                    (MIN_QUESTIONS_PER_DIFFICULTY - count > 1 ? "s" : ""),
                    count, 
                    MIN_QUESTIONS_PER_DIFFICULTY));
            }
        }
        
        if (issues.length() > 0) {
            return issues.toString().trim();
        }
        
        return "Question bank is valid (" + total + " questions).";
    }
    
    /**
     * Get a summary of question counts per difficulty.
     * Useful for displaying stats in the admin panel.
     * 
     * @return A formatted string showing counts per difficulty
     */
    public String getStatsSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Total: %d/%d", getQuestionCount(), MIN_TOTAL_QUESTIONS));
        for (QuestionDifficulty difficulty : QuestionDifficulty.values()) {
            int count = getQuestionCount(difficulty);
            sb.append(String.format(" | %s: %d/%d", difficulty.name(), count, MIN_QUESTIONS_PER_DIFFICULTY));
        }
        return sb.toString();
    }
    
    /**
     * Clear all questions from the bank.
     */
    public void clear() {
        for (List<Question> questions : questionsByDifficulty.values()) {
            questions.clear();
        }
        lastAskedQuestion = null;
        askedQuestionIds.clear();
    }
    
    /**
     * Reset the session history of asked questions.
     * Should be called when starting a new game to allow all questions to be asked again.
     */
    public void resetSessionHistory() {
        askedQuestionIds.clear();
        lastAskedQuestion = null;
    }
    
    /**
     * Get the last asked question.
     * Useful for testing anti-repetition logic.
     * 
     * @return The last asked question, or null if none
     */
    public Question getLastAskedQuestion() {
        return lastAskedQuestion;
    }
}

