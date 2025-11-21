package com.minesweeper.model.board;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.tile.*;
import com.minesweeper.utils.Constants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

/**
 * Represents a game board for one player in the MineSweeper game.
 * Manages the grid of tiles, mine placement, and tile calculations.
 * Each board is independent with its own randomized mine placement.
 */
public class GameBoard {
    
    private final Tile[][] tiles;
    private final int rows;
    private final int cols;
    private final int mineCount;
    private int unrevealedMineCount;
    private final Difficulty difficulty;
    private final Random random;
    
    /**
     * Constructor for GameBoard.
     * Initializes the board based on the provided difficulty level.
     * 
     * @param difficulty The difficulty level that determines board size and mine count
     */
    public GameBoard(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.rows = difficulty.getBoardSize();
        this.cols = difficulty.getBoardSize();
        this.mineCount = difficulty.getMineCount();
        this.unrevealedMineCount = mineCount;
        this.tiles = new Tile[rows][cols];
        this.random = new Random();
        
        initializeBoard();
    }
    
    /**
     * Constructor with custom Random for testing purposes.
     * 
     * @param difficulty The difficulty level
     * @param random Custom Random instance for deterministic testing
     */
    public GameBoard(Difficulty difficulty, Random random) {
        this.difficulty = difficulty;
        this.rows = difficulty.getBoardSize();
        this.cols = difficulty.getBoardSize();
        this.mineCount = difficulty.getMineCount();
        this.unrevealedMineCount = mineCount;
        this.tiles = new Tile[rows][cols];
        this.random = random;
        
        initializeBoard();
    }
    
    /**
     * Initialize the board by placing mines randomly and calculating numbered tiles.
     * This creates an independent board configuration.
     */
    private void initializeBoard() {
        placeMinesRandomly(mineCount);
        calculateNumberedTiles();
    }
    
    /**
     * Randomly place mines on the board.
     * Uses a shuffled list of positions to ensure uniform distribution.
     * 
     * @param count The number of mines to place
     */
    private void placeMinesRandomly(int count) {
        // Create a list of all positions
        List<int[]> positions = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                positions.add(new int[]{row, col});
            }
        }
        
        // Shuffle and select first 'count' positions for mines
        Collections.shuffle(positions, random);
        
        for (int i = 0; i < count; i++) {
            int[] pos = positions.get(i);
            tiles[pos[0]][pos[1]] = new MineTile(pos[0], pos[1]);
        }
    }
    
    /**
     * Calculate and place numbered or empty tiles for all non-mine positions.
     * Iterates through all non-mine tiles and counts adjacent mines.
     * Creates NumberTile if count > 0, otherwise creates EmptyTile.
     */
    private void calculateNumberedTiles() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                // Skip if this position already has a mine
                if (tiles[row][col] instanceof MineTile) {
                    continue;
                }
                
                int adjacentMines = countAdjacentMines(row, col);
                
                if (adjacentMines > 0) {
                    tiles[row][col] = new NumberTile(row, col, adjacentMines);
                } else {
                    tiles[row][col] = new EmptyTile(row, col);
                }
            }
        }
    }
    
    /**
     * Count the number of mines adjacent to a given position.
     * Checks all 8 neighboring cells (up, down, left, right, and diagonals).
     * 
     * @param row The row position to check
     * @param col The column position to check
     * @return The number of adjacent mines (0-8)
     */
    private int countAdjacentMines(int row, int col) {
        int count = 0;
        
        // Check all 8 adjacent positions using the offset array
        for (int[] offset : Constants.NEIGHBOR_OFFSETS) {
            int newRow = row + offset[0];
            int newCol = col + offset[1];
            
            if (isValidPosition(newRow, newCol) && tiles[newRow][newCol] instanceof MineTile) {
                count++;
            }
        }
        
        return count;
    }
    
    /**
     * Check if a position is within the board boundaries.
     * 
     * @param row The row to check
     * @param col The column to check
     * @return true if the position is valid, false otherwise
     */
    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }
    
    /**
     * Get the tile at a specific position.
     * 
     * @param row The row position
     * @param col The column position
     * @return The tile at the specified position
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    public Tile getTile(int row, int col) {
        if (!isValidPosition(row, col)) {
            throw new IndexOutOfBoundsException(
                String.format("Invalid position: (%d, %d). Board size: %dx%d", row, col, rows, cols)
            );
        }
        return tiles[row][col];
    }
    
    /**
     * @return The number of rows in the board
     */
    public int getRows() {
        return rows;
    }
    
    /**
     * @return The number of columns in the board
     */
    public int getCols() {
        return cols;
    }
    
    /**
     * @return The total number of mines on the board
     */
    public int getMineCount() {
        return mineCount;
    }
    
    /**
     * @return The number of unrevealed mines remaining
     */
    public int getUnrevealedMineCount() {
        return unrevealedMineCount;
    }
    
    /**
     * Update the unrevealed mine count when a mine is revealed or flagged.
     * 
     * @param delta The change in unrevealed mine count (typically -1 when revealed)
     */
    public void updateUnrevealedMineCount(int delta) {
        this.unrevealedMineCount += delta;
    }
    
    /**
     * @return The difficulty level of this board
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }
    
    /**
     * Perform flood reveal algorithm starting from the given position.
     * This implements the classic Minesweeper behavior where clicking an empty tile
     * automatically reveals all connected empty tiles and their numbered neighbors.
     * 
     * Algorithm:
     * 1. Uses BFS (Breadth-First Search) with a queue to process tiles
     * 2. Only floods through EMPTY tiles (tiles with 0 adjacent mines)
     * 3. Reveals numbered tiles on the border but doesn't flood through them
     * 4. Skips mines, flagged tiles, and already revealed tiles
     * 
     * @param startRow The starting row position for the flood
     * @param startCol The starting column position for the flood
     * @return List of all tiles that were revealed during the flood
     */
    public List<Tile> floodReveal(int startRow, int startCol) {
        List<Tile> revealed = new ArrayList<>();
        Deque<int[]> toVisit = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        
        // Start with the origin position
        toVisit.add(new int[]{startRow, startCol});
        
        while (!toVisit.isEmpty()) {
            int[] position = toVisit.removeFirst();
            int row = position[0];
            int col = position[1];
            
            // Create unique key for this position
            String posKey = row + "," + col;
            
            // Skip if already visited
            if (!visited.add(posKey)) {
                continue;
            }
            
            // Validate position
            if (!isValidPosition(row, col)) {
                continue;
            }
            
            Tile tile = tiles[row][col];
            
            // Skip if flagged or already revealed
            if (tile.isFlagged() || tile.isRevealed()) {
                continue;
            }
            
            // Skip mines - don't reveal them during flood
            if (tile.getType() == TileType.MINE) {
                continue;
            }
            
            // Reveal the tile and add to results
            if (tile.reveal()) {
                revealed.add(tile);
            }
            
            // Only continue flooding through EMPTY tiles
            if (tile.getType() != TileType.EMPTY) {
                continue;
            }
            
            // Add all neighbors for processing
            for (int[] offset : Constants.NEIGHBOR_OFFSETS) {
                int newRow = row + offset[0];
                int newCol = col + offset[1];
                
                if (!isValidPosition(newRow, newCol)) {
                    continue;
                }
                
                Tile neighborTile = tiles[newRow][newCol];
                String neighborKey = newRow + "," + newCol;
                
                // Skip mines
                if (neighborTile.getType() == TileType.MINE) {
                    continue;
                }
                
                // If it's a NUMBER tile, reveal it but don't add to queue
                if (neighborTile.getType() == TileType.NUMBER) {
                    if (!neighborTile.isRevealed() && !neighborTile.isFlagged()) {
                        if (neighborTile.reveal()) {
                            revealed.add(neighborTile);
                        }
                        visited.add(neighborKey);
                    }
                } else if (!visited.contains(neighborKey)) {
                    // For EMPTY tiles, add to queue for further processing
                    toVisit.add(new int[]{newRow, newCol});
                }
            }
        }
        
        return revealed;
    }
}

