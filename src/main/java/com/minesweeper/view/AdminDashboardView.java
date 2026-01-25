package com.minesweeper.view;

import com.minesweeper.model.question.Question;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Main dashboard for Admin Question Management.
 * Implements the "Question Management Wizard" design.
 */
public class AdminDashboardView extends StackPane {

    private final BorderPane contentRoot;
    private final VBox questionsContainer;
    private final Label totalCountLabel;
    private final Label easyCountLabel;
    private final Label mediumCountLabel;
    private final Label hardCountLabel;
    private final Label expertCountLabel;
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
    
    // Filter components
    private ObservableList<Question> allQuestions;
    private ComboBox<String> difficultyFilter;
    private TextField questionSearchField;
    private TextField answerSearchField;
    private Runnable onResetHandler;
    

    public AdminDashboardView() {
        setStyle("-fx-background-color: #C49A6C;"); // Desert brown theme
        contentRoot = new BorderPane();
        contentRoot.setStyle("-fx-background-color: #C49A6C;");
        contentRoot.setPadding(new Insets(20));

        // --- Header ---
        VBox headerBox = new VBox(10);
        
        StackPane headerStack = new StackPane();
        headerStack.setPadding(new Insets(0, 0, 10, 0));
        
        // Banner image - Large and Centered
        ImageView titleBanner = null;
        try {
            Image bannerImg = new Image(getClass().getResourceAsStream("/buttons/admin_dashboard.png"));
            titleBanner = new ImageView(bannerImg);
            titleBanner.setPreserveRatio(true);
            titleBanner.setFitHeight(120); // Made larger as requested
        } catch (Exception e) {
            System.err.println("Could not load admin banner: " + e.getMessage());
        }
        
        // Keep mainTitle for unsaved changes indicator (fallback)
        mainTitle = new Label(TITLE_BASE);
        mainTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        mainTitle.setTextFill(Color.web("#3D2914"));
        mainTitle.setVisible(false);
        
        // Image back button
        Button backBtn = new Button();
        backBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
        try {
            Image backImg = new Image(getClass().getResourceAsStream("/buttons/Back.png"));
            ImageView backIv = new ImageView(backImg);
            backIv.setPreserveRatio(true);
            backIv.setFitHeight(45); // Slightly larger
            backBtn.setGraphic(backIv);
        } catch (Exception e) {
            backBtn.setText("← Back");
            backBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        }
        backBtn.setOnMouseEntered(e -> backBtn.setOpacity(0.8));
        backBtn.setOnMouseExited(e -> backBtn.setOpacity(1.0));
        backBtn.setOnAction(e -> {
            if (onBackHandler != null) onBackHandler.run();
        });
        
        // Assemble text/banner in center
        if (titleBanner != null) {
            headerStack.getChildren().add(titleBanner);
            StackPane.setAlignment(titleBanner, Pos.CENTER);
        } else {
            headerStack.getChildren().add(mainTitle);
            StackPane.setAlignment(mainTitle, Pos.CENTER);
        }
        
        // Back button on the right
        headerStack.getChildren().add(backBtn);
        StackPane.setAlignment(backBtn, Pos.CENTER_RIGHT);
        
        // Action Bar
        HBox actionBar = new HBox(20);
        actionBar.setPadding(new Insets(10, 0, 0, 0));
        
        // Image add button
        Button addBtn = new Button();
        addBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
        try {
            Image addImg = new Image(getClass().getResourceAsStream("/buttons/Add_Question.png"));
            ImageView addIv = new ImageView(addImg);
            addIv.setPreserveRatio(true);
            addIv.setFitHeight(45);
            addBtn.setGraphic(addIv);
        } catch (Exception e) {
            addBtn.setText("+ Add New Question");
            addBtn.setStyle(
                "-fx-background-color: #FFC107; -fx-text-fill: black; -fx-font-weight: bold; " +
                "-fx-background-radius: 5; -fx-padding: 8 20 8 20; -fx-cursor: hand;"
            );
        }
        addBtn.setOnMouseEntered(e -> addBtn.setOpacity(0.8));
        addBtn.setOnMouseExited(e -> addBtn.setOpacity(1.0));
        addBtn.setOnAction(e -> {
            if (onAddHandler != null) onAddHandler.run();
        });
        
        // Image save button
        saveButton = new Button();
        saveButton.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
        try {
            Image saveImg = new Image(getClass().getResourceAsStream("/buttons/save.png"));
            ImageView saveIv = new ImageView(saveImg);
            saveIv.setPreserveRatio(true);
            saveIv.setFitHeight(45);
            saveButton.setGraphic(saveIv);
        } catch (Exception e) {
            saveButton.setText("Save Changes");
            saveButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        }
        saveButton.setOnMouseEntered(e -> saveButton.setOpacity(0.8));
        saveButton.setOnMouseExited(e -> saveButton.setOpacity(1.0));
        saveButton.setOnAction(e -> {
            if (onSaveHandler != null) onSaveHandler.run();
        });
        
        Region headerSpacerActionBar = new Region();
        HBox.setHgrow(headerSpacerActionBar, Priority.ALWAYS);
        
        actionBar.getChildren().addAll(addBtn, headerSpacerActionBar, saveButton);
        
        // Validation Warning Label - shown below action bar when bank is invalid
        warningLabel = new Label("ATTENTION: Requirements not met.");
        warningLabel.setTextFill(Color.WHITE);
        warningLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        warningLabel.setPadding(new Insets(10, 15, 10, 15));
        warningLabel.setStyle(
            "-fx-background-color: #C62828; " +  // Dark red background
            "-fx-background-radius: 6; " +
            "-fx-border-color: #B71C1C; " +       // Even darker red border
            "-fx-border-width: 2; " +
            "-fx-border-radius: 6;"
        );
        warningLabel.setVisible(false); // Managed by controller/update
        warningLabel.setManaged(false); // Don't take space when hidden
        warningLabel.setWrapText(true);
        warningLabel.setMaxWidth(Double.MAX_VALUE); // Allow full width
        
        // Filter Panel
        HBox filterPanel = createFilterPanel();
        
        headerBox.getChildren().addAll(headerStack, actionBar, warningLabel, filterPanel);
        contentRoot.setTop(headerBox);

        // --- Center List ---
        questionsContainer = new VBox(10);
        questionsContainer.setPadding(new Insets(10));
        questionsContainer.setStyle("-fx-background-color: #D4A574;"); // Lighter desert
        
        ScrollPane scrollPane = new ScrollPane(questionsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #D4A574; -fx-border-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        // Wrap scrollPane in a container with padding/border if needed
        VBox centerBox = new VBox(scrollPane);
        centerBox.setPadding(new Insets(20, 0, 20, 0));
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        VBox.setVgrow(centerBox, Priority.ALWAYS);
        
        contentRoot.setCenter(centerBox);

        // --- Footer Stats ---
        BorderPane footerPane = new BorderPane();
        footerPane.setPadding(new Insets(10));
        
        // Stats in Center
        HBox statsBox = new HBox(15);
        statsBox.setAlignment(Pos.CENTER);
        
        totalCountLabel = createStatBox("Total Questions", statsBox, Constants.COLOR_TOTAL);
        easyCountLabel = createStatBox("Easy", statsBox, Constants.COLOR_EASY);
        mediumCountLabel = createStatBox("Medium", statsBox, Constants.COLOR_MEDIUM);
        hardCountLabel = createStatBox("Hard", statsBox, Constants.COLOR_HARD);
        expertCountLabel = createStatBox("Expert", statsBox, Constants.COLOR_EXPERT);
        
        // Box is added to parent inside createStatBox
        footerPane.setCenter(statsBox);
        
        // Reset Button on Left
        Button resetBtn = new Button();
        try {
            Image resetImg = new Image(getClass().getResourceAsStream("/buttons/reset_to_default.png"));
            ImageView resetView = new ImageView(resetImg);
            resetView.setPreserveRatio(true);
            resetView.setFitHeight(50); 
            resetBtn.setGraphic(resetView);
            resetBtn.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 0;");
            
            // Hover effects
            resetBtn.setOnMouseEntered(e -> resetBtn.setOpacity(0.8));
            resetBtn.setOnMouseExited(e -> resetBtn.setOpacity(1.0));
        } catch (Exception e) {
            // Fallback
            resetBtn.setText("Reset to Defaults");
            resetBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5;");
        }
        
        resetBtn.setTooltip(new Tooltip("Delete custom edits and restore original questions"));
        resetBtn.setOnAction(e -> {
            if (onResetHandler != null) onResetHandler.run();
        });
        
        // Add some margin to separate from edge
        BorderPane.setMargin(resetBtn, new Insets(0, 20, 0, 0));
        BorderPane.setAlignment(resetBtn, Pos.CENTER_LEFT);
        
        footerPane.setLeft(resetBtn);
        
        // Dummy spacer on right to balance center alignment (optional, but helps visual centering)
        Region rightSpacer = new Region();
        rightSpacer.setPrefWidth(100); // Approximate width of reset button
        footerPane.setRight(rightSpacer);
        
        contentRoot.setBottom(footerPane);

        StackPane baseRoot = new StackPane();
        baseRoot.setPrefSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        baseRoot.setMinSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        baseRoot.setMaxSize(ScaledViewContainer.BASE_WIDTH, ScaledViewContainer.BASE_HEIGHT);
        baseRoot.getChildren().add(contentRoot);

        ScaledViewContainer scaledContainer = new ScaledViewContainer(baseRoot);
        scaledContainer.setMinSize(0, 0);
        scaledContainer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        getChildren().add(scaledContainer);
    }
    
    // --- Public methods for Controller ---
    
    public void setQuestions(ObservableList<Question> questions) {
        this.allQuestions = questions;
        filterQuestions(); // Apply current filter (or show all if no filter)
    }
    
    public void updateStats(int total, int easy, int medium, int hard, int expert) {
        totalCountLabel.setText(String.valueOf(total));
        easyCountLabel.setText(String.valueOf(easy));
        mediumCountLabel.setText(String.valueOf(medium));
        hardCountLabel.setText(String.valueOf(hard));
        expertCountLabel.setText(String.valueOf(expert));
    }
    
    public void setSaveEnabled(boolean enabled, String warningText) {
        saveButton.setDisable(!enabled);
        
        // Show/hide warning label with validation message
        if (warningLabel != null) {
            warningLabel.setVisible(!enabled);
            warningLabel.setManaged(!enabled); // Don't take space when hidden
            if (!enabled && warningText != null) {
                warningLabel.setText("⚠ Cannot Save:\n" + warningText);
            }
        }

        // Style save button based on validity
        if (saveButton.getGraphic() != null) {
            // Image button mode - keep transparent background, adjust opacity
            saveButton.setStyle("-fx-background-color: transparent; -fx-cursor: " + (enabled ? "hand" : "default") + "; -fx-padding: 0;");
            saveButton.setOpacity(enabled ? 1.0 : 0.5);
            
            if (enabled) {
                saveButton.setTooltip(null);
            } else if (warningText != null) {
                saveButton.setTooltip(new Tooltip("Cannot save: " + warningText));
            }
        } else {
            // Text button mode (fallback)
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
    }
    
    public void setOnAdd(Runnable handler) { this.onAddHandler = handler; }
    public void setOnSave(Runnable handler) { this.onSaveHandler = handler; }
    public void setOnBack(Runnable handler) { this.onBackHandler = handler; }
    public void setOnReset(Runnable handler) { this.onResetHandler = handler; }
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
            mainTitle.setTextFill(Color.web("#3D2914")); // Original color
        }
    }
    
    // --- Filter Methods ---
    
    /**
     * Create the filter panel with difficulty dropdown, question search, answer search, and clear button.
     */
    private HBox createFilterPanel() {
        HBox filterPanel = new HBox(10);
        filterPanel.setAlignment(Pos.CENTER_LEFT);
        filterPanel.setPadding(new Insets(10, 0, 10, 0));
        
        // Difficulty filter label
        Label diffLabel = new Label("Difficulty:");
        diffLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        diffLabel.setTextFill(Color.web("#3D2914"));
        
        // Difficulty filter combo box
        difficultyFilter = new ComboBox<>();
        difficultyFilter.getItems().addAll(
            "All Difficulties",
            "Easy",
            "Intermediate",
            "Hard",
            "Expert"
        );
        difficultyFilter.setValue("All Difficulties");
        difficultyFilter.setStyle(
            "-fx-background-color: #FFF8E7; " +
            "-fx-border-color: #C9A86C; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-font-size: 12px;"
        );
        difficultyFilter.setOnAction(e -> filterQuestions());
        
        // Question search label
        Label questionLabel = new Label("Question:");
        questionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        questionLabel.setTextFill(Color.web("#3D2914"));
        
        // Question search text field
        questionSearchField = new TextField();
        questionSearchField.setPromptText("Search question...");
        questionSearchField.setPrefWidth(150);
        questionSearchField.setStyle(
            "-fx-background-color: #FFF8E7; " +
            "-fx-border-color: #C9A86C; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-font-size: 12px;"
        );
        questionSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterQuestions());
        
        // Answer search label
        Label answerLabel = new Label("Answer:");
        answerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        answerLabel.setTextFill(Color.web("#3D2914"));
        
        // Answer search text field
        answerSearchField = new TextField();
        answerSearchField.setPromptText("Search answers...");
        answerSearchField.setPrefWidth(150);
        answerSearchField.setStyle(
            "-fx-background-color: #FFF8E7; " +
            "-fx-border-color: #C9A86C; " +
            "-fx-border-width: 2; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-font-size: 12px;"
        );
        answerSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterQuestions());
        
        // Clear button
        Button clearButton = new Button("Clear");
        clearButton.setStyle(
            "-fx-background-color: #C9A86C; " +
            "-fx-text-fill: #3D2914; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 12px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 5 15;"
        );
        clearButton.setOnMouseEntered(e -> clearButton.setStyle(
            "-fx-background-color: #D4B896; " +
            "-fx-text-fill: #3D2914; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 12px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 5 15;"
        ));
        clearButton.setOnMouseExited(e -> clearButton.setStyle(
            "-fx-background-color: #C9A86C; " +
            "-fx-text-fill: #3D2914; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 12px; " +
            "-fx-border-radius: 5; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand; " +
            "-fx-padding: 5 15;"
        ));
        clearButton.setOnAction(e -> {
            difficultyFilter.setValue("All Difficulties");
            questionSearchField.clear();
            answerSearchField.clear();
            filterQuestions();
        });
        
        filterPanel.getChildren().addAll(
            diffLabel, difficultyFilter,
            questionLabel, questionSearchField,
            answerLabel, answerSearchField,
            clearButton
        );
        return filterPanel;
    }
    
    /**
     * Filter the questions based on current filter settings.
     */
    private void filterQuestions() {
        if (allQuestions == null) return;
        
        String diffFilter = difficultyFilter.getValue();
        String questionText = questionSearchField.getText().toLowerCase().trim();
        String answerText = answerSearchField.getText().toLowerCase().trim();
        
        List<Question> filtered = allQuestions.stream()
            .filter(q -> matchesDifficulty(q, diffFilter))
            .filter(q -> matchesQuestion(q, questionText))
            .filter(q -> matchesAnswer(q, answerText))
            .collect(Collectors.toList());
        
        displayFilteredQuestions(filtered);
    }
    
    /**
     * Check if the question matches the difficulty filter.
     */
    private boolean matchesDifficulty(Question q, String diffFilter) {
        if ("All Difficulties".equals(diffFilter)) {
            return true;
        }
        return q.difficulty().toString().equalsIgnoreCase(diffFilter);
    }
    
    /**
     * Check if the question prompt contains the search text.
     */
    private boolean matchesQuestion(Question q, String searchText) {
        if (searchText.isEmpty()) {
            return true;
        }
        return q.prompt().toLowerCase().contains(searchText);
    }
    
    /**
     * Check if any of the question's answer options contain the search text.
     */
    private boolean matchesAnswer(Question q, String searchText) {
        if (searchText.isEmpty()) {
            return true;
        }
        for (String option : q.options()) {
            if (option.toLowerCase().contains(searchText)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Display the filtered questions in the container.
     */
    private void displayFilteredQuestions(List<Question> questions) {
        questionsContainer.getChildren().clear();
        for (Question q : questions) {
            questionsContainer.getChildren().add(createQuestionCard(q));
        }
    }
    
    // --- Helpers ---
    
    private javafx.scene.Node createQuestionCard(Question q) {
        HBox card = new HBox(15);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #FFF8E7; -fx-background-radius: 8; -fx-border-color: #C9A86C; -fx-border-radius: 8; -fx-border-width: 2;");
        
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
        promptLabel.setTextFill(Color.web("#3D2914")); // Dark brown
        promptLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
        promptLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;"); // Enforce bold styling and fixed font size
        promptLabel.setWrapText(true);
        promptLabel.setMinHeight(Region.USE_PREF_SIZE); // Prevent height collapsing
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
        String baseStyle = "-fx-background-color: transparent; -fx-text-fill: " + color + "; -fx-border-color: " + color + "; -fx-border-radius: 5; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: " + color + "; -fx-text-fill: white; -fx-border-color: " + color + "; -fx-border-radius: 5; -fx-cursor: hand;";
        
        btn.setStyle(baseStyle);
        btn.setPrefSize(35, 35);
        
        // Hover effect - fill with matching color
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));
    }
    
    private Label createStatBox(String title, Pane parent, String colorCode) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10));
        box.setPrefWidth(120);
        box.setStyle("-fx-background-color: #FFF8E7; -fx-background-radius: 8; -fx-border-color: #C9A86C; -fx-border-width: 2;");
        
        Label valLabel = new Label("0");
        valLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        valLabel.setTextFill(colorCode != null ? Color.web(colorCode) : Color.web("#FFC107")); 
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font(10));
        titleLabel.setTextFill(Color.web("#3D2914"));
        
        box.getChildren().addAll(valLabel, titleLabel);
        parent.getChildren().add(box);
        
        return valLabel;
    }
    
    // Internal constants helper class if implementation doesn't have access to Constants
    private static class Constants {
        static final String COLOR_EASY = "#4CAF50";
        static final String COLOR_MEDIUM = "#FFC107";
        static final String COLOR_HARD = "#FF5252";
        static final String COLOR_EXPERT = "#E040FB";
        static final String COLOR_TOTAL = "#2196F3";
    }
}
