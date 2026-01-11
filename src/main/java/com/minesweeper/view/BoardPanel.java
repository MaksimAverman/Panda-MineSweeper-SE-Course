package com.minesweeper.view;

import com.minesweeper.model.board.GameBoard;
import com.minesweeper.model.tile.Tile;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.BiConsumer;

/**
 * BoardPanel displays a single player's game board with tiles and mine counter.
 * Handles mouse clicks for tile reveal (left-click) and flag (right-click).
 * 
 * Implements FR-UI-001: Display game board with tile states.
 * Implements FR-MINE-003: Display mine counter per board.
 * Implements FR-TURN-003: Visual distinction for active/inactive board.
 */
public class BoardPanel extends VBox {
    
    private final int playerNumber;
    private final String playerName;
    private final Label titleLabel;
    private final Label mineCounterLabel;
    private final Label flagCounterLabel;
    private final GridPane tileGrid;
    private TileButton[][] tileButtons;
    private GameBoard gameBoard;
    
    // Callbacks for tile interactions
    private BiConsumer<Integer, Integer> onLeftClick;  // (row, col) -> reveal
    private BiConsumer<Integer, Integer> onRightClick; // (row, col) -> flag
    
    // Style constants
    private static final String ACTIVE_BORDER_COLOR = "#3498db";
    private static final String INACTIVE_BORDER_COLOR = "#95a5a6";
    private static final double ACTIVE_OPACITY = 1.0;
    private static final double INACTIVE_OPACITY = 0.7;
    
    /**
     * Constructor for BoardPanel.
     * 
     * @param playerNumber The player number (1 or 2)
     * @param playerName The player's name
     */
    public BoardPanel(int playerNumber, String playerName) {
        this.playerNumber = playerNumber;
        this.playerName = playerName;
        
        // Layout configuration
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setPadding(new Insets(15));
        getStyleClass().add("board-container");
        
        // Player title
        titleLabel = new Label(playerName + "'s Board");
        titleLabel.getStyleClass().add("section-header");
        titleLabel.setStyle("-fx-font-size: 16px;"); // Slight override for size
        
        // Counters container
        HBox countersBox = new HBox(15);
        countersBox.setAlignment(Pos.CENTER);
        
        // Mine counter
        mineCounterLabel = new Label("💣 Mines: 0");
        mineCounterLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 14px;");
        
        // Flag counter - white text for better visibility
        flagCounterLabel = new Label("🚩 Flags: 0");
        flagCounterLabel.setStyle("-fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-font-size: 14px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 2, 0, 1, 1);");
        
        countersBox.getChildren().addAll(mineCounterLabel, flagCounterLabel);
        
        // Tile grid
        tileGrid = new GridPane();
        tileGrid.setAlignment(Pos.CENTER);
        tileGrid.setHgap(2);
        tileGrid.setVgap(2);
        tileGrid.setPadding(new Insets(5));
        tileGrid.setStyle("-fx-background-color: #34495e; -fx-background-radius: 5;");
        
        // Add components
        getChildren().addAll(titleLabel, countersBox, tileGrid);
        
        // Initial inactive style
        setActive(false);
    }

    /**
     * Initialize the board with a GameBoard model.
     * Creates TileButton grid based on board dimensions.
     * 
     * @param board The GameBoard to display
     */
    public void initializeBoard(GameBoard board) {
        this.gameBoard = board;
        
        // Clear existing tiles
        tileGrid.getChildren().clear();
        
        int rows = board.getRows();
        int cols = board.getCols();
        tileButtons = new TileButton[rows][cols];
        
        // Create tile buttons
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                Tile tile = board.getTile(row, col);
                TileButton button = new TileButton(row, col, tile);
                
                // Set click handlers
                final int r = row;
                final int c = col;
                
                button.setOnMousePressed(event -> {
                    if (event.getButton() == MouseButton.PRIMARY) {
                        // Left click - reveal
                        if (onLeftClick != null) {
                            onLeftClick.accept(r, c);
                        }
                    } else if (event.getButton() == MouseButton.SECONDARY) {
                        // Right click - flag
                        if (onRightClick != null) {
                            onRightClick.accept(r, c);
                        }
                    }
                });
                
                tileButtons[row][col] = button;
                tileGrid.add(button, col, row);
            }
        }
        
        // Update mine counter
        updateMineCounter();
    }
    
    /**
     * Refresh all tile visuals from the model.
     * Called after game state changes.
     */
    public void refreshBoard() {
        if (gameBoard == null || tileButtons == null) {
            return;
        }
        
        for (int row = 0; row < gameBoard.getRows(); row++) {
            for (int col = 0; col < gameBoard.getCols(); col++) {
                Tile tile = gameBoard.getTile(row, col);
                tileButtons[row][col].setTile(tile);
            }
        }
        
        updateMineCounter();
    }
    
    /**
     * Update the mine counter display.
     * Shows: Total Mines - Flagged Tiles
     * Implements FR-MINE-003.
     */
    public void updateMineCounter() {
        if (gameBoard == null) {
            mineCounterLabel.setText("💣 Mines: 0");
            flagCounterLabel.setText("🚩 Flags: 0");
            return;
        }
        
        int unrevealedMines = gameBoard.getUnrevealedMineCount();
        int remainingFlags = gameBoard.getRemainingFlags();
        
        mineCounterLabel.setText("💣 Mines: " + unrevealedMines);
        flagCounterLabel.setText("🚩 Flags: " + remainingFlags);
    }

     /**
     * Set the active state of this board panel.
     * Active boards are highlighted, inactive boards are dimmed.
     * Implements FR-TURN-003: Visually distinguish active board.
     * 
     * @param active true if this is the active player's board
     */
    public void setActive(boolean active) {
        if (active) {
            if (!getStyleClass().contains("active-board")) {
                getStyleClass().add("active-board");
            }
            titleLabel.setStyle("-fx-text-fill: #f1c40f; -fx-font-weight: bold; -fx-font-size: 16px;");
            setOpacity(1.0);
        } else {
            getStyleClass().remove("active-board");
            titleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 16px;");
            setOpacity(0.7);
        }
    }
    
    /**
     * Set the callback for left-click (reveal) actions.
     * 
     * @param handler BiConsumer receiving (row, col)
     */
    public void setOnLeftClick(BiConsumer<Integer, Integer> handler) {
        this.onLeftClick = handler;
    }
    
    /**
     * Set the callback for right-click (flag) actions.
     * 
     * @param handler BiConsumer receiving (row, col)
     */
    public void setOnRightClick(BiConsumer<Integer, Integer> handler) {
        this.onRightClick = handler;
    }
    
    /**
     * @return The player number (1 or 2)
     */
    public int getPlayerNumber() {
        return playerNumber;
    }
    
    /**
     * @return The player's name
     */
    public String getPlayerName() {
        return playerName;
    }
    
    /**
     * @return The GameBoard model
     */
    public GameBoard getGameBoard() {
        return gameBoard;
    }
}

