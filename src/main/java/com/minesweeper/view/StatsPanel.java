package com.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * StatsPanel displays game statistics including player names, score, and hearts.
 * Highlights the active player to indicate whose turn it is.
 * 
 * Implements FR-UI-001: Display player names, shared score, and hearts.
 * Implements FR-TURN-002: Display active player name in status area.
 */
public class StatsPanel extends HBox implements com.minesweeper.model.observer.GameObserver {
    
    private final VBox player1Box;
    private final VBox player2Box;
    private final Label player1NameLabel;
    private final Label player2NameLabel;
    private final Label scoreLabel;
    // Hearts display
    private final HBox heartsContainer;
    private final int maxHearts;
    
    private final Label turnIndicator;
    
    private String player1Name = "Player 1";
    private String player2Name = "Player 2";
    private int activePlayer = 1;
    
    // PNG icon paths (place in src/main/resources/icons/)
    private static final String ICON_COIN = "/icons/icon_coin.png";
    private static final String ICON_HEART = "/icons/icon_heart.png";
    private static final String ICON_HEART_EMPTY = "/icons/icon_heart_empty.png";
    private static final String ICON_PANDA = "/icons/icon_panda.png";
    private static final int ICON_SIZE = 20;
    
    /**
     * Constructor for StatsPanel.
     */
    public StatsPanel() {
        // Layout configuration
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setPadding(new Insets(15, 30, 15, 30));
        getStyleClass().add("stats-panel");
        
        // Player 1 box
        player1NameLabel = createPlayerLabel(player1Name);
        Label p1Title = new Label("Player 1");
        p1Title.getStyleClass().add("text-content");
        p1Title.setStyle("-fx-font-size: 12px;");
        
        player1Box = new VBox(5);
        player1Box.setAlignment(Pos.CENTER);
        player1Box.getChildren().addAll(p1Title, player1NameLabel);
        player1Box.getStyleClass().add("player-box"); // Base class
        player1Box.setPrefWidth(150);
        
        // Center stats box
        VBox centerBox = new VBox(8);
        centerBox.setAlignment(Pos.CENTER);
        
        // Score display - cartoon coin style
        scoreLabel = new Label("Score: 0");
        ImageView coinIcon = loadIcon(ICON_COIN);
        if (coinIcon != null) {
            scoreLabel.setGraphic(coinIcon);
        }
        scoreLabel.getStyleClass().addAll("score-label", "score-display"); 
        scoreLabel.setStyle("-fx-text-fill: #F1C40F; -fx-font-size: 22px; -fx-font-weight: bold;");
        
        // Hearts display initialization
        heartsContainer = new HBox(2);
        heartsContainer.setAlignment(Pos.CENTER);
        maxHearts = 10; // Default
        
        // Turn indicator - with panda icon
        turnIndicator = new Label("Player 1's Turn");
        ImageView pandaIcon = loadIcon(ICON_PANDA);
        if (pandaIcon != null) {
            turnIndicator.setGraphic(pandaIcon);
        }
        turnIndicator.getStyleClass().add("text-content");
        turnIndicator.setStyle("-fx-text-fill: #FFF8DC; -fx-font-weight: bold; -fx-font-size: 16px;");
        
        centerBox.getChildren().addAll(scoreLabel, heartsContainer, turnIndicator);
        
        // Player 2 box
        player2NameLabel = createPlayerLabel(player2Name);
        Label p2Title = new Label("Player 2");
        p2Title.getStyleClass().add("text-content");
        p2Title.setStyle("-fx-font-size: 12px;");
        
        player2Box = new VBox(5);
        player2Box.setAlignment(Pos.CENTER);
        player2Box.getChildren().addAll(p2Title, player2NameLabel);
        player2Box.getStyleClass().add("player-box");
        player2Box.setPrefWidth(150);
        
        // Spacers
        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        
        // Add all components
        getChildren().addAll(player1Box, leftSpacer, centerBox, rightSpacer, player2Box);
        
        // Initial hearts render
        updateHeartsBar(maxHearts); // Start full
    }
    
    /**
     * Create a styled player name label.
     */
    private Label createPlayerLabel(String name) {
        Label label = new Label(name);
        label.getStyleClass().add("text-content"); // Base text style
        label.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px;");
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
        
        // Update score with coin icon
        scoreLabel.setText("Score: " + score);
        
        // Update hearts bar
        updateHeartsBar(hearts);
        
        // Update turn indicator
        String activeName = (activePlayerNum == 1) ? p1Name : p2Name;
        turnIndicator.setText(activeName + "'s Turn");
        
        // Update player box styles
        updateActivePlayerHighlight();
    }
    
    /**
     * Update visual heart bar.
     */
    private void updateHeartsBar(int currentHearts) {
        heartsContainer.getChildren().clear();
        
        // Render up to maxHearts (10)
        for (int i = 0; i < maxHearts; i++) {
            Label heart = new Label();
            ImageView heartIcon = loadIcon(i < currentHearts ? ICON_HEART : ICON_HEART_EMPTY);
            if (heartIcon != null) {
                heart.setGraphic(heartIcon);
            } else {
                heart.setText("\u2764"); // Fallback heart symbol
            }
            if (i < currentHearts) {
                heart.getStyleClass().add("heart-filled");
            } else {
                heart.getStyleClass().add("heart-empty");
            }
            heartsContainer.getChildren().add(heart);
        }
    }

    /**
     * Update the visual highlighting of the active player.
     * Implements FR-TURN-002.
     */
    private void updateActivePlayerHighlight() {
        // Desert canyon themed active/inactive styles
        String activeStyle = "-fx-background-color: linear-gradient(to bottom, #F39C12, #D68910); -fx-background-radius: 15; -fx-padding: 12; -fx-effect: dropshadow(three-pass-box, rgba(243, 156, 18, 0.7), 20, 0, 0, 0);";
        String inactiveStyle = "-fx-background-color: linear-gradient(to bottom, rgba(139,69,19,0.6), rgba(101,67,33,0.6)); -fx-background-radius: 15; -fx-padding: 12;";
        
        if (activePlayer == 1) {
            player1Box.setStyle(activeStyle);
            player2Box.setStyle(inactiveStyle);
        } else {
            player1Box.setStyle(inactiveStyle);
            player2Box.setStyle(activeStyle);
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
     * Load an icon image from resources.
     * Returns null if image not found.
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
            return null;
        }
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
        updateHeartsBar(hearts);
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
    
    // --- GameObserver Implementation ---
    
    @Override
    public void onScoreChanged(int distinctScore, int sharedScore) {
        javafx.application.Platform.runLater(() -> updateScore(sharedScore));
    }

    @Override
    public void onLivesChanged(int currentHearts, int maxHearts) {
        javafx.application.Platform.runLater(() -> updateHearts(currentHearts));
    }

    @Override
    public void onTurnChanged(int activePlayer) {
        javafx.application.Platform.runLater(() -> setActivePlayer(activePlayer));
    }

    @Override
    public void onGameMessage(String message) {
        // StatsPanel might not show messages directly, but we can log or ignore
        // Or if we had a message area here. currently GameView handles messages via label.
    }
}
