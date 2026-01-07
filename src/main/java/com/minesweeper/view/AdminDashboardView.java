package com.minesweeper.view;

import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionDifficulty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

/**
 * Main dashboard for Admin Question Management.
 * Implements the "Question Management Wizard" design.
 */
public class AdminDashboardView extends BorderPane {

    private final VBox questionsContainer;
    private final Label totalCountLabel;
    private final Label easyCountLabel;
    private final Label mediumCountLabel;
    private final Label hardCountLabel;
    private final Button saveButton;
    private final Label warningLabel; // Promoted to field
    private final Label mainTitle; // For unsaved changes indicator
    
    private static final String TITLE_BASE = "Admin: Question Management Wizard";
    
    private Consumer<Question> onDoubleClickHandler;
    private Consumer<Question> onEditHandler;
    private Consumer<Question> onDeleteHandler;
    private Runnable onAddHandler;
    private Runnable onSaveHandler;
    private Runnable onBackHandler;

    public AdminDashboardView() {
        setStyle("-fx-background-color: #1c2129;"); // Deep dark blue/grey
        setPadding(new Insets(20));

        // --- Header ---
        VBox headerBox = new VBox(10);
        
        HBox titleRow = new HBox();
        titleRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox titleText = new VBox(5);
        mainTitle = new Label(TITLE_BASE);
        mainTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        mainTitle.setTextFill(Color.web("#d65db1")); // Pinkish purplish per design
        
        Label subTitle = new Label("Manage your question bank for surprise and question tiles");
        subTitle.setTextFill(Color.web("#8b9bb4"));
        
        titleText.getChildren().addAll(mainTitle, subTitle);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button backBtn = new Button("← Back");
        styleButton(backBtn, false);
        backBtn.setOnAction(e -> {
            if (onBackHandler != null) onBackHandler.run();
        });
        
        titleRow.getChildren().addAll(titleText, spacer, backBtn);
        
        // Action Bar (Yellow Add Button)
        HBox actionBar = new HBox(20);
        actionBar.setPadding(new Insets(10, 0, 0, 0));
        
        Button addBtn = new Button("+ Add New Question");
        addBtn.setStyle(
            "-fx-background-color: #FFC107; -fx-text-fill: black; -fx-font-weight: bold; " +
            "-fx-background-radius: 5; -fx-padding: 8 20 8 20; -fx-cursor: hand;"
        );
        addBtn.setOnAction(e -> {
            if (onAddHandler != null) onAddHandler.run();
        });
        
        saveButton = new Button("Save Changes");
        saveButton.setStyle(
            "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; " +
            "-fx-background-radius: 5; -fx-padding: 8 20 8 20; -fx-cursor: hand;"
        );
        saveButton.setOnAction(e -> {
            if (onSaveHandler != null) onSaveHandler.run();
        });
        
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        
        actionBar.getChildren().addAll(addBtn, headerSpacer, saveButton);
        
        // Validation Warning Label - shown below action bar when bank is invalid
        warningLabel = new Label("ATTENTION: Requirements not met.");
        warningLabel.setTextFill(Color.web("#FF5252"));
        warningLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        warningLabel.setPadding(new Insets(5, 0, 0, 0));
        warningLabel.setVisible(false); // Managed by controller/update
        warningLabel.setManaged(false); // Don't take space when hidden
        warningLabel.setWrapText(true);
        
        headerBox.getChildren().addAll(titleRow, actionBar, warningLabel);
        setTop(headerBox);

        // --- Center List ---
        questionsContainer = new VBox(10);
        questionsContainer.setPadding(new Insets(10));
        questionsContainer.setStyle("-fx-background-color: #1c2129;");
        
        ScrollPane scrollPane = new ScrollPane(questionsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #1c2129; -fx-border-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        // Wrap scrollPane in a container with padding/border if needed
        VBox centerBox = new VBox(scrollPane);
        centerBox.setPadding(new Insets(20, 0, 20, 0));
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        VBox.setVgrow(centerBox, Priority.ALWAYS);
        
        setCenter(centerBox);

        // --- Footer Stats ---
        HBox footerBox = new HBox(15);
        footerBox.setAlignment(Pos.CENTER);
        footerBox.setPadding(new Insets(10));
        
        totalCountLabel = createStatBox("Total Questions", footerBox, null);
        easyCountLabel = createStatBox("Easy", footerBox, Constants.COLOR_EASY);
        mediumCountLabel = createStatBox("Medium", footerBox, Constants.COLOR_MEDIUM);
        hardCountLabel = createStatBox("Hard/Expert", footerBox, Constants.COLOR_HARD);
        
        setBottom(footerBox);
    }
    
    // --- Public methods for Controller ---
    
    public void setQuestions(ObservableList<Question> questions) {
        questionsContainer.getChildren().clear();
        for (Question q : questions) {
            questionsContainer.getChildren().add(createQuestionCard(q));
        }
    }
    
    public void updateStats(int total, int easy, int medium, int hard) {
        totalCountLabel.setText(String.valueOf(total));
        easyCountLabel.setText(String.valueOf(easy));
        mediumCountLabel.setText(String.valueOf(medium));
        hardCountLabel.setText(String.valueOf(hard));
    }
    
    public void setSaveEnabled(boolean enabled, String warningText) {
        saveButton.setDisable(!enabled);
        
        // Show/hide warning label with validation message
        if (warningLabel != null) {
            warningLabel.setVisible(!enabled);
            warningLabel.setManaged(!enabled); // Don't take space when hidden
            if (!enabled && warningText != null) {
                warningLabel.setText("⚠ Cannot Save: " + warningText);
            }
        }

        // Style save button based on validity
        if (enabled) {
            saveButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 8 20 8 20; -fx-cursor: hand;");
            saveButton.setTooltip(null);
        } else {
            saveButton.setStyle("-fx-background-color: #555555; -fx-text-fill: #aaaaaa; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 8 20 8 20;");
            if (warningText != null) {
                saveButton.setTooltip(new Tooltip("Cannot save: " + warningText));
            }
        }
    }
    
    public void setOnAdd(Runnable handler) { this.onAddHandler = handler; }
    public void setOnSave(Runnable handler) { this.onSaveHandler = handler; }
    public void setOnBack(Runnable handler) { this.onBackHandler = handler; }
    public void setOnEdit(Consumer<Question> handler) { this.onEditHandler = handler; }
    public void setOnDelete(Consumer<Question> handler) { this.onDeleteHandler = handler; }
    
    /**
     * Set visual indicator for unsaved changes.
     * Shows asterisk (*) in title when there are pending changes.
     * 
     * @param hasChanges true if there are unsaved changes
     */
    public void setUnsavedChanges(boolean hasChanges) {
        if (hasChanges) {
            mainTitle.setText(TITLE_BASE + " *");
            mainTitle.setTextFill(Color.web("#FFC107")); // Yellow to indicate unsaved
        } else {
            mainTitle.setText(TITLE_BASE);
            mainTitle.setTextFill(Color.web("#d65db1")); // Original color
        }
    }
    
    // --- Helpers ---
    
    private Node createQuestionCard(Question q) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #242B36; -fx-background-radius: 5; -fx-border-color: #3C3C3C; -fx-border-radius: 5;");
        
        // Difficulty Badge
        Label diffBadge = new Label(q.difficulty().toString());
        diffBadge.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        diffBadge.setPadding(new Insets(4, 10, 4, 10));
        diffBadge.setTextFill(Color.BLACK);
        
        String badgeColor = "#4CAF50"; // Green default (Easy)
        switch(q.difficulty()) {
            case EASY: badgeColor = "#4CAF50"; break;
            case INTERMEDIATE: badgeColor = "#FFC107"; break; // Yellow
            case HARD: badgeColor = "#FF5252"; break; // Red
            case EXPERT: badgeColor = "#E040FB"; break; // Purple
        }
        diffBadge.setStyle("-fx-background-color: " + badgeColor + "; -fx-background-radius: 15;");
        diffBadge.setMinWidth(70);
        diffBadge.setAlignment(Pos.CENTER);
        
        // Content
        VBox content = new VBox(5);
        Label idLabel = new Label("ID: " + q.id());
        idLabel.setTextFill(Color.web("#606060"));
        idLabel.setFont(Font.font(10));
        
        Label promptLabel = new Label(q.prompt());
        promptLabel.setTextFill(Color.WHITE);
        promptLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        promptLabel.setWrapText(true);
        
        Label answerLabel = new Label("Answer: " + q.getOption(q.correctIndex()));
        answerLabel.setTextFill(Color.web("#4FC3F7")); // Highlighting answer
        answerLabel.setFont(Font.font(12));
        
        content.getChildren().addAll(idLabel, promptLabel, answerLabel);
        HBox.setHgrow(content, Priority.ALWAYS);
        
        // Actions
        Button editBtn = new Button("✎"); // Pencil
        styleActionButton(editBtn, "#2196F3");
        editBtn.setOnAction(e -> { if(onEditHandler != null) onEditHandler.accept(q); });
        
        Button delBtn = new Button("🗑"); // Trash
        styleActionButton(delBtn, "#F44336");
        delBtn.setOnAction(e -> { if(onDeleteHandler != null) onDeleteHandler.accept(q); });
        
        card.getChildren().addAll(diffBadge, content, editBtn, delBtn);
        return card;
    }
    
    private void styleButton(Button btn, boolean primary) {
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: white; -fx-border-color: #646464; -fx-cursor: hand;"
        );
    }
    
    private void styleActionButton(Button btn, String color) {
        btn.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: " + color + "; -fx-border-color: " + color + "; -fx-border-radius: 5; -fx-cursor: hand;"
        );
        btn.setPrefSize(35, 35);
    }
    
    private Label createStatBox(String title, Pane parent, String colorCode) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10));
        box.setPrefWidth(120);
        box.setStyle("-fx-background-color: #242B36; -fx-background-radius: 5; -fx-border-color: #3C3C3C;");
        
        Label valLabel = new Label("0");
        valLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        valLabel.setTextFill(colorCode != null ? Color.web(colorCode) : Color.web("#FFC107")); 
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font(10));
        titleLabel.setTextFill(Color.WHITE);
        
        box.getChildren().addAll(valLabel, titleLabel);
        parent.getChildren().add(box);
        
        return valLabel;
    }
    
    // Internal constants helper class if implementation doesn't have access to Constants
    private static class Constants {
        static final String COLOR_EASY = "#4CAF50";
        static final String COLOR_MEDIUM = "#FFC107";
        static final String COLOR_HARD = "#FF5252";
    }
}
