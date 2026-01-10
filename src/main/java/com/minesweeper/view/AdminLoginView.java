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
        root.setStyle("-fx-background-color: #C49A6C;"); // Desert brown theme
        
        Label titleLabel = new Label("Admin Verification");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #3D2914;");

        Label betaLabel = new Label("Manage questions for the game");
        betaLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #5D4E37; -fx-font-style: italic;");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        
        Label userLabel = new Label("Username:");
        userLabel.setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold;");
        usernameField = new TextField();
        usernameField.setStyle("-fx-background-color: #FFF8E7; -fx-text-fill: #3D2914;");
        
        Label passLabel = new Label("Password:");
        passLabel.setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold;");
        passwordField = new PasswordField();
        passwordField.setStyle("-fx-background-color: #FFF8E7; -fx-text-fill: #3D2914;");
        
        grid.add(userLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        
        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);
        loginButton.setStyle(
            "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;"
        );
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setCancelButton(true);
        cancelButton.setStyle(
            "-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-border-radius: 5; -fx-background-radius: 5; -fx-cursor: hand;"
        );
        
        loginButton.setOnAction(e -> {
            boolean success = Constants.ADMIN_USERNAME.equals(usernameField.getText()) 
                && Constants.ADMIN_PASSWORD.equals(passwordField.getText());
            if (success) {
                onLoginResult.accept(true);
                close();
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
