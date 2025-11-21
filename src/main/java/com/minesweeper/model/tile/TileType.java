package com.minesweeper.model.tile;

/**
 * Enum representing the type of content a tile contains.
 * Different tile types have different behaviors and scoring rules.
 */
public enum TileType {
    
    /**
     * Tile contains a mine (bomb). Revealing loses a life but gains points.
     */
    MINE,
    
    /**
     * Tile displays a number indicating adjacent mines (1-8)
     */
    NUMBER,
    
    /**
     * Tile is empty with no adjacent mines
     */
    EMPTY,
    
    /**
     * Tile contains a question mark that reveals tile category
     */
    QUESTION,
    
    /**
     * Tile contains a surprise/hint that reveals content of chosen tile
     */
    SURPRISE
}

