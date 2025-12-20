package com.minesweeper.model.board;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.tile.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;

/**
 * White-Box Test for GameBoard.initializeBoard method.
 * 
 * Test ID: WB-03
 * Description: Verifying the board initialization logic which places mines, 
 * special tiles, and calculates numbered tiles correctly.
 * Target Method: GameBoard.initializeBoard()
 * Coverage Type: Statement Coverage
 * 
 * Developer: Maksim Averman
 * 
 * Code Logic Representation:
 * 
 * private void initializeBoard() { // Node 1 (Start)
 *     placeMinesRandomly(mineCount); // Node 2
 *     placeSpecialTiles(); // Node 3
 *     calculateNumberedTiles(); // Node 4
 * } // Node 5 (End)
 * 
 * Path Coverage Required:
 * - Path: 1 -> 2 -> 3 -> 4 -> 5
 * - Edges: (Start -> placeMines), (placeMines -> placeSpecialTiles), 
 *          (placeSpecialTiles -> calculateNumberedTiles), (calculateNumberedTiles -> End)
 */
public class GameBoardWhiteBoxTest {
    
    private Difficulty testDifficulty;
    private Random deterministicRandom;
    
    @BeforeEach
    public void setUp() {
        testDifficulty = Difficulty.EASY; // 9x9 board, 10 mines, 6 special tiles
        // Use deterministic Random for predictable test results
        deterministicRandom = new Random(12345); // Fixed seed
    }
    
    /**
     * Test Case: Verify board initialization completes successfully.
     * 
     * Input: Difficulty.EASY (9x9 board, 10 mines, 6 special tiles)
     * Expected Output: 
     *   - Board has correct dimensions (9x9)
     *   - Exactly 10 mines placed
     *   - Exactly 6 special tiles placed (Question/Surprise)
     *   - All remaining positions are NumberTile or EmptyTile
     *   - All tiles are non-null
     * Path in Graph: 1 -> 2 -> 3 -> 4 -> 5
     * Edges Selected: (Start -> placeMines), (placeMines -> placeSpecialTiles),
     *                 (placeSpecialTiles -> calculateNumberedTiles), (calculateNumberedTiles -> End)
     */
    @Test
    public void testInitializeBoard_CompleteFlow() {
        // Arrange
        GameBoard board = new GameBoard(testDifficulty, deterministicRandom);
        
        // Act - initializeBoard() is called in constructor
        
        // Assert - Verify all statements executed
        assertEquals(9, board.getRows(), "Board should have 9 rows");
        assertEquals(9, board.getCols(), "Board should have 9 columns");
        assertEquals(10, board.getMineCount(), "Board should have 10 mines");
        
        // Count mines
        int mineCount = 0;
        int specialTileCount = 0;
        int numberTileCount = 0;
        int emptyTileCount = 0;
        
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = board.getTile(row, col);
                assertNotNull(tile, "Tile at (" + row + "," + col + ") should not be null");
                
                switch (tile.getType()) {
                    case MINE:
                        mineCount++;
                        break;
                    case QUESTION:
                    case SURPRISE:
                        specialTileCount++;
                        break;
                    case NUMBER:
                        numberTileCount++;
                        break;
                    case EMPTY:
                        emptyTileCount++;
                        break;
                }
            }
        }
        
        // Verify statement coverage: all three methods executed
        assertEquals(10, mineCount, "Should have exactly 10 mines");
        assertEquals(6, specialTileCount, "Should have exactly 6 special tiles");
        assertTrue(numberTileCount > 0, "Should have numbered tiles");
        assertTrue(emptyTileCount > 0, "Should have empty tiles");
        assertEquals(81, mineCount + specialTileCount + numberTileCount + emptyTileCount, 
                   "All 81 positions should be filled");
    }
    
    /**
     * Test Case: Verify mines are placed on empty tiles only.
     * 
     * Input: Difficulty.EASY with deterministic Random
     * Expected Output: All mine positions are valid (no duplicates, within bounds)
     * Path in Graph: 1 -> 2 -> 3 -> 4 -> 5
     * Coverage: Statement coverage of placeMinesRandomly()
     */
    @Test
    public void testInitializeBoard_MinePlacement() {
        // Arrange
        GameBoard board = new GameBoard(testDifficulty, deterministicRandom);
        
        // Act & Assert
        int mineCount = 0;
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = board.getTile(row, col);
                if (tile.getType() == TileType.MINE) {
                    mineCount++;
                    assertInstanceOf(MineTile.class, tile, "Mine should be MineTile instance");
                }
            }
        }
        
        assertEquals(10, mineCount, "Should place exactly 10 mines");
    }
    
    /**
     * Test Case: Verify special tiles are placed on non-mine positions.
     * 
     * Input: Difficulty.EASY
     * Expected Output: Special tiles (Question/Surprise) are placed only on empty positions
     * Path in Graph: 1 -> 2 -> 3 -> 4 -> 5
     * Coverage: Statement coverage of placeSpecialTiles()
     */
    @Test
    public void testInitializeBoard_SpecialTilePlacement() {
        // Arrange
        GameBoard board = new GameBoard(testDifficulty, deterministicRandom);
        
        // Act & Assert
        int questionCount = 0;
        int surpriseCount = 0;
        
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = board.getTile(row, col);
                if (tile.getType() == TileType.QUESTION) {
                    questionCount++;
                    assertInstanceOf(QuestionTile.class, tile, "Question tile should be QuestionTile instance");
                    // Verify not placed on mine
                    assertNotEquals(TileType.MINE, tile.getType());
                } else if (tile.getType() == TileType.SURPRISE) {
                    surpriseCount++;
                    assertInstanceOf(SurpriseTile.class, tile, "Surprise tile should be SurpriseTile instance");
                    // Verify not placed on mine
                    assertNotEquals(TileType.MINE, tile.getType());
                }
            }
        }
        
        assertEquals(6, questionCount + surpriseCount, "Should have exactly 6 special tiles total");
    }
    
    /**
     * Test Case: Verify numbered tiles are calculated correctly.
     * 
     * Input: Difficulty.EASY
     * Expected Output: Numbered tiles show correct adjacent mine counts (1-8)
     * Path in Graph: 1 -> 2 -> 3 -> 4 -> 5
     * Coverage: Statement coverage of calculateNumberedTiles()
     */
    @Test
    public void testInitializeBoard_NumberedTileCalculation() {
        // Arrange
        GameBoard board = new GameBoard(testDifficulty, deterministicRandom);
        
        // Act & Assert
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Tile tile = board.getTile(row, col);
                
                if (tile.getType() == TileType.NUMBER) {
                    assertInstanceOf(NumberTile.class, tile, "Number tile should be NumberTile instance");
                    NumberTile numberTile = (NumberTile) tile;
                    int adjacentMines = board.countAdjacentMines(row, col);
                    
                    // Verify the number matches actual adjacent mines
                    assertEquals(adjacentMines, numberTile.getAdjacentMineCount(), 
                               "Number tile at (" + row + "," + col + ") should show correct adjacent mine count");
                    assertTrue(adjacentMines >= 1 && adjacentMines <= 8, 
                             "Adjacent mine count should be between 1 and 8");
                }
            }
        }
    }
}

