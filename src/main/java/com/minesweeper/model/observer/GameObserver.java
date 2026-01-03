package com.minesweeper.model.observer;

/**
 * Interface for objects that want to be notified of game state changes.
 * Part of the Observer Design Pattern.
 * 
 * Implements loose coupling between the Model (GameManager) and View (StatsPanel).
 */
public interface GameObserver {
    
    /**
     * Called when the score changes.
     * 
     * @param distinctScore The score for the specific player (if applicable, or shared)
     * @param sharedScore The total shared score
     */
    void onScoreChanged(int distinctScore, int sharedScore);
    
    /**
     * Called when lives (hearts) change.
     * 
     * @param currentHearts Current number of hearts
     * @param maxHearts Maximum number of hearts
     */
    void onLivesChanged(int currentHearts, int maxHearts);
    
    /**
     * Called when the active player changes.
     * 
     * @param activePlayer The number of the new active player (1 or 2)
     */
    void onTurnChanged(int activePlayer);
    
    /**
     * Called when a system message needs to be displayed.
     * 
     * @param message The message to display
     */
    void onGameMessage(String message);
}
