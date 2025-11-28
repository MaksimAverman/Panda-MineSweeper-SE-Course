package com.minesweeper;

import com.minesweeper.controller.GameController;
import com.minesweeper.controller.MainMenuController;
import com.minesweeper.controller.SetupController;
import com.minesweeper.model.GameManager;
import com.minesweeper.view.GameSetupView;
import com.minesweeper.view.MainMenuView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Main entry point for the Minesweeper application.
 * Initializes the GameManager and Controllers following MVC architecture.
 * Implements FR-INIT-001: Application launch with main menu.
 * Uses JavaFX for the UI framework.
 */
public class Main extends Application {
    
    private StackPane rootContainer;
    private MainMenuView mainMenuView;
    private GameSetupView gameSetupView;
    private GameManager gameManager;
    
    @Override
    public void start(Stage primaryStage) {
        // Initialize Model
        gameManager = new GameManager();
        
        // Root container for view switching
        rootContainer = new StackPane();
        
        // Initialize Views
        mainMenuView = new MainMenuView();
        gameSetupView = new GameSetupView();
        
        // Initialize Controllers with navigation callbacks
        new MainMenuController(mainMenuView, this::showSetup, this::showHistory, this::showAdmin);
        new SetupController(gameSetupView, gameManager, this::showMenu, this::showGame);
        
        // Initialize GameController (for game logic)
        new GameController(gameManager);
        
        // Start with main menu
        showMenu();
        
        // Scene setup
        Scene scene = new Scene(rootContainer, 800, 600);
        
        // Stage setup
        primaryStage.setTitle("Panda Minesweeper");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(500);
        primaryStage.show();
    }
    
    /**
     * Show the main menu view.
     */
    public void showMenu() {
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(mainMenuView);
    }
    
    /**
     * Show the game setup view.
     */
    public void showSetup() {
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(gameSetupView);
    }
    
    /**
     * Show the game view (to be implemented).
     */
    public void showGame() {
        // TODO: Implement GameView (Arbel's main task)
        // For now, show a placeholder message
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle("Game Started");
        alert.setHeaderText("Game View Coming Soon!");
        alert.setContentText("Player 1: " + gameManager.getPlayer1Name() + 
                           "\nPlayer 2: " + gameManager.getPlayer2Name() +
                           "\nDifficulty: " + gameManager.getDifficulty());
        alert.showAndWait();
    }
    
    /**
     * Show the game history view (placeholder).
     */
    public void showHistory() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle("Game History");
        alert.setHeaderText("Coming Soon!");
        alert.setContentText("Game History feature will be implemented in a future iteration.");
        alert.showAndWait();
    }
    
    /**
     * Show the admin/question management view (placeholder).
     */
    public void showAdmin() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle("Question Management");
        alert.setHeaderText("Coming Soon!");
        alert.setContentText("Question Management feature will be implemented in a future iteration.");
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
