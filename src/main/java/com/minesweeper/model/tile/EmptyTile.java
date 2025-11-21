package com.minesweeper.model.tile;

import com.minesweeper.utils.Constants;

/**
 * Represents an empty tile with no adjacent mines.
 * Revealing this tile awards points. Removing it (incorrect action) incurs a penalty.
 * Empty tiles are candidates for replacement with special tiles (question or surprise).
 */
public class EmptyTile extends Tile {
    
    /**
     * Constructor for EmptyTile.
     * 
     * @param row The row position of the tile
     * @param col The column position of the tile
     */
    public EmptyTile(int row, int col) {
        super(row, col, TileType.EMPTY);
    }
    
    /**
     * Get the points for revealing this empty tile.
     * According to specifications: revealing an empty tile gives +1 point.
     * 
     * @return Points awarded for revealing this tile
     */
    @Override
    public int getPoints() {
        return Constants.REVEAL_TILE_POINTS;
    }
}

