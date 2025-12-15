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
        setSpacing(20);
        setPadding(new Insets(40));
        getStyleClass().add("root"); // Ensure root style is applied if used as root
        
        // Logo
        javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(
            new javafx.scene.image.Image(getClass().getResourceAsStream("/panda_logo.png"))
        );
        logoView.setFitHeight(150);
        logoView.setPreserveRatio(true);
        
        // Title
        Label titleLabel = new Label("Panda Team\nMinesweeper");
        titleLabel.getStyleClass().add("title-label");
        titleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        
        // Subtitle
        Label subtitleLabel = new Label("A cooperative minesweeper experience");
        subtitleLabel.getStyleClass().add("subtitle-label");
        
        // Spacer
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        spacer.setPrefHeight(30);
        
        // Buttons
        newGameButton = createMenuButton("Start New Game", "action-button");
        newGameButton.setGraphic(createIcon("\u25B6")); // Play triangle
        
        historyButton = createMenuButton("View Stats", "menu-button");
        historyButton.setGraphic(createIcon("\uD83D\uDCCA")); // Bar chart
        
        adminButton = createMenuButton("Admin Login", "admin-button");
        adminButton.getStyleClass().add("menu-button"); // Add base class
        adminButton.setGraphic(createIcon("\uD83D\uDEE1")); // Shield
        
        exitButton = createMenuButton("Exit", "exit-button");
        exitButton.getStyleClass().add("menu-button"); // Add base class
        exitButton.setGraphic(createIcon("\u2715")); // Cross
        
        // Add exit functionality
        exitButton.setOnAction(e -> System.exit(0));
        
        // Add all components
        getChildren().addAll(
            logoView,
            titleLabel,
            subtitleLabel,
            spacer,
            newGameButton,
            historyButton,
            adminButton,
            createSpacer(10),
            exitButton
        );
    }
    
    /**
     * Create a styled menu button.
     */
    /**
     * Create a styled menu button.
     */
    private Button createMenuButton(String text, String styleClass) {
        Button button = new Button(text);
        if (styleClass.equals("action-button")) {
             // Special handling for the main action button to inherit menu-button props but override colors
             button.getStyleClass().addAll("menu-button", "action-button");
        } else {
             button.getStyleClass().add(styleClass);
        }
        return button;
    }
    
    private Label createIcon(String text) {
        Label icon = new Label(text);
        icon.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-padding: 0 10 0 0;");
        return icon;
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
