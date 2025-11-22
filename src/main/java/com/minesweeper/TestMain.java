package com.minesweeper;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.Difficulty;
import com.minesweeper.model.Game;
import com.minesweeper.model.GameManager;
import com.minesweeper.model.Player;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.tile.Tile;

/**
 * Test class to verify game logic without UI.
 * Demonstrates game initialization, player validation, and tile interactions.
 */
public class TestMain {
    
    public static void main(String[] args) {
        System.out.println("=== MineSweeper Test Console ===\n");
        
        // Initialize GameManager and Controller
        GameManager gameManager = new GameManager();
        GameController controller = new GameController(gameManager);
        
        System.out.println("1. Initial State: " + gameManager.getGameState());
        System.out.println();
        
        // Start a new game
        System.out.println("2. Starting new EASY game...");
        gameManager.startNewGame(Difficulty.EASY, "Alice", "Bob");
        System.out.println("   Game State: " + gameManager.getGameState());
        System.out.println();
        
        // Get game details
        Game game = gameManager.getCurrentGame();
        Player activePlayer = gameManager.getActivePlayer();
        
        System.out.println("3. Game Details:");
        System.out.println("   Difficulty: " + game.getDifficulty());
        System.out.println("   Board Size: " + game.getBoard(1).getRows() + "x" + game.getBoard(1).getCols());
        System.out.println("   Starting Score: " + game.getSharedScore());
        System.out.println("   Starting Hearts: " + game.getSharedHearts());
        System.out.println("   Active Player: " + activePlayer.getName() + " (Player " + activePlayer.getPlayerNumber() + ")");
        System.out.println();
        
        // Display board info
        System.out.println("4. Board Information:");
        for (int playerNum = 1; playerNum <= 2; playerNum++) {
            GameBoard board = game.getBoard(playerNum);
            System.out.println("   Player " + playerNum + " (" + game.getPlayerName(playerNum) + "):");
            System.out.println("   - Total Tiles: " + (board.getRows() * board.getCols()));
            System.out.println("   - Mines: " + board.getMineCount());
            System.out.println("   - Unrevealed Mines: " + board.getUnrevealedMineCount());
        }
        System.out.println();
        
        // Test player validation
        System.out.println("5. Testing Player Validation:");
        
        // Valid action - Player 1's turn
        GameController.ActionResult result1 = controller.validateActivePlayer(1);
        System.out.println("   Player 1 validation: " + result1);
        
        // Invalid action - Not Player 2's turn
        GameController.ActionResult result2 = controller.validateActivePlayer(2);
        System.out.println("   Player 2 validation: " + result2);
        System.out.println();
        
        // Test tile interaction
        System.out.println("6. Testing Tile Interaction (Player 1 reveals tile at 0,0):");
        GameController.ActionResult clickResult = controller.handleLeftClick(1, 0, 0);
        System.out.println("   Result: " + clickResult);
        
        if (clickResult.isSuccess()) {
            Tile tile = game.getBoard(1).getTile(0, 0);
            System.out.println("   Tile state: " + tile.getState());
            System.out.println("   Tile type: " + tile.getType());
            System.out.println("   New active player: " + gameManager.getActivePlayer().getName());
            System.out.println("   New score: " + game.getSharedScore());
        }
        System.out.println();
        
        // Test wrong player trying to play
        System.out.println("7. Testing Validation - Player 1 tries to play again:");
        GameController.ActionResult wrongTurn = controller.handleLeftClick(1, 0, 1);
        System.out.println("   Result: " + wrongTurn);
        System.out.println();
        
        // Test right click (flagging)
        System.out.println("8. Testing Flagging (Player 2 flags tile at 1,1):");
        GameController.ActionResult flagResult = controller.handleRightClick(2, 1, 1);
        System.out.println("   Result: " + flagResult);
        
        if (flagResult.isSuccess()) {
            Tile tile = game.getBoard(2).getTile(1, 1);
            System.out.println("   Tile state: " + tile.getState());
            System.out.println("   New active player: " + gameManager.getActivePlayer().getName());
        }
        System.out.println();
        
        // Display final board state (first 5x5 area of Player 1's board)
        System.out.println("9. Sample Board State (Player 1, top-left 5x5):");
        displayBoardSection(game.getBoard(1), 5, 5);
        System.out.println();
        
        // Test reset functionality
        System.out.println("10. Testing Game Reset:");
        System.out.println("    Current score before reset: " + game.getSharedScore());
        gameManager.resetCurrentGame();
        System.out.println("    Score after reset: " + gameManager.getCurrentGame().getSharedScore());
        System.out.println("    Active player after reset: " + gameManager.getActivePlayer().getName());
        System.out.println();
        
        System.out.println("=== Test Complete ===");
    }
    
    /**
     * Display a section of the board in a grid format.
     */
    private static void displayBoardSection(GameBoard board, int maxRows, int maxCols) {
        int rows = Math.min(maxRows, board.getRows());
        int cols = Math.min(maxCols, board.getCols());
        
        System.out.print("     ");
        for (int col = 0; col < cols; col++) {
            System.out.printf("%3d", col);
        }
        System.out.println();
        System.out.print("    ");
        for (int col = 0; col < cols; col++) {
            System.out.print("---");
        }
        System.out.println();
        
        for (int row = 0; row < rows; row++) {
            System.out.printf("%3d |", row);
            for (int col = 0; col < cols; col++) {
                Tile tile = board.getTile(row, col);
                String symbol = getTileSymbol(tile);
                System.out.printf("%3s", symbol);
            }
            System.out.println();
        }
    }
    
    /**
     * Get a symbol representation for a tile.
     */
    private static String getTileSymbol(Tile tile) {
        if (tile.isFlagged()) {
            return "F";
        } else if (tile.isRevealed()) {
            switch (tile.getType()) {
                case MINE: return "*";
                case EMPTY: return ".";
                case NUMBER: 
                    // Get the number for display
                    try {
                        java.lang.reflect.Method method = tile.getClass().getMethod("getAdjacentMineCount");
                        int count = (int) method.invoke(tile);
                        return String.valueOf(count);
                    } catch (Exception e) {
                        return "N";
                    }
                case QUESTION: return "?";
                case SURPRISE: return "!";
                default: return "?";
            }
        } else {
            return "#";
        }
    }
}

