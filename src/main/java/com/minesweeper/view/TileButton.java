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
        
        // Initial render
        updateVisual();
    }
    
    /**
     * Update the visual appearance based on current tile state.
     * Called after any tile state change.
     */
    public void updateVisual() {
        setDisable(false); // Reset disabled state
        if (tile == null) {
            setHiddenStyle();
            return;
        }
        
        TileState state = tile.getState();
        
        switch (state) {
            case HIDDEN:
                setHiddenStyle();
                break;
            case FLAGGED:
                setFlaggedStyle();
                break;
            case REVEALED:
                setRevealedStyle();
                break;
        }
    }
    
    /**
     * Set the style for a hidden tile.
     */
    private void setHiddenStyle() {
        setText("");
        setStyle(createStyle(COLOR_HIDDEN, "white", true));
        
        // Hover effect for hidden tiles
        setOnMouseEntered(e -> setStyle(createStyle(COLOR_HIDDEN_HOVER, "white", true)));
        setOnMouseExited(e -> setStyle(createStyle(COLOR_HIDDEN, "white", true)));
    }
    
    /**
     * Set the style for a flagged tile.
     * Implements FR-MINE-006: Flagged tile visual representation.
     */
    private void setFlaggedStyle() {
        setText(SYMBOL_FLAG);
        setText(SYMBOL_FLAG);
        // setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 16));
        setStyle(createStyle(COLOR_FLAGGED, "white", true) + "-fx-font-family: 'Segoe UI Emoji', 'Apple Color Emoji', 'Symbol', 'Verdana'; -fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Remove hover effect for flagged tiles
        setOnMouseEntered(null);
        setOnMouseExited(null);
    }
    
    /**
     * Set the style for a revealed tile based on its type.
     */
    private void setRevealedStyle() {
        TileType type = tile.getType();
        
        // Remove hover effects for revealed tiles
        setOnMouseEntered(null);
        setOnMouseExited(null);
        
        switch (type) {
            case EMPTY:
                setText("");
                setStyle(createStyle(COLOR_EMPTY, "#2c3e50", false));
                break;
                
            case NUMBER:
                int count = getAdjacentMineCount();
                setText(String.valueOf(count));
                setFont(Font.font("Arial", FontWeight.BOLD, 16));
                String numberColor = (count >= 1 && count <= 8) ? NUMBER_COLORS[count - 1] : "#2c3e50";
                setStyle(createStyle(COLOR_EMPTY, numberColor, false));
                break;
                
            case MINE:
                setText(SYMBOL_MINE);
                // setFont(Font.font("Segoe UI Emoji", FontWeight.BOLD, 16));
                setStyle(createStyle(COLOR_MINE, "white", false) + "-fx-font-family: 'Segoe UI Emoji', 'Apple Color Emoji', 'Symbol', 'Verdana'; -fx-font-size: 16px; -fx-font-weight: bold;");
                break;
                
            case QUESTION:
                setText(SYMBOL_QUESTION);
                String qStyle = "-fx-font-family: 'Segoe UI Emoji', 'Apple Color Emoji', 'Symbol', 'Verdana'; -fx-font-size: 16px; -fx-font-weight: bold;";
                if (tile instanceof ActivatableTile && ((ActivatableTile) tile).isActivated()) {
                    setText(SYMBOL_QUESTION + " \u2713");
                    setStyle(createStyle("#8e44ad", "white", false) + "-fx-opacity: 0.7;" + qStyle); // Darker purple + Opacity
                    setDisable(true);
                } else {
                    setStyle(createStyle(COLOR_QUESTION, "white", false) + qStyle);
                }
                break;
                
            case SURPRISE:
                setText(SYMBOL_SURPRISE);
                String sStyle = "-fx-font-family: 'Segoe UI Emoji', 'Apple Color Emoji', 'Symbol', 'Verdana'; -fx-font-size: 16px; -fx-font-weight: bold;";
                if (tile instanceof ActivatableTile && ((ActivatableTile) tile).isActivated()) {
                    setText(SYMBOL_SURPRISE + " \u2713");
                    setStyle(createStyle("#d35400", "white", false) + "-fx-opacity: 0.7;" + sStyle); // Darker orange + Opacity
                    setDisable(true);
                } else {
                    setStyle(createStyle(COLOR_SURPRISE, "white", false) + sStyle);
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
     * Create a CSS style string for the button.
     */
    private String createStyle(String bgColor, String textColor, boolean raised) {
        StringBuilder style = new StringBuilder();
        style.append("-fx-background-color: ").append(bgColor).append(";");
        style.append("-fx-text-fill: ").append(textColor).append(";");
        style.append("-fx-background-radius: 4;");
        style.append("-fx-border-radius: 4;");
        style.append("-fx-cursor: hand;");
        
        if (raised) {
            style.append("-fx-border-color: #bdc3c7 #7f8c8d #7f8c8d #bdc3c7;");
            style.append("-fx-border-width: 2;");
        } else {
            style.append("-fx-border-color: #bdc3c7;");
            style.append("-fx-border-width: 1;");
        }
        
        return style.toString();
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

