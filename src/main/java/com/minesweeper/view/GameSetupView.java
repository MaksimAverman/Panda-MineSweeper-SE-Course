package com.minesweeper.view;

import com.minesweeper.model.Difficulty;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * GameSetupView provides the interface for configuring a new game.
 * Allows users to enter player names and select difficulty.
 * Implements FR-UI-004: Game Setup Input.
 * Implements FR-INIT-001A: Setup dialog display.
 * 
 * JavaFX implementation using VBox with GridPane for form layout.
 */
public class GameSetupView extends VBox {
    
    private final TextField player1NameField;
    private final TextField player2NameField;
    private final ComboBox<Difficulty> difficultyComboBox;
    private final Button startButton;
    private final Button backButton;

    public GameSetupView() {
        // Layout configuration
        setAlignment(Pos.CENTER);
        setSpacing(20);
        setPadding(new Insets(40));
        getStyleClass().add("root");
        
        // Card Container
        VBox card = new VBox(20);
        card.setMaxWidth(500);
        card.getStyleClass().add("setup-card");
        card.setAlignment(Pos.CENTER);
        
        // Title
        Label titleLabel = new Label("New Game Setup");
        titleLabel.getStyleClass().add("section-header");
        
        // Subtitle
        Label subtitleLabel = new Label("Enter player names and select your difficulty level");
        subtitleLabel.getStyleClass().add("text-content");
        
        // Form Grid
        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        
        // Player 1 Name
        Label player1Label = createFormLabel("Player 1 Name");
        player1NameField = createTextField("Enter Player 1 name");
        VBox p1Box = new VBox(5, player1Label, player1NameField);
        
        // Player 2 Name
        Label player2Label = createFormLabel("Player 2 Name");
        player2NameField = createTextField("Enter Player 2 name");
        VBox p2Box = new VBox(5, player2Label, player2NameField);
        
        // Difficulty
        Label difficultyLabel = createFormLabel("Select Difficulty");
        difficultyComboBox = new ComboBox<>(FXCollections.observableArrayList(Difficulty.values()));
        difficultyComboBox.setValue(Difficulty.EASY);
        difficultyComboBox.setPrefWidth(300);
        difficultyComboBox.getStyleClass().add("combo-box");
        // Set button cell to show white text for selected value
        difficultyComboBox.setButtonCell(new ListCell<Difficulty>() {
            @Override
            protected void updateItem(Difficulty item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: white;");
                }
            }
        });
        
        // Difficulty info label
        Label difficultyInfo = new Label();
        difficultyInfo.getStyleClass().add("text-content");
        difficultyInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: white;"); // White text on dark background
        updateDifficultyInfo(difficultyInfo, Difficulty.EASY);
        
        difficultyComboBox.setOnAction(e -> 
            updateDifficultyInfo(difficultyInfo, difficultyComboBox.getValue())
        );
        
        VBox diffBox = new VBox(5, difficultyLabel, difficultyComboBox, difficultyInfo);
        
        // Add to card container
        card.getChildren().addAll(
            titleLabel,
            subtitleLabel,
            createSpacer(10),
            p1Box,
            p2Box,
            diffBox,
            createSpacer(20)
        );
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        backButton = createButton("Back", "secondary-button");
        startButton = createButton("Start Game", "action-button");
        startButton.setPrefWidth(200);
        
        buttonBox.getChildren().addAll(backButton, startButton);
        card.getChildren().add(buttonBox);
        
        // Add card to main view
        getChildren().add(card);
    }
    
    /**
     * Create a styled form label.
     */
    private Label createFormLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("input-label");
        return label;
    }
    
    /**
     * Create a styled text field.
     */
    private TextField createTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        field.setPrefWidth(300);
        field.setPrefHeight(40);
        field.getStyleClass().add("text-field");
        return field;
    }
    
    /**
     * Create a styled button.
     */
    private Button createButton(String text, String styleClass) {
        Button button = new Button(text);
        button.setPrefWidth(120);
        button.setPrefHeight(40);
        button.getStyleClass().add(styleClass);
        return button;
    }
    
    /**
     * Darken a hex color for hover effects.
     */
    private String darkenColor(String hexColor) {
        // Simple darkening by using predefined darker versions
        switch (hexColor) {
            case "#27ae60": return "#1e8449";
            case "#95a5a6": return "#7f8c8d";
            default: return hexColor;
        }
    }
    
    /**
     * Update the difficulty info label.
     */
    private void updateDifficultyInfo(Label label, Difficulty difficulty) {
        String info = String.format("%d Mines", difficulty.getMineCount());
        // Detailed info can be added if needed, matching mockup which just shows "10 mines" etc inside the selection essentially
        // But for now keeping it informative below the box
        label.setText(info);
    }
    
    /**
     * Create a spacer region.
     */
    private javafx.scene.layout.Region createSpacer(double height) {
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        spacer.setPrefHeight(height);
        return spacer;
    }
    
    // --- Getter Methods ---
    
    /**
     * Get the entered Player 1 name.
     * @return Player 1 name (trimmed)
     */
    public String getPlayer1Name() {
        return player1NameField.getText().trim();
    }
    
    /**
     * Get the entered Player 2 name.
     * @return Player 2 name (trimmed)
     */
    public String getPlayer2Name() {
        return player2NameField.getText().trim();
    }
    
    /**
     * Get the selected difficulty.
     * @return Selected Difficulty enum value
     */
    public Difficulty getSelectedDifficulty() {
        return difficultyComboBox.getValue();
    }
    
    // --- Listener Methods ---
    
    /**
     * Set the action for the Start button.
     * @param action The action to execute when clicked
     */
    public void setOnStart(Runnable action) {
        startButton.setOnAction(e -> action.run());
    }
    
    /**
     * Set the action for the Back button.
     * @param action The action to execute when clicked
     */
    public void setOnBack(Runnable action) {
        backButton.setOnAction(e -> action.run());
    }
    
    /**
     * Display an error alert dialog.
     * @param message The error message to display
     */
    public void displayError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Input Error");
        alert.setHeaderText("Invalid Input");
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
        }
        alert.showAndWait();
    }
    
    /**
     * Clear the input fields.
     */
    public void clearFields() {
        player1NameField.clear();
        player2NameField.clear();
        difficultyComboBox.setValue(Difficulty.EASY);
    }
}
