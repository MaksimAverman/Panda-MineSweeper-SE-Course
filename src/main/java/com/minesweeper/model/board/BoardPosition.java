package com.minesweeper.model.board;

import java.util.Objects;

/**
 * Immutable value object representing a position on the game board.
 * Used for type-safe position handling throughout the board logic.
 * Implements proper equals/hashCode for use in collections like Set and Map.
 */
public class BoardPosition {
    
    private final int row;
    private final int column;
    
    /**
     * Constructor for BoardPosition.
     * 
     * @param row The row coordinate (0-indexed)
     * @param column The column coordinate (0-indexed)
     */
    public BoardPosition(int row, int column) {
        this.row = row;
        this.column = column;
    }
    
    /**
     * @return The row coordinate
     */
    public int row() {
        return row;
    }
    
    /**
     * @return The column coordinate
     */
    public int column() {
        return column;
    }
    
    /**
     * Check equality based on row and column coordinates.
     * Required for proper Set and Map functionality.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        BoardPosition that = (BoardPosition) obj;
        return row == that.row && column == that.column;
    }
    
    /**
     * Generate hash code based on row and column coordinates.
     * Required for proper Set and Map functionality.
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }
    
    /**
     * String representation for debugging.
     */
    @Override
    public String toString() {
        return "(" + row + ", " + column + ")";
    }
}

