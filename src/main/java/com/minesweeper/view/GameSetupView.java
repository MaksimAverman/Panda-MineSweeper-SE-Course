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
        
        // Title
        Label titleLabel = new Label("Game Setup");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        // Subtitle
        Label subtitleLabel = new Label("Configure your game settings");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");
        
        // Form Grid
        GridPane formGrid = new GridPane();
        formGrid.setAlignment(Pos.CENTER);
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        
        // Player 1 Name
        Label player1Label = createFormLabel("Player 1 Name:");
        player1NameField = createTextField("Enter name...");
        formGrid.add(player1Label, 0, 0);
        formGrid.add(player1NameField, 1, 0);
        
        // Player 2 Name
        Label player2Label = createFormLabel("Player 2 Name:");
        player2NameField = createTextField("Enter name...");
        formGrid.add(player2Label, 0, 1);
        formGrid.add(player2NameField, 1, 1);
        
        // Difficulty
        Label difficultyLabel = createFormLabel("Difficulty:");
        difficultyComboBox = new ComboBox<>(FXCollections.observableArrayList(Difficulty.values()));
        difficultyComboBox.setValue(Difficulty.EASY);
        difficultyComboBox.setPrefWidth(220);
        difficultyComboBox.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 5;"
        );
        formGrid.add(difficultyLabel, 0, 2);
        formGrid.add(difficultyComboBox, 1, 2);
        
        // Difficulty info label
        Label difficultyInfo = new Label();
        difficultyInfo.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        updateDifficultyInfo(difficultyInfo, Difficulty.EASY);
        difficultyComboBox.setOnAction(e -> 
            updateDifficultyInfo(difficultyInfo, difficultyComboBox.getValue())
        );
        formGrid.add(difficultyInfo, 1, 3);
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        backButton = createButton("Back", "#95a5a6");
        startButton = createButton("Start Game", "#27ae60");
        
        buttonBox.getChildren().addAll(backButton, startButton);
        
        // Add all components
        getChildren().addAll(
            titleLabel,
            subtitleLabel,
            createSpacer(10),
            formGrid,
            createSpacer(20),
            buttonBox
        );
        
        // Background style
        setStyle("-fx-background-color: linear-gradient(to bottom, #ecf0f1, #bdc3c7);");
    }
    
    /**
     * Create a styled form label.
     */
    private Label createFormLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        label.setStyle("-fx-text-fill: #34495e;");
        return label;
    }
    
    /**
     * Create a styled text field.
     */
    private TextField createTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        field.setPrefWidth(220);
        field.setPrefHeight(35);
        field.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-background-radius: 5;" +
            "-fx-border-radius: 5;" +
            "-fx-border-color: #bdc3c7;" +
            "-fx-border-width: 1;"
        );
        return field;
    }
    
    /**
     * Create a styled button.
     */
    private Button createButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefWidth(140);
        button.setPrefHeight(40);
        button.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effect
        String hoverColor = darkenColor(color);
        button.setOnMouseEntered(e -> 
            button.setStyle(
                "-fx-background-color: " + hoverColor + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            )
        );
        button.setOnMouseExited(e -> 
            button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            )
        );
        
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
        String info = String.format("Board: %dx%d | Mines: %d | Hearts: %d",
            difficulty.getBoardSize(),
            difficulty.getBoardSize(),
            difficulty.getMineCount(),
            difficulty.getStartingHearts()
        );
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
