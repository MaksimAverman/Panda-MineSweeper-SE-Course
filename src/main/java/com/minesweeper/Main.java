package com.minesweeper;

import com.minesweeper.controller.GameController;
import com.minesweeper.controller.MainMenuController;
import com.minesweeper.controller.SetupController;
import com.minesweeper.model.GameManager;
import com.minesweeper.view.GameSetupView;
import com.minesweeper.view.GameView;
import com.minesweeper.view.MainMenuView;

import javafx.application.Application;
import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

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
    private com.minesweeper.view.GameHistoryView gameHistoryView;
    private GameManager gameManager;
    private GameController gameController;
    private boolean lockAspectRatio = false;
    private boolean isAdjusting = false;
    private double lastAppliedWidth = -1;
    private double lastAppliedHeight = -1;
    private boolean resizePending = false;
    private ResizeAxis resizeAxis = ResizeAxis.NONE;
    private PauseTransition resizeResetTimer;
    private static final double GAME_ASPECT_RATIO = 1000.0 / 1600.0;
    private static final double RESIZE_THRESHOLD = 1.0;
    
    private enum ResizeAxis {
        NONE,
        WIDTH,
        HEIGHT
    }
    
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
        
        // Scene setup - Start large enough for Hard board
        Scene scene = new Scene(rootContainer, 1600, 1000);
        
        // Stage setup
        primaryStage.setTitle("Panda Minesweeper");
        primaryStage.getIcons().add(new javafx.scene.image.Image(getClass().getResourceAsStream("/panda_logo.png")));
        primaryStage.setScene(scene);
        
        // Load CSS
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        
        primaryStage.setMinWidth(1000); // Minimum capable size (Easy mode)
        primaryStage.setMinHeight(700);
        primaryStage.show();

        resizeResetTimer = new PauseTransition(Duration.millis(150));
        resizeResetTimer.setOnFinished(event -> resizeAxis = ResizeAxis.NONE);

        primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> scheduleAspectResize());
        primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> scheduleAspectResize());
    }

    private void scheduleAspectResize() {
        if (!lockAspectRatio || isAdjusting) {
            return;
        }
        if (resizePending) {
            return;
        }
        resizeResetTimer.playFromStart();
        resizePending = true;
        javafx.application.Platform.runLater(() -> {
            resizePending = false;
            handleAspectResize();
        });
    }
    
    private void handleAspectResize() {
        if (!lockAspectRatio || isAdjusting) {
            return;
        }
        double currentWidth = primaryStage.getWidth();
        double currentHeight = primaryStage.getHeight();
        if (currentWidth <= 0 || currentHeight <= 0) {
            return;
        }
        if (lastAppliedWidth < 0 || lastAppliedHeight < 0) {
            lastAppliedWidth = currentWidth;
            lastAppliedHeight = currentHeight;
            return;
        }

        double deltaW = Math.abs(currentWidth - lastAppliedWidth);
        double deltaH = Math.abs(currentHeight - lastAppliedHeight);
        if (deltaW < RESIZE_THRESHOLD && deltaH < RESIZE_THRESHOLD) {
            return;
        }
        
        if (resizeAxis == ResizeAxis.NONE) {
            resizeAxis = (deltaW >= deltaH) ? ResizeAxis.WIDTH : ResizeAxis.HEIGHT;
        }

        isAdjusting = true;
        if (resizeAxis == ResizeAxis.WIDTH) {
            double targetHeight = currentWidth * GAME_ASPECT_RATIO;
            if (Math.abs(targetHeight - currentHeight) >= RESIZE_THRESHOLD) {
                primaryStage.setHeight(targetHeight);
            }
        } else {
            double targetWidth = currentHeight / GAME_ASPECT_RATIO;
            if (Math.abs(targetWidth - currentWidth) >= RESIZE_THRESHOLD) {
                primaryStage.setWidth(targetWidth);
            }
        }
        isAdjusting = false;

        lastAppliedWidth = primaryStage.getWidth();
        lastAppliedHeight = primaryStage.getHeight();
    }
    
    /**
     * Show the main menu view.
     */
    public void showMenu() {
        gameManager.returnToMenu();
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(mainMenuView);
        primaryStage.setTitle("Panda Minesweeper");
        lockAspectRatio = false;
        resetAspectTracking();
        
        // Resume video background when returning to menu
        mainMenuView.resumeVideo();
        
        // Reset window size for menu
        // Use sizeToScene to ensure menu content fits
        if (primaryStage.isShowing()) {
            primaryStage.sizeToScene();
        }
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        // If not showing yet, the Scene size (1000x700) or min size will take effect on show()
    }
    
    /**
     * Show the game setup view.
     */
    public void showSetup() {
        // Stop video when leaving main menu
        mainMenuView.stopVideo();
        
        gameManager.enterSetup();
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(gameSetupView);
        primaryStage.setTitle("Panda Minesweeper - Game Setup");
        lockAspectRatio = false;
        resetAspectTracking();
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
        lockAspectRatio = true;
        lastAppliedWidth = primaryStage.getWidth();
        lastAppliedHeight = primaryStage.getHeight();
        resizeAxis = ResizeAxis.NONE;
    }
    
    /**
     * Adjust window size based on the game difficulty.
     * Uses sizeToScene to ensure all content fits without cropping.
     */
    private void adjustWindowForGame() {
        // Wrap in runLater to ensure the scene graph has been laid out 
        // before we attempt to resize the window to fit the content.
        javafx.application.Platform.runLater(() -> {
            // Reset constraints that might prevent shrinking/sizing
            primaryStage.setMinWidth(0);
            primaryStage.setMinHeight(0);
            
            // Ensure the stage is showing 
            if (!primaryStage.isShowing()) {
                primaryStage.show();
            }
            
            // Force a layout pass to ensure preferred sizes are calculated
            if (rootContainer.getScene() != null) {
                rootContainer.applyCss();
                rootContainer.layout();
            }
            
            // Let JavaFX calculate the required size for the content
            primaryStage.sizeToScene();
            
            // Center on screen
            primaryStage.centerOnScreen();

            // Keep a hard minimum size (requested)
            primaryStage.setMinWidth(840);
            primaryStage.setMinHeight(640);
        });
    }
    
    /**
     * Show the game history view (placeholder).
     */
    /**
     * Show the game history view.
     * Implements FR-UI-009: Switch to history view.
     */
    public void showHistory() {
        if (gameHistoryView == null) {
            gameHistoryView = new com.minesweeper.view.GameHistoryView();
            gameHistoryView.setOnBackAction(this::showMenu);
        }
        
        // Stop video when leaving main menu
        mainMenuView.stopVideo();
        
        gameHistoryView.refresh();
        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(gameHistoryView);
        primaryStage.setTitle("Panda Minesweeper - History");
        lockAspectRatio = false;
        resetAspectTracking();
        
        // Ensure nice size
        if (primaryStage.getWidth() < 800) {
            primaryStage.setWidth(800);
        }
    }
    
    /**
     * Show the admin/question management view.
     * Initiates the Admin Controller flow (Login -> Dashboard).
     * Implements FR-INIT-008: Display warning if question bank is invalid.
     */
    public void showAdmin() {
        // Check for question bank warnings before showing admin
        com.minesweeper.model.SysData sysData = com.minesweeper.model.SysData.getInstance();
        if (sysData.hasLoadWarning()) {
            javafx.scene.control.Alert warning = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING);
            warning.setTitle("Question Bank Warning");
            warning.setHeaderText("Question bank validation issue detected");
            warning.setContentText(sysData.getLoadWarning() + 
                "\n\nYou can add more questions in the admin panel.");
            warning.initOwner(primaryStage);
            warning.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
            if (warning.getDialogPane().lookup(".content.label") != null) {
                warning.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
            }
            if (warning.getDialogPane().lookup(".header-panel .label") != null) {
                warning.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
            }
            warning.showAndWait();
        }
        
        // Stop video when leaving main menu
        mainMenuView.stopVideo();
        
        com.minesweeper.controller.AdminController adminController = 
            new com.minesweeper.controller.AdminController(primaryStage, this::showMenu);
            
        com.minesweeper.view.AdminDashboardView dashboard = adminController.authenticateAndGetView();
        
        if (dashboard != null) {
            rootContainer.getChildren().clear();
            rootContainer.getChildren().add(dashboard);
            primaryStage.setTitle("Panda Minesweeper - Question Management");
            lockAspectRatio = false;
            resetAspectTracking();
            
            // Ensure good size for wizard
            if (primaryStage.getWidth() < 900) {
                primaryStage.setWidth(900);
            }
            if (primaryStage.getHeight() < 700) {
                primaryStage.setHeight(700);
            }
        }
    }

    private void resetAspectTracking() {
        lastAppliedWidth = -1;
        lastAppliedHeight = -1;
        resizeAxis = ResizeAxis.NONE;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
