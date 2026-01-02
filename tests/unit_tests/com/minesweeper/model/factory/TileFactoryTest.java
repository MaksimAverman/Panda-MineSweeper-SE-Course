package com.minesweeper.model.factory;

import com.minesweeper.model.tile.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TileFactory class.
 * 
 * Verifies that TileFactory correctly creates instances of all tile types
 * with proper parameters and handles edge cases.
 * 
 * Test ID: UT-FACTORY-001
 * Description: Unit tests for TileFactory tile creation logic
 * Target Class: TileFactory
 * Coverage Type: Unit Testing
 * 
 * Developer: Maksim Averman
 * 
 * Tests cover:
 * - Creating all tile types (MINE, EMPTY, QUESTION, SURPRISE, NUMBER)
 * - Verifying correct tile type and position
 * - Handling Random injection for SurpriseTile
 * - Error handling for invalid inputs
 * - NumberTile creation with valid adjacent mine counts
 */
public class TileFactoryTest {
    
    private Random testRandom;
    private static final int TEST_ROW = 5;
    private static final int TEST_COL = 7;
    
    @BeforeEach
    public void setUp() {
        testRandom = new Random(42); // Deterministic for testing
    }
    
    /**
     * Test: Create MineTile using factory.
     */
    @Test
    @DisplayName("Create MineTile - Verify type and position")
    public void testCreateTile_Mine() {
        // Act
        Tile tile = TileFactory.createTile(TileType.MINE, TEST_ROW, TEST_COL);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(MineTile.class, tile, "Should be instance of MineTile");
        assertEquals(TileType.MINE, tile.getType(), "Tile type should be MINE");
        assertEquals(TEST_ROW, tile.getRow(), "Row should match");
        assertEquals(TEST_COL, tile.getCol(), "Column should match");
    }
    
    /**
     * Test: Create EmptyTile using factory.
     */
    @Test
    @DisplayName("Create EmptyTile - Verify type and position")
    public void testCreateTile_Empty() {
        // Act
        Tile tile = TileFactory.createTile(TileType.EMPTY, TEST_ROW, TEST_COL);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(EmptyTile.class, tile, "Should be instance of EmptyTile");
        assertEquals(TileType.EMPTY, tile.getType(), "Tile type should be EMPTY");
        assertEquals(TEST_ROW, tile.getRow(), "Row should match");
        assertEquals(TEST_COL, tile.getCol(), "Column should match");
    }
    
    /**
     * Test: Create QuestionTile using factory.
     */
    @Test
    @DisplayName("Create QuestionTile - Verify type and position")
    public void testCreateTile_Question() {
        // Act
        Tile tile = TileFactory.createTile(TileType.QUESTION, TEST_ROW, TEST_COL);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(QuestionTile.class, tile, "Should be instance of QuestionTile");
        assertEquals(TileType.QUESTION, tile.getType(), "Tile type should be QUESTION");
        assertEquals(TEST_ROW, tile.getRow(), "Row should match");
        assertEquals(TEST_COL, tile.getCol(), "Column should match");
    }
    
    /**
     * Test: Create SurpriseTile using factory (default Random).
     */
    @Test
    @DisplayName("Create SurpriseTile - Default Random")
    public void testCreateTile_Surprise_DefaultRandom() {
        // Act
        Tile tile = TileFactory.createTile(TileType.SURPRISE, TEST_ROW, TEST_COL);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(SurpriseTile.class, tile, "Should be instance of SurpriseTile");
        assertEquals(TileType.SURPRISE, tile.getType(), "Tile type should be SURPRISE");
        assertEquals(TEST_ROW, tile.getRow(), "Row should match");
        assertEquals(TEST_COL, tile.getCol(), "Column should match");
    }
    
    /**
     * Test: Create SurpriseTile using factory with injected Random.
     */
    @Test
    @DisplayName("Create SurpriseTile - With injected Random")
    public void testCreateTile_Surprise_WithRandom() {
        // Act
        Tile tile = TileFactory.createTile(TileType.SURPRISE, TEST_ROW, TEST_COL, testRandom);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(SurpriseTile.class, tile, "Should be instance of SurpriseTile");
        assertEquals(TileType.SURPRISE, tile.getType(), "Tile type should be SURPRISE");
        assertEquals(TEST_ROW, tile.getRow(), "Row should match");
        assertEquals(TEST_COL, tile.getCol(), "Column should match");
    }
    
    /**
     * Test: Create NumberTile using factory with valid adjacent mine count.
     */
    @Test
    @DisplayName("Create NumberTile - Valid adjacent mine count")
    public void testCreateNumberTile_ValidCount() {
        // Test all valid adjacent mine counts (1-8)
        for (int adjacentMines = 1; adjacentMines <= 8; adjacentMines++) {
            // Act
            Tile tile = TileFactory.createNumberTile(TEST_ROW, TEST_COL, adjacentMines);
            
            // Assert
            assertNotNull(tile, "Tile should not be null for count: " + adjacentMines);
            assertInstanceOf(NumberTile.class, tile, "Should be instance of NumberTile for count: " + adjacentMines);
            assertEquals(TileType.NUMBER, tile.getType(), "Tile type should be NUMBER");
            assertEquals(TEST_ROW, tile.getRow(), "Row should match");
            assertEquals(TEST_COL, tile.getCol(), "Column should match");
            
            NumberTile numberTile = (NumberTile) tile;
            assertEquals(adjacentMines, numberTile.getAdjacentMineCount(), 
                "Adjacent mine count should match for count: " + adjacentMines);
        }
    }
    
    /**
     * Test: Create NumberTile with minimum valid count (1).
     */
    @Test
    @DisplayName("Create NumberTile - Minimum count (1)")
    public void testCreateNumberTile_MinimumCount() {
        // Act
        Tile tile = TileFactory.createNumberTile(TEST_ROW, TEST_COL, 1);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(NumberTile.class, tile, "Should be instance of NumberTile");
        NumberTile numberTile = (NumberTile) tile;
        assertEquals(1, numberTile.getAdjacentMineCount(), "Adjacent mine count should be 1");
    }
    
    /**
     * Test: Create NumberTile with maximum valid count (8).
     */
    @Test
    @DisplayName("Create NumberTile - Maximum count (8)")
    public void testCreateNumberTile_MaximumCount() {
        // Act
        Tile tile = TileFactory.createNumberTile(TEST_ROW, TEST_COL, 8);
        
        // Assert
        assertNotNull(tile, "Tile should not be null");
        assertInstanceOf(NumberTile.class, tile, "Should be instance of NumberTile");
        NumberTile numberTile = (NumberTile) tile;
        assertEquals(8, numberTile.getAdjacentMineCount(), "Adjacent mine count should be 8");
    }
    
    /**
     * Test: Attempt to create NumberTile with invalid count (0).
     */
    @Test
    @DisplayName("Create NumberTile - Invalid count (0) should throw exception")
    public void testCreateNumberTile_InvalidCount_Zero() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> TileFactory.createNumberTile(TEST_ROW, TEST_COL, 0),
            "Should throw IllegalArgumentException for count 0"
        );
        
        assertTrue(exception.getMessage().contains("Adjacent mine count must be between 1 and 8"),
            "Exception message should indicate valid range");
    }
    
    /**
     * Test: Attempt to create NumberTile with invalid count (9).
     */
    @Test
    @DisplayName("Create NumberTile - Invalid count (9) should throw exception")
    public void testCreateNumberTile_InvalidCount_TooHigh() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> TileFactory.createNumberTile(TEST_ROW, TEST_COL, 9),
            "Should throw IllegalArgumentException for count 9"
        );
        
        assertTrue(exception.getMessage().contains("Adjacent mine count must be between 1 and 8"),
            "Exception message should indicate valid range");
    }
    
    /**
     * Test: Attempt to create NumberTile using createTile with NUMBER type.
     */
    @Test
    @DisplayName("Create NumberTile via createTile - Should throw exception")
    public void testCreateTile_NumberType_ShouldThrowException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> TileFactory.createTile(TileType.NUMBER, TEST_ROW, TEST_COL),
            "Should throw IllegalArgumentException when using createTile for NUMBER type"
        );
        
        assertTrue(exception.getMessage().contains("Cannot create NumberTile without adjacentMineCount"),
            "Exception message should indicate to use createNumberTile instead");
    }
    
    /**
     * Test: Create tiles at different positions.
     */
    @Test
    @DisplayName("Create tiles at different positions - Verify position correctness")
    public void testCreateTile_DifferentPositions() {
        int[][] positions = {
            {0, 0},      // Top-left corner
            {8, 8},      // Bottom-right corner (for 9x9 board)
            {4, 4},      // Center
            {0, 8},      // Top-right corner
            {8, 0}       // Bottom-left corner
        };
        
        for (int[] pos : positions) {
            int row = pos[0];
            int col = pos[1];
            
            // Test with MineTile
            Tile tile = TileFactory.createTile(TileType.MINE, row, col);
            assertEquals(row, tile.getRow(), "Row should match for position (" + row + ", " + col + ")");
            assertEquals(col, tile.getCol(), "Column should match for position (" + row + ", " + col + ")");
        }
    }
    
    /**
     * Test: Verify all created tiles start in HIDDEN state.
     */
    @Test
    @DisplayName("All created tiles should start in HIDDEN state")
    public void testCreateTile_InitialState_Hidden() {
        Tile[] tiles = {
            TileFactory.createTile(TileType.MINE, TEST_ROW, TEST_COL),
            TileFactory.createTile(TileType.EMPTY, TEST_ROW, TEST_COL),
            TileFactory.createTile(TileType.QUESTION, TEST_ROW, TEST_COL),
            TileFactory.createTile(TileType.SURPRISE, TEST_ROW, TEST_COL),
            TileFactory.createNumberTile(TEST_ROW, TEST_COL, 3)
        };
        
        for (Tile tile : tiles) {
            assertEquals(TileState.HIDDEN, tile.getState(), 
                "Tile of type " + tile.getType() + " should start in HIDDEN state");
            assertFalse(tile.isRevealed(), "Tile should not be revealed initially");
            assertFalse(tile.isFlagged(), "Tile should not be flagged initially");
        }
    }
    
    /**
     * Test: Verify QuestionTile and SurpriseTile implement ActivatableTile.
     */
    @Test
    @DisplayName("QuestionTile and SurpriseTile should implement ActivatableTile")
    public void testCreateTile_ActivatableTiles() {
        // Act
        Tile questionTile = TileFactory.createTile(TileType.QUESTION, TEST_ROW, TEST_COL);
        Tile surpriseTile = TileFactory.createTile(TileType.SURPRISE, TEST_ROW, TEST_COL);
        
        // Assert
        assertInstanceOf(ActivatableTile.class, questionTile, 
            "QuestionTile should implement ActivatableTile");
        assertInstanceOf(ActivatableTile.class, surpriseTile, 
            "SurpriseTile should implement ActivatableTile");
        
        ActivatableTile questionActivatable = (ActivatableTile) questionTile;
        ActivatableTile surpriseActivatable = (ActivatableTile) surpriseTile;
        
        assertFalse(questionActivatable.isActivated(), "QuestionTile should not be activated initially");
        assertFalse(surpriseActivatable.isActivated(), "SurpriseTile should not be activated initially");
    }
}

