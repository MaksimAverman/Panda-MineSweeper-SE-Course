package com.minesweeper.model.tile;

/**
 * Abstract base class representing a tile in the game board.
 * Each tile has a position, state, and type. Subclasses define specific tile behaviors.
 * Follows Open/Closed Principle: open for extension via inheritance, closed for modification.
 */
public abstract class Tile {
    
    private final int row;
    private final int col;
    private TileState state;
    private final TileType type;
    
    /**
     * Constructor for Tile.
     * 
     * @param row The row position of the tile (0-indexed)
     * @param col The column position of the tile (0-indexed)
     * @param type The type of tile content
     */
    protected Tile(int row, int col, TileType type) {
        this.row = row;
        this.col = col;
        this.type = type;
        this.state = TileState.HIDDEN; // All tiles start hidden
    }
    
    /**
     * @return The row position of this tile
     */
    public int getRow() {
        return row;
    }
    
    /**
     * @return The column position of this tile
     */
    public int getCol() {
        return col;
    }
    
    /**
     * @return The current state of this tile (HIDDEN, REVEALED, or FLAGGED)
     */
    public TileState getState() {
        return state;
    }
    
    /**
     * @return The type of this tile (MINE, NUMBER, EMPTY, etc.)
     */
    public TileType getType() {
        return type;
    }
    
    /**
     * Check if this tile has been revealed.
     * 
     * @return true if the tile is revealed, false otherwise
     */
    public boolean isRevealed() {
        return state == TileState.REVEALED;
    }
    
    /**
     * Check if this tile has been flagged.
     * 
     * @return true if the tile is flagged, false otherwise
     */
    public boolean isFlagged() {
        return state == TileState.FLAGGED;
    }
    
    /**
     * Check if this tile is hidden.
     * 
     * @return true if the tile is hidden, false otherwise
     */
    public boolean isHidden() {
        return state == TileState.HIDDEN;
    }
    
    /**
     * Reveal this tile, making its content visible.
     * Can only reveal hidden tiles.
     * 
     * @return true if the tile was successfully revealed, false if already revealed or flagged
     */
    public boolean reveal() {
        if (state == TileState.HIDDEN) {
            state = TileState.REVEALED;
            return true;
        }
        return false;
    }
    
    /**
     * Toggle the flag state of this tile.
     * Can only flag/unflag hidden or flagged tiles, not revealed ones.
     * 
     * @return true if the flag state was successfully toggled, false otherwise
     */
    public boolean toggleFlag() {
        if (state == TileState.HIDDEN) {
            state = TileState.FLAGGED;
            return true;
        } else if (state == TileState.FLAGGED) {
            state = TileState.HIDDEN;
            return true;
        }
        return false; // Cannot flag revealed tiles
    }
    
    /**
     * Get the points awarded or deducted for revealing this tile.
     * Subclasses must implement this method to define their specific scoring behavior.
     * 
     * @return The points value for revealing this tile
     */
    public abstract int getPoints();
}

