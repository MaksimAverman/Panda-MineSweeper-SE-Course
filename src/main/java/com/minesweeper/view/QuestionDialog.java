package com.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.scene.control.ButtonBar.ButtonData;

import com.minesweeper.model.question.QuestionDifficulty;

/**
 * Dialog for displaying question and options.
 * Uses Desert Theme styling.
 * 
 * Implements FR-UI-005: QuestionDialog component.
 */
public class QuestionDialog extends Dialog<Integer> {
    
    // Desert theme colors
    private static final String DESERT_BG = "#C49A6C";
    private static final String DESERT_DARK_TEXT = "#3D2914";
    private static final String DESERT_ACCENT = "#8B5A2B";
    
    /**
     * Constructor for QuestionDialog.
     * 
     * @param question The question text
     * @param options Array of 4 options
     * @param difficulty The difficulty level of the question
     */
    public QuestionDialog(String question, String[] options, QuestionDifficulty difficulty) {
        setTitle("Question Tile");
        setHeaderText("Answer Correctly to Reveal!");
        
        ButtonType submitButtonType = new ButtonType("Submit", ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().add(submitButtonType);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER_LEFT);
        
        // Difficulty badge with colored background (matching AdminDashboardView style)
        Label difficultyLabel = new Label(formatDifficultyName(difficulty));
        difficultyLabel.setStyle(
            "-fx-font-size: 12px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: black; " +
            "-fx-background-color: " + getDifficultyColor(difficulty) + "; " +
            "-fx-background-radius: 15; " +
            "-fx-padding: 4 12;"
        );
        
        Label questionLabel = new Label(question);
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + DESERT_DARK_TEXT + ";");
        
        VBox optionsBox = new VBox(10);
        ToggleGroup group = new ToggleGroup();
        
        for (int i = 0; i < options.length; i++) {
            RadioButton rb = new RadioButton(options[i]);
            rb.setWrapText(true);
            rb.setStyle("-fx-text-fill: " + DESERT_DARK_TEXT + ";");
            rb.setToggleGroup(group);
            rb.setUserData(i + 1); // 1-based index
            optionsBox.getChildren().add(rb);
        }
        
        content.getChildren().addAll(difficultyLabel, questionLabel, optionsBox);
        getDialogPane().setContent(content);
        
        // Apply Desert Theme
        getDialogPane().setStyle("-fx-background-color: " + DESERT_BG + ";");
        
        // Disable Submit button until an answer is selected
        javafx.scene.Node submitButton = getDialogPane().lookupButton(submitButtonType);
        submitButton.setDisable(true);
        
        // Enable Submit button when an option is selected
        group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            submitButton.setDisable(newValue == null);
        });
        
        // Prevent dialog from being closed without answering (ESC key and X button)
        setOnShowing(event -> {
            javafx.stage.Window window = getDialogPane().getScene().getWindow();
            window.setOnCloseRequest(closeEvent -> {
                // Always prevent closing - dialog can only be closed via Submit button
                closeEvent.consume(); // Prevent closing
            });
            
            // Block ESC key from closing the dialog
            getDialogPane().getScene().getWindow().addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, keyEvent -> {
                if (keyEvent.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    // Always block ESC - dialog can only be closed via Submit button
                    keyEvent.consume(); // Block ESC key
                }
            });
            
            // Remove focus from first radio button to prevent initial highlight
            javafx.application.Platform.runLater(() -> {
                questionLabel.requestFocus();
            });
            
            // Look up the header text and style it with desert theme
            javafx.scene.Node headerNode = getDialogPane().lookup(".header-panel");
            if (headerNode != null) {
                headerNode.setStyle("-fx-background-color: " + DESERT_BG + ";");
                javafx.scene.Node labelNode = headerNode.lookup(".label");
                if (labelNode != null) {
                    labelNode.setStyle("-fx-text-fill: " + DESERT_DARK_TEXT + "; -fx-font-weight: bold;");
                }
            }
        });
        
        // Fallback for header styling if needed
        if (getDialogPane().lookup(".header-panel .label") != null) {
            getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: " + DESERT_DARK_TEXT + ";");
        }
        
        // Result converter
        setResultConverter(dialogButton -> {
            if (dialogButton == submitButtonType) {
                if (group.getSelectedToggle() != null) {
                    return (Integer) group.getSelectedToggle().getUserData();
                }
            }
            return null;
        });
        
        // Fix for cropping - Set a preferred minimum width
        getDialogPane().setMinWidth(450);
    }
    
    /**
     * Format the difficulty name for display with proper capitalization.
     * 
     * @param difficulty The question difficulty
     * @return Formatted difficulty name (e.g., "Easy", "Intermediate", "Hard", "Expert")
     */
    private String formatDifficultyName(QuestionDifficulty difficulty) {
        String name = difficulty.name();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }
    
    /**
     * Get a color for the difficulty label based on the difficulty level.
     * 
     * @param difficulty The question difficulty
     * @return A hex color string
     */
    private String getDifficultyColor(QuestionDifficulty difficulty) {
        // Colors matching AdminDashboardView badge colors
        switch (difficulty) {
            case EASY:
                return "#4CAF50"; // Green
            case INTERMEDIATE:
                return "#FFC107"; // Yellow
            case HARD:
                return "#FF5252"; // Red
            case EXPERT:
                return "#E040FB"; // Purple
            default:
                return "#C49A6C"; // Desert fallback
        }
    }
}
