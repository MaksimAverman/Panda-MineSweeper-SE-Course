package com.minesweeper.model.tile;

/**
 * Interface for tiles that can be activated with special behaviors.
 * Implemented by Question and Surprise tiles.
 */
public interface ActivatableTile {
    
    /**
     * Activate the special tile behavior.
     * 
     * @return true if activation was successful, false otherwise
     */
    boolean activate();
    
    /**
     * Check if this tile has already been activated.
     * 
     * @return true if activated, false otherwise
     */
    boolean isActivated();
}

