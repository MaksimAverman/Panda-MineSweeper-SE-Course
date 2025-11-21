package com.minesweeper.model.tile;

/**
 * Enum representing the current state of a tile in the game.
 * A tile can be hidden (not yet revealed), revealed (content visible), or flagged (marked by player).
 */
public enum TileState {
    
    /**
     * Tile is hidden and its content is not visible to the player
     */
    HIDDEN,
    
    /**
     * Tile has been revealed and its content is visible
     */
    REVEALED,
    
    /**
     * Tile has been flagged by the player (suspected mine)
     */
    FLAGGED
}

