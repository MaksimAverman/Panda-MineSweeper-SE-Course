package com.minesweeper.view;

import com.minesweeper.model.Difficulty;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * GameSetupView provides the interface for configuring a new game.
 * Allows users to enter player names and select difficulty.
 * Implements FR-UI-004: Game Setup Input.
 * Implements FR-INIT-001A: Setup dialog display.
 * 
 * JavaFX implementation using StackPane with background image.
 */
public class GameSetupView extends StackPane {
    
    private final TextField player1NameField;
    private final TextField player2NameField;
    private final ComboBox<Difficulty> difficultyComboBox;
    private final Button startButton;
    private final Button backButton;

    public GameSetupView() {
        // Setup background image first
        setupImageBackground();
        
        // Content container
        VBox contentBox = new VBox();
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setSpacing(20);
        contentBox.setPadding(new Insets(40));
        
        // Card Container
        VBox card = new VBox(20);
        card.setMaxWidth(500);
        card.getStyleClass().add("setup-card");
        card.setAlignment(Pos.CENTER);
        
        // Title Image Header
        ImageView titleImage = null;
        try {
            Image headerImg = new Image(getClass().getResourceAsStream("/buttons/new_game_setup.png"));
            titleImage = new ImageView(headerImg);
            titleImage.setPreserveRatio(true);
            titleImage.setFitWidth(400); // Fit within the card
        } catch (Exception e) {
            System.err.println("Could not load header image: " + e.getMessage());
        }
        
        // Fallback title label if image fails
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
        // Set button cell to show dark text for visibility
        difficultyComboBox.setButtonCell(new ListCell<Difficulty>() {
            @Override
            protected void updateItem(Difficulty item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold;");
                }
            }
        });
        
        // Difficulty info label
        Label difficultyInfo = new Label();
        difficultyInfo.getStyleClass().add("text-content");
        difficultyInfo.setStyle("-fx-font-size: 12px; -fx-text-fill: #3D2914; -fx-font-weight: bold;");
        updateDifficultyInfo(difficultyInfo, Difficulty.EASY);
        
        difficultyComboBox.setOnAction(e -> 
            updateDifficultyInfo(difficultyInfo, difficultyComboBox.getValue())
        );
        
        VBox diffBox = new VBox(5, difficultyLabel, difficultyComboBox, difficultyInfo);
        
        // Add to card container (use image header if available, else text)
        if (titleImage != null) {
            card.getChildren().addAll(
                titleImage,
                subtitleLabel,
                createSpacer(10),
                p1Box,
                p2Box,
                diffBox,
                createSpacer(20)
            );
        } else {
            card.getChildren().addAll(
                titleLabel,
                subtitleLabel,
                createSpacer(10),
                p1Box,
                p2Box,
                diffBox,
                createSpacer(20)
            );
        }
        
        // Buttons (image-based)
        HBox buttonBox = new HBox(20);
        buttonBox.setAlignment(Pos.CENTER);
        
        backButton = createImageButton("/buttons/Back.png", 50);
        startButton = createImageButton("/buttons/start_game.png", 60);
        
        buttonBox.getChildren().addAll(backButton, startButton);
        card.getChildren().add(buttonBox);
        
        // Add card to content
        contentBox.getChildren().add(card);
        
        // Base-sized root for scaling
        StackPane contentRoot = new StackPane();
        contentRoot.setPrefSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.setMinSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.setMaxSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        contentRoot.getChildren().add(contentBox);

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
     * Create an image-based button.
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
            // Fallback to text
            String fallbackText = imagePath.contains("start") ? "Start Game" : "Back";
            button.setText(fallbackText);
            button.getStyleClass().add("action-button");
        }
        
        // Hover effect
        button.setOnMouseEntered(e -> button.setOpacity(0.8));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
        
        // Press effect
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
            
            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(widthProperty());
            bgView.fitHeightProperty().bind(heightProperty());
            
            getChildren().add(bgView);
        } catch (Exception e) {
            System.err.println("Could not load background image: " + e.getMessage());
            setStyle("-fx-background-color: #1a1a2e;");
        }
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

        // Limit input to 12 characters
        field.setTextFormatter(new TextFormatter<>(change -> 
            change.getControlNewText().length() > 12 ? null : change));
            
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
