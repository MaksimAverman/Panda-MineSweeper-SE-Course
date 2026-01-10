package com.minesweeper.model.board;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.factory.TileFactory;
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
    private int remainingFlags;
    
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
        this.remainingFlags = mineCount;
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
        this.remainingFlags = mineCount;
        this.tiles = new Tile[rows][cols];
        this.random = random;
        
        initializeBoard();
    }
    
    /**
     * Initialize the board by placing mines, special tiles, and calculating numbers.
     * This creates an independent board configuration.
     */
    private void initializeBoard() {
        placeMinesRandomly(mineCount);
        placeSpecialTiles();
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
        
        int placed = 0;
        int i = 0;
        while (placed < count && i < positions.size()) {
            int[] pos = positions.get(i);
            // Only place if empty (should be always true for mines as it's first)
            if (tiles[pos[0]][pos[1]] == null) {
                tiles[pos[0]][pos[1]] = TileFactory.createTile(TileType.MINE, pos[0], pos[1]);
                placed++;
            }
            i++;
        }
    }
    
    /**
     * Randomly place special tiles (Surprise and Question) on the board.
     * Placed on non-mine positions. 
     * Implements FR-INIT-003: Special tile placement.
     */
    private void placeSpecialTiles() {
        int count = difficulty.getSpecialTileCount();
        if (count <= 0) return;
        
        List<int[]> emptyPositions = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (tiles[row][col] == null) {
                    emptyPositions.add(new int[]{row, col});
                }
            }
        }
        
        Collections.shuffle(emptyPositions, random);
        
        // Distribute roughly 50/50 between Question and Surprise
        for (int i = 0; i < count && i < emptyPositions.size(); i++) {
            int[] pos = emptyPositions.get(i);
            // Alternate or random? Let's do roughly half-half.
            // Even indices -> Question, Odd -> Surprise
            if (i % 2 == 0) {
                tiles[pos[0]][pos[1]] = TileFactory.createTile(TileType.QUESTION, pos[0], pos[1]);
            } else {
                tiles[pos[0]][pos[1]] = TileFactory.createTile(TileType.SURPRISE, pos[0], pos[1], random);
            }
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
                // Skip if this position is already occupied (Mine or Special Tile)
                if (tiles[row][col] != null) {
                    continue;
                }
                
                int adjacentMines = countAdjacentMines(row, col);
                
                if (adjacentMines > 0) {
                    tiles[row][col] = TileFactory.createNumberTile(row, col, adjacentMines);
                } else {
                    tiles[row][col] = TileFactory.createTile(TileType.EMPTY, row, col);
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
    /**
     * Count the number of mines adjacent to a given position.
     * Checks all 8 neighboring cells (up, down, left, right, and diagonals).
     * 
     * @param row The row position to check
     * @param col The column position to check
     * @return The number of adjacent mines (0-8)
     */
    public int countAdjacentMines(int row, int col) {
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
     * Get the tile at a specific position using BoardPosition.
     * 
     * @param position The board position
     * @return The tile at the specified position
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    public Tile tileAt(BoardPosition position) {
        validate(position);
        return tiles[position.row()][position.column()];
    }
    
    /**
     * Validate that a position is within board boundaries.
     * 
     * @param position The position to validate
     * @throws IndexOutOfBoundsException if the position is out of bounds
     */
    private void validate(BoardPosition position) {
        if (!isValidPosition(position.row(), position.column())) {
            throw new IndexOutOfBoundsException(
                String.format("Position out of bounds: %s. Board size: %dx%d", 
                    position, rows, cols)
            );
        }
    }
    
    /**
     * Get all valid neighbor positions for a given position.
     * Returns all 8 adjacent positions that are within board boundaries.
     * 
     * @param position The center position
     * @return List of valid neighbor positions (up to 8 neighbors)
     */
    public List<BoardPosition> neighbors(BoardPosition position) {
        List<BoardPosition> result = new ArrayList<>(8);
        
        for (int[] offset : Constants.NEIGHBOR_OFFSETS) {
            int newRow = position.row() + offset[0];
            int newCol = position.column() + offset[1];
            
            if (isValidPosition(newRow, newCol)) {
                result.add(new BoardPosition(newRow, newCol));
            }
        }
        
        return result;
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
     * @return The number of flags players can still place
     */
    public int getRemainingFlags() {
        return remainingFlags;
    }

    /**
     * Decrement the remaining flags count.
     * Used when a mine is revealed directly (consumes a potential flag use).
     */
    public void decrementRemainingFlags() {
        this.remainingFlags--;
        if (this.remainingFlags < 0) {
            this.remainingFlags = 0; // Prevent negative limits, though logic should prevent this
        }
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
     * Toggle a flag on the tile at the specified position and update board counters.
     *
     * @param row row index
     * @param col column index
     * @return true if the tile changed state, false otherwise
     */
    public boolean toggleFlag(int row, int col) {
        Tile tile = getTile(row, col);

        if (tile.isRevealed()) {
            return false;
        }

        if (tile.isFlagged()) {
            boolean toggled = tile.toggleFlag();
            if (toggled) {
                remainingFlags++;
                if (tile.getType() == TileType.MINE) {
                    unrevealedMineCount++;
                }
            }
            return toggled;
        }

        if (remainingFlags <= 0) {
            return false;
        }

        boolean toggled = tile.toggleFlag();
        if (toggled) {
            remainingFlags--;
            if (tile.getType() == TileType.MINE) {
                unrevealedMineCount--;
            }
        }

        return toggled;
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
     * Uses BFS to flood through EMPTY tiles and reveal NUMBER tiles on borders.
     * Skips mines, flagged tiles, and already revealed tiles.
     * 
     * @param startRow The starting row position for the flood
     * @param startCol The starting column position for the flood
     * @return List of all tiles that were revealed during the flood
     */
    public List<Tile> floodReveal(int startRow, int startCol) {
        List<Tile> revealed = new ArrayList<>();
        Deque<BoardPosition> toVisit = new ArrayDeque<>();
        Set<BoardPosition> visited = new HashSet<>();
        
        toVisit.add(new BoardPosition(startRow, startCol));
        
        while (!toVisit.isEmpty()) {
            BoardPosition position = toVisit.removeFirst();
            
            if (!visited.add(position)) {
                continue;
            }
            
            Tile tile = tileAt(position);
            
            if (tile.isFlagged() || tile.isRevealed()) {
                continue;
            }
            
            if (tile.getType() == TileType.MINE) {
                continue;
            }
            
            if (tile.reveal()) {
                revealed.add(tile);
            }
            
            boolean shouldPropagate = (tile.getType() == TileType.EMPTY);
            
            // Also propagate Question/Surprise tiles if they have 0 adjacent mines (acting as Empty)
            if (!shouldPropagate && (tile.getType() == TileType.QUESTION || tile.getType() == TileType.SURPRISE)) {
                if (countAdjacentMines(position.row(), position.column()) == 0) {
                    shouldPropagate = true;
                }
            }
            
            if (!shouldPropagate) {
                continue;
            }
            
            for (BoardPosition neighbor : neighbors(position)) {
                Tile neighborTile = tileAt(neighbor);
                
                if (neighborTile.getType() == TileType.MINE) {
                    continue;
                }
                
                if (neighborTile.getType() == TileType.NUMBER) {
                    if (!neighborTile.isRevealed() && !neighborTile.isFlagged()) {
                        if (neighborTile.reveal()) {
                            revealed.add(neighborTile);
                        }
                    }
                } else if (!visited.contains(neighbor)) {
                    toVisit.add(neighbor);
                }
            }
        }
        
        return revealed;
    }
    
    /**
     * Reveal all tiles on the board.
     * Used at game end to show the complete board state.
     * Implements FR-END-003: Auto-reveal all tiles on game finish.
     */
    public void revealAllTiles() {
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = tiles[row][col];
                if (tile != null && !tile.isRevealed()) {
                    tile.reveal();
                }
            }
        }
    }
}

