package com.minesweeper.utils;

import com.minesweeper.model.tile.TileType;
import java.util.Set;

/**
 * Utility class for application constants.
 * Contains game configuration values for different difficulty levels and scoring rules.
 */
public class Constants {
    
    // Private constructor to prevent instantiation
    private Constants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }
    
    // Board dimensions
    public static final int EASY_BOARD_SIZE = 9;
    public static final int MEDIUM_BOARD_SIZE = 13;
    public static final int HARD_BOARD_SIZE = 16;
    
    // Mine counts per difficulty
    public static final int EASY_MINE_COUNT = 10;
    public static final int MEDIUM_MINE_COUNT = 26;
    public static final int HARD_MINE_COUNT = 44;
    
    // Special tile counts per difficulty
    public static final int EASY_SPECIAL_TILES = 6;
    public static final int MEDIUM_SPECIAL_TILES = 7;
    public static final int HARD_SPECIAL_TILES = 11;
    
    // Starting hearts (shared lives) per difficulty
    public static final int EASY_STARTING_HEARTS = 10;
    public static final int MEDIUM_STARTING_HEARTS = 8;
    public static final int HARD_STARTING_HEARTS = 6;
    
    // Hint points - points added when using a hint
    public static final int EASY_HINT_ADD_POINTS = 5;
    public static final int MEDIUM_HINT_ADD_POINTS = 8;
    public static final int HARD_HINT_ADD_POINTS = 12;
    
    // Correct hint bonus points
    public static final int EASY_CORRECT_HINT_POINTS = 8;
    public static final int MEDIUM_CORRECT_HINT_POINTS = 12;
    public static final int HARD_CORRECT_HINT_POINTS = 16;
    
    // Incorrect hint penalty points
    public static final int EASY_INCORRECT_HINT_POINTS = -8;
    public static final int MEDIUM_INCORRECT_HINT_POINTS = -12;
    public static final int HARD_INCORRECT_HINT_POINTS = -16;
    
    // Surprise tile points (Good/Bad effect values)
    public static final int EASY_SURPRISE_POINTS = 8;
    public static final int MEDIUM_SURPRISE_POINTS = 12;
    public static final int HARD_SURPRISE_POINTS = 16;
    
    // Tile action points
    public static final int REVEAL_TILE_POINTS = 1;       // Points for revealing any tile
    public static final int REMOVE_TILE_PENALTY = -3;     // Penalty for removing a tile
    public static final int MINE_REVEAL_POINTS = 1;       // Points gained when revealing a mine
    public static final int MINE_FLAG_POINTS = 1;         // Points for correctly flagging a mine
    
    // Game over threshold
    public static final int GAME_OVER_HEARTS = -10;       // Game ends when hearts drop below this value
    
    // Maximum hearts cap (FR-SCORE-009)
    public static final int MAX_HEARTS = 10;
    
    // Activation costs for Question/Surprise tiles (FR-SCORE-007)
    // These also serve as points-per-heart conversion rates
    public static final int EASY_ACTIVATION_COST = 5;
    public static final int MEDIUM_ACTIVATION_COST = 8;
    public static final int HARD_ACTIVATION_COST = 12;
    
    // Number of players
    public static final int NUMBER_OF_PLAYERS = 2;
    
    // Adjacent cell offsets for mine counting (8 directions)
    public static final int[][] NEIGHBOR_OFFSETS = {
        {-1, -1}, {-1, 0}, {-1, 1},  // Top row
        {0, -1},           {0, 1},    // Same row
        {1, -1},  {1, 0},  {1, 1}     // Bottom row
    };
    
    // Tile types that trigger flood reveal (tiles with 0 adjacent mines)
    public static final Set<TileType> FLOOD_TYPES = Set.of(TileType.EMPTY);
    
    // ==================== Admin Authentication (FR-UI-008) ====================
    // Configurable admin credentials for Question Management access
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "admin123";
}

