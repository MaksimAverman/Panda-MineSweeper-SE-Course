package com.minesweeper.view;

import com.minesweeper.model.tile.Tile;
import com.minesweeper.model.tile.TileState;
import com.minesweeper.model.tile.TileType;
import com.minesweeper.model.tile.ActivatableTile;
import com.minesweeper.model.tile.NumberTile;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
    
    // Tile size constants - smaller to fit HARD mode (16x16) boards
    private static final int TILE_SIZE = 35;
    private static final int ICON_SIZE = 22;
    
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
    
    // PNG image paths for special tiles (place these in src/main/resources/icons/)
    private static final String ICON_FLAG = "/icons/icon_flag.png";
    private static final String ICON_MINE = "/icons/icon_mine.png";
    private static final String ICON_QUESTION = "/icons/icon_question.png";
    private static final String ICON_SURPRISE = "/icons/icon_surprise.png";
    private static final String ICON_DEFUSED = "/icons/icon_defused.png";
    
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
        setContentDisplay(ContentDisplay.CENTER);
        setPadding(javafx.geometry.Insets.EMPTY);
        setTextOverrun(javafx.scene.control.OverrunStyle.CLIP);
        
        // Initial style class
        getStyleClass().add("tile-button");
        
        // Initial render
        updateVisual();
    }
    
    /**
     * Load an icon image from resources.
     * Returns null if image not found (placeholder).
     */
    private ImageView loadIcon(String path) {
        try {
            Image img = new Image(getClass().getResourceAsStream(path));
            ImageView iv = new ImageView(img);
            iv.setFitWidth(ICON_SIZE);
            iv.setFitHeight(ICON_SIZE);
            iv.setPreserveRatio(true);
            return iv;
        } catch (Exception e) {
            // Image not found - return placeholder text indicator
            return null;
        }
    }
    
    /**
     * Update the visual appearance based on current tile state.
     * Called after any tile state change.
     */
    public void updateVisual() {
        setDisable(false); // Reset disabled state
        setGraphic(null);  // Clear any previous icon
        setText("");       // Clear any previous text
        getStyleClass().removeAll("tile-revealed", "tile-mine", "tile-flagged", "tile-question", "tile-surprise", "tile-mine-defused");
        // Remove number classes
        for(int i=1; i<=8; i++) getStyleClass().remove("tile-revealed-" + i);

        if (tile == null) {
            return;
        }
        
        TileState state = tile.getState();
        
        switch (state) {
            case HIDDEN:
                // Empty hidden tile
                break;
            case FLAGGED:
                ImageView flagIcon = loadIcon(ICON_FLAG);
                if (flagIcon != null) {
                    setGraphic(flagIcon);
                } else {
                    setText("F"); // Fallback text
                }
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
                // Empty revealed tile - no content
                break;
                
            case NUMBER:
                int count = getAdjacentMineCount();
                setText(String.valueOf(count));
                if (count >= 1 && count <= 8) {
                    getStyleClass().add("tile-revealed-" + count);
                }
                break;
                
            case MINE:
                boolean isDefused = tile instanceof com.minesweeper.model.tile.MineTile && 
                    ((com.minesweeper.model.tile.MineTile) tile).isDefused();
                
                ImageView mineIcon = loadIcon(isDefused ? ICON_DEFUSED : ICON_MINE);
                if (mineIcon != null) {
                    setGraphic(mineIcon);
                } else {
                    setText(isDefused ? "OK" : "X"); // Fallback text
                }
                getStyleClass().add(isDefused ? "tile-mine-defused" : "tile-mine");
                break;
                
            case QUESTION:
                if (tile instanceof ActivatableTile && ((ActivatableTile) tile).isActivated()) {
                    setText("Q+"); // Activated question
                    setDisable(true);
                } else {
                    ImageView qIcon = loadIcon(ICON_QUESTION);
                    if (qIcon != null) {
                        setGraphic(qIcon);
                    } else {
                        setText("Q"); // Fallback text
                    }
                    getStyleClass().add("tile-question");
                }
                break;
                
            case SURPRISE:
                if (tile instanceof ActivatableTile && ((ActivatableTile) tile).isActivated()) {
                    setText("S+"); // Activated surprise
                    setDisable(true);
                } else {
                    ImageView sIcon = loadIcon(ICON_SURPRISE);
                    if (sIcon != null) {
                        setGraphic(sIcon);
                    } else {
                        setText("S"); // Fallback text
                    }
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

