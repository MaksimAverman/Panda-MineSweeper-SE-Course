package com.minesweeper.model.factory;

import com.minesweeper.model.tile.*;

import java.util.Random;

/**
 * Factory class for creating Tile instances.
 * Centralizes tile creation logic and decouples tile instantiation from GameBoard.
 * 
 * Implements Factory Method Pattern to provide a unified interface for creating
 * different types of tiles without exposing the concrete classes to clients.
 * 
 * Benefits:
 * - Single Responsibility: All tile creation logic in one place
 * - Open/Closed Principle: Easy to add new tile types without modifying GameBoard
 * - Decoupling: GameBoard doesn't need to know about concrete tile constructors
 */
public class TileFactory {
    
    /**
     * Create a tile based on the specified type and position.
     * 
     * @param type The type of tile to create (MINE, EMPTY, QUESTION, SURPRISE)
     * @param row The row position of the tile
     * @param col The column position of the tile
     * @return A new Tile instance of the specified type
     * @throws IllegalArgumentException if type is NUMBER (use createNumberTile instead)
     */
    public static Tile createTile(TileType type, int row, int col) {
        return createTile(type, row, col, null);
    }
    
    /**
     * Create a tile based on the specified type and position.
     * Allows injection of Random for testing purposes (used by SurpriseTile).
     * 
     * @param type The type of tile to create (MINE, EMPTY, QUESTION, SURPRISE)
     * @param row The row position of the tile
     * @param col The column position of the tile
     * @param random Optional Random instance for SurpriseTile (null uses default)
     * @return A new Tile instance of the specified type
     * @throws IllegalArgumentException if type is NUMBER (use createNumberTile instead)
     */
    public static Tile createTile(TileType type, int row, int col, Random random) {
        if (type == TileType.NUMBER) {
            throw new IllegalArgumentException(
                "Cannot create NumberTile without adjacentMineCount. Use createNumberTile() instead."
            );
        }
        
        switch (type) {
            case MINE:
                return new MineTile(row, col);
                
            case EMPTY:
                return new EmptyTile(row, col);
                
            case QUESTION:
                return new QuestionTile(row, col);
                
            case SURPRISE:
                if (random != null) {
                    return new SurpriseTile(row, col, random);
                } else {
                    return new SurpriseTile(row, col);
                }
                
            default:
                throw new IllegalArgumentException("Unknown tile type: " + type);
        }
    }
    
    /**
     * Create a NumberTile with the specified position and adjacent mine count.
     * 
     * @param row The row position of the tile
     * @param col The column position of the tile
     * @param nearbyMines The number of adjacent mines (1-8)
     * @return A new NumberTile instance
     * @throws IllegalArgumentException if nearbyMines is not between 1 and 8
     */
    public static Tile createNumberTile(int row, int col, int nearbyMines) {
        return new NumberTile(row, col, nearbyMines);
    }
}

