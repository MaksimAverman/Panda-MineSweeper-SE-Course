package com.minesweeper.view;

import com.minesweeper.utils.Constants;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * Dialog for Admin Login.
 * Simple username/password check.
 */
public class AdminLoginView extends Stage {

    private final PasswordField passwordField;
    private final TextField usernameField;
    
    public AdminLoginView(Stage owner, Consumer<Boolean> onLoginResult) {
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle("Admin Login");
        setResizable(false);
        
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #242B36;"); // Match dark theme
        
        Label titleLabel = new Label("Admin Verification");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label betaLabel = new Label("Manage questions for the game");
        betaLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #4CAF50; -fx-font-style: italic;");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        
        Label userLabel = new Label("Username:");
        userLabel.setStyle("-fx-text-fill: white;");
        usernameField = new TextField();
        
        Label passLabel = new Label("Password:");
        passLabel.setStyle("-fx-text-fill: white;");
        passwordField = new PasswordField();
        
        grid.add(userLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        
        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setStyle(
            "-fx-background-color: #FFC107; -fx-text-fill: black; -fx-font-weight: bold; -fx-cursor: hand;"
        );
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setCancelButton(true);
        cancelButton.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: #646464; -fx-cursor: hand;"
        );
        
        loginButton.setOnAction(e -> {
            boolean success = Constants.ADMIN_USERNAME.equals(usernameField.getText()) 
                && Constants.ADMIN_PASSWORD.equals(passwordField.getText());
            if (success) {
                close();
                onLoginResult.accept(true);
            } else {
                 Alert alert = new Alert(Alert.AlertType.ERROR);
                 alert.setTitle("Login Failed");
                 alert.setHeaderText(null);
                 alert.setContentText("Invalid credentials.");
                 alert.getDialogPane().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: white;");
                 if (alert.getDialogPane().lookup(".content.label") != null) {
                     alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
                 }
                 alert.showAndWait();
            }
        });
        
        cancelButton.setOnAction(e -> {
             close();
             onLoginResult.accept(false);
        });
        
        javafx.scene.layout.HBox buttons = new javafx.scene.layout.HBox(10, cancelButton, loginButton);
        buttons.setAlignment(Pos.CENTER);
        
        root.getChildren().addAll(titleLabel, betaLabel, grid, buttons);
        
        Scene scene = new Scene(root, 400, 300); // Slightly larger for text
        setScene(scene);
    }
}
