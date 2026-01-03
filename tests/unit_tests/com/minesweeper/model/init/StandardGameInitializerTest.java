package com.minesweeper.model.init;

import com.minesweeper.model.Difficulty;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.Player;
import com.minesweeper.model.ScoreLifeManager;
import com.minesweeper.model.board.GameBoard;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for StandardGameInitializer class.
 * Verifies the Template Method pattern implementation for game initialization.
 * 
 * Contains:
 * - UT-INIT-01: Tests for StandardGameInitializer correctly initializing a GameManager instance
 * 
 * Developer: Template Method Pattern Implementation
 * 
 * @see StandardGameInitializer
 * @see GameInitializer
 */
public class StandardGameInitializerTest {
    
    private GameManager gameManager;
    private StandardGameInitializer initializer;
    
    @BeforeEach
    void setUp() {
        gameManager = new GameManager();
        initializer = new StandardGameInitializer();
    }
    
    // ============================================================================
    // UT-INIT-01: Unit Tests for StandardGameInitializer Class
    // ============================================================================
    /**
     * UT-INIT-01: Unit Testing - StandardGameInitializer Class
     * 
     * Test ID: UT-INIT-01
     * Description: Unit tests verifying StandardGameInitializer correctly initializes
     *              a GameManager instance according to the Template Method pattern.
     * 
     * Test Methods:
     * 1. testInitializesGameManagerCorrectly() - Verify all fields are set properly
     * 2. testDifficultyIsSet() - Verify difficulty is set correctly
     * 3. testScoreLifeManagerCreated() - Verify ScoreLifeManager is created
     * 4. testBoardsCreated() - Verify both boards are created
     * 5. testPlayersCreated() - Verify both players are created
     * 6. testGameStateSetToPlaying() - Verify game state is PLAYING
     * 7. testActivePlayerIsPlayer1() - Verify player 1 starts
     * 8. testValidationRejectsNullDifficulty() - Verify null difficulty throws exception
     * 9. testValidationRejectsNullPlayerNames() - Verify null names throw exception
     * 10. testValidationRejectsEmptyPlayerNames() - Verify empty names throw exception
     */
    @Nested
    @DisplayName("UT-INIT-01: Unit Tests for StandardGameInitializer")
    class UnitTestsStandardGameInitializer {
        
        @Test
        @DisplayName("UT-INIT-01-A: Verify StandardGameInitializer correctly initializes GameManager")
        void testInitializesGameManagerCorrectly() {
            // Test: Verify complete initialization flow
            // Input: Valid difficulty and player names
            // Expected: All GameManager fields properly initialized
            
            initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", "Bob");
            
            // Verify all components are properly set
            assertNotNull(gameManager.getDifficulty(), "Difficulty should be set");
            assertNotNull(gameManager.getBoard(1), "Player 1 board should be created");
            assertNotNull(gameManager.getBoard(2), "Player 2 board should be created");
            assertNotNull(gameManager.getPlayer1(), "Player 1 should be created");
            assertNotNull(gameManager.getPlayer2(), "Player 2 should be created");
            assertEquals(GameManager.GameState.PLAYING, gameManager.getGameState(), 
                "Game state should be PLAYING");
            assertEquals(1, gameManager.getActivePlayerNum(), 
                "Player 1 should be the active player");
        }
        
        @Test
        @DisplayName("UT-INIT-01-B: Verify difficulty is set correctly for each level")
        void testDifficultyIsSet() {
            // Test: Verify difficulty setting for all levels
            
            // Test EASY
            GameManager easyManager = new GameManager();
            initializer.initializeGame(easyManager, Difficulty.EASY, "Player1", "Player2");
            assertEquals(Difficulty.EASY, easyManager.getDifficulty());
            
            // Test MEDIUM
            GameManager mediumManager = new GameManager();
            initializer.initializeGame(mediumManager, Difficulty.MEDIUM, "Player1", "Player2");
            assertEquals(Difficulty.MEDIUM, mediumManager.getDifficulty());
            
            // Test HARD
            GameManager hardManager = new GameManager();
            initializer.initializeGame(hardManager, Difficulty.HARD, "Player1", "Player2");
            assertEquals(Difficulty.HARD, hardManager.getDifficulty());
        }
        
        @Test
        @DisplayName("UT-INIT-01-C: Verify ScoreLifeManager is created with correct initial values")
        void testScoreLifeManagerCreated() {
            // Test: Verify ScoreLifeManager initialization
            // Expected: Starting hearts based on difficulty, score = 0
            
            initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", "Bob");
            
            assertEquals(0, gameManager.getSharedScore(), 
                "Initial score should be 0");
            assertEquals(Difficulty.EASY.getStartingHearts(), gameManager.getSharedHearts(), 
                "Starting hearts should match difficulty setting");
        }
        
        @Test
        @DisplayName("UT-INIT-01-D: Verify boards are created with correct dimensions")
        void testBoardsCreated() {
            // Test: Verify both boards are created with correct size
            
            initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", "Bob");
            
            GameBoard board1 = gameManager.getBoard(1);
            GameBoard board2 = gameManager.getBoard(2);
            
            assertNotNull(board1, "Player 1 board should exist");
            assertNotNull(board2, "Player 2 board should exist");
            
            // Verify board dimensions match difficulty
            assertEquals(Difficulty.EASY.getBoardSize(), board1.getRows(), 
                "Board 1 rows should match difficulty");
            assertEquals(Difficulty.EASY.getBoardSize(), board1.getCols(), 
                "Board 1 cols should match difficulty");
            assertEquals(Difficulty.EASY.getBoardSize(), board2.getRows(), 
                "Board 2 rows should match difficulty");
            assertEquals(Difficulty.EASY.getBoardSize(), board2.getCols(), 
                "Board 2 cols should match difficulty");
            
            // Verify boards are independent (different instances)
            assertNotSame(board1, board2, 
                "Each player should have their own board instance");
        }
        
        @Test
        @DisplayName("UT-INIT-01-E: Verify players are created with correct names and boards")
        void testPlayersCreated() {
            // Test: Verify player objects are correctly created
            
            initializer.initializeGame(gameManager, Difficulty.MEDIUM, "Alice", "Bob");
            
            Player player1 = gameManager.getPlayer1();
            Player player2 = gameManager.getPlayer2();
            
            assertNotNull(player1, "Player 1 should be created");
            assertNotNull(player2, "Player 2 should be created");
            
            assertEquals("Alice", player1.getName(), 
                "Player 1 name should be 'Alice'");
            assertEquals("Bob", player2.getName(), 
                "Player 2 name should be 'Bob'");
            
            assertEquals(1, player1.getPlayerNumber(), 
                "Player 1 should have number 1");
            assertEquals(2, player2.getPlayerNumber(), 
                "Player 2 should have number 2");
            
            // Verify players have correct boards
            assertSame(gameManager.getBoard(1), player1.getBoard(), 
                "Player 1 should have board 1");
            assertSame(gameManager.getBoard(2), player2.getBoard(), 
                "Player 2 should have board 2");
        }
        
        @Test
        @DisplayName("UT-INIT-01-F: Verify game state is set to PLAYING after initialization")
        void testGameStateSetToPlaying() {
            // Test: Verify game state transition
            
            assertEquals(GameManager.GameState.MENU, gameManager.getGameState(), 
                "Initial state should be MENU");
            
            initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", "Bob");
            
            assertEquals(GameManager.GameState.PLAYING, gameManager.getGameState(), 
                "State should be PLAYING after initialization");
            assertTrue(gameManager.isGameActive(), 
                "isGameActive() should return true");
        }
        
        @Test
        @DisplayName("UT-INIT-01-G: Verify player 1 is set as active player")
        void testActivePlayerIsPlayer1() {
            // Test: Verify player 1 starts the game
            
            initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", "Bob");
            
            assertEquals(1, gameManager.getActivePlayerNum(), 
                "Active player should be player 1");
            assertSame(gameManager.getPlayer1(), gameManager.getActivePlayer(), 
                "Active player should be same as player 1 object");
        }
        
        @Test
        @DisplayName("UT-INIT-01-H: Verify null difficulty throws IllegalArgumentException")
        void testValidationRejectsNullDifficulty() {
            // Test: Null difficulty should throw exception
            
            assertThrows(IllegalArgumentException.class, 
                () -> initializer.initializeGame(gameManager, null, "Alice", "Bob"),
                "Null difficulty should throw IllegalArgumentException");
        }
        
        @Test
        @DisplayName("UT-INIT-01-I: Verify null player names throw IllegalArgumentException")
        void testValidationRejectsNullPlayerNames() {
            // Test: Null player names should throw exception
            
            assertThrows(IllegalArgumentException.class, 
                () -> initializer.initializeGame(gameManager, Difficulty.EASY, null, "Bob"),
                "Null player 1 name should throw IllegalArgumentException");
            
            assertThrows(IllegalArgumentException.class, 
                () -> initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", null),
                "Null player 2 name should throw IllegalArgumentException");
        }
        
        @Test
        @DisplayName("UT-INIT-01-J: Verify empty player names throw IllegalArgumentException")
        void testValidationRejectsEmptyPlayerNames() {
            // Test: Empty player names should throw exception
            
            assertThrows(IllegalArgumentException.class, 
                () -> initializer.initializeGame(gameManager, Difficulty.EASY, "", "Bob"),
                "Empty player 1 name should throw IllegalArgumentException");
            
            assertThrows(IllegalArgumentException.class, 
                () -> initializer.initializeGame(gameManager, Difficulty.EASY, "   ", "Bob"),
                "Whitespace-only player 1 name should throw IllegalArgumentException");
            
            assertThrows(IllegalArgumentException.class, 
                () -> initializer.initializeGame(gameManager, Difficulty.EASY, "Alice", ""),
                "Empty player 2 name should throw IllegalArgumentException");
        }
    }
    
    // ============================================================================
    // Integration Tests with GameManager
    // ============================================================================
    @Nested
    @DisplayName("Integration Tests: GameInitializer with GameManager")
    class IntegrationTests {
        
        @Test
        @DisplayName("Verify GameManager uses StandardGameInitializer by default")
        void testGameManagerUsesStandardInitializer() {
            // Test: GameManager should use StandardGameInitializer by default
            
            GameManager manager = new GameManager();
            manager.startNewGame(Difficulty.EASY, "Alice", "Bob");
            
            // Verify all fields are initialized (proves initializer was used)
            assertNotNull(manager.getDifficulty());
            assertNotNull(manager.getBoard(1));
            assertNotNull(manager.getBoard(2));
            assertNotNull(manager.getPlayer1());
            assertNotNull(manager.getPlayer2());
            assertEquals(GameManager.GameState.PLAYING, manager.getGameState());
        }
        
        @Test
        @DisplayName("Verify GameManager can use custom initializer")
        void testGameManagerWithCustomInitializer() {
            // Test: GameManager should accept custom initializer
            
            StandardGameInitializer customInitializer = new StandardGameInitializer();
            GameManager manager = new GameManager(customInitializer);
            
            manager.startNewGame(Difficulty.HARD, "Player1", "Player2");
            
            assertEquals(Difficulty.HARD, manager.getDifficulty());
            assertEquals(GameManager.GameState.PLAYING, manager.getGameState());
        }
        
        @Test
        @DisplayName("Verify null initializer throws IllegalArgumentException")
        void testGameManagerRejectsNullInitializer() {
            // Test: GameManager should reject null initializer
            
            assertThrows(IllegalArgumentException.class, 
                () -> new GameManager(null),
                "Null initializer should throw IllegalArgumentException");
        }
        
        @Test
        @DisplayName("Verify resetCurrentGame uses initializer")
        void testResetCurrentGameUsesInitializer() {
            // Test: Reset should reinitialize using the initializer
            
            GameManager manager = new GameManager();
            manager.startNewGame(Difficulty.MEDIUM, "Alice", "Bob");
            
            // Store original board references
            GameBoard originalBoard1 = manager.getBoard(1);
            GameBoard originalBoard2 = manager.getBoard(2);
            
            // Reset the game
            manager.resetCurrentGame();
            
            // Verify new boards were created (different instances)
            assertNotSame(originalBoard1, manager.getBoard(1), 
                "Board 1 should be a new instance after reset");
            assertNotSame(originalBoard2, manager.getBoard(2), 
                "Board 2 should be a new instance after reset");
            
            // Verify same player names and difficulty
            assertEquals("Alice", manager.getPlayer1Name());
            assertEquals("Bob", manager.getPlayer2Name());
            assertEquals(Difficulty.MEDIUM, manager.getDifficulty());
        }
    }
}

