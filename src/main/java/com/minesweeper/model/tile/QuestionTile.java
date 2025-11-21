package com.minesweeper.model.tile;

/**
 * Represents a question mark tile that reveals the category of the tile.
 * This is a special tile type that will be fully implemented in a future iteration.
 * Provides minimal implementation for compilation purposes.
 */
public class QuestionTile extends Tile implements ActivatableTile {
    
    private boolean activated;
    
    /**
     * Constructor for QuestionTile.
     * 
     * @param row The row position of the tile
     * @param col The column position of the tile
     */
    public QuestionTile(int row, int col) {
        super(row, col, TileType.QUESTION);
        this.activated = false;
    }
    
    /**
     * Activate the question tile to reveal the category.
     * TODO: Full implementation in future iteration
     * 
     * @return true if activation was successful
     */
    @Override
    public boolean activate() {
        if (!activated && !isRevealed()) {
            activated = true;
            return true;
        }
        return false;
    }
    
    /**
     * Check if this tile has been activated.
     * 
     * @return true if activated, false otherwise
     */
    @Override
    public boolean isActivated() {
        return activated;
    }
    
    /**
     * Get points for this tile.
     * TODO: Implement proper scoring in future iteration
     * 
     * @return Points for this tile
     */
    @Override
    public int getPoints() {
        return 0; // TODO: Implement proper scoring
    }
}

