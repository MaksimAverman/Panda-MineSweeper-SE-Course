package com.minesweeper.view;

import com.minesweeper.utils.SoundManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * MainMenuView represents the main menu screen of the application.
 * Provides options to start a new game, view history, manage questions, or exit.
 * Implements FR-UI-002: Game Control options.
 * Implements FR-MENU-001: Main menu navigation.
 * 
 * JavaFX implementation using StackPane with image background.
 */
public class MainMenuView extends StackPane {
    
    private final Button newGameButton;
    private final Button historyButton;
    private final Button adminButton;
    private final Button exitButton;
    private Button muteButton;

    public MainMenuView() {
        // Setup image background
        setupImageBackground();
        
        // Create content VBox
        VBox contentBox = new VBox();
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setSpacing(10); // Reduced spacing for denser buttons
        contentBox.setPadding(new Insets(30));
        
        // No overlay so the background shows through unmodified
        
        // Logo - slightly smaller to give buttons more centered position
        javafx.scene.image.ImageView logoView = new javafx.scene.image.ImageView(
            new javafx.scene.image.Image(getClass().getResourceAsStream("/panda_logo.png"))
        );
        logoView.setFitWidth(600);
        logoView.setFitHeight(400);
        logoView.setPreserveRatio(false);
        
        // Smaller spacer between logo and buttons
        javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
        spacer.setPrefHeight(10);
        
        newGameButton = createImageButton("/buttons/mainmenu_start_game.png", 120);
        historyButton = createImageButton("/buttons/mainmenu_view_stats.png", 100);
        adminButton = createImageButton("/buttons/mainmenu_admin_login.png", 90);
        exitButton = createImageButton("/buttons/mainmenu_exit.png", 90);
        
        // Add exit functionality
        exitButton.setOnAction(e -> {
            System.exit(0);
        });
        
        // Add all components to content box (tighter spacing)
        contentBox.getChildren().addAll(
            logoView,
            spacer,
            newGameButton,
            historyButton,
            adminButton,
            createSpacer(5),
            exitButton
        );
        
        // Base-sized root for scaling
        StackPane contentRoot = new StackPane();
        contentRoot.setPrefSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.setMinSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.setMaxSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.getChildren().add(contentBox);
        
        // Create mute button and position it in upper left
        muteButton = createMuteButton();
        StackPane.setAlignment(muteButton, Pos.TOP_LEFT);
        StackPane.setMargin(muteButton, new Insets(20, 0, 0, 20));
        contentRoot.getChildren().add(muteButton);

        // Add scaled content on top of background
        ScaledViewContainer scaledContainer = new ScaledViewContainer(contentRoot);
        scaledContainer.setMinSize(0, 0);
        scaledContainer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        scaledContainer.prefWidthProperty().bind(widthProperty());
        scaledContainer.prefHeightProperty().bind(heightProperty());
        getChildren().add(scaledContainer);
        getStyleClass().add("root");
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    }
    
    /**
     * Create an image-based button from a PNG file.
     * @param imagePath Path to the button image
     * @param height Height to scale the button to
     */
    private Button createImageButton(String imagePath, double height) {
        Button button = new Button();
        button.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 0;"
        );
        
        try {
            Image img = new Image(getClass().getResourceAsStream(imagePath));
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitHeight(height);
            button.setGraphic(iv);
        } catch (Exception e) {
            // Fallback to text if image not found
            String fallbackText = imagePath.contains("start") ? "Start Game" :
                                  imagePath.contains("stats") ? "View Stats" :
                                  imagePath.contains("admin") ? "Admin Login" : "Exit";
            button.setText(fallbackText);
            button.getStyleClass().add("menu-button");
        }
        
        // Hover effect
        button.setOnMouseEntered(e -> button.setOpacity(0.8));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
        
        // Press effect
        button.setOnMousePressed(e -> button.setScaleX(0.95));
        button.setOnMousePressed(e -> { button.setScaleX(0.95); button.setScaleY(0.95); });
        button.setOnMouseReleased(e -> { button.setScaleX(1.0); button.setScaleY(1.0); });
        
        return button;
    }
    
    /**
     * Setup the image background.
     */
    private void setupImageBackground() {
        try {
            Image bgImage = new Image(getClass().getResourceAsStream("/game_background.png"));
            ImageView bgView = new ImageView(bgImage);
            
            // Fill the entire background
            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(widthProperty());
            bgView.fitHeightProperty().bind(heightProperty());
            
            // Add image as background (first child)
            getChildren().add(bgView);
            
        } catch (Exception e) {
            System.err.println("Could not load background image: " + e.getMessage());
            // Fallback: use a dark background
            setStyle("-fx-background-color: #1a1a2e;");
        }
    }
    
    /**
     * Create the mute toggle button with icons.
     */
    private Button createMuteButton() {
        Button btn = new Button();
        btn.setPrefSize(50, 50);
        btn.setMinSize(50, 50);
        btn.setStyle(
            "-fx-background-color: rgba(0, 0, 0, 0.5);" +
            "-fx-background-radius: 25;" +
            "-fx-cursor: hand;" +
            "-fx-padding: 0;"
        );
        
        // Set initial icon based on current state
        boolean currentlyMuted = SoundManager.getInstance().isMuted();
        updateMuteButtonIcon(btn, currentlyMuted);
        
        // Toggle mute on click
        btn.setOnAction(e -> {
            SoundManager.getInstance().toggleMute();
            boolean isMuted = SoundManager.getInstance().isMuted();
            updateMuteButtonIcon(btn, isMuted);
        });
        
        // Hover effects
        btn.setOnMouseEntered(e -> btn.setOpacity(0.8));
        btn.setOnMouseExited(e -> btn.setOpacity(1.0));
        btn.setOnMousePressed(e -> { btn.setScaleX(0.95); btn.setScaleY(0.95); });
        btn.setOnMouseReleased(e -> { btn.setScaleX(1.0); btn.setScaleY(1.0); });
        
        return btn;
    }
    
    /**
     * Update the mute button icon based on mute state.
     */
    private void updateMuteButtonIcon(Button btn, boolean isMuted) {
        try {
            String iconPath = isMuted ? "/icons/muted.png" : "/icons/unmuted.png";
            Image img = new Image(getClass().getResourceAsStream(iconPath));
            ImageView iv = new ImageView(img);
            iv.setFitWidth(30);
            iv.setFitHeight(30);
            iv.setPreserveRatio(true);
            btn.setGraphic(iv);
        } catch (Exception e) {
            // Fallback to text if icons not found
            btn.setText(isMuted ? "🔇" : "🔊");
            btn.setGraphic(null);
        }
    }
    
    /**
     * Start playing background music.
     * Also refreshes the mute button icon to reflect current state.
     */
    public void startMusic() {
        SoundManager.getInstance().playBackgroundMusic();
        // Refresh mute button icon to reflect current state (unmuted after fresh start)
        updateMuteButtonIcon(muteButton, SoundManager.getInstance().isMuted());
    }
    
    /**
     * Stop playing background music.
     */
    public void stopMusic() {
        SoundManager.getInstance().stopBackgroundMusic();
    }
    
    /**
     * Stop video - delegates to stopMusic for compatibility.
     */
    public void stopVideo() {
        stopMusic();
    }
    
    /**
     * Resume video - delegates to startMusic for compatibility.
     */
    public void resumeVideo() {
        startMusic();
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
