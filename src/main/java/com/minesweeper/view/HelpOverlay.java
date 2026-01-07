package com.minesweeper.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

/**
 * HelpOverlay displays game instructions and controls over the game board.
 * Refined to be compact, scrollable, and contain detailed rules.
 */
public class HelpOverlay extends StackPane {

    public HelpOverlay(Runnable onClose) {
        // Overlay Background (Semi-transparent)
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");
        setAlignment(Pos.CENTER);

        // Main Card (Square shape, compact)
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_LEFT);
        card.setMaxWidth(600);
        card.setMaxHeight(600);
        card.getStyleClass().add("setup-card");
        // Remove padding from card to let ScrollPane fill it, or keep padding and put ScrollPane inside.
        // The setup-card has padding 30. Let's maximize space for content.
        card.setPadding(new Insets(20));

        // Header
        Label titleLabel = new Label("Game Rules & Instructions");
        titleLabel.getStyleClass().add("title-label");
        titleLabel.setStyle("-fx-font-size: 24px;"); // Slightly smaller for compact view
        HBox titleBox = new HBox(titleLabel);
        titleBox.setAlignment(Pos.CENTER);
        titleBox.setPadding(new Insets(0, 0, 10, 0));

        // Scrollable Content
        VBox contentBox = new VBox(15);
        contentBox.setPadding(new Insets(0, 10, 0, 0)); // Right padding for scrollbar space
        
        contentBox.getChildren().addAll(
            // Goal
            createSection("Goal", 
                "Clear the board by revealing all non-mine tiles. Avoid mines! " +
                "You share Points and Lives (Hearts) with your partner (Co-Op)."
            ),
            
            // Squares & Scoring
            createSectionHeader("Square Types & Points"),
            createCompactRow("Number Tile", "Reveal: +1 Point | Flag: -3 Points"),
            createCompactRow("Empty Tile", "Reveal: +1 Point | Flag: -3 Points"),
            createCompactRow("Mine Tile", "Reveal: -1 Life | Flag: +1 Point"),
            
            // Special Tiles
            createSectionHeader("Special Tiles"),
            createNote("Activation possible once after exposure. Costs points."),
            createCompactRow("Surprise Tile", "Cost: 5/8/12 pts (Easy/Med/Hard)"),
            createCompactRow("Effect", "50% Good (Points+Life) / 50% Bad (Loss)"),
            createCompactRow("Question Tile", "Cost: 5/8/12 pts"),
            createCompactRow("Effect", "Answer for Points/Life. Wrong = Penalty."),
            
            // General Rules
            createSectionHeader("Important Rules"),
            createBullet("Max 10 Lives. Excess hearts convert to points."),
            createBullet("Turn ends after one action."),
            createBullet("Game Over if all mines found OR 0 Lives."),
            
            // Controls
            createSectionHeader("Controls"),
            createCompactRow("Left Click", "Reveal Tile"),
            createCompactRow("Right Click", "Flag Tile / Defuse Mine")
        );

        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.getStyleClass().add("edge-to-edge"); // Helper if exists, else just works

        // Close Button Area
        Button closeButton = new Button("Close");
        closeButton.getStyleClass().add("secondary-button"); // Grey
        closeButton.setOnAction(e -> onClose.run());
        
        HBox buttonBox = new HBox(closeButton);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(15, 0, 0, 0));

        // Assemble
        card.getChildren().addAll(titleBox, scrollPane, buttonBox);
        
        getChildren().add(card);
    }

    private VBox createSection(String header, String body) {
        VBox box = new VBox(5);
        box.getChildren().add(createSectionHeader(header));
        Label bodyLabel = new Label(body);
        bodyLabel.getStyleClass().add("text-content");
        bodyLabel.setStyle("-fx-text-fill: white;"); // White text on dark background
        bodyLabel.setWrapText(true);
        box.getChildren().add(bodyLabel);
        return box;
    }

    private Label createSectionHeader(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-header");
        label.setStyle("-fx-font-size: 18px; -fx-text-fill: #f1c40f; -fx-font-weight: bold; -fx-padding: 5 0 0 0;"); 
        return label;
    }

    private HBox createCompactRow(String title, String value) {
        Label t = new Label(title + ": ");
        t.getStyleClass().add("text-content");
        t.setStyle("-fx-font-weight: bold; -fx-text-fill: white;"); // Changed from gray to white
        t.setMinWidth(100); 

        Label v = new Label(value);
        v.getStyleClass().add("text-content");
        v.setStyle("-fx-text-fill: white;"); // White text on dark background
        v.setWrapText(true);
        
        return new HBox(t, v);
    }
    
    private Label createNote(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("text-content");
        label.setStyle("-fx-font-style: italic; -fx-font-size: 12px; -fx-text-fill: white;"); // Changed from gray to white
        return label;
    }
    
    private Label createBullet(String text) {
        Label label = new Label("• " + text);
        label.getStyleClass().add("text-content");
        label.setStyle("-fx-text-fill: white;"); // White text on dark background
        return label;
    }
}
