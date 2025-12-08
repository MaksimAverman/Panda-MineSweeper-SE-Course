package com.minesweeper;

import com.minesweeper.controller.GameController;
import com.minesweeper.controller.MainMenuController;
import com.minesweeper.controller.SetupController;
import com.minesweeper.model.GameManager;
import com.minesweeper.view.GameSetupView;
import com.minesweeper.view.GameView;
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
    
    private Stage primaryStage;
    private StackPane rootContainer;
    private MainMenuView mainMenuView;
    private GameSetupView gameSetupView;
    private GameView gameView;
    private GameManager gameManager;
    private GameController gameController;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Initialize Model
        gameManager = new GameManager();
        
        // Initialize GameController
        gameController = new GameController(gameManager);
        
        // Root container for view switching
        rootContainer = new StackPane();
        
        // Initialize Views
        mainMenuView = new MainMenuView();
        gameSetupView = new GameSetupView();
        
        // Initialize Controllers with navigation callbacks
        new MainMenuController(mainMenuView, this::showSetup, this::showHistory, this::showAdmin);
        new SetupController(gameSetupView, gameManager, this::showMenu, this::showGame);
        
        // Start with main menu
        showMenu();
        
        // Scene setup
        Scene scene = new Scene(rootContainer, 1000, 700);
        
        // Stage setup
        primaryStage.setTitle("Panda Minesweeper");
        primaryStage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/panda_logo.png")));
        primaryStage.setScene(scene);
        
        // Load CSS
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }
    
    /**
     * Show the main menu view.
     */
    public void showMenu() {
        gameManager.returnToMenu();
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(mainMenuView);
        primaryStage.setTitle("Panda Minesweeper");
        
        // Reset window size for menu
        primaryStage.setWidth(800);
        primaryStage.setHeight(600);
    }
    
    /**
     * Show the game setup view.
     */
    public void showSetup() {
        gameManager.enterSetup();
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(gameSetupView);
        primaryStage.setTitle("Panda Minesweeper - Game Setup");
    }
    
    /**
     * Show the game view with the active game.
     * Creates a new GameView instance with current game state.
     */
    public void showGame() {
        // Create new GameView with current game state
        gameView = new GameView(gameManager, gameController);
        
        // Set navigation callbacks
        gameView.setOnBackToMenu(this::showMenu);
        gameView.setOnNewGame(this::showSetup);
        
        // Display the game view
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(gameView);
        
        // Update title and resize window for game
        primaryStage.setTitle("Panda Minesweeper - " + 
            gameManager.getPlayer1Name() + " vs " + gameManager.getPlayer2Name());
        
        // Adjust window size based on difficulty
        adjustWindowForGame();
    }
    
    /**
     * Adjust window size based on the game difficulty.
     */
    private void adjustWindowForGame() {
        int boardSize = gameManager.getDifficulty().getBoardSize();
        
        // Calculate approximate window size needed
        // Each tile is ~35px, plus margins and panels
        int tileSize = 35;
        int boardWidth = boardSize * tileSize + 100; // Add padding
        int totalWidth = (boardWidth * 2) + 100; // Two boards + spacing
        int totalHeight = (boardSize * tileSize) + 250; // Board + stats + controls
        
        // Set minimum reasonable size
        totalWidth = Math.max(totalWidth, 900);
        totalHeight = Math.max(totalHeight, 650);
        
        primaryStage.setWidth(totalWidth);
        primaryStage.setHeight(totalHeight);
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
