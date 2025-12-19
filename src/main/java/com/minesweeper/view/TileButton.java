package com.minesweeper.view;

import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileState;
import com.minesweeper.model.tile.TileType;
import com.minesweeper.model.tile.ActivatableTile;
import com.minesweeper.model.tile.NumberTile;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * TileButton represents a single tile on the game board.
 * Displays different visual states based on tile state (HIDDEN/REVEALED/FLAGGED)
 * and tile type (MINE/NUMBER/EMPTY/QUESTION/SURPRISE).
 * 
 * Implements FR-TILE-008: Update tile visual representation after every action.
 * Implements FR-MINE-006: Flagged tile visual representation.
 */
public class TileButton extends Button {
    
    // Tile size constants
    private static final int TILE_SIZE = 35;
    
    // Color constants for different tile states and types
    private static final String COLOR_HIDDEN = "#7f8c8d";
    private static final String COLOR_HIDDEN_HOVER = "#95a5a6";
    private static final String COLOR_FLAGGED = "#e74c3c"; // Red
    private static final String COLOR_EMPTY = "#ecf0f1";
    private static final String COLOR_MINE = "#2c3e50";    // Dark/Black
    private static final String COLOR_QUESTION = "#9b59b6";
    private static final String COLOR_SURPRISE = "#f39c12"; // Orange
    
    // Number colors (1-8) - classic minesweeper colors
    private static final String[] NUMBER_COLORS = {
        "#3498db", // 1 - blue
        "#27ae60", // 2 - green
        "#e74c3c", // 3 - red
        "#8e44ad", // 4 - purple
        "#c0392b", // 5 - dark red
        "#16a085", // 6 - teal
        "#2c3e50", // 7 - dark
        "#7f8c8d"  // 8 - gray
    };
    
    // Unicode symbols for special tiles
    private static final String SYMBOL_FLAG = "\uD83D\uDEA9"; // Flag
    private static final String SYMBOL_MINE = "\uD83D\uDCA3"; // Bomb
    private static final String SYMBOL_QUESTION = "Q";
    private static final String SYMBOL_SURPRISE = "S";
    
    private final int row;
    private final int col;
    private Tile tile;
    
    /**
     * Constructor for TileButton.
     * 
     * @param row The row position of this tile
     * @param col The column position of this tile
     * @param tile The tile model this button represents
     */
    public TileButton(int row, int col, Tile tile) {
        this.row = row;
        this.col = col;
        this.tile = tile;
        
        // Set fixed size
        setPrefSize(TILE_SIZE, TILE_SIZE);
        setMinSize(TILE_SIZE, TILE_SIZE);
        setMaxSize(TILE_SIZE, TILE_SIZE);
        
        // Set alignment
        setAlignment(Pos.CENTER);
        setPadding(javafx.geometry.Insets.EMPTY); // Fix: Remove padding to max space
        setTextOverrun(javafx.scene.control.OverrunStyle.CLIP); // Fix: Prevent "..." truncation
        
        // Initial style class
        getStyleClass().add("tile-button");
        
        // Initial render
        updateVisual();
    }
    
    /**
     * Update the visual appearance based on current tile state.
     * Called after any tile state change.
     */
    public void updateVisual() {
        setDisable(false); // Reset disabled state
        getStyleClass().removeAll("tile-revealed", "tile-mine", "tile-flagged");
        // Remove number classes
        for(int i=1; i<=8; i++) getStyleClass().remove("tile-revealed-" + i);

        if (tile == null) {
            setText("");
            return;
        }
        
        TileState state = tile.getState();
        
        switch (state) {
            case HIDDEN:
                setText("");
                break;
            case FLAGGED:
                setText(SYMBOL_FLAG);
                getStyleClass().add("tile-flagged");
                break;
            case REVEALED:
                setRevealedStyle();
                break;
        }
    }
    
    /**
     * Set the style for a revealed tile based on its type.
     */
    private void setRevealedStyle() {
        getStyleClass().add("tile-revealed");
        TileType type = tile.getType();
        
        switch (type) {
            case EMPTY:
                setText("");
                break;
                
            case NUMBER:
                int count = getAdjacentMineCount();
                setText(String.valueOf(count));
                if (count >= 1 && count <= 8) {
                    getStyleClass().add("tile-revealed-" + count);
                }
                break;
                
            case MINE:
                setText(SYMBOL_MINE);
                if (tile instanceof com.minesweeper.model.tile.MineTile && 
                    ((com.minesweeper.model.tile.MineTile) tile).isDefused()) {
                    getStyleClass().add("tile-mine-defused");
                } else {
                    getStyleClass().add("tile-mine");
                }
                break;
                
            case QUESTION:
                setText(SYMBOL_QUESTION);
                if (tile instanceof ActivatableTile && ((ActivatableTile) tile).isActivated()) {
                    setText(SYMBOL_QUESTION + " \u2713");
                    setDisable(true);
                } else {
                    getStyleClass().add("tile-question");
                }
                break;
                
            case SURPRISE:
                setText(SYMBOL_SURPRISE);
                if (tile instanceof ActivatableTile && ((ActivatableTile) tile).isActivated()) {
                    setText(SYMBOL_SURPRISE + " \u2713");
                    setDisable(true);
                } else {
                    getStyleClass().add("tile-surprise");
                }
                break;
        }
    }
    
    /**
     * Get the adjacent mine count for number tiles.
     */
    private int getAdjacentMineCount() {
        if (tile instanceof NumberTile) {
            return ((NumberTile) tile).getAdjacentMineCount();
        }
        return 0;
    }
    
    /**
     * Update the tile reference and refresh visual.
     * 
     * @param tile The new tile to display
     */
    public void setTile(Tile tile) {
        this.tile = tile;
        updateVisual();
    }
    
    /**
     * @return The row position of this tile
     */
    public int getRow() {
        return row;
    }
    
    /**
     * @return The column position of this tile
     */
    public int getCol() {
        return col;
    }
    
    /**
     * @return The tile model this button represents
     */
    public Tile getTile() {
        return tile;
    }
}

