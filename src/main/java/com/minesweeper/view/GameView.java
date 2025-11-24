package com.minesweeper.view;

import com.minesweeper.model.GameManager;
import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.Difficulty;
import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileState;
import com.minesweeper.model.tile.NumberTile;

/**
 * View layer for the MineSweeper game following MVC pattern.
 * Provides data access methods for rendering the game state.
 * Does not contain rendering logic - serves as a data provider for the UI layer.
 * Follows Dependency Inversion: depends on Game abstraction, not concrete implementations.
 */
public class GameView {
    
    private final GameManager gameManager;
    
    /**
     * Constructor for GameView.
     * 
     * @param gameManager The GameManager model this view represents
     * @throws IllegalArgumentException if gameManager is null
     */
    public GameView(GameManager gameManager) {
        if (gameManager == null) {
            throw new IllegalArgumentException("GameManager cannot be null");
        }
        this.gameManager = gameManager;
    }
    
    /**
     * Get board data for rendering a specific player's board.
     * Returns a 2D array containing tile information for the UI to display.
     * 
     * @param playerNum The player number (1 or 2)
     * @return 2D array of TileDisplayData containing state and display information
     * @throws IllegalArgumentException if playerNum is not 1 or 2
     */
    public TileDisplayData[][] getBoardData(int playerNum) {
        GameBoard board = gameManager.getBoard(playerNum);
        int rows = board.getRows();
        int cols = board.getCols();
        
        TileDisplayData[][] displayData = new TileDisplayData[rows][cols];
        
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = board.getTile(row, col);
                displayData[row][col] = createTileDisplayData(tile);
            }
        }
        
        return displayData;
    }
    
    /**
     * Create display data for a single tile.
     * Encapsulates what should be shown to the player based on tile state.
     * 
     * @param tile The tile to create display data for
     * @return TileDisplayData containing display information
     */
    private TileDisplayData createTileDisplayData(Tile tile) {
        TileState state = tile.getState();
        String displayValue = "";
        
        // Only show content if tile is revealed
        if (state == TileState.REVEALED) {
            if (tile instanceof NumberTile) {
                NumberTile numberTile = (NumberTile) tile;
                displayValue = String.valueOf(numberTile.getAdjacentMineCount());
            } else {
                displayValue = tile.getType().toString();
            }
        } else if (state == TileState.FLAGGED) {
            displayValue = "FLAG";
        } else {
            displayValue = "HIDDEN";
        }
        
        return new TileDisplayData(
            tile.getRow(),
            tile.getCol(),
            state,
            tile.getType(),
            displayValue
        );
    }
    
    /**
     * Get player information including names and active turn indicator.
     * 
     * @return PlayerInfo object containing player names and active player
     */
    public PlayerInfo getPlayerInfo() {
        return new PlayerInfo(
            gameManager.getPlayer1Name(),
            gameManager.getPlayer2Name(),
            gameManager.getActivePlayerNum()
        );
    }
    
    /**
     * Get current game statistics for display.
     * Includes score, hearts, unrevealed mine counts, and difficulty parameters.
     * 
     * @return GameStats object containing current game statistics
     */
    public GameStats getGameStats() {
        return new GameStats(
            gameManager.getSharedScore(),
            gameManager.getSharedHearts(),
            gameManager.getBoard(1).getUnrevealedMineCount(),
            gameManager.getBoard(2).getUnrevealedMineCount(),
            gameManager.getDifficulty()
        );
    }
    
    /**
     * Inner class representing display data for a single tile.
     */
    public static class TileDisplayData {
        private final int row;
        private final int col;
        private final TileState state;
        private final com.minesweeper.model.tile.TileType type;
        private final String displayValue;
        
        public TileDisplayData(int row, int col, TileState state, 
                              com.minesweeper.model.tile.TileType type, String displayValue) {
            this.row = row;
            this.col = col;
            this.state = state;
            this.type = type;
            this.displayValue = displayValue;
        }
        
        public int getRow() { return row; }
        public int getCol() { return col; }
        public TileState getState() { return state; }
        public com.minesweeper.model.tile.TileType getType() { return type; }
        public String getDisplayValue() { return displayValue; }
    }
    
    /**
     * Inner class representing player information.
     */
    public static class PlayerInfo {
        private final String player1Name;
        private final String player2Name;
        private final int activePlayer;
        
        public PlayerInfo(String player1Name, String player2Name, int activePlayer) {
            this.player1Name = player1Name;
            this.player2Name = player2Name;
            this.activePlayer = activePlayer;
        }
        
        public String getPlayer1Name() { return player1Name; }
        public String getPlayer2Name() { return player2Name; }
        public int getActivePlayer() { return activePlayer; }
        public String getActivePlayerName() {
            return activePlayer == 1 ? player1Name : player2Name;
        }
    }
    
    /**
     * Inner class representing game statistics.
     */
    public static class GameStats {
        private final int sharedScore;
        private final int sharedHearts;
        private final int player1UnrevealedMines;
        private final int player2UnrevealedMines;
        private final Difficulty difficulty;
        
        public GameStats(int sharedScore, int sharedHearts, 
                        int player1UnrevealedMines, int player2UnrevealedMines,
                        Difficulty difficulty) {
            this.sharedScore = sharedScore;
            this.sharedHearts = sharedHearts;
            this.player1UnrevealedMines = player1UnrevealedMines;
            this.player2UnrevealedMines = player2UnrevealedMines;
            this.difficulty = difficulty;
        }
        
        public int getSharedScore() { return sharedScore; }
        public int getSharedHearts() { return sharedHearts; }
        public int getPlayer1UnrevealedMines() { return player1UnrevealedMines; }
        public int getPlayer2UnrevealedMines() { return player2UnrevealedMines; }
        public Difficulty getDifficulty() { return difficulty; }
        public String getDifficultyName() { return difficulty.name(); }
    }
}
