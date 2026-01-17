package com.minesweeper.model;

import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.init.GameInitializer;
import com.minesweeper.model.init.StandardGameInitializer;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import com.minesweeper.utils.Constants;
import com.minesweeper.model.GameRecord;

/**
 * GameManager orchestrates the overall game lifecycle and player management.
 * Acts as the primary Model component, managing game state and business logic.
 * Implements FR-INIT-001, FR-INIT-002: Game initialization logic with player configuration.
 * Follows MVC: This is a Model component that manages game state and business logic.
 */
public class GameManager {
    
    // Game State Fields (formerly in Game)
    private GameBoard player1Board;
    private GameBoard player2Board;
    private String player1Name;
    private String player2Name;
    private ScoreLifeManager scoreLifeManager;
    private Difficulty difficulty;
    private int activePlayer; // 1 or 2

    // Application State
    private Player player1Obj;
    private Player player2Obj;
    private GameState gameState;
    
    // Template Method Pattern: Game Initializer
    private final GameInitializer gameInitializer;
    
    /**
     * Enum representing the overall state of the game application.
     */
    public enum GameState {
        /** No game is currently active - showing main menu */
        MENU,
        /** Game setup in progress - collecting player names and difficulty */
        SETUP,
        /** Game is actively being played */
        PLAYING,
        /** Game has ended - showing results */
        GAME_OVER
    }
    
    /**
     * Constructor for GameManager.
     * Initializes the manager in MENU state with the standard game initializer.
     */
    public GameManager() {
        this.gameInitializer = new StandardGameInitializer();
        this.gameState = GameState.MENU;
        clearGameState();
    }
    
    /**
     * Constructor for GameManager with a custom initializer.
     * Allows for different game initialization strategies (Template Method pattern).
     * 
     * @param initializer The GameInitializer to use for game setup
     * @throws IllegalArgumentException if initializer is null
     */
    public GameManager(GameInitializer initializer) {
        if (initializer == null) {
            throw new IllegalArgumentException("GameInitializer cannot be null");
        }
        this.gameInitializer = initializer;
        this.gameState = GameState.MENU;
        clearGameState();
    }

    private void clearGameState() {
        this.player1Board = null;
        this.player2Board = null;
        this.player1Name = null;
        this.player2Name = null;
        this.scoreLifeManager = null;
        this.difficulty = null;
        this.activePlayer = 0;
        this.player1Obj = null;
        this.player2Obj = null;
    }
    
    /**
     * Start a new game with the specified difficulty and player names.
     * Uses the Template Method pattern via GameInitializer to set up the game.
     * Implements FR-INIT-002: Accept two player names and difficulty selection,
     * then create new game with specified parameters.
     * 
     * @param difficulty The difficulty level for the game
     * @param player1Name The name of player 1
     * @param player2Name The name of player 2
     * @throws IllegalArgumentException if player names are null/empty or difficulty is null
     */
    public void startNewGame(Difficulty difficulty, String player1Name, String player2Name) {
        // Store player names for later access
        this.player1Name = player1Name;
        this.player2Name = player2Name;
        
        // Reset question session history for the new game
        getSysData().getQuestionBank().resetSessionHistory();
        
        // Delegate to the GameInitializer (Template Method pattern)
        gameInitializer.initializeGame(this, difficulty, player1Name, player2Name);
    }
    
    /**
     * Reset the current game with the same player names and difficulty.
     * Implements FR-INIT-007: Reset Current Game functionality.
     * 
     * @throws IllegalStateException if no game exists to reset
     */
    public void resetCurrentGame() {
        if (difficulty == null) {
             throw new IllegalStateException("No game exists to reset");
        }
        
        // Start a new game with the same parameters
        startNewGame(this.difficulty, this.player1Name, this.player2Name);
    }
    
    /**
     * End the current game and transition to GAME_OVER state.
     * Implements FR-END-003: Auto-reveal all tiles on game finish.
     * Implements FR-END-004: Convert remaining hearts to score (heart = activation cost).
     * Implements FR-END-006: Save game results to history.
     * 
     * @throws IllegalStateException if no game is currently active
     */
    public void endGame() {
        if (difficulty == null) {
            throw new IllegalStateException("No game is currently active");
        }
        
        // Determine outcome before any state changes
        boolean victory = isVictory();
        
        // 1. Reveal all tiles on both boards
        if (player1Board != null) {
            player1Board.revealAllTiles();
        }
        if (player2Board != null) {
            player2Board.revealAllTiles();
        }
        
        // 2. Convert remaining hearts to score (each heart = activation cost points)
        if (scoreLifeManager != null && victory) {
            int remainingHearts = scoreLifeManager.hearts();
            int pointsPerHeart = difficulty.getActivationCost();
            int bonusPoints = remainingHearts * pointsPerHeart;
            
            if (bonusPoints > 0) {
                scoreLifeManager.addPoints(bonusPoints);
            }
        }
        
        // 3. Save game result to history (FR-END-006)
        saveGameToHistory(victory ? "Victory" : "Defeat");
        
        this.gameState = GameState.GAME_OVER;
    }
    
    /**
     * Return to the main menu, clearing the current game.
     * Implements FR-MENU-001: Main menu navigation.
     */
    public void returnToMenu() {
        clearGameState();
        this.gameState = GameState.MENU;
    }
    
    /**
     * Transition to the setup state for configuring a new game.
     * Implements FR-INIT-001A: Display setup dialog.
     */
    public void enterSetup() {
        this.gameState = GameState.SETUP;
    }
    
    // --- Game Logic Methods (Moved from Game.java) ---

    /**
     * Get the board for a specific player.
     * 
     * @param playerNum The player number (1 or 2)
     * @return The GameBoard for the specified player
     * @throws IllegalArgumentException if playerNum is not 1 or 2
     */
    public GameBoard getBoard(int playerNum) {
        if (playerNum == 1) {
            return player1Board;
        } else if (playerNum == 2) {
            return player2Board;
        } else {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNum);
        }
    }

    /**
     * Switch the turn to the other player.
     */
    public void switchTurn() {
        activePlayer = (activePlayer == 1) ? 2 : 1;
        notifyTurnChanged();
    }

    /**
     * @return The current shared score
     */
    public int getSharedScore() {
        return scoreLifeManager != null ? scoreLifeManager.score() : 0;
    }

    /**
     * @return The current shared hearts (lives)
     */
    public int getSharedHearts() {
        return scoreLifeManager != null ? scoreLifeManager.hearts() : 0;
    }

    /**
     * @return The maximum possible hearts (lives)
     */
    public int getMaxHearts() {
        return scoreLifeManager != null ? scoreLifeManager.maxHearts() : 10;
    }

    /**
     * Modify the shared score by a specified amount.
     * Can be positive (adding points) or negative (penalty).
     * Implements FR-SCORE-008: Score floor enforcement with heart conversion.
     * 
     * @param points The points to add or subtract
     */
    public void modifyScore(int points) {
        if (scoreLifeManager != null) {
            scoreLifeManager.addPoints(points);
            notifyScoreChanged();
            updateGameState();
        }
    }

    /**
     * Modify the shared hearts by a specified amount.
     * Can be positive (gaining lives) or negative (losing lives).
     * Implements FR-SCORE-009: Hearts cap with excess-to-points conversion.
     * 
     * @param hearts The hearts to add or subtract
     */
    public void modifyHearts(int hearts) {
        if (scoreLifeManager != null) {
            if (hearts > 0) {
                scoreLifeManager.addHearts(hearts);
            } else if (hearts < 0) {
                scoreLifeManager.removeHearts(-hearts);
            }
            notifyLivesChanged();
            updateGameState();
        }
    }

    /**
     * Try to spend points (e.g., for activation costs).
     * Implements FR-QUEST-002, FR-SURP-002: Verify sufficient score.
     * 
     * @param amount Points to spend
     * @return true if sufficient points and successfully spent, false otherwise
     */
    public boolean trySpendPoints(int amount) {
        boolean success = scoreLifeManager != null && scoreLifeManager.trySpendPoints(amount);
        if (success) {
            updateGameState();
        }
        return success;
    }

    /**
     * Get the ScoreLifeManager instance (for testing/internal use).
     * 
     * @return The ScoreLifeManager
     */
    public ScoreLifeManager getScoreLifeManager() {
        return scoreLifeManager;
    }

    /**
     * Toggle a flag on the active player's board.
     *
     * @param row row index
     * @param col column index
     * @return true if the tile changed state, false otherwise
     */
    public boolean toggleFlagForActivePlayer(int row, int col) {
        if (!isGameActive()) {
            throw new IllegalStateException("Cannot toggle flag without an active game");
        }

        GameBoard board = getBoard(activePlayer);
        Tile tile = board.getTile(row, col);
        
        // 1. If Hidden Mine -> Reveal it, +3 Points
        // 2. If Hidden Safe -> Flag it, -3 Points
        // 3. If Flagged -> Unflag, Refund 3 Points (neutralizes the penalty?)
        //    Actually if we unflag, we should probably just reverse the action.
        
        if (tile.isHidden()) {
            if (tile.getType() == TileType.MINE) {
                // Reveal Mine, +3 Points
                if (tile instanceof com.minesweeper.model.tile.MineTile) {
                    ((com.minesweeper.model.tile.MineTile) tile).setDefused(true);
                }
                tile.reveal(); 
                modifyScore(3);
                
                // Update counters
                board.updateUnrevealedMineCount(-1);
                board.decrementRemainingFlags(); // Treat as "found/flagged" for counter purposes
                
                updateGameState();
                return true; 
            } else {
                // Flag Safe Tile, -3 Points
                boolean changed = board.toggleFlag(row, col);
                if (changed) {
                    modifyScore(-3);
                    updateGameState();
                }
                return changed;
            }
        } 
        else if (tile.isFlagged()) {
             // Unflagging - No point refund (Penalty is permanent)
             boolean changed = board.toggleFlag(row, col);
             if (changed) {
                 updateGameState();
             }
             return changed;
        }
        
        return false;
    }

    /**
     * Get remaining flags for a specific player.
     *
     * @param playerNum player number (1 or 2)
     * @return remaining flag count
     */
    public int getRemainingFlags(int playerNum) {
        return getBoard(playerNum).getRemainingFlags();
    }

    /**
     * Get unrevealed mine count for a specific player.
     *
     * @param playerNum player number (1 or 2)
     * @return unrevealed mine count
     */
    public int getUnrevealedMineCount(int playerNum) {
        return getBoard(playerNum).getUnrevealedMineCount();
    }

    /**
     * @return The name of player 1
     */
    public String getPlayer1Name() {
        return player1Name;
    }

    /**
     * @return The name of player 2
     */
    public String getPlayer2Name() {
        return player2Name;
    }

    /**
     * Get the name of a specific player.
     * 
     * @param playerNum The player number (1 or 2)
     * @return The name of the specified player
     * @throws IllegalArgumentException if playerNum is not 1 or 2
     */
    public String getPlayerName(int playerNum) {
        if (playerNum == 1) {
            return player1Name;
        } else if (playerNum == 2) {
            return player2Name;
        } else {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNum);
        }
    }

    /**
     * @return The difficulty level of this game
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    // --- Initialization Setters (Used by GameInitializer) ---
    
    /**
     * Set the difficulty level.
     * Package-private: Called by GameInitializer during game setup.
     * 
     * @param difficulty The difficulty level to set
     */
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
    
    /**
     * Set the ScoreLifeManager.
     * Package-private: Called by GameInitializer during game setup.
     * 
     * @param scoreLifeManager The ScoreLifeManager to set
     */
    public void setScoreLifeManager(ScoreLifeManager scoreLifeManager) {
        this.scoreLifeManager = scoreLifeManager;
    }
    
    /**
     * Set the game boards for both players.
     * Package-private: Called by GameInitializer during game setup.
     * 
     * @param player1Board The board for player 1
     * @param player2Board The board for player 2
     */
    public void setBoards(GameBoard player1Board, GameBoard player2Board) {
        this.player1Board = player1Board;
        this.player2Board = player2Board;
    }
    
    /**
     * Set the player objects for both players.
     * Package-private: Called by GameInitializer during game setup.
     * 
     * @param player1 Player 1 object
     * @param player2 Player 2 object
     */
    public void setPlayers(Player player1, Player player2) {
        this.player1Obj = player1;
        this.player2Obj = player2;
    }
    
    /**
     * Set the active player number.
     * Package-private: Called by GameInitializer during game setup.
     * 
     * @param playerNum The active player number (1 or 2)
     */
    public void setActivePlayer(int playerNum) {
        this.activePlayer = playerNum;
    }
    
    /**
     * Set the game state.
     * Package-private: Called by GameInitializer during game setup.
     * 
     * @param state The new game state
     */
    public void setGameState(GameState state) {
        this.gameState = state;
    }

    /**
     * Check if the game is over.
     * Implements FR-END-002: Game ends when hearts reach 0.
     * 
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
        return scoreLifeManager != null && scoreLifeManager.isOutOfHearts();
    }

    // --- Player Accessors (Updated) ---
    
    /**
     * Get player 1.
     * 
     * @return Player 1, or null if no game is active
     */
    public Player getPlayer1() {
        return player1Obj;
    }
    
    /**
     * Get player 2.
     * 
     * @return Player 2, or null if no game is active
     */
    public Player getPlayer2() {
        return player2Obj;
    }
    
    /**
     * Get a player by their player number.
     * 
     * @param playerNumber The player number (1 or 2)
     * @return The specified Player, or null if no game is active
     * @throws IllegalArgumentException if playerNumber is not 1 or 2
     */
    public Player getPlayer(int playerNumber) {
        if (playerNumber != 1 && playerNumber != 2) {
            throw new IllegalArgumentException("Player number must be 1 or 2, got: " + playerNumber);
        }
        return (playerNumber == 1) ? player1Obj : player2Obj;
    }
    
    /**
     * Get the active player (whose turn it is).
     * 
     * @return The active Player, or null if no game is active
     */
    public Player getActivePlayer() {
        if (difficulty == null) { // No game
            return null;
        }
        return getPlayer(activePlayer);
    }
    
    /**
     * Get the active player number.
     * 
     * @return 1 or 2, or 0 if no game is active
     */
    public int getActivePlayerNum() {
        return activePlayer;
    }
    
    /**
     * Get the current game state.
     * 
     * @return The current GameState
     */
    public GameState getGameState() {
        return gameState;
    }
    
    /**
     * Check if a game is currently active.
     * 
     * @return true if a game is active, false otherwise
     */
    public boolean isGameActive() {
        return gameState == GameState.PLAYING;
    }
    
    /**
     * Update game state based on game conditions.
     * Should be called after each action to check if game has ended.
     * Implements FR-END-001, FR-END-002: Game termination detection.
     */
    /**
     * Update game state based on game conditions.
     * Should be called after each action to check if game has ended.
     * Implements FR-END-001, FR-END-002: Game termination detection.
     * Note: Game saving to history is handled by endGame() after all calculations.
     */
    public void updateGameState() {
        if (gameState != GameState.PLAYING) return;

        boolean gameOver = isGameOver();
        boolean victory = isVictory();
        
        if (gameOver || victory) {
            this.gameState = GameState.GAME_OVER;
            // Note: Do NOT save here - endGame() handles saving after heart->points conversion
        }
    }

    /**
     * Save the current game result to history.
     */
    private void saveGameToHistory(String outcome) {
        GameRecord record = new GameRecord(
            player1Name,
            player2Name,
            difficulty.toString(), // Assuming Difficulty has nice toString or use name()
            getSharedScore(),
            outcome
        );
        SysData.getInstance().saveGame(record);
    }

    /**
     * Check if the game is won (all mines revealed on at least ONE board).
     * Victory occurs when either player clears all mines from their board.
     * 
     * @return true if victory condition met
     */
    public boolean isVictory() {
        if (player1Board == null || player2Board == null) return false;
        // Victory when ANY board has all mines revealed
        return player1Board.getUnrevealedMineCount() == 0 || 
               player2Board.getUnrevealedMineCount() == 0;
    }
    /**
     * Handle surprise tile activation.
     * Applies effect and returns the result message.
     * 
     * @param tile The surprise tile
     * @return The effect message
     */
    public String handleSurpriseActivation(com.minesweeper.model.tile.SurpriseTile tile) {
        if (!isGameActive()) return "Game not active";
        
        // Deduct cost first? Or is cost paid before calling this?
        // Logic suggests cost is paid in Controller upon confirmation.
        
        String result = tile.applyEffect(scoreLifeManager);
        updateGameState();
        return result;
    }
    
    // --- Observer Pattern Implementation ---
    
    private final java.util.List<com.minesweeper.model.observer.GameObserver> observers = new java.util.ArrayList<>();
    
    /**
     * Add an observer to the list.
     * 
     * @param observer The observer to add
     */
    public void addObserver(com.minesweeper.model.observer.GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    /**
     * Remove an observer from the list.
     * 
     * @param observer The observer to remove
     */
    public void removeObserver(com.minesweeper.model.observer.GameObserver observer) {
        observers.remove(observer);
    }
    
    /**
     * Notify all observers that the score has changed.
     */
    private void notifyScoreChanged() {
        int sharedScore = getSharedScore();
        // Assuming shared score strategy for now, so distinctScore is same or unused (0)
        // Adjust if we track individual scores later.
        for (com.minesweeper.model.observer.GameObserver o : observers) {
            o.onScoreChanged(sharedScore, sharedScore);
        }
    }
    
    /**
     * Notify all observers that lives (hearts) have changed.
     */
    private void notifyLivesChanged() {
        int hearts = getSharedHearts();
        int max = getMaxHearts();
        for (com.minesweeper.model.observer.GameObserver o : observers) {
            o.onLivesChanged(hearts, max);
        }
    }
    
    /**
     * Notify all observers that the turn has changed.
     */
    private void notifyTurnChanged() {
        for (com.minesweeper.model.observer.GameObserver o : observers) {
            o.onTurnChanged(activePlayer);
        }
    }
    
    /**
     * Notify all observers of a game message.
     */
    public void notifyGameMessage(String message) {
        for (com.minesweeper.model.observer.GameObserver o : observers) {
            o.onGameMessage(message);
        }
    }

    /**
     * Handle question tile answer.
     * 
     * @param correct true if answer was correct
     * @return Points change amount
     */
    public int handleQuestionAnswer(boolean correct) {
        if (!isGameActive()) return 0;
        
        int points;
        if (correct) {
            points = difficulty.getCorrectHintPoints();
        } else {
            points = difficulty.getIncorrectHintPoints();
        }
        
        modifyScore(points);
        updateGameState();
        return points;
    }
    
    /**
     * Get system data (questions).
     * 
     * @return The SysData instance
     */
    public SysData getSysData() {
        return SysData.getInstance();
    }
}
