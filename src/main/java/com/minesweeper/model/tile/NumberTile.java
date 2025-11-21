package com.minesweeper.model.tile;

import com.minesweeper.utils.Constants;

/**
 * Represents a numbered tile that displays the count of adjacent mines (1-8).
 * Revealing this tile awards points. Removing it (incorrect action) incurs a penalty.
 */
public class NumberTile extends Tile {
    
    private final int adjacentMineCount;
    
    /**
     * Constructor for NumberTile.
     * 
     * @param row The row position of the tile
     * @param col The column position of the tile
     * @param adjacentMineCount The number of mines adjacent to this tile (1-8)
     * @throws IllegalArgumentException if adjacentMineCount is not between 1 and 8
     */
    public NumberTile(int row, int col, int adjacentMineCount) {
        super(row, col, TileType.NUMBER);
        
        if (adjacentMineCount < 1 || adjacentMineCount > 8) {
            throw new IllegalArgumentException(
                "Adjacent mine count must be between 1 and 8, got: " + adjacentMineCount
            );
        }
        
        this.adjacentMineCount = adjacentMineCount;
    }
    
    /**
     * Get the number of mines adjacent to this tile.
     * 
     * @return The count of adjacent mines (1-8)
     */
    public int getAdjacentMineCount() {
        return adjacentMineCount;
    }
    
    /**
     * Get the points for revealing this numbered tile.
     * According to specifications: revealing a numbered tile gives +1 point.
     * 
     * @return Points awarded for revealing this tile
     */
    @Override
    public int getPoints() {
        return Constants.REVEAL_TILE_POINTS;
    }
}

