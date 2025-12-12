package com.minesweeper.model.board;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.tile.MineTile;
import com.minesweeper.model.tile.QuestionTile;
import com.minesweeper.model.tile.SurpriseTile;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.RepeatedTest;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Tests for GameBoard class.
 * 
 * Contains:
 * - OR-TEST-001: Unit tests for special tile position validity
 * 
 * Test Focus: Ensure special tiles (Question, Surprise) are placed only on empty 
 * (non-mine, non-occupied) positions during board initialization.
 * 
 * Developer: Nir Manor
 * 
 * Requirement: FR-INIT-003 - "The system shall create two independent boards per 
 * difficulty specifications with randomized mine, question, and surprise tile placement."
 * 
 * @see GameBoard
 */
public class GameBoardTest {

    // ============================================================================
    // OR-TEST-001: Unit Tests for Special Tile Position Validity
    // ============================================================================
    /**
     * OR-TEST-001: Unit Testing - Special Tile Position Validity
     * 
     * Test ID: OR-TEST-001-TILE
     * Description: Ensure special tiles (Question and Surprise) are placed only on 
     *              empty tiles (not on mines, not overlapping with each other).
     * 
     * Requirement (FR-INIT-003):
     * "The system shall create two independent boards per difficulty specifications 
     * with randomized mine, question, and surprise tile placement."
     * 
     * Additional Logic from Board Building (Section 2.2 of Project Instructions):
     * 1. Mine squares are randomly dispersed across the board.
     * 2. Remaining squares become Empty or Number based on adjacent mines.
     * 3. Empty squares are randomly selected and converted into Question Squares.
     * 4. Other empty squares are randomly selected and converted into Surprise Squares.
     * 
     * Test Cases:
     * 1. No special tile overlaps with a mine
     * 2. No two special tiles occupy the same position
     * 3. Special tiles are placed in valid board positions
     * 4. Correct number of special tiles per difficulty
     */
    @Nested
    @DisplayName("OR-TEST-001: Special Tile Position Validity")
    class SpecialTilePositionValidityTests {

        @Test
        @DisplayName("Special tiles are not placed on mine positions")
        void testSpecialTilesNotOnMines() {
            // Test all difficulty levels
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                // Collect all mine positions
                Set<String> minePositions = new HashSet<>();
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        if (tile instanceof MineTile) {
                            minePositions.add(row + "," + col);
                        }
                    }
                }
                
                // Verify no special tiles are at mine positions
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        String pos = row + "," + col;
                        
                        if (tile instanceof QuestionTile || tile instanceof SurpriseTile) {
                            assertFalse(minePositions.contains(pos),
                                String.format("[%s] Special tile at (%d,%d) should not be on a mine position",
                                    difficulty, row, col));
                        }
                    }
                }
            }
        }

        @Test
        @DisplayName("No two special tiles occupy the same position")
        void testNoOverlappingSpecialTiles() {
            // Test all difficulty levels
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                Set<String> specialTilePositions = new HashSet<>();
                int specialTileCount = 0;
                
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        
                        if (tile instanceof QuestionTile || tile instanceof SurpriseTile) {
                            String pos = row + "," + col;
                            boolean isNew = specialTilePositions.add(pos);
                            
                            assertTrue(isNew,
                                String.format("[%s] Position (%d,%d) has multiple special tiles",
                                    difficulty, row, col));
                            specialTileCount++;
                        }
                    }
                }
                
                // Verify count matches unique positions
                assertEquals(specialTilePositions.size(), specialTileCount,
                    "[" + difficulty + "] Special tile count should match unique positions");
            }
        }

        @Test
        @DisplayName("Special tiles are placed within valid board boundaries")
        void testSpecialTilesWithinBoundaries() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                int boardSize = difficulty.getBoardSize();
                
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        
                        if (tile instanceof QuestionTile || tile instanceof SurpriseTile) {
                            assertTrue(row >= 0 && row < boardSize,
                                String.format("[%s] Special tile row %d should be within [0, %d)",
                                    difficulty, row, boardSize));
                            assertTrue(col >= 0 && col < boardSize,
                                String.format("[%s] Special tile col %d should be within [0, %d)",
                                    difficulty, col, boardSize));
                        }
                    }
                }
            }
        }

        @Test
        @DisplayName("Correct number of special tiles per difficulty")
        void testCorrectSpecialTileCount() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                int expectedCount = difficulty.getSpecialTileCount();
                
                int actualCount = 0;
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        if (tile instanceof QuestionTile || tile instanceof SurpriseTile) {
                            actualCount++;
                        }
                    }
                }
                
                assertEquals(expectedCount, actualCount,
                    String.format("[%s] Expected %d special tiles, found %d",
                        difficulty, expectedCount, actualCount));
            }
        }

        @Test
        @DisplayName("Each tile position has exactly one tile type")
        void testEachPositionHasOneTileType() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        
                        assertNotNull(tile,
                            String.format("[%s] Position (%d,%d) should have a tile",
                                difficulty, row, col));
                        
                        // Count how many types this tile matches
                        int typeCount = 0;
                        if (tile.getType() == TileType.MINE) typeCount++;
                        if (tile.getType() == TileType.NUMBER) typeCount++;
                        if (tile.getType() == TileType.EMPTY) typeCount++;
                        if (tile.getType() == TileType.QUESTION) typeCount++;
                        if (tile.getType() == TileType.SURPRISE) typeCount++;
                        
                        assertEquals(1, typeCount,
                            String.format("[%s] Position (%d,%d) should have exactly one tile type",
                                difficulty, row, col));
                    }
                }
            }
        }

        @RepeatedTest(5)
        @DisplayName("Random board generation maintains validity (stress test)")
        void testRandomBoardGenerationMaintainsValidity() {
            // Use different random seeds to test randomness
            Random random = new Random();
            
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty, random);
                
                Set<String> allPositions = new HashSet<>();
                int mineCount = 0;
                int questionCount = 0;
                int surpriseCount = 0;
                
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        String pos = row + "," + col;
                        
                        // Ensure position is unique
                        assertTrue(allPositions.add(pos),
                            "Position should be unique");
                        
                        // Count tile types
                        if (tile instanceof MineTile) mineCount++;
                        if (tile instanceof QuestionTile) questionCount++;
                        if (tile instanceof SurpriseTile) surpriseCount++;
                        
                        // Special tiles should never be mines
                        if (tile instanceof QuestionTile || tile instanceof SurpriseTile) {
                            assertNotEquals(TileType.MINE, tile.getType(),
                                "Special tile should not be a mine");
                        }
                    }
                }
                
                // Verify expected counts
                assertEquals(difficulty.getMineCount(), mineCount,
                    "[" + difficulty + "] Mine count should match");
                assertEquals(difficulty.getSpecialTileCount(), questionCount + surpriseCount,
                    "[" + difficulty + "] Special tile count should match");
            }
        }
    }

    // ============================================================================
    // Additional Board Initialization Tests
    // ============================================================================
    @Nested
    @DisplayName("Board Initialization Tests")
    class BoardInitializationTests {

        @Test
        @DisplayName("Board size matches difficulty specification")
        void testBoardSizeMatchesDifficulty() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                assertEquals(difficulty.getBoardSize(), board.getRows(),
                    "[" + difficulty + "] Rows should match difficulty");
                assertEquals(difficulty.getBoardSize(), board.getCols(),
                    "[" + difficulty + "] Cols should match difficulty");
            }
        }

        @Test
        @DisplayName("Mine count matches difficulty specification")
        void testMineCountMatchesDifficulty() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                int actualMines = 0;
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        if (board.getTile(row, col) instanceof MineTile) {
                            actualMines++;
                        }
                    }
                }
                
                assertEquals(difficulty.getMineCount(), actualMines,
                    "[" + difficulty + "] Mine count should match");
                assertEquals(difficulty.getMineCount(), board.getMineCount(),
                    "[" + difficulty + "] getMineCount() should return correct value");
            }
        }

        @Test
        @DisplayName("Number tiles have correct adjacent mine counts")
        void testNumberTilesHaveCorrectCounts() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        
                        if (tile.getType() == TileType.NUMBER) {
                            int adjacentMines = board.countAdjacentMines(row, col);
                            assertTrue(adjacentMines >= 1 && adjacentMines <= 8,
                                String.format("[%s] Number tile at (%d,%d) should have 1-8 adjacent mines, has %d",
                                    difficulty, row, col, adjacentMines));
                        } else if (tile.getType() == TileType.EMPTY) {
                            int adjacentMines = board.countAdjacentMines(row, col);
                            assertEquals(0, adjacentMines,
                                String.format("[%s] Empty tile at (%d,%d) should have 0 adjacent mines",
                                    difficulty, row, col));
                        }
                    }
                }
            }
        }

        @Test
        @DisplayName("All board positions are filled")
        void testAllPositionsFilled() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                int expectedTotal = difficulty.getBoardSize() * difficulty.getBoardSize();
                int actualCount = 0;
                
                for (int row = 0; row < board.getRows(); row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Tile tile = board.getTile(row, col);
                        assertNotNull(tile,
                            String.format("[%s] Position (%d,%d) should not be null",
                                difficulty, row, col));
                        actualCount++;
                    }
                }
                
                assertEquals(expectedTotal, actualCount,
                    "[" + difficulty + "] All positions should be filled");
            }
        }

        @Test
        @DisplayName("Board reports correct unrevealed mine count")
        void testUnrevealedMineCount() {
            for (Difficulty difficulty : Difficulty.values()) {
                GameBoard board = new GameBoard(difficulty);
                
                assertEquals(difficulty.getMineCount(), board.getUnrevealedMineCount(),
                    "[" + difficulty + "] Initial unrevealed mine count should match mine count");
            }
        }
    }

    // ============================================================================
    // Board Validation Tests
    // ============================================================================
    @Nested
    @DisplayName("Board Position Validation Tests")
    class BoardPositionValidationTests {

        @Test
        @DisplayName("isValidPosition returns true for valid positions")
        void testIsValidPositionTrue() {
            GameBoard board = new GameBoard(Difficulty.EASY);
            
            assertTrue(board.isValidPosition(0, 0), "Top-left should be valid");
            assertTrue(board.isValidPosition(0, board.getCols() - 1), "Top-right should be valid");
            assertTrue(board.isValidPosition(board.getRows() - 1, 0), "Bottom-left should be valid");
            assertTrue(board.isValidPosition(board.getRows() - 1, board.getCols() - 1), "Bottom-right should be valid");
            assertTrue(board.isValidPosition(board.getRows() / 2, board.getCols() / 2), "Center should be valid");
        }

        @Test
        @DisplayName("isValidPosition returns false for invalid positions")
        void testIsValidPositionFalse() {
            GameBoard board = new GameBoard(Difficulty.EASY);
            
            assertFalse(board.isValidPosition(-1, 0), "Negative row should be invalid");
            assertFalse(board.isValidPosition(0, -1), "Negative col should be invalid");
            assertFalse(board.isValidPosition(-1, -1), "Negative row and col should be invalid");
            assertFalse(board.isValidPosition(board.getRows(), 0), "Row at size should be invalid");
            assertFalse(board.isValidPosition(0, board.getCols()), "Col at size should be invalid");
            assertFalse(board.isValidPosition(100, 100), "Far out of bounds should be invalid");
        }

        @Test
        @DisplayName("getTile throws exception for invalid positions")
        void testGetTileThrowsForInvalidPosition() {
            GameBoard board = new GameBoard(Difficulty.EASY);
            
            assertThrows(IndexOutOfBoundsException.class,
                () -> board.getTile(-1, 0),
                "Should throw for negative row");
            
            assertThrows(IndexOutOfBoundsException.class,
                () -> board.getTile(0, -1),
                "Should throw for negative col");
            
            assertThrows(IndexOutOfBoundsException.class,
                () -> board.getTile(board.getRows(), 0),
                "Should throw for row out of bounds");
        }
    }
}
