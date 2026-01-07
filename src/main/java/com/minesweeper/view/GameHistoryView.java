package com.minesweeper.view;

import com.minesweeper.model.GameRecord;
import com.minesweeper.model.SysData;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.List;

/**
 * View for displaying game history and statistics.
 * JavaFX implementation matching the dark theme design.
 * Implements FR-UI-009: Game History View.
 */
public class GameHistoryView extends VBox {

    private TableView<GameRecordProxy> historyTable;
    private Runnable onBackAction;
    
    // Stats labels
    private Label totalGamesLabel;
    private Label victoriesLabel;
    private Label defeatsLabel;
    private Label highScoreLabel;

    public GameHistoryView() {
        // Layout configuration
        setSpacing(20);
        setPadding(new Insets(30));
        setAlignment(Pos.TOP_CENTER);
        
        // CSS Style classes (assuming style.css exists or inline styles)
        setStyle("-fx-background-color: #1c2129;"); // Dark blue-grey BG

        // --- Header Section ---
        BorderPane headerPane = new BorderPane();
        headerPane.setPadding(new Insets(0, 0, 20, 0));
        
        VBox titleContainer = new VBox(5);
        Label titleLabel = new Label("Game History & Stats");
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        titleLabel.setTextFill(Color.web("#FFC107")); // Amber/Gold
        
        Label subtitleLabel = new Label("View your past game results and high scores");
        subtitleLabel.setFont(Font.font("Segoe UI", 14));
        subtitleLabel.setTextFill(Color.WHITE); // White text on dark background
        
        titleContainer.getChildren().addAll(titleLabel, subtitleLabel);
        
        Button backButton = new Button("← Back");
        backButton.setStyle(
            "-fx-background-color: #242B36; " +
            "-fx-text-fill: #E6E6E6; " +
            "-fx-border-color: #646464; " +
            "-fx-font-size: 14px; " +
            "-fx-cursor: hand;"
        );
        backButton.setOnAction(e -> {
            if (onBackAction != null) onBackAction.run();
        });
        
        headerPane.setLeft(titleContainer);
        headerPane.setRight(backButton);
        
        getChildren().add(headerPane);

        // --- Table Section ---
        historyTable = new TableView<>();
        historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        historyTable.setStyle("-fx-base: #242B36; -fx-control-inner-background: #242B36; -fx-background-color: #242B36;");
        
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
        getChildren().add(historyTable);

        // --- Stats Section ---
        HBox statsPanel = new HBox(20);
        statsPanel.setAlignment(Pos.CENTER);
        statsPanel.setPadding(new Insets(20, 0, 0, 0));
        
        totalGamesLabel = createStatCard("Games Played", "0", statsPanel, null);
        victoriesLabel = createStatCard("Victories", "0", statsPanel, Color.web("#4CAF50"));
        defeatsLabel = createStatCard("Defeats", "0", statsPanel, Color.web("#F44336"));
        highScoreLabel = createStatCard("High Score", "0", statsPanel, Color.web("#FFC107"));
        
        getChildren().add(statsPanel);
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
            "-fx-background-color: #242B36; " +
            "-fx-border-color: #3C3C3C; " +
            "-fx-border-width: 1; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5;"
        );
        
        Label valLabel = new Label(initialValue);
        valLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        valLabel.setTextFill(valueColor != null ? valueColor : Color.WHITE);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", 12));
        titleLabel.setTextFill(Color.WHITE);
        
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
