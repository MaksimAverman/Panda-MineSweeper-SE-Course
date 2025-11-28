package com.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * MainMenuView represents the main menu screen of the application.
 * Provides options to start a new game, view history, manage questions, or exit.
 * Implements FR-UI-002: Game Control options.
 * Implements FR-MENU-001: Main menu navigation.
 * 
 * JavaFX implementation using VBox layout.
 */
public class MainMenuView extends VBox {
    
    private final Button newGameButton;
    private final Button historyButton;
    private final Button adminButton;
    private final Button exitButton;

    public MainMenuView() {
        // Layout configuration
        setAlignment(Pos.CENTER);
        setSpacing(15);
        setPadding(new Insets(40));
        
        // Title
        Label titleLabel = new Label("Panda Minesweeper");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        
        // Subtitle
        Label subtitleLabel = new Label("Two-Player Edition");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");
        
        // Buttons with consistent styling
        newGameButton = createMenuButton("New Game");
        historyButton = createMenuButton("Game History");
        adminButton = createMenuButton("Question Management");
        exitButton = createMenuButton("Exit");
        
        // Exit button with different style
        exitButton.setStyle(exitButton.getStyle() + "-fx-background-color: #e74c3c;");
        
        // Add exit functionality
        exitButton.setOnAction(e -> System.exit(0));
        
        // Add all components
        getChildren().addAll(
            titleLabel,
            subtitleLabel,
            createSpacer(20),
            newGameButton,
            historyButton,
            adminButton,
            createSpacer(10),
            exitButton
        );
        
        // Background style
        setStyle("-fx-background-color: linear-gradient(to bottom, #ecf0f1, #bdc3c7);");
    }
    
    /**
     * Create a styled menu button.
     */
    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(250);
        button.setPrefHeight(45);
        button.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 14));
        button.setStyle(
            "-fx-background-color: #3498db;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effects
        button.setOnMouseEntered(e -> 
            button.setStyle(
                "-fx-background-color: #2980b9;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            )
        );
        button.setOnMouseExited(e -> 
            button.setStyle(
                "-fx-background-color: #3498db;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
            )
        );
        
        return button;
    }
    
    /**
     * Create a spacer region.
     */
    private javafx.scene.layout.Region createSpacer(double height) {
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        spacer.setPrefHeight(height);
        return spacer;
    }
    
    // --- Listener Methods ---
    
    /**
     * Set the action for the New Game button.
     * @param action The action to execute when clicked
     */
    public void setOnNewGame(Runnable action) {
        newGameButton.setOnAction(e -> action.run());
    }
    
    /**
     * Set the action for the History button.
     * @param action The action to execute when clicked
     */
    public void setOnHistory(Runnable action) {
        historyButton.setOnAction(e -> action.run());
    }
    
    /**
     * Set the action for the Admin button.
     * @param action The action to execute when clicked
     */
    public void setOnAdmin(Runnable action) {
        adminButton.setOnAction(e -> action.run());
    }
    
    /**
     * Set the action for the Exit button.
     * @param action The action to execute when clicked
     */
    public void setOnExit(Runnable action) {
        exitButton.setOnAction(e -> action.run());
    }
}
