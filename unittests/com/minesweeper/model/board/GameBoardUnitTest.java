package com.minesweeper.model.board;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.tile.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Random;

/**
 * Unit Test for GameBoard class.
 * 
 * Test ID: UT-03
 * Description: Comprehensive unit tests for GameBoard class functionality
 * Target Class: GameBoard
 * Coverage Type: Unit Testing
 * 
 * Developer: Maksim Averman
 * 
 * Tests cover:
 * - Board creation with different difficulties
 * - Tile retrieval operations
 * - Position validation
 * - Neighbor calculation
 * - Flood reveal algorithm
 * - Flag toggling
 * - Mine count tracking
 * - Remaining flags tracking
 */
public class GameBoardUnitTest {
    
    private Difficulty easyDifficulty;
    private Difficulty mediumDifficulty;
    private Difficulty hardDifficulty;
    private Random testRandom;
    
    @BeforeEach
    public void setUp() {
        easyDifficulty = Difficulty.EASY;    // 9x9, 10 mines
        mediumDifficulty = Difficulty.MEDIUM; // 13x13, 26 mines
        hardDifficulty = Difficulty.HARD;    // 16x16, 44 mines
        testRandom = new Random(42); // Deterministic for testing
    }
    
    /**
     * Test: Board creation with EASY difficulty.
     */
    @Test
    public void testBoardCreation_Easy() {
        // Act
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        
        // Assert
        assertEquals(9, board.getRows(), "Easy board should have 9 rows");
        assertEquals(9, board.getCols(), "Easy board should have 9 columns");
        assertEquals(10, board.getMineCount(), "Easy board should have 10 mines");
        assertEquals(10, board.getUnrevealedMineCount(), "All mines should be unrevealed initially");
        assertEquals(10, board.getRemainingFlags(), "Should have 10 remaining flags");
        assertEquals(easyDifficulty, board.getDifficulty(), "Difficulty should match");
    }
    
    /**
     * Test: Board creation with MEDIUM difficulty.
     */
    @Test
    public void testBoardCreation_Medium() {
        // Act
        GameBoard board = new GameBoard(mediumDifficulty, testRandom);
        
        // Assert
        assertEquals(13, board.getRows(), "Medium board should have 13 rows");
        assertEquals(13, board.getCols(), "Medium board should have 13 columns");
        assertEquals(26, board.getMineCount(), "Medium board should have 26 mines");
        assertEquals(26, board.getUnrevealedMineCount(), "All mines should be unrevealed initially");
    }
    
    /**
     * Test: Board creation with HARD difficulty.
     */
    @Test
    public void testBoardCreation_Hard() {
        // Act
        GameBoard board = new GameBoard(hardDifficulty, testRandom);
        
        // Assert
        assertEquals(16, board.getRows(), "Hard board should have 16 rows");
        assertEquals(16, board.getCols(), "Hard board should have 16 columns");
        assertEquals(44, board.getMineCount(), "Hard board should have 44 mines");
        assertEquals(44, board.getUnrevealedMineCount(), "All mines should be unrevealed initially");
    }
    
    /**
     * Test: Tile retrieval using getTile().
     */
    @Test
    public void testGetTile_ValidPosition() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        
        // Act & Assert
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = board.getTile(row, col);
                assertNotNull(tile, "Tile at (" + row + "," + col + ") should not be null");
                assertTrue(tile instanceof Tile, "Should be a Tile instance");
            }
        }
    }
    
    /**
     * Test: Tile retrieval with invalid position throws exception.
     */
    @Test
    public void testGetTile_InvalidPosition() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> board.getTile(-1, 0),
                    "Should throw exception for negative row");
        assertThrows(IndexOutOfBoundsException.class, () -> board.getTile(0, -1),
                    "Should throw exception for negative column");
        assertThrows(IndexOutOfBoundsException.class, () -> board.getTile(9, 0),
                    "Should throw exception for row out of bounds");
        assertThrows(IndexOutOfBoundsException.class, () -> board.getTile(0, 9),
                    "Should throw exception for column out of bounds");
    }
    
    /**
     * Test: Position validation using isValidPosition().
     */
    @Test
    public void testIsValidPosition() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        
        // Act & Assert - Valid positions
        assertTrue(board.isValidPosition(0, 0), "Position (0,0) should be valid");
        assertTrue(board.isValidPosition(4, 4), "Position (4,4) should be valid");
        assertTrue(board.isValidPosition(8, 8), "Position (8,8) should be valid");
        
        // Invalid positions
        assertFalse(board.isValidPosition(-1, 0), "Negative row should be invalid");
        assertFalse(board.isValidPosition(0, -1), "Negative column should be invalid");
        assertFalse(board.isValidPosition(9, 0), "Row >= rows should be invalid");
        assertFalse(board.isValidPosition(0, 9), "Column >= cols should be invalid");
    }
    
    /**
     * Test: Neighbor calculation.
     */
    @Test
    public void testNeighbors() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        BoardPosition center = new BoardPosition(4, 4);
        
        // Act
        List<BoardPosition> neighbors = board.neighbors(center);
        
        // Assert
        assertEquals(8, neighbors.size(), "Center position should have 8 neighbors");
        
        // Verify all neighbors are valid positions
        for (BoardPosition neighbor : neighbors) {
            assertTrue(board.isValidPosition(neighbor.row(), neighbor.column()),
                       "Neighbor should be valid position");
        }
    }
    
    /**
     * Test: Neighbors at corner position (should have fewer neighbors).
     */
    @Test
    public void testNeighbors_Corner() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        BoardPosition corner = new BoardPosition(0, 0);
        
        // Act
        List<BoardPosition> neighbors = board.neighbors(corner);
        
        // Assert
        assertEquals(3, neighbors.size(), "Corner position should have 3 neighbors");
    }
    
    /**
     * Test: Neighbors at edge position.
     */
    @Test
    public void testNeighbors_Edge() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        BoardPosition edge = new BoardPosition(0, 4);
        
        // Act
        List<BoardPosition> neighbors = board.neighbors(edge);
        
        // Assert
        assertEquals(5, neighbors.size(), "Edge position should have 5 neighbors");
    }
    
    /**
     * Test: Flood reveal algorithm on empty tile.
     */
    @Test
    public void testFloodReveal_EmptyTile() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        
        // Find an empty tile (one with 0 adjacent mines)
        int emptyRow = -1, emptyCol = -1;
        for (int row = 0; row < board.getRows() && emptyRow == -1; row++) {
            for (int col = 0; col < board.getCols() && emptyRow == -1; col++) {
                Tile tile = board.getTile(row, col);
                if (tile.getType() == TileType.EMPTY) {
                    emptyRow = row;
                    emptyCol = col;
                }
            }
        }
        
        // Act
        if (emptyRow != -1) {
            List<Tile> revealed = board.floodReveal(emptyRow, emptyCol);
            
            // Assert
            assertTrue(revealed.size() > 0, "Flood reveal should reveal at least one tile");
            
            // Verify all revealed tiles are actually revealed
            for (Tile tile : revealed) {
                assertTrue(tile.isRevealed(), "Revealed tile should be marked as revealed");
            }
        }
    }
    
    /**
     * Test: Flag toggling on hidden tile.
     */
    @Test
    public void testToggleFlag_HiddenTile() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        int initialFlags = board.getRemainingFlags();
        Tile tile = board.getTile(0, 0);
        
        // Act - Toggle flag on
        boolean toggled = board.toggleFlag(0, 0);
        
        // Assert
        if (toggled && !tile.isRevealed()) {
            assertTrue(tile.isFlagged(), "Tile should be flagged");
            assertEquals(initialFlags - 1, board.getRemainingFlags(), 
                       "Remaining flags should decrease");
        }
    }
    
    /**
     * Test: Flag toggling off (unflag).
     */
    @Test
    public void testToggleFlag_Unflag() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        board.toggleFlag(0, 0); // Flag first
        int flagsAfterFlag = board.getRemainingFlags();
        Tile tile = board.getTile(0, 0);
        
        // Act - Unflag
        if (tile.isFlagged()) {
            boolean toggled = board.toggleFlag(0, 0);
            
            // Assert
            if (toggled) {
                assertFalse(tile.isFlagged(), "Tile should be unflagged");
                assertEquals(flagsAfterFlag + 1, board.getRemainingFlags(), 
                           "Remaining flags should increase");
            }
        }
    }
    
    /**
     * Test: Flag toggling on revealed tile (should fail).
     */
    @Test
    public void testToggleFlag_RevealedTile() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        Tile tile = board.getTile(0, 0);
        
        // Reveal the tile first
        if (tile.getType() != TileType.MINE) {
            tile.reveal();
            
            // Act - Try to flag revealed tile
            boolean toggled = board.toggleFlag(0, 0);
            
            // Assert
            assertFalse(toggled, "Should not be able to flag revealed tile");
        }
    }
    
    /**
     * Test: Mine count tracking after mine reveal.
     */
    @Test
    public void testUpdateUnrevealedMineCount() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        int initialCount = board.getUnrevealedMineCount();
        // Verify initial count matches mine count
        assertEquals(easyDifficulty.getMineCount(), initialCount,
                    "Initial unrevealed mine count should equal total mine count");
        
        // Act - Update mine count (simulating mine reveal)
        // Call updateUnrevealedMineCount directly to test the method
        board.updateUnrevealedMineCount(-1);
        
        // Assert - Count should decrease by exactly 1
        int actualCount = board.getUnrevealedMineCount();
        assertEquals(initialCount - 1, actualCount,
                   String.format("Unrevealed mine count should decrease by 1 (was %d, expected %d, got %d)", 
                               initialCount, initialCount - 1, actualCount));
        
        // Test that decrementRemainingFlags doesn't affect mine count
        int countBeforeFlags = board.getUnrevealedMineCount();
        int flagsBefore = board.getRemainingFlags();
        board.decrementRemainingFlags();
        assertEquals(countBeforeFlags, board.getUnrevealedMineCount(),
                   "decrementRemainingFlags should not affect unrevealed mine count");
        assertEquals(flagsBefore - 1, board.getRemainingFlags(),
                   "Remaining flags should decrease by 1");
    }
    
    /**
     * Test: Remaining flags tracking.
     */
    @Test
    public void testRemainingFlags() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        int initialFlags = board.getRemainingFlags();
        
        // Act - Place a flag
        board.toggleFlag(0, 0);
        
        // Assert
        assertEquals(initialFlags - 1, board.getRemainingFlags(),
                   "Remaining flags should decrease after flagging");
        
        // Act - Remove flag
        board.toggleFlag(0, 0);
        
        // Assert
        assertEquals(initialFlags, board.getRemainingFlags(),
                   "Remaining flags should increase after unflagging");
    }
    
    /**
     * Test: Count adjacent mines.
     */
    @Test
    public void testCountAdjacentMines() {
        // Arrange
        GameBoard board = new GameBoard(easyDifficulty, testRandom);
        
        // Act & Assert
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                int count = board.countAdjacentMines(row, col);
                assertTrue(count >= 0 && count <= 8, 
                          "Adjacent mine count should be between 0 and 8");
            }
        }
    }
}

