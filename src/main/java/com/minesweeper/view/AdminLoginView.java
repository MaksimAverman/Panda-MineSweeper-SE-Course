package com.minesweeper.view;

import com.minesweeper.utils.Constants;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * Dialog for Admin Login.
 * Simple username/password check.
 * Uses Desert Theme styling.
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
        // Desert theme - warm sandy background
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #D4A574, #C49A6C);");
        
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
        usernameField.setStyle("-fx-background-color: #FFF8E7; -fx-text-fill: #3D2914; -fx-border-color: #8B5A2B; -fx-border-radius: 3;");
        
        Label passLabel = new Label("Password:");
        passLabel.setStyle("-fx-text-fill: #3D2914; -fx-font-weight: bold;");
        passwordField = new PasswordField();
        passwordField.setStyle("-fx-background-color: #FFF8E7; -fx-text-fill: #3D2914; -fx-border-color: #8B5A2B; -fx-border-radius: 3;");
        
        grid.add(userLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        
        // Image Buttons
        Button loginButton = createImageButton("/buttons/login.png", 50);
        Button cancelButton = createImageButton("/buttons/Back.png", 50);
        
        // Login handler - used by both button and Enter key
        Runnable handleLogin = () -> {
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
                 // Desert theme for alert
                 alert.getDialogPane().setStyle("-fx-background-color: #C49A6C;");
                 if (alert.getDialogPane().lookup(".content.label") != null) {
                     alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: #3D2914;");
                 }
                 alert.showAndWait();
            }
        };
        
        loginButton.setOnAction(e -> handleLogin.run());
        
        // Allow Enter key to trigger login from either field
        usernameField.setOnAction(e -> handleLogin.run());
        passwordField.setOnAction(e -> handleLogin.run());
        
        cancelButton.setOnAction(e -> {
             close();
             onLoginResult.accept(false);
        });
        
        HBox buttons = new HBox(15, cancelButton, loginButton);
        buttons.setAlignment(Pos.CENTER);
        
        root.getChildren().addAll(titleLabel, betaLabel, grid, buttons);
        
        Scene scene = new Scene(root, 400, 320);
        setScene(scene);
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
            String fallbackText = imagePath.contains("login") ? "Login" : "Back";
            button.setText(fallbackText);
            button.setStyle("-fx-background-color: #8B5A2B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        }
        
        // Hover effects
        button.setOnMouseEntered(e -> button.setOpacity(0.8));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
        button.setOnMousePressed(e -> { button.setScaleX(0.95); button.setScaleY(0.95); });
        button.setOnMouseReleased(e -> { button.setScaleX(1.0); button.setScaleY(1.0); });
        
        return button;
    }
}
