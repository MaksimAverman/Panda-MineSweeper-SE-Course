package com.minesweeper.view;

import com.minesweeper.controller.GameController;
import com.minesweeper.model.GameManager;
import com.minesweeper.utils.SoundManager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Scale;

import java.util.Optional;

/**
 * GameView is the main game screen displaying both player boards and game statistics.
 * Composes StatsPanel (top), two BoardPanels (center), and control buttons (bottom).
 * 
 * Implements FR-UI-001: Display both game boards with tile states, player names,
 * active turn indicator, shared score/hearts, and unrevealed mine count per board.
 * Implements FR-UI-002: Game control options (new game, reset, exit).
 */
public class GameView extends StackPane {
    
    private final GameManager gameManager;
    private final GameController gameController;
    private final BorderPane gameLayout; // The actual game UI
    private final Group scaledRoot;
    private final Scale scaleTransform;
    private static final double BASE_WIDTH = 1600;
    private static final double BASE_HEIGHT = 1000;
    
    private final Label messageLabel; 
    private final StatsPanel statsPanel;
    private final BoardPanel player1Board;
    private final BoardPanel player2Board;
    
    // Navigation callbacks
    private Runnable onBackToMenu;
    private Runnable onNewGame;
    
    // Mute button (needs to be field for icon updates)
    private Button muteButton;
    
    public GameView(GameManager gameManager, GameController gameController) {
        this.gameManager = gameManager;
        this.gameController = gameController;
        
        // Pre-initialize SoundManager to load all clips early
        SoundManager.getInstance();
        
        getStyleClass().add("root");
        
        gameLayout = new BorderPane();
        scaledRoot = new Group(gameLayout);
        scaleTransform = new Scale(1.0, 1.0, 0, 0);
        scaledRoot.getTransforms().add(scaleTransform);
        scaledRoot.setManaged(false);
        
        // Create components
        statsPanel = new StatsPanel();
        
        // Message Label - Enhanced visibility with larger font and text stroke
        messageLabel = new Label("Welcome to Panda MineSweeper!");
        messageLabel.getStyleClass().add("text-content");
        messageLabel.setStyle(
            "-fx-text-fill: #ecf0f1; " +
            "-fx-padding: 12 20; " +
            "-fx-background-color: rgba(0,0,0,0.7); " +
            "-fx-background-radius: 8; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 18px; " +
            "-fx-effect: dropshadow(gaussian, white, 1, 1, 0, 0);"
        );
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setAlignment(Pos.CENTER);
        
        // Create control panel (now at top)
        HBox controlPanel = createControlPanel();

        // Container for Top area (0 spacing to remove gap between toolbar and stats)
        VBox topContainer = new VBox(0);
        topContainer.setAlignment(Pos.CENTER);
        topContainer.getChildren().addAll(controlPanel, statsPanel, messageLabel);
        
        player1Board = new BoardPanel(1, gameManager.getPlayer1Name());
        player2Board = new BoardPanel(2, gameManager.getPlayer2Name());
        
        // Initialize boards
        player1Board.initializeBoard(gameManager.getBoard(1));
        player2Board.initializeBoard(gameManager.getBoard(2));
        
        // Set up click handlers
        setupClickHandlers();
        
        // Create boards container (center)
        HBox boardsContainer = new HBox(30);
        boardsContainer.setAlignment(Pos.CENTER);
        boardsContainer.setPadding(new Insets(20));
        boardsContainer.setStyle("-fx-background-color: transparent;"); 
        boardsContainer.getChildren().addAll(player1Board, player2Board);
        HBox.setHgrow(player1Board, Priority.NEVER);
        HBox.setHgrow(player2Board, Priority.NEVER);
        
        // Layout
        gameLayout.setTop(topContainer);
        gameLayout.setCenter(boardsContainer);
        // gameLayout.setBottom(controlPanel); // Removed from bottom
        
        // Add background image first (behind everything)
        setupBackgroundImage();
        
        // Add layout on top of background
        getChildren().add(scaledRoot);
        StackPane.setAlignment(scaledRoot, Pos.CENTER);
        gameLayout.setMinSize(0, 0);
        gameLayout.setPrefSize(BASE_WIDTH, BASE_HEIGHT);
        gameLayout.setMaxSize(BASE_WIDTH, BASE_HEIGHT);
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        
        // Scale the UI to fit the current window size
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            newScene.widthProperty().addListener((o, ov, nv) ->
                updateScale(nv.doubleValue(), newScene.getHeight()));
            newScene.heightProperty().addListener((o, ov, nv) ->
                updateScale(newScene.getWidth(), nv.doubleValue()));
            updateScale(newScene.getWidth(), newScene.getHeight());
        });
        
        // Initial update
        refreshAll();
    }

    /**
     * Scale the UI to fit the available window size while keeping proportions.
     */
    private void updateScale(double availableWidth, double availableHeight) {
        if (availableWidth <= 0 || availableHeight <= 0) {
            return;
        }
        double scale = Math.min(availableWidth / BASE_WIDTH, availableHeight / BASE_HEIGHT);
        scaleTransform.setX(scale);
        scaleTransform.setY(scale);

        // Center horizontally, keep the top aligned to the window
        double scaledWidth = BASE_WIDTH * scale;
        scaledRoot.setTranslateX((availableWidth - scaledWidth) / 2.0);
        scaledRoot.setTranslateY(0);
    }
    
    /**
     * Setup background image for game view.
     * Place game_background.png in src/main/resources/
     */
    private void setupBackgroundImage() {
        try {
            javafx.scene.image.Image bgImage = new javafx.scene.image.Image(
                getClass().getResourceAsStream("/game_background.png")
            );
            javafx.scene.image.ImageView bgView = new javafx.scene.image.ImageView(bgImage);
            
            // Make it cover the entire area
            bgView.setPreserveRatio(false);
            bgView.fitWidthProperty().bind(widthProperty());
            bgView.fitHeightProperty().bind(heightProperty());
            
            // Add slight transparency for better readability
            bgView.setOpacity(0.85);
            
            getChildren().add(bgView);
        } catch (Exception e) {
            // Background image not found - use CSS gradient fallback
            System.out.println("Game background image not found, using CSS fallback.");
        }
    }
    
    /**
     * Check if the game is over (defeat or victory) and show appropriate dialog.
     */
    private void checkGameOver() {
        // Check for defeat (hearts == 0) OR victory (all mines revealed on either board)
        if (gameManager.isGameOver() || gameManager.isVictory()) {
            gameManager.endGame();
            
            // Refresh boards to show all revealed tiles
            refreshAll();
            
            // Add a delay so player can see the fully revealed board before popup
            javafx.animation.PauseTransition delay = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(2));
            delay.setOnFinished(event -> showGameOverDialog());
            delay.play();
        }
    }
    
    /**
     * Show game over dialog.
     * Implements FR-UI-007: Game Termination Display.
     */
    private void showGameOverDialog() {
        // Use proper victory check: win if all mines revealed, lose if hearts depleted
        boolean isWin = gameManager.isVictory();
        
        // Play appropriate sound based on win/loss
        if (isWin) {
            SoundManager.getInstance().playVictory();
        } else {
            SoundManager.getInstance().playGameOver();
        }
        
        GameOverView overlay = new GameOverView(
            isWin,
            gameManager.getSharedScore(),
            "",
            () -> {
                if(onNewGame != null) onNewGame.run();
            },
            () -> {
                 if(onBackToMenu != null) onBackToMenu.run();
            }
        );
        
        getChildren().add(overlay);
    }

    /**
     * Show help overlay.
     */
    private void showHelpOverlay() {
        HelpOverlay overlay = new HelpOverlay(() -> {
            // On Close: Remove overlay
            getChildren().removeIf(node -> node instanceof HelpOverlay);
        });
        
        getChildren().add(overlay);
    }
    
    /**
     * Create the control panel with game buttons.
     * Layout: [Reset] [Help] [Sound] (left corner) [Spacer] [Back to Menu] (right corner)
     */
    private HBox createControlPanel() {
        HBox panel = new HBox(15);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPadding(new Insets(12, 15, 12, 15)); // Increased vertical padding to lower buttons
        // Desert theme toolbar - warm sandy gradient with subtle shadow
        panel.setStyle("-fx-background-color: linear-gradient(to bottom, #D4A574, #C49A6C); " +
                       "-fx-effect: dropshadow(three-pass-box, rgba(61,41,20,0.5), 8, 0, 0, 3); " +
                       "-fx-border-color: #8B5A2B; -fx-border-width: 0 0 2 0;");
        
        // Left buttons container (Reset, Help, Sound) - in left corner
        HBox leftButtons = new HBox(12);
        leftButtons.setAlignment(Pos.CENTER_LEFT);
        
        // Reset button
        Button resetButton = createImageButton("/icons/reset_game.png", 40);
        resetButton.setOnAction(e -> resetGame());
        Tooltip.install(resetButton, new Tooltip("Reset Game"));
        
        // Help button
        Button helpButton = createImageButton("/icons/help.png", 40);
        helpButton.setOnAction(e -> showHelpOverlay());
        Tooltip.install(helpButton, new Tooltip("Help"));
        
        // Mute button (with larger icon)
        muteButton = createMuteButton();
        
        leftButtons.getChildren().addAll(resetButton, helpButton, muteButton);
        
        // Spacer to push back button to right corner
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Back to Menu button (right corner with back_to_menu.png image)
        Button menuButton = createImageButton("/buttons/back_to_menu.png", 45);
        menuButton.setOnAction(e -> {
            if (onBackToMenu != null) {
                confirmAndExit();
            }
        });
        Tooltip.install(menuButton, new Tooltip("Back to Main Menu"));
        
        // Layout: [leftButtons] [spacer] [menuButton]
        panel.getChildren().addAll(leftButtons, spacer, menuButton);
        
        return panel;
    }
    
    /**
     * Create the mute toggle button with icons.
     */
    private Button createMuteButton() {
        Button btn = new Button();
        btn.setPrefSize(45, 45);
        btn.setMinSize(45, 45);
        btn.setStyle(
            "-fx-background-color: transparent;" +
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
        
        addButtonEffects(btn);
        
        return btn;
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
            javafx.scene.image.Image img = new javafx.scene.image.Image(getClass().getResourceAsStream(imagePath));
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitHeight(height);
            button.setGraphic(iv);
        } catch (Exception e) {
            // Fallback to text if image not found
            button.setText("Button");
            button.setStyle("-fx-base: #95a5a6;");
        }
        
        addButtonEffects(button);
        return button;
    }

    /**
     * Add hover and press effects to buttons.
     */
    private void addButtonEffects(Button button) {
        button.setOnMouseEntered(e -> button.setOpacity(0.8));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
        button.setOnMousePressed(e -> button.setScaleX(0.95));
        button.setOnMousePressed(e -> { button.setScaleX(0.95); button.setScaleY(0.95); });
        button.setOnMouseReleased(e -> { button.setScaleX(1.0); button.setScaleY(1.0); });
    }
    
    /**
     * Update the mute button icon based on mute state.
     * Icon size increased to match other control buttons (Reset, Help).
     */
    private void updateMuteButtonIcon(Button btn, boolean isMuted) {
        try {
            String iconPath = isMuted ? "/icons/muted.png" : "/icons/unmuted.png";
            javafx.scene.image.Image img = new javafx.scene.image.Image(
                getClass().getResourceAsStream(iconPath)
            );
            javafx.scene.image.ImageView iv = new javafx.scene.image.ImageView(img);
            iv.setFitWidth(38);  // Enlarged to match Reset/Help button sizes
            iv.setFitHeight(38);
            iv.setPreserveRatio(true);
            btn.setGraphic(iv);
        } catch (Exception e) {
            // Fallback to text if icons not found
            btn.setText(isMuted ? "🔇" : "🔊");
            btn.setGraphic(null);
        }
    }
    
    /**
     * Set up click handlers for both boards.
     */
    private void setupClickHandlers() {
        // Player 1 board handlers
        player1Board.setOnLeftClick((row, col) -> handleTileClick(1, row, col, false));
        player1Board.setOnRightClick((row, col) -> handleTileClick(1, row, col, true));
        
        // Player 2 board handlers
        player2Board.setOnLeftClick((row, col) -> handleTileClick(2, row, col, false));
        player2Board.setOnRightClick((row, col) -> handleTileClick(2, row, col, true));
    }

    /**
     * Handle a tile click event.
     * 
     * @param playerNum The player's board that was clicked
     * @param row The row of the clicked tile
     * @param col The column of the clicked tile
     * @param isRightClick true if right-click (flag), false if left-click (reveal)
     */
    private void handleTileClick(int playerNum, int row, int col, boolean isRightClick) {
        // Enforce turn at UI level to prevent confusion
        if (gameManager.getActivePlayerNum() != playerNum) {
            showActionFeedback("Not your turn! It's Player " + gameManager.getActivePlayerNum() + "'s turn.");
            return;
        }

        GameController.ActionResult result = null;
        
        if (isRightClick) {
            // Check if tile was flagged BEFORE action to detect unflagging
            com.minesweeper.model.tile.Tile tileBefore = gameManager.getBoard(playerNum).getTile(row, col);
            boolean wasFlagged = tileBefore.getState() == com.minesweeper.model.tile.TileState.FLAGGED;
            
            result = gameController.handleRightClick(playerNum, row, col);
            
            // Play flagging/unflagging sounds based on result
            if (result != null && result.isSuccess()) {
                com.minesweeper.model.tile.Tile tileAfter = gameManager.getBoard(playerNum).getTile(row, col);
                boolean isFlaggedNow = tileAfter.getState() == com.minesweeper.model.tile.TileState.FLAGGED;
                
                if (wasFlagged && !isFlaggedNow) {
                    // Tile was unflagged
                    SoundManager.getInstance().playUnflag();
                } else {
                    // Check for standard flagging OR mine defusal (which reveals the tile)
                    if (isFlaggedNow) {
                         // Standard flag on non-mine (or mine if controller didn't reveal it, but valid for logic)
                        if (tileAfter.getType() == com.minesweeper.model.tile.TileType.MINE) {
                             // Should not happen if controller reveals mines, but safe fallback
                            SoundManager.getInstance().playMineDefuse();
                        } else {
                            SoundManager.getInstance().playBadFlagging();
                        }
                    } else if (tileAfter.getType() == com.minesweeper.model.tile.TileType.MINE && tileAfter.isRevealed()) {
                        // Mine was revealed via right-click -> Defused!
                        SoundManager.getInstance().playMineDefuse();
                    }
                }
            }
        } else {
            // Check state before action
            com.minesweeper.model.tile.Tile tile = gameManager.getBoard(playerNum).getTile(row, col);
            
            if (tile.isRevealed()) {
                 // If already revealed, try to activate special tile
                 checkForSpecialTileActivation(playerNum, row, col);
                 // checkForSpecialTileActivation updates feedback/UI internally
            } else {
                // Reveal (Standard Move)
                result = gameController.handleLeftClick(playerNum, row, col);
                
                // Play appropriate sound
                if (result != null && result.isSuccess()) {
                    if (result.getMessage().contains("BOOM")) {
                        SoundManager.getInstance().playExplosion();
                    } else {
                        // Successful tile reveal (not a mine)
                        SoundManager.getInstance().playTileReveal();
                    }
                }
            }
        }
        
        // Updated to use strict types
        if (result != null) {
            // Moved explosion sound into the reveal block above
            showActionFeedback(result.getMessage(), result.getFeedbackType());
        }
        
        refreshAll();
        checkGameOver();
    }
    
    /**
     * Check if the clicked tile is a special tile that needs activation.
     */
    private void checkForSpecialTileActivation(int playerNum, int row, int col) {
        com.minesweeper.model.tile.Tile tile = gameManager.getBoard(playerNum).getTile(row, col);
        handleSpecialTileInteraction(playerNum, row, col, tile);
    }

    /**
     * Handle interaction with a special tile (Activation flow).
     */
    private void handleSpecialTileInteraction(int playerNum, int row, int col, com.minesweeper.model.tile.Tile tile) {
        if (!(tile instanceof com.minesweeper.model.tile.ActivatableTile)) {
             // Not activatable (e.g. Empty or Number or Mine)
             return;
        }
        com.minesweeper.model.tile.ActivatableTile aTile = (com.minesweeper.model.tile.ActivatableTile) tile;
        
        if (aTile.isActivated()) {
            showActionFeedback("Already activated.");
            return;
        }

        int cost = gameManager.getDifficulty().getActivationCost();
        int currentScore = gameManager.getSharedScore();
        
        // Check points first
        if (currentScore < cost) {
            ActivationDialog.showInsufficientPoints(cost, currentScore);
            return;
        }
        
        String title = (tile instanceof com.minesweeper.model.tile.SurpriseTile) ? "Surprise Tile" : "Question Tile";
        String desc = "Activate this tile for " + cost + " points?";
        
        if (ActivationDialog.show(title, desc, cost)) {
            // Processing based on type
            if (tile instanceof com.minesweeper.model.tile.SurpriseTile) {
                GameController.ActionResult res = gameController.activateSurprise(playerNum, row, col);
                if (res.isSuccess()) {
                    // Play appropriate sound based on surprise outcome
                    if (res.getFeedbackType() == GameController.FeedbackType.POSITIVE) {
                        SoundManager.getInstance().playGoodSurprise();
                    } else if (res.getFeedbackType() == GameController.FeedbackType.NEGATIVE) {
                        SoundManager.getInstance().playBadSurprise();
                    } else {
                        SoundManager.getInstance().playSurprise(); // Neutral fallback
                    }
                    statsPanel.showHeartConversionFeedback(); 
                }
                showActionFeedback(res.getMessage(), res.getFeedbackType());
            } else if (tile instanceof com.minesweeper.model.tile.QuestionTile) {
                // Use new Question system
                java.util.Optional<com.minesweeper.model.question.Question> questionOpt = gameController.getRandomQuestionFromBank();
                if (questionOpt.isPresent()) {
                    com.minesweeper.model.question.Question question = questionOpt.get();
                    QuestionDialog qDialog = new QuestionDialog(question.prompt(), question.getOptionsArray(), question.difficulty());
                    Optional<Integer> answer = qDialog.showAndWait();
                    
                    if (answer.isPresent()) {
                         GameController.ActionResult res = gameController.activateQuestion(playerNum, row, col, answer.get(), question);
                         // Play sound based on whether answer was correct or incorrect
                         if (res.getFeedbackType() == GameController.FeedbackType.POSITIVE) {
                             SoundManager.getInstance().playCorrectAnswer();
                         } else if (res.getFeedbackType() == GameController.FeedbackType.NEGATIVE) {
                             SoundManager.getInstance().playIncorrectAnswer();
                         }
                         showActionFeedback(res.getMessage(), res.getFeedbackType());
                    } else {
                        showActionFeedback("Cancelled question.", GameController.FeedbackType.NEUTRAL);
                    }
                } else {
                    showActionFeedback("No questions available in bank.", GameController.FeedbackType.NEUTRAL);
                }
            }
        }
    }
    
    /**
     * Show feedback with specific type.
     * Enhanced with larger font and text stroke for better visibility.
     */
    private void showActionFeedback(String message, GameController.FeedbackType type) {
        if (messageLabel != null) {
            messageLabel.setText(message);
            
            String baseStyle = 
                "-fx-padding: 12 20; " +
                "-fx-background-color: rgba(0,0,0,0.7); " +
                "-fx-background-radius: 8; " +
                "-fx-font-weight: bold; " +
                "-fx-font-size: 18px; ";
            
            switch (type) {
                case POSITIVE:
                    messageLabel.setStyle(baseStyle + 
                        "-fx-text-fill: #2ecc71; " +
                        "-fx-effect: dropshadow(gaussian, white, 2, 0.8, 0, 0);");
                    break;
                case NEGATIVE:
                    messageLabel.setStyle(baseStyle + 
                        "-fx-text-fill: #e74c3c; " +
                        "-fx-effect: dropshadow(gaussian, white, 2, 0.8, 0, 0);");
                    break;
                case NEUTRAL:
                default:
                    messageLabel.setStyle(baseStyle + 
                        "-fx-text-fill: #ecf0f1; " +
                        "-fx-effect: dropshadow(gaussian, white, 1, 0.5, 0, 0);");
                    break;
            }
        }
    }
    
    // Legacy support for simple strings (default neutral or infer if simple)
    private void showActionFeedback(String message) {
        // Fallback for direct string calls
        showActionFeedback(message, GameController.FeedbackType.NEUTRAL);
    }
    
    /**
     * Check if the game is over and show appropriate dialog.
     */

    
    /**
     * Create a styled control button.
     */
    private Button createControlButton(String text, String color) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.SEMI_BOLD, 12));
        button.setPrefHeight(35);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 5;" +
            "-fx-cursor: hand;"
        );
        
        String hoverColor = darkenColor(color);
        button.setOnMouseEntered(e -> 
            button.setStyle(
                "-fx-background-color: " + hoverColor + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        button.setOnMouseExited(e -> 
            button.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 5;" +
                "-fx-cursor: hand;"
            )
        );
        
        return button;
    }
    
    /**
     * Darken a color for hover effects.
     */
    private String darkenColor(String color) {
        switch (color) {
            case "#95a5a6": return "#7f8c8d";
            case "#3498db": return "#2980b9";
            case "#e67e22": return "#d35400";
            case "#27ae60": return "#1e8449";
            default: return color;
        }
    }
    
    /**
     * Confirm before exiting to menu.
     */
    private void confirmAndExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Exit");
        alert.setHeaderText("Return to Main Menu?");
        alert.setContentText("Your current game progress will be lost.");
        
        // Desert theme styling
        alert.getDialogPane().setStyle(
            "-fx-background-color: linear-gradient(to bottom, #D4A574, #C49A6C); " +
            "-fx-border-color: #8B5A2B; -fx-border-width: 2;"
        );
        alert.getDialogPane().lookup(".header-panel").setStyle(
            "-fx-background-color: #C49A6C;"
        );
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold; -fx-font-size: 16px;");
        }
        // Style buttons
        alert.getDialogPane().lookupAll(".button").forEach(node -> 
            node.setStyle("-fx-background-color: #8B5A2B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;")
        );
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (onBackToMenu != null) {
                onBackToMenu.run();
            }
        }
    }
    
    /**
     * Reset the current game.
     * Implements FR-INIT-007: Reset Current Game.
     */
    private void resetGame() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reset Game");
        alert.setHeaderText("Reset the current game?");
        alert.setContentText("This will restart with the same players and difficulty.");
        
        // Desert theme styling
        alert.getDialogPane().setStyle(
            "-fx-background-color: linear-gradient(to bottom, #D4A574, #C49A6C); " +
            "-fx-border-color: #8B5A2B; -fx-border-width: 2;"
        );
        alert.getDialogPane().lookup(".header-panel").setStyle(
            "-fx-background-color: #C49A6C;"
        );
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold; -fx-font-size: 16px;");
        }
        // Style buttons
        alert.getDialogPane().lookupAll(".button").forEach(node -> 
            node.setStyle("-fx-background-color: #8B5A2B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;")
        );
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            gameManager.resetCurrentGame();
            
            // Re-initialize boards
            player1Board.initializeBoard(gameManager.getBoard(1));
            player2Board.initializeBoard(gameManager.getBoard(2));
            
            refreshAll();
        }
    }
    
    /**
     * Refresh all UI components with current game state.
     */
    public void refreshAll() {
        // Update stats panel
        statsPanel.updateStats(
            gameManager.getPlayer1Name(),
            gameManager.getPlayer2Name(),
            gameManager.getSharedScore(),
            gameManager.getSharedHearts(),
            gameManager.getActivePlayerNum()
        );
        
        // Update board active states
        int activePlayer = gameManager.getActivePlayerNum();
        player1Board.setActive(activePlayer == 1);
        player2Board.setActive(activePlayer == 2);
        
        // Refresh board tiles
        player1Board.refreshBoard();
        player2Board.refreshBoard();
    }
    
    /**
     * Set the callback for returning to main menu.
     * 
     * @param callback The callback to invoke
     */
    public void setOnBackToMenu(Runnable callback) {
        this.onBackToMenu = callback;
    }
    
    /**
     * Set the callback for starting a new game.
     * 
     * @param callback The callback to invoke
     */
    public void setOnNewGame(Runnable callback) {
        this.onNewGame = callback;
    }
}

