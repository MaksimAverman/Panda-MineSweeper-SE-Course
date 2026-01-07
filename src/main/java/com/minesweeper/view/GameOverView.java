package com.minesweeper.view;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

/**
 * GameOverView displays the victory or loss screen as an overlay.
 * Features a trophy icon, score display, and navigation buttons.
 */
public class GameOverView extends VBox {

    public GameOverView(boolean isWin, int score, String highScoreMessage, Runnable onPlayAgain, Runnable onMenu) {
        // Overlay Layout
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);"); // Semi-transparent dark background
        
        // Card
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setMaxWidth(400);
        card.setPadding(new javafx.geometry.Insets(40));
        card.getStyleClass().add("setup-card"); // Reuse card style
        
        // Icon
        ImageView iconView = new ImageView();
        try {
            if (isWin) {
                iconView.setImage(new Image(getClass().getResourceAsStream("/trophy.png")));
                iconView.setFitHeight(120);
            } else {
                // For loss, maybe a skull or broken heart? 
                // Using generic mine or just text for now if no specific asset.
                // Re-using trophy but grayscale or just text? 
                // Let's use a nice text label instead of missing image for loss.
            }
        } catch (Exception e) {
            // fast fail safe
        }
        iconView.setPreserveRatio(true);
        
        // Title
        Label titleLabel = new Label(isWin ? "Victory!" : "Game Over");
        titleLabel.getStyleClass().add("title-label");
        titleLabel.setStyle(titleLabel.getStyle() + (isWin ? "-fx-text-fill: #f1c40f;" : "-fx-text-fill: #e74c3c;"));
        
        // Message
        Label msgLabel = new Label(isWin ? "Congratulations! Board Cleared!" : "Better luck next time!");
        msgLabel.getStyleClass().add("text-content");
        msgLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;"); // White text on dark background
        
        // Score Box
        VBox scoreBox = new VBox(5);
        scoreBox.setAlignment(Pos.CENTER);
        scoreBox.setStyle("-fx-background-color: #34495e; -fx-padding: 15; -fx-background-radius: 10;");
        
        Label scoreTitle = new Label("Final Score");
        scoreTitle.setStyle("-fx-text-fill: white; -fx-font-size: 12px;"); // Changed from gray to white
        
        Label scoreValue = new Label(String.valueOf(score));
        scoreValue.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold;");
        
        scoreBox.getChildren().addAll(scoreTitle, scoreValue);
        
        // Buttons
        Button playAgainBtn = new Button("Play Again");
        playAgainBtn.getStyleClass().add("action-button");
        playAgainBtn.setPrefWidth(200);
        playAgainBtn.setOnAction(e -> onPlayAgain.run());
        
        Button menuBtn = new Button("Main Menu"); // styleClass menu-button might be too big
        menuBtn.getStyleClass().add("secondary-button");
        menuBtn.setPrefWidth(200);
        menuBtn.setOnAction(e -> onMenu.run());
        
        // Assemble Card
        card.getChildren().add(titleLabel);
        if (isWin && iconView.getImage() != null) card.getChildren().add(iconView);
        card.getChildren().addAll(msgLabel, scoreBox, playAgainBtn, menuBtn);
        
        getChildren().add(card);
    }
}
