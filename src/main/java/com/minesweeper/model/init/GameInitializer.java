package com.minesweeper.model.init;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.Player;
import com.minesweeper.model.ScoreLifeManager;
import com.minesweeper.model.board.GameBoard;

/**
 * Abstract class that defines the template method for game initialization.
 * Implements the Template Method design pattern to standardize game setup.
 * 
 * The template method {@link #initializeGame} defines the skeleton algorithm
 * for setting up a game, while allowing subclasses to customize specific steps.
 * 
 * This pattern allows for:
 * - Consistent initialization flow across different game modes
 * - Easy extension for future game variants
 * - Clear separation of initialization concerns
 * 
 * @see StandardGameInitializer for the default implementation
 */
public abstract class GameInitializer {
    
    /**
     * Template method that defines the skeleton algorithm for game initialization.
     * This method is final to ensure the algorithm structure is preserved.
     * 
     * The initialization flow:
     * 1. Validate parameters
     * 2. Initialize shared resources (score/life manager)
     * 3. Create game boards
     * 4. Create players
     * 5. Finalize setup (set active player and game state)
     * 
     * @param manager The GameManager instance to initialize
     * @param difficulty The difficulty level for the game
     * @param player1Name The name of player 1
     * @param player2Name The name of player 2
     * @throws IllegalArgumentException if parameters are invalid
     */
    public final void initializeGame(GameManager manager, Difficulty difficulty, 
                                      String player1Name, String player2Name) {
        validateParameters(difficulty, player1Name, player2Name);
        initializeSharedResources(manager, difficulty);
        createBoards(manager, difficulty);
        createPlayers(manager, player1Name, player2Name);
        finalizeSetup(manager);
    }
    
    /**
     * Validate the initialization parameters.
     * Default implementation validates that difficulty and player names are not null/empty.
     * 
     * @param difficulty The difficulty level
     * @param player1Name The name of player 1
     * @param player2Name The name of player 2
     * @throws IllegalArgumentException if any parameter is invalid
     */
    protected void validateParameters(Difficulty difficulty, String player1Name, String player2Name) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null");
        }
        if (player1Name == null || player1Name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player 1 name cannot be null or empty");
        }
        if (player2Name == null || player2Name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player 2 name cannot be null or empty");
        }
    }
    
    /**
     * Initialize shared resources such as the ScoreLifeManager.
     * This is an abstract method (hook) that must be implemented by subclasses.
     * 
     * @param manager The GameManager instance
     * @param difficulty The difficulty level
     */
    protected abstract void initializeSharedResources(GameManager manager, Difficulty difficulty);
    
    /**
     * Create the game boards for both players.
     * Default implementation creates two independent GameBoard instances.
     * 
     * @param manager The GameManager instance
     * @param difficulty The difficulty level
     */
    protected void createBoards(GameManager manager, Difficulty difficulty) {
        GameBoard player1Board = new GameBoard(difficulty);
        GameBoard player2Board = new GameBoard(difficulty);
        manager.setBoards(player1Board, player2Board);
    }
    
    /**
     * Create the Player objects for both players.
     * Default implementation creates Player instances associated with their boards.
     * 
     * @param manager The GameManager instance
     * @param player1Name The name of player 1
     * @param player2Name The name of player 2
     */
    protected void createPlayers(GameManager manager, String player1Name, String player2Name) {
        GameBoard player1Board = manager.getBoard(1);
        GameBoard player2Board = manager.getBoard(2);
        
        Player player1 = new Player(1, player1Name, player1Board);
        Player player2 = new Player(2, player2Name, player2Board);
        
        manager.setPlayers(player1, player2);
    }
    
    /**
     * Finalize the game setup by setting active player and game state.
     * Default implementation sets player 1 as active and state to PLAYING.
     * 
     * @param manager The GameManager instance
     */
    protected void finalizeSetup(GameManager manager) {
        manager.setActivePlayer(1);
        manager.setGameState(GameManager.GameState.PLAYING);
    }
}

