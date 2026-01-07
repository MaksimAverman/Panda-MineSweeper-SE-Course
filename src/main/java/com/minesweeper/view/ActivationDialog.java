package com.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import java.util.Optional;

/**
 * Dialog to confirming tile activation and showing cost.
 * 
 * Implements FR-UI-006: ActivationDialog component.
 */
public class ActivationDialog {
    
    /**
     * Show activation confirmation dialog.
     * 
     * @param title Dialog title
     * @param description Description of the tile/action
     * @param cost Cost to activate
     * @return true if confirmed, false if cancelled
     */
    public static boolean show(String title, String description, int cost) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText("Activate " + title + "?");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.setAlignment(Pos.CENTER_LEFT);
        
        Label descLabel = new Label(description);
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: white;"); // White text on dark background
        
        Label costLabel = new Label("Cost: " + cost + " Points");
        costLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        
        content.getChildren().addAll(descLabel, costLabel);
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
        }
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    /**
     * Show insufficient points warning.
     * Implements FR-UI-010: Insufficient points notification.
     * 
     * @param cost Cost required
     * @param currentScore Current points
     */
    public static void showInsufficientPoints(int cost, int currentScore) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Insufficient Points");
        alert.setHeaderText("Cannot Activate Tile");
        alert.setContentText(String.format("This action requires %d points.\nYou only have %d points.", cost, currentScore));
        alert.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        }
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
        }
        alert.showAndWait();
    }
}
