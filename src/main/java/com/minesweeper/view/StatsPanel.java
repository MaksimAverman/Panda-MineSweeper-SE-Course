package com.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * StatsPanel displays game statistics including player names, score, and hearts.
 * Highlights the active player to indicate whose turn it is.
 * 
 * Implements FR-UI-001: Display player names, shared score, and hearts.
 * Implements FR-TURN-002: Display active player name in status area.
 */
public class StatsPanel extends HBox {
    
    private final VBox player1Box;
    private final VBox player2Box;
    private final Label player1NameLabel;
    private final Label player2NameLabel;
    private final Label scoreLabel;
    private final Label heartsLabel;
    private final Label turnIndicator;
    
    private String player1Name = "Player 1";
    private String player2Name = "Player 2";
    private int activePlayer = 1;
    
    // Style constants
    private static final String ACTIVE_PLAYER_STYLE = 
        "-fx-background-color: #3498db;" +
        "-fx-background-radius: 10;" +
        "-fx-padding: 10;";
    
    private static final String INACTIVE_PLAYER_STYLE = 
        "-fx-background-color: #bdc3c7;" +
        "-fx-background-radius: 10;" +
        "-fx-padding: 10;";
    
    /**
     * Constructor for StatsPanel.
     */
    public StatsPanel() {
        // Layout configuration
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setPadding(new Insets(15, 30, 15, 30));
        setStyle("-fx-background-color: #2c3e50; -fx-background-radius: 0 0 15 15;");
        
        // Player 1 box
        player1NameLabel = createPlayerLabel(player1Name);
        Label p1Title = new Label("Player 1");
        p1Title.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        p1Title.setStyle("-fx-text-fill: white;");
        
        player1Box = new VBox(5);
        player1Box.setAlignment(Pos.CENTER);
        player1Box.getChildren().addAll(p1Title, player1NameLabel);
        player1Box.setStyle(ACTIVE_PLAYER_STYLE);
        player1Box.setPrefWidth(150);
        
        // Center stats box
        VBox centerBox = new VBox(8);
        centerBox.setAlignment(Pos.CENTER);
        
        // Score display
        scoreLabel = new Label("Score: 0");
        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        scoreLabel.setStyle("-fx-text-fill: #f1c40f;");
        
        // Hearts display
        heartsLabel = new Label("\u2764 10");
        heartsLabel.setFont(Font.font("System", 18));
        heartsLabel.setStyle("-fx-text-fill: #e74c3c;");
        
        // Turn indicator
        turnIndicator = new Label("Player 1's Turn");
        turnIndicator.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        turnIndicator.setStyle("-fx-text-fill: #ecf0f1;");
        
        centerBox.getChildren().addAll(scoreLabel, heartsLabel, turnIndicator);
        
        // Player 2 box
        player2NameLabel = createPlayerLabel(player2Name);
        Label p2Title = new Label("Player 2");
        p2Title.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        p2Title.setStyle("-fx-text-fill: white;");
        
        player2Box = new VBox(5);
        player2Box.setAlignment(Pos.CENTER);
        player2Box.getChildren().addAll(p2Title, player2NameLabel);
        player2Box.setStyle(INACTIVE_PLAYER_STYLE);
        player2Box.setPrefWidth(150);
        
        // Spacers
        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        
        // Add all components
        getChildren().addAll(player1Box, leftSpacer, centerBox, rightSpacer, player2Box);
    }
    
    /**
     * Create a styled player name label.
     */
    private Label createPlayerLabel(String name) {
        Label label = new Label(name);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setStyle("-fx-text-fill: white;");
        return label;
    }
    
    /**
     * Update the display with current game stats.
     * 
     * @param p1Name Player 1's name
     * @param p2Name Player 2's name
     * @param score Current shared score
     * @param hearts Current shared hearts
     * @param activePlayerNum The active player number (1 or 2)
     */
    public void updateStats(String p1Name, String p2Name, int score, int hearts, int activePlayerNum) {
        this.player1Name = p1Name;
        this.player2Name = p2Name;
        this.activePlayer = activePlayerNum;
        
        // Update player names
        player1NameLabel.setText(p1Name);
        player2NameLabel.setText(p2Name);
        
        // Update score
        scoreLabel.setText("Score: " + score);
        
        // Update hearts with emoji
        heartsLabel.setText(createHeartsDisplay(hearts));
        
        // Update turn indicator
        String activeName = (activePlayerNum == 1) ? p1Name : p2Name;
        turnIndicator.setText(activeName + "'s Turn");
        
        // Update player box styles
        updateActivePlayerHighlight();
    }
    
    /**
     * Create hearts display string with emoji.
     */
    private String createHeartsDisplay(int hearts) {
        if (hearts <= 5) {
            // Show individual hearts for low count
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < hearts; i++) {
                sb.append("\u2764 ");
            }
            return sb.toString().trim();
        } else {
            // Show count for high values
            return "\u2764 " + hearts;
        }
    }
    
    /**
     * Update the visual highlighting of the active player.
     * Implements FR-TURN-002.
     */
    private void updateActivePlayerHighlight() {
        DropShadow glow = new DropShadow();
        glow.setColor(Color.web("#3498db"));
        glow.setRadius(15);
        glow.setSpread(0.3);
        
        if (activePlayer == 1) {
            player1Box.setStyle(ACTIVE_PLAYER_STYLE);
            player1Box.setEffect(glow);
            player2Box.setStyle(INACTIVE_PLAYER_STYLE);
            player2Box.setEffect(null);
        } else {
            player1Box.setStyle(INACTIVE_PLAYER_STYLE);
            player1Box.setEffect(null);
            player2Box.setStyle(ACTIVE_PLAYER_STYLE);
            player2Box.setEffect(glow);
        }
    }
    
    /**
     * Set the active player and update highlighting.
     * 
     * @param playerNum The active player number (1 or 2)
     */
    public void setActivePlayer(int playerNum) {
        this.activePlayer = playerNum;
        String activeName = (playerNum == 1) ? player1Name : player2Name;
        turnIndicator.setText(activeName + "'s Turn");
        updateActivePlayerHighlight();
    }
    
    /**
     * Update just the score display.
     * 
     * @param score The new score
     */
    public void updateScore(int score) {
        scoreLabel.setText("Score: " + score);
    }
    
    /**
     * Update just the hearts display.
     * 
     * @param hearts The new hearts count
     */
    public void updateHearts(int hearts) {
        heartsLabel.setText(createHeartsDisplay(hearts));
    }
    /**
     * Show feedback for heart-to-score conversion.
     * Implements FR-UI-001 improvement.
     */
    public void showHeartConversionFeedback() {
        // Flash score label
        javafx.animation.ScaleTransition st = new javafx.animation.ScaleTransition(javafx.util.Duration.millis(200), scoreLabel);
        st.setByX(0.5f);
        st.setByY(0.5f);
        st.setCycleCount(2);
        st.setAutoReverse(true);
        st.play();
        
        // Change text color temporarily
        String originalStyle = scoreLabel.getStyle();
        scoreLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;"); // Orange flash
        st.setOnFinished(e -> scoreLabel.setStyle(originalStyle));
    }
}

