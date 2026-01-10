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

/**
 * Dialog for displaying question and options.
 * 
 * Implements FR-UI-005: QuestionDialog component.
 */
public class QuestionDialog extends Dialog<Integer> {
    
    /**
     * Constructor for QuestionDialog.
     * 
     * @param question The question text
     * @param options Array of 4 options
     */
    public QuestionDialog(String question, String[] options) {
        setTitle("Question Tile");
        setHeaderText("Answer Correctly to Reveal!");
        
        ButtonType submitButtonType = new ButtonType("Submit", ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().add(submitButtonType);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.CENTER_LEFT);
        
        Label questionLabel = new Label(question);
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: black;");
        
        VBox optionsBox = new VBox(10);
        ToggleGroup group = new ToggleGroup();
        
        for (int i = 0; i < options.length; i++) {
            RadioButton rb = new RadioButton(options[i]);
            rb.setWrapText(true);
            rb.setStyle("-fx-text-fill: black;"); // Dark text on white background
            rb.setToggleGroup(group);
            rb.setUserData(i + 1); // 1-based index
            optionsBox.getChildren().add(rb);
        }
        
        content.getChildren().addAll(questionLabel, optionsBox);
        getDialogPane().setContent(content);
        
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
                // Only allow closing if an answer is selected
                if (group.getSelectedToggle() == null) {
                    closeEvent.consume(); // Prevent closing
                }
            });
            
            // Block ESC key from closing the dialog
            getDialogPane().getScene().getWindow().addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, keyEvent -> {
                if (keyEvent.getCode() == javafx.scene.input.KeyCode.ESCAPE) {
                    if (group.getSelectedToggle() == null) {
                        keyEvent.consume(); // Block ESC if no answer selected
                    }
                }
            });
            
            // Remove focus from first radio button to prevent initial highlight
            javafx.application.Platform.runLater(() -> {
                questionLabel.requestFocus();
            });
        });
        
        // The content area is white, so header should be dark
        if (getDialogPane().lookup(".header-panel .label") != null) {
            getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: black;");
        }
        
        // Fix for cropping - Set a preferred minimum width
        getDialogPane().setMinWidth(600);
        getDialogPane().getScene().getWindow().sizeToScene();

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
        getDialogPane().setMinWidth(400);
        getDialogPane().getScene().getWindow().sizeToScene();
    }
}
