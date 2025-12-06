package com.minesweeper.model;

import com.minesweeper.utils.Constants;

/**
 * Enum representing game difficulty levels with associated configuration parameters.
 * Each difficulty level defines board size, mine count, special tiles, starting hearts, and hint points.
 */
public enum Difficulty {
    
    /**
     * Easy difficulty: 9x9 board, 10 mines, 6 special tiles, 10 starting hearts
     */
    EASY(
        Constants.EASY_BOARD_SIZE,
        Constants.EASY_MINE_COUNT,
        Constants.EASY_SPECIAL_TILES,
        Constants.EASY_STARTING_HEARTS,
        Constants.EASY_HINT_ADD_POINTS,
        Constants.EASY_CORRECT_HINT_POINTS,
        Constants.EASY_INCORRECT_HINT_POINTS
    ),
    
    /**
     * Medium difficulty: 13x13 board, 26 mines, 7 special tiles, 8 starting hearts
     */
    MEDIUM(
        Constants.MEDIUM_BOARD_SIZE,
        Constants.MEDIUM_MINE_COUNT,
        Constants.MEDIUM_SPECIAL_TILES,
        Constants.MEDIUM_STARTING_HEARTS,
        Constants.MEDIUM_HINT_ADD_POINTS,
        Constants.MEDIUM_CORRECT_HINT_POINTS,
        Constants.MEDIUM_INCORRECT_HINT_POINTS
    ),
    
    /**
     * Hard difficulty: 16x16 board, 44 mines, 11 special tiles, 6 starting hearts
     */
    HARD(
        Constants.HARD_BOARD_SIZE,
        Constants.HARD_MINE_COUNT,
        Constants.HARD_SPECIAL_TILES,
        Constants.HARD_STARTING_HEARTS,
        Constants.HARD_HINT_ADD_POINTS,
        Constants.HARD_CORRECT_HINT_POINTS,
        Constants.HARD_INCORRECT_HINT_POINTS
    );
    
    private final int boardSize;
    private final int mineCount;
    private final int specialTileCount;
    private final int startingHearts;
    private final int hintAddPoints;
    private final int correctHintPoints;
    private final int incorrectHintPoints;
    
    /**
     * Constructor for Difficulty enum.
     * 
     * @param boardSize The size of the board (rows and columns)
     * @param mineCount The number of mines on the board
     * @param specialTileCount The number of special tiles (hints and questions)
     * @param startingHearts The initial number of shared hearts (lives)
     * @param hintAddPoints Points added when using a hint
     * @param correctHintPoints Points awarded for correct hint
     * @param incorrectHintPoints Points deducted for incorrect hint
     */
    Difficulty(int boardSize, int mineCount, int specialTileCount, int startingHearts,
               int hintAddPoints, int correctHintPoints, int incorrectHintPoints) {
        this.boardSize = boardSize;
        this.mineCount = mineCount;
        this.specialTileCount = specialTileCount;
        this.startingHearts = startingHearts;
        this.hintAddPoints = hintAddPoints;
        this.correctHintPoints = correctHintPoints;
        this.incorrectHintPoints = incorrectHintPoints;
    }
    
    /**
     * @return The board size (number of rows and columns)
     */
    public int getBoardSize() {
        return boardSize;
    }
    
    /**
     * @return The number of mines for this difficulty
     */
    public int getMineCount() {
        return mineCount;
    }
    
    /**
     * @return The number of special tiles for this difficulty
     */
    public int getSpecialTileCount() {
        return specialTileCount;
    }
    
    /**
     * @return The starting number of hearts (lives) for this difficulty
     */
    public int getStartingHearts() {
        return startingHearts;
    }
    
    /**
     * @return Points added when using a hint
     */
    public int getHintAddPoints() {
        return hintAddPoints;
    }
    
    /**
     * @return Points awarded for a correct hint
     */
    public int getCorrectHintPoints() {
        return correctHintPoints;
    }
    
    /**
     * @return Points deducted for an incorrect hint
     */
    public int getIncorrectHintPoints() {
        return incorrectHintPoints;
    }
    
    /**
     * Get the activation cost for Question/Surprise tiles.
     * Implements FR-SCORE-007: Activation cost depends on difficulty level.
     * 
     * @return The activation cost (Easy: 5, Medium: 8, Hard: 12 points)
     */
    public int getActivationCost() {
        return hintAddPoints; // Same value as hint points per specification
    }
    
    /**
     * Get the points-per-heart conversion rate for this difficulty.
     * Used for score floor enforcement (FR-SCORE-008) and hearts cap (FR-SCORE-009).
     * 
     * @return The conversion rate (Easy: 5, Medium: 8, Hard: 12 points per heart)
     */
    public int getPointsPerHeart() {
        return hintAddPoints; // Same rate as activation cost per specification
    }
}

