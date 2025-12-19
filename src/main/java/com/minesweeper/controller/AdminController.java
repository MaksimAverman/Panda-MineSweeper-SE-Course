package com.minesweeper.controller;

import com.minesweeper.model.SysData;
import com.minesweeper.model.question.Question;
import com.minesweeper.model.question.QuestionBank;
import com.minesweeper.model.question.QuestionDifficulty;
import com.minesweeper.view.AdminDashboardView;
import com.minesweeper.view.AdminLoginView;
import com.minesweeper.view.QuestionFormDialog;

import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for Admin interactions.
 * Manage Login -> Dashboard flow.
 * Manage Question CRUD operations.
 */
public class AdminController {

    private final Stage primaryStage;
    private final Runnable onBackToMenu;
    private AdminDashboardView dashboardView;
    private final SysData sysData;
    
    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    public AdminController(Stage primaryStage, Runnable onBackToMenu) {
        this.primaryStage = primaryStage;
        this.onBackToMenu = onBackToMenu;
        this.sysData = SysData.getInstance();
    }
    
    /**
     * Start the Admin flow (Login -> Dashboard).
     */
    public void start() {
        // Show Login Dialog
        new AdminLoginView(primaryStage, (success) -> {
            if (success) {
                showDashboard();
            }
        }).showAndWait();
    }
    
    private void showDashboard() {
        dashboardView = new AdminDashboardView();
        
        // Wire up events
        dashboardView.setOnBack(onBackToMenu);
        dashboardView.setOnAdd(this::handleAddQuestion);
        dashboardView.setOnEdit(this::handleEditQuestion);
        dashboardView.setOnDelete(this::handleDeleteQuestion);
        dashboardView.setOnSave(this::handleSaveChanges);
        
        // Initial Data Load
        refreshDashboard();
        
        
    }
    
    // --- Public interface for Main ---
    
    /**
     * Checks if user authenticates and returns the dashboard view if successful.
     * @return The Dashboard View if login success, null otherwise.
     */
    public AdminDashboardView authenticateAndGetView() {
        final AdminDashboardView[] viewContainer = new AdminDashboardView[1];
        
        // Login is modal, so it blocks
        new AdminLoginView(primaryStage, (success) -> {
            if (success) {
                viewContainer[0] = new AdminDashboardView();
                initController(viewContainer[0]);
            }
        }).showAndWait();
        
        return viewContainer[0];
    }
    
    private void initController(AdminDashboardView view) {
        this.dashboardView = view;
        
        view.setOnBack(onBackToMenu);
        view.setOnAdd(this::handleAddQuestion);
        view.setOnEdit(this::handleEditQuestion);
        view.setOnDelete(this::handleDeleteQuestion);
        view.setOnSave(this::handleSaveChanges);
        
        refreshDashboard();
    }

    private void refreshDashboard() {
        QuestionBank bank = sysData.getQuestionBank();
        
        // Update List
        dashboardView.setQuestions(FXCollections.observableArrayList(bank.getAllQuestions()));
        
        // Update Stats
        int total = bank.getQuestionCount();
        int easy = bank.getQuestionCount(QuestionDifficulty.EASY);
        int medium = bank.getQuestionCount(QuestionDifficulty.INTERMEDIATE);
        int hard = bank.getQuestionCount(QuestionDifficulty.HARD) + bank.getQuestionCount(QuestionDifficulty.EXPERT);
        
        dashboardView.updateStats(total, easy, medium, hard);
        
        // Update Save Validity
        boolean isValid = bank.isValid();
        dashboardView.setSaveEnabled(isValid, isValid ? null : bank.getValidationMessage());
    }

    private void handleAddQuestion() {
        new QuestionFormDialog(primaryStage, null, (newQuestion) -> {
            // ID generation: find max ID + 1
            int newId = sysData.getQuestionBank().getAllQuestions().stream()
                .mapToInt(Question::id)
                .max().orElse(0) + 1;
            
            // Re-create with correct ID (Question is immutable)
            Question startQuestion = new Question(
                newId, 
                newQuestion.difficulty(), 
                newQuestion.prompt(), 
                newQuestion.options(), 
                newQuestion.correctIndex()
            );
            
            sysData.getQuestionBank().addQuestion(startQuestion);
            refreshDashboard();
            
        }).showAndWait();
    }

    private void handleEditQuestion(Question q) {
        new QuestionFormDialog(primaryStage, q, (updatedQuestion) -> {
            // Remove old
            sysData.getQuestionBank().removeQuestion(q.id());
            // Add new (keep same ID)
            sysData.getQuestionBank().addQuestion(updatedQuestion);
            refreshDashboard();
        }).showAndWait();
    }

    private void handleDeleteQuestion(Question q) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Delete question " + q.id() + "?");
        confirm.initOwner(primaryStage);
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            sysData.getQuestionBank().removeQuestion(q.id());
            refreshDashboard();
        }
    }

    private void handleSaveChanges() {
        try {
            sysData.saveQuestions();
            Alert info = new Alert(Alert.AlertType.INFORMATION, "Changes saved successfully to questions.csv!");
            info.initOwner(primaryStage);
            info.showAndWait();
        } catch (Exception e) {
            String msg = e.getMessage();
            LOGGER.log(Level.SEVERE, "Save failed", e);
            Alert err = new Alert(Alert.AlertType.ERROR, "Failed to save: " + msg);
            err.initOwner(primaryStage);
            err.showAndWait();
        }
    }
}
