package com.minesweeper.model.tile;

import com.minesweeper.utils.Constants;

/**
 * Represents a mine tile in the game.
 * Revealing a mine causes the player to lose 1 life but awards points for discovering it.
 * Flagging a mine correctly gives bonus points.
 */
public class MineTile extends Tile {
    
    /**
     * Constructor for MineTile.
     * 
     * @param row The row position of the tile
     * @param col The column position of the tile
     */
    public MineTile(int row, int col) {
        super(row, col, TileType.MINE);
    }
    
    private boolean defused = false;
    
    /**
     * Get the points for revealing this mine tile.
     * According to specifications: revealing a mine gives +1 point (but costs 1 life).
     * 
     * @return Points awarded for revealing this mine tile
     */
    @Override
    public int getPoints() {
        return Constants.MINE_REVEAL_POINTS;
    }
    
    /**
     * Set the defused state of this mine.
     * 
     * @param defused true if the mine was safely defused/flagged
     */
    public void setDefused(boolean defused) {
        this.defused = defused;
    }
    
    /**
     * Check if this mine was defused.
     * 
     * @return true if defused, false otherwise
     */
    public boolean isDefused() {
        return defused;
    }
}

