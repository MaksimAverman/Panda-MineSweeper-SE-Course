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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    
    // Search components
    private ObservableList<GameRecordProxy> allData;
    private TextField searchField;
    private ComboBox<String> fieldSelector;
    
    // Multi-field search support
    private Map<String, String> fieldSearchTerms = new HashMap<>();
    private String previousField = "All Fields";

    public GameHistoryView() {
        // Setup background image
        setupImageBackground();
        
        // Content container with semi-transparent overlay
        VBox contentBox = new VBox();
        contentBox.setSpacing(20);
        contentBox.setPadding(new Insets(30));
        contentBox.setAlignment(Pos.TOP_CENTER);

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

        // --- Search Section ---
        HBox searchPanel = createSearchPanel();
        contentBox.getChildren().add(searchPanel);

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
        
        // Base-sized root for scaling
        StackPane contentRoot = new StackPane();
        contentRoot.setPrefSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.setMinSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.setMaxSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.getChildren().add(contentBox);
        StackPane.setAlignment(contentBox, Pos.TOP_CENTER);

        // Add scaled content on top of background
        ScaledViewContainer scaledContainer = new ScaledViewContainer(contentRoot);
        scaledContainer.setMinSize(0, 0);
        scaledContainer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        scaledContainer.prefWidthProperty().bind(widthProperty());
        scaledContainer.prefHeightProperty().bind(heightProperty());
        getChildren().add(scaledContainer);
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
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
     * Create the search panel with search field, field selector, and clear button.
     */
    private HBox createSearchPanel() {
        HBox searchPanel = new HBox(10);
        searchPanel.setAlignment(Pos.CENTER_LEFT);
        searchPanel.setPadding(new Insets(10, 0, 10, 0));
        
        // Search label
        Label searchLabel = new Label("Search:");
        searchLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        searchLabel.setTextFill(Color.web("#FFF8E7"));
        
        // Search text field
        searchField = new TextField();
        searchField.setPromptText("Enter search term...");
        searchField.setPrefWidth(200);
        searchField.setStyle(
            "-fx-background-color: #FFF8E7; " +
            "-fx-border-color: #C9A86C; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-font-size: 14px;"
        );
        // Filter as user types
        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterTable());
        
        // Field selector label
        Label fieldLabel = new Label("Field:");
        fieldLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        fieldLabel.setTextFill(Color.web("#FFF8E7"));
        
        // Field selector combo box
        fieldSelector = new ComboBox<>();
        fieldSelector.getItems().addAll(
            "All Fields",
            "Timestamp",
            "Player 1",
            "Player 2",
            "Difficulty",
            "Final Score",
            "Outcome"
        );
        fieldSelector.setValue("All Fields");
        fieldSelector.setStyle(
            "-fx-background-color: #FFF8E7; " +
            "-fx-border-color: #C9A86C; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-font-size: 14px;"
        );
        // Re-filter when field selection changes
        fieldSelector.setOnAction(e -> {
            // Save current search text for the previous field
            String currentText = searchField.getText().trim();
            if (!currentText.isEmpty()) {
                fieldSearchTerms.put(previousField, currentText);
            }
            
            // Load search term for the new field (or empty if none)
            String newField = fieldSelector.getValue();
            String storedTerm = fieldSearchTerms.getOrDefault(newField, "");
            searchField.setText(storedTerm);
            
            // Update previous field tracker
            previousField = newField;
            
            filterTable();
        });
        
        // Clear button
        Button clearButton = new Button("Clear");
        clearButton.setStyle(
            "-fx-background-color: #C9A86C; " +
            "-fx-text-fill: #3D2914; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 5 15;"
        );
        clearButton.setOnMouseEntered(e -> clearButton.setStyle(
            "-fx-background-color: #D4B896; " +
            "-fx-text-fill: #3D2914; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 5 15;"
        ));
        clearButton.setOnMouseExited(e -> clearButton.setStyle(
            "-fx-background-color: #C9A86C; " +
            "-fx-text-fill: #3D2914; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 14px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 5 15;"
        ));
        clearButton.setOnAction(e -> {
            fieldSearchTerms.clear();
            searchField.clear();
            fieldSelector.setValue("All Fields");
            previousField = "All Fields";
            filterTable();
        });
        
        searchPanel.getChildren().addAll(searchLabel, searchField, fieldLabel, fieldSelector, clearButton);
        return searchPanel;
    }
    
    /**
     * Filter the table based on all stored search terms (multi-field AND filtering).
     */
    private void filterTable() {
        if (allData == null) return;
        
        // Save current search text for the current field
        String currentText = searchField.getText().trim();
        String selectedField = fieldSelector.getValue();
        if (!currentText.isEmpty()) {
            fieldSearchTerms.put(selectedField, currentText);
        } else {
            // Remove empty search terms
            fieldSearchTerms.remove(selectedField);
        }
        
        // If no filters are active, show all data
        if (fieldSearchTerms.isEmpty()) {
            historyTable.setItems(allData);
            return;
        }
        
        // Apply all stored filters with AND logic
        ObservableList<GameRecordProxy> filtered = FXCollections.observableArrayList();
        for (GameRecordProxy record : allData) {
            if (matchesAllFilters(record)) {
                filtered.add(record);
            }
        }
        historyTable.setItems(filtered);
    }
    
    /**
     * Check if a record matches ALL stored filters (AND logic).
     */
    private boolean matchesAllFilters(GameRecordProxy record) {
        for (Map.Entry<String, String> entry : fieldSearchTerms.entrySet()) {
            String fieldName = entry.getKey();
            String searchText = entry.getValue().toLowerCase();
            
            if (searchText.isEmpty()) continue;
            
            if ("All Fields".equals(fieldName)) {
                if (!matchesAnyField(record, searchText)) {
                    return false;
                }
            } else {
                if (!matchesField(record, fieldName, searchText)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    /**
     * Check if any field in the record matches the search text.
     */
    private boolean matchesAnyField(GameRecordProxy record, String searchText) {
        return record.getTimestamp().toLowerCase().contains(searchText) ||
               record.getPlayer1().toLowerCase().contains(searchText) ||
               record.getPlayer2().toLowerCase().contains(searchText) ||
               record.getDifficulty().toLowerCase().contains(searchText) ||
               record.getFinalScore().toLowerCase().contains(searchText) ||
               record.getOutcome().toLowerCase().contains(searchText);
    }
    
    /**
     * Check if a specific field in the record matches the search text.
     */
    private boolean matchesField(GameRecordProxy record, String fieldName, String searchText) {
        switch (fieldName) {
            case "Timestamp":
                return record.getTimestamp().toLowerCase().contains(searchText);
            case "Player 1":
                return record.getPlayer1().toLowerCase().contains(searchText);
            case "Player 2":
                return record.getPlayer2().toLowerCase().contains(searchText);
            case "Difficulty":
                return record.getDifficulty().toLowerCase().contains(searchText);
            case "Final Score":
                return record.getFinalScore().toLowerCase().contains(searchText);
            case "Outcome":
                return record.getOutcome().toLowerCase().contains(searchText);
            default:
                return false;
        }
    }
    
    /**
     * Refresh the data from SysData.
     */
    public void refresh() {
        List<GameRecord> history = SysData.getInstance().getGameHistory();
        allData = FXCollections.observableArrayList();
        
        int victories = 0;
        int defeats = 0;
        int highScore = 0;
        
        // Populate (reverse order)
        for (int i = history.size() - 1; i >= 0; i--) {
            GameRecord rec = history.get(i);
            allData.add(new GameRecordProxy(rec));
            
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
        
        // Apply current filter (or show all if no filter)
        filterTable();
        
        // Update stats (always shows stats for ALL games, not filtered)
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
