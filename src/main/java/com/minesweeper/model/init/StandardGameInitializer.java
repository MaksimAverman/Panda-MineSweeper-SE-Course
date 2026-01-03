package com.minesweeper.model.init;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.ScoreLifeManager;

/**
 * Standard implementation of GameInitializer for the classic Minesweeper game mode.
 * 
 * This class provides the default initialization behavior that was previously
 * embedded directly in GameManager.startNewGame(). It implements the abstract
 * {@link #initializeSharedResources} method to create the ScoreLifeManager.
 * 
 * The Template Method pattern allows this implementation to be swapped out
 * for alternative game modes in the future (e.g., timed mode, survival mode)
 * while maintaining the same initialization skeleton.
 * 
 * Implements:
 * - FR-INIT-001: Game initialization logic
 * - FR-INIT-002: Player configuration
 * - FR-INIT-003: Board creation with randomized mine placement
 * - FR-INIT-004: Shared resources initialization
 * 
 * @see GameInitializer
 */
public class StandardGameInitializer extends GameInitializer {
    
    /**
     * Initialize shared resources for the standard game mode.
     * Creates a ScoreLifeManager with the specified difficulty settings.
     * 
     * Implements FR-INIT-004: Shared resource initialization including
     * score tracking and life management based on difficulty level.
     * 
     * @param manager The GameManager instance
     * @param difficulty The difficulty level determining starting hearts and conversion rates
     */
    @Override
    protected void initializeSharedResources(GameManager manager, Difficulty difficulty) {
        ScoreLifeManager scoreLifeManager = new ScoreLifeManager(difficulty);
        manager.setScoreLifeManager(scoreLifeManager);
        manager.setDifficulty(difficulty);
    }
}

