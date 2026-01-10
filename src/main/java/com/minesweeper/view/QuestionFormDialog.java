package com.minesweeper.view;

import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionDifficulty;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/**
 * Dialog for Adding or Editing a Question.
 */
public class QuestionFormDialog extends Stage {

    private final ComboBox<QuestionDifficulty> difficultyBox;
    private final TextArea promptArea;
    private final TextField optA;
    private final TextField optB;
    private final TextField optC;
    private final TextField optD;
    private final ComboBox<String> correctBox;
    
    public QuestionFormDialog(Stage owner, Question existingQuestion, Consumer<Question> onSave) {
        initOwner(owner);
        initModality(Modality.APPLICATION_MODAL);
        setTitle(existingQuestion == null ? "Add New Question" : "Edit Question");
        setResizable(false);
        
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        // Desert theme - warm sandy gradient
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #D4A574, #C49A6C);");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        
        // Styling helpers - brown text on desert background
        String labelStyle = "-fx-text-fill: #3D2914; -fx-font-weight: bold;";
        String inputStyle = "-fx-background-color: #FFF8E7; -fx-text-fill: #3D2914; -fx-border-color: #8B5A2B; -fx-border-radius: 3;";
        // ComboBox needs special styling for the button cell (displayed value)
        String comboBoxStyle = inputStyle + 
            "-fx-prompt-text-fill: #5D4E37;" +
            "-fx-text-inner-color: #3D2914;";
        
        // Difficulty
        Label diffLabel = new Label("Difficulty:");
        diffLabel.setStyle(labelStyle);
        difficultyBox = new ComboBox<>(FXCollections.observableArrayList(QuestionDifficulty.values()));
        difficultyBox.setStyle(comboBoxStyle);
        // Set button cell to show white text for selected value
        difficultyBox.setButtonCell(new javafx.scene.control.ListCell<QuestionDifficulty>() {
            @Override
            protected void updateItem(QuestionDifficulty item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.toString());
                    setStyle("-fx-text-fill: #3D2914;");
                }
            }
        });
        difficultyBox.setValue(QuestionDifficulty.EASY);
        
        // Prompt
        Label promptLabel = new Label("Question:");
        promptLabel.setStyle(labelStyle);
        promptArea = new TextArea();
        promptArea.setPrefRowCount(3);
        // Explicitly set control-inner-background for TextArea
        promptArea.setStyle("-fx-control-inner-background: #FFF8E7; -fx-text-fill: #3D2914; -fx-prompt-text-fill: #8B5A2B;"); 
        
        // Options
        optA = new TextField(); optA.setStyle(inputStyle);
        optB = new TextField(); optB.setStyle(inputStyle);
        optC = new TextField(); optC.setStyle(inputStyle);
        optD = new TextField(); optD.setStyle(inputStyle);
        
        // Correct Answer
        Label correctLabel = new Label("Correct Answer:");
        correctLabel.setStyle(labelStyle);
        correctBox = new ComboBox<>(FXCollections.observableArrayList("A", "B", "C", "D"));
        correctBox.setStyle(comboBoxStyle);
        // Set button cell to show white text for selected value
        correctBox.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #3D2914;");
                }
            }
        });
        correctBox.setValue("A");
        
        // Layout
        grid.getColumnConstraints().add(new ColumnConstraints(100)); // Fixed width for labels
        ColumnConstraints growCol = new ColumnConstraints();
        growCol.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().add(growCol); // Second column grows

        grid.add(diffLabel, 0, 0);
        grid.add(difficultyBox, 1, 0);
        
        grid.add(promptLabel, 0, 1);
        grid.add(promptArea, 1, 1);
        
        Label optALabel = new Label("Option A:"); optALabel.setStyle(labelStyle);
        Label optBLabel = new Label("Option B:"); optBLabel.setStyle(labelStyle);
        Label optCLabel = new Label("Option C:"); optCLabel.setStyle(labelStyle);
        Label optDLabel = new Label("Option D:"); optDLabel.setStyle(labelStyle);
        
        grid.add(optALabel, 0, 2); grid.add(optA, 1, 2);
        grid.add(optBLabel, 0, 3); grid.add(optB, 1, 3);
        grid.add(optCLabel, 0, 4); grid.add(optC, 1, 4);
        grid.add(optDLabel, 0, 5); grid.add(optD, 1, 5);
        
        grid.add(correctLabel, 0, 6);
        grid.add(correctBox, 1, 6);
        
        // Fix labels style to match
        for (javafx.scene.Node n : grid.getChildren()) {
            if (n instanceof Label) {
                ((Label)n).setStyle(labelStyle);
                ((Label)n).setMinWidth(90); // Ensure min width
            }
        }
        
        // Populate if editing
        if (existingQuestion != null) {
            difficultyBox.setValue(existingQuestion.difficulty());
            promptArea.setText(existingQuestion.prompt());
            List<String> opts = existingQuestion.options();
            if (opts.size() >= 4) {
                optA.setText(opts.get(0));
                optB.setText(opts.get(1));
                optC.setText(opts.get(2));
                optD.setText(opts.get(3));
            }
            // Map 1-4 to A-D
            String[] letters = {"A", "B", "C", "D"};
            if (existingQuestion.correctIndex() >= 1 && existingQuestion.correctIndex() <= 4) {
                correctBox.setValue(letters[existingQuestion.correctIndex() - 1]);
            }
        }
        
        // Buttons
        Button saveBtn = new Button("Save");
        saveBtn.setDefaultButton(true);
        saveBtn.setStyle("-fx-background-color: #8B5A2B; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setCancelButton(true);
        cancelBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3D2914; -fx-border-color: #8B5A2B; -fx-border-radius: 5; -fx-cursor: hand;");
        
        saveBtn.setOnAction(e -> {
            if (validateInputs()) {
                Question q = createQuestionObject(existingQuestion != null ? existingQuestion.id() : -1); // -1 for new ID generation handling
                onSave.accept(q);
                close();
            }
        });
        
        cancelBtn.setOnAction(e -> close());
        
        HBox buttons = new HBox(10, cancelBtn, saveBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        // Title label with brown text on desert background
        Label titleLabel = new Label(getTitle());
        titleLabel.setStyle("-fx-text-fill: #3D2914; -fx-font-size: 18px; -fx-font-weight: bold;");
        
        root.getChildren().addAll(titleLabel, grid, buttons);
        
        Scene scene = new Scene(root, 500, 500);
        setScene(scene);
    }
    
    private boolean validateInputs() {
        if (promptArea.getText().trim().isEmpty() || 
            optA.getText().trim().isEmpty() ||
            optB.getText().trim().isEmpty() ||
            optC.getText().trim().isEmpty() ||
            optD.getText().trim().isEmpty()) {
            
            Alert alert = new Alert(Alert.AlertType.ERROR, "All fields are required.");
            alert.getDialogPane().setStyle("-fx-background-color: #C49A6C;");
            if (alert.getDialogPane().lookup(".content.label") != null) {
                alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: #3D2914;");
            }
            alert.showAndWait();
            return false;
        }
        return true;
    }
    
    private Question createQuestionObject(int id) {
        int correctIndex = 1;
        switch(correctBox.getValue()) {
            case "A": correctIndex = 1; break;
            case "B": correctIndex = 2; break;
            case "C": correctIndex = 3; break;
            case "D": correctIndex = 4; break;
        }
        
        return new Question(
            id, // Controller will handle ID assignment for new questions
            difficultyBox.getValue(),
            promptArea.getText().trim(),
            Arrays.asList(
                optA.getText().trim(),
                optB.getText().trim(),
                optC.getText().trim(),
                optD.getText().trim()
            ),
            correctIndex
        );
    }
}
