package com.minesweeper.view;

import com.minesweeper.model.GameRecord;
import com.minesweeper.model.SysData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;

/**
 * View for displaying game history and statistics.
 * JavaFX implementation with desert theme and background image.
 * Implements FR-UI-009: Game History View.
 */
public class GameHistoryView extends StackPane {

    private TableView<GameRecordProxy> historyTable;
    private Runnable onBackAction;
    
    // Stats labels
    private Label totalGamesLabel;
    private Label victoriesLabel;
    private Label defeatsLabel;
    private Label highScoreLabel;

    public GameHistoryView() {
        // Setup background image
        setupImageBackground();
        
        // Content container with semi-transparent overlay
        VBox contentBox = new VBox();
        contentBox.setSpacing(20);
        contentBox.setPadding(new Insets(30));
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        // --- Header Section ---
        BorderPane headerPane = new BorderPane();
        headerPane.setPadding(new Insets(0, 0, 20, 0));
        
        // Banner image instead of text header
        ImageView titleBanner = null;
        try {
            Image bannerImg = new Image(getClass().getResourceAsStream("/buttons/game_hisory.png"));
            titleBanner = new ImageView(bannerImg);
            titleBanner.setPreserveRatio(true);
            titleBanner.setFitHeight(80);
        } catch (Exception e) {
            System.err.println("Could not load banner: " + e.getMessage());
        }
        
        // Image back button
        Button backButton = new Button();
        backButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
        try {
            Image backImg = new Image(getClass().getResourceAsStream("/buttons/Back.png"));
            ImageView backIv = new ImageView(backImg);
            backIv.setPreserveRatio(true);
            backIv.setFitHeight(45);
            backButton.setGraphic(backIv);
        } catch (Exception e) {
            backButton.setText("← Back");
            backButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        }
        backButton.setOnMouseEntered(e -> backButton.setOpacity(0.8));
        backButton.setOnMouseExited(e -> backButton.setOpacity(1.0));
        backButton.setOnAction(e -> {
            if (onBackAction != null) onBackAction.run();
        });
        
        if (titleBanner != null) {
            headerPane.setLeft(titleBanner);
        }
        headerPane.setRight(backButton);
        
        contentBox.getChildren().add(headerPane);

        // --- Table Section ---
        historyTable = new TableView<>();
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        historyTable.setStyle(
            "-fx-base: #FFF8E7; " +
            "-fx-control-inner-background: #FFF8E7; " +
            "-fx-background-color: #FFF8E7; " +
            "-fx-font-size: 14px; " +
            "-fx-font-weight: bold;"
        );
        
        TableColumn<GameRecordProxy, String> timestampCol = new TableColumn<>("Timestamp");
        timestampCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        
        TableColumn<GameRecordProxy, String> p1Col = new TableColumn<>("Player 1");
        p1Col.setCellValueFactory(new PropertyValueFactory<>("player1"));
        
        TableColumn<GameRecordProxy, String> p2Col = new TableColumn<>("Player 2");
        p2Col.setCellValueFactory(new PropertyValueFactory<>("player2"));
        
        TableColumn<GameRecordProxy, String> diffCol = new TableColumn<>("Difficulty");
        diffCol.setCellValueFactory(new PropertyValueFactory<>("difficulty"));
        
        TableColumn<GameRecordProxy, String> scoreCol = new TableColumn<>("Final Score");
        scoreCol.setCellValueFactory(new PropertyValueFactory<>("finalScore"));
        
        TableColumn<GameRecordProxy, String> outcomeCol = new TableColumn<>("Outcome");
        outcomeCol.setCellValueFactory(new PropertyValueFactory<>("outcome"));
        
        // Custom cell factory for Outcome color
        outcomeCol.setCellFactory(column -> new TableCell<GameRecordProxy, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    if ("Victory".equalsIgnoreCase(item)) {
                        setTextFill(Color.web("#4CAF50")); // Green
                    } else if ("Defeat".equalsIgnoreCase(item)) {
                        setTextFill(Color.web("#F44336")); // Red
                    } else {
                        setTextFill(Color.WHITE);
                    }
                }
            }
        });

        // Add columns
        historyTable.getColumns().addAll(timestampCol, p1Col, p2Col, diffCol, scoreCol, outcomeCol);
        
        // Make table grow
        VBox.setVgrow(historyTable, Priority.ALWAYS);
        contentBox.getChildren().add(historyTable);

        // --- Stats Section ---
        HBox statsPanel = new HBox(20);
        statsPanel.setAlignment(Pos.CENTER);
        statsPanel.setPadding(new Insets(20, 0, 0, 0));
        
        totalGamesLabel = createStatCard("Games Played", "0", statsPanel, null);
        victoriesLabel = createStatCard("Victories", "0", statsPanel, Color.web("#4CAF50"));
        defeatsLabel = createStatCard("Defeats", "0", statsPanel, Color.web("#F44336"));
        highScoreLabel = createStatCard("High Score", "0", statsPanel, Color.web("#FFC107"));
        
        contentBox.getChildren().add(statsPanel);
        
        // Add content on top of background
        getChildren().add(contentBox);
    }
    
    /**
     * Setup the image background.
     */
    private void setupImageBackground() {
        try {
            Image bgImage = new Image(getClass().getResourceAsStream("/game_background.png"));
            ImageView bgView = new ImageView(bgImage);
            
            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(widthProperty());
            bgView.fitHeightProperty().bind(heightProperty());
            
            getChildren().add(bgView);
        } catch (Exception e) {
            System.err.println("Could not load background image: " + e.getMessage());
            setStyle("-fx-background-color: #C49A6C;");
        }
    }
    
    public void setOnBackAction(Runnable action) {
        this.onBackAction = action;
    }
    
    /**
     * Refresh the data from SysData.
     */
    public void refresh() {
        List<GameRecord> history = SysData.getInstance().getGameHistory();
        ObservableList<GameRecordProxy> data = FXCollections.observableArrayList();
        
        int victories = 0;
        int defeats = 0;
        int highScore = 0;
        
        // Populate (reverse order)
        for (int i = history.size() - 1; i >= 0; i--) {
            GameRecord rec = history.get(i);
            data.add(new GameRecordProxy(rec));
            
            if ("Victory".equalsIgnoreCase(rec.getOutcome())) {
                victories++;
            } else {
                defeats++;
            }
            
            try {
                int score = Integer.parseInt(rec.getFinalScore());
                if (score > highScore) highScore = score;
            } catch (NumberFormatException ignored) {}
        }
        
        historyTable.setItems(data);
        
        // Update stats
        totalGamesLabel.setText(String.valueOf(history.size()));
        victoriesLabel.setText(String.valueOf(victories));
        defeatsLabel.setText(String.valueOf(defeats));
        highScoreLabel.setText(String.valueOf(highScore));
    }
    
    private Label createStatCard(String title, String initialValue, Pane parent, Color valueColor) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefWidth(200);
        card.setStyle(
            "-fx-background-color: #FFF8E7; " +
            "-fx-border-color: #C9A86C; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8;"
        );
        
        Label valLabel = new Label(initialValue);
        valLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        // Use dark color for "Games Played" (null valueColor), otherwise use provided color
        valLabel.setTextFill(valueColor != null ? valueColor : Color.web("#3D2914"));
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        titleLabel.setTextFill(Color.web("#3D2914")); // Dark brown text
        
        card.getChildren().addAll(valLabel, titleLabel);
        parent.getChildren().add(card);
        
        return valLabel;
    }
    
    /**
     * Proxy class for PropertyValueFactory to work with standard POJOs easily in JavaFX.
     * GameRecord is standard Java, this wraps it for JavaFX conventions if needed, 
     * but PropertyValueFactory works with getters too.
     * We'll just point to standard getters, but let's confirm.
     * Actually PropertyValueFactory works with 'getTimestamp' for 'timestamp' property.
     * So we might not need a proxy if GameRecord has getters. 
     * However, to be safe and strictly typed:
     */
    public static class GameRecordProxy {
        private final GameRecord record;
        public GameRecordProxy(GameRecord record) { this.record = record; }
        public String getTimestamp() { return record.getTimestamp(); }
        public String getPlayer1() { return record.getPlayer1(); }
        public String getPlayer2() { return record.getPlayer2(); }
        public String getDifficulty() { return record.getDifficulty(); }
        public String getFinalScore() { return record.getFinalScore(); }
        public String getOutcome() { return record.getOutcome(); }
    }
}
