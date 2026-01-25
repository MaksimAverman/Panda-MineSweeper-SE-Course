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
    
    /** Track if there are unsaved changes */
    private boolean hasUnsavedChanges = false;
    
    private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

    /**
     * Utility method to style Alert dialogs for readability on dark backgrounds.
     */
    private void styleAlert(Alert alert) {
        alert.getDialogPane().setStyle(
            "-fx-background-color: #2b2b2b;" +
            "-fx-text-fill: white;"
        );
        // Style content label
        if (alert.getDialogPane().lookup(".content.label") != null) {
            alert.getDialogPane().lookup(".content.label").setStyle("-fx-text-fill: white;");
        }
        // Style header label
        if (alert.getDialogPane().lookup(".header-panel .label") != null) {
            alert.getDialogPane().lookup(".header-panel .label").setStyle("-fx-text-fill: white;");
        }
    }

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
        dashboardView.setOnReset(this::handleResetQuestions);
        
        // Initial Data Load
        refreshDashboard();
        
        // Switch view
        if (primaryStage.getScene() != null) {
            primaryStage.getScene().setRoot(dashboardView);
        } else {
            // Fallback if no scene exists (unlikely given flow)
            javafx.scene.Scene scene = new javafx.scene.Scene(dashboardView);
            primaryStage.setScene(scene);
        }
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
        this.hasUnsavedChanges = false;
        
        view.setOnBack(this::handleBack);
        view.setOnAdd(this::handleAddQuestion);
        view.setOnEdit(this::handleEditQuestion);
        view.setOnDelete(this::handleDeleteQuestion);
        view.setOnSave(this::handleSaveChanges);
        view.setOnReset(this::handleResetQuestions);
        
        refreshDashboard();
    }
    
    /**
     * Handle back button with unsaved changes warning.
     */
    private void handleBack() {
        if (hasUnsavedChanges) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Unsaved Changes");
            confirm.setHeaderText("You have unsaved changes");
            confirm.setContentText("Are you sure you want to exit without saving?");
            confirm.initOwner(primaryStage);
            styleAlert(confirm);
            
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return; // Don't exit
            }
        }
        onBackToMenu.run();
    }
    
    /**
     * Mark that changes have been made and update UI.
     */
    private void markAsChanged() {
        hasUnsavedChanges = true;
        if (dashboardView != null) {
            dashboardView.setUnsavedChanges(true);
        }
    }
    
    /**
     * Mark that changes have been saved and update UI.
     */
    private void markAsSaved() {
        hasUnsavedChanges = false;
        if (dashboardView != null) {
            dashboardView.setUnsavedChanges(false);
        }
    }

    private void refreshDashboard() {
        QuestionBank bank = sysData.getQuestionBank();
        
        // Update List
        dashboardView.setQuestions(FXCollections.observableArrayList(bank.getAllQuestions()));
        
        // Update Stats
        int total = bank.getQuestionCount();
        int easy = bank.getQuestionCount(QuestionDifficulty.EASY);
        int medium = bank.getQuestionCount(QuestionDifficulty.INTERMEDIATE);
        int hard = bank.getQuestionCount(QuestionDifficulty.HARD);
        int expert = bank.getQuestionCount(QuestionDifficulty.EXPERT);
        
        dashboardView.updateStats(total, easy, medium, hard, expert);
        
        // Update Save Validity
        boolean isValid = bank.isValid();
        dashboardView.setSaveEnabled(isValid, isValid ? null : bank.getValidationMessage());
    }

    private void handleAddQuestion() {
        new QuestionFormDialog(primaryStage, null, sysData.getQuestionBank(), (newQuestion) -> {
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
            markAsChanged();
            refreshDashboard();
            
        }).showAndWait();
    }

    private void handleEditQuestion(Question q) {
        new QuestionFormDialog(primaryStage, q, sysData.getQuestionBank(), (updatedQuestion) -> {
            // Remove old
            sysData.getQuestionBank().removeQuestion(q.id());
            // Add new (keep same ID)
            sysData.getQuestionBank().addQuestion(updatedQuestion);
            markAsChanged();
            refreshDashboard();
        }).showAndWait();
    }

    private void handleDeleteQuestion(Question q) {
        // Check if deletion would violate minimum requirements
        QuestionBank bank = sysData.getQuestionBank();
        int currentTotal = bank.getQuestionCount();
        int currentDifficultyCount = bank.getQuestionCount(q.difficulty());
        
        // Check if deletion would violate requirements
        boolean violatesTotal = (currentTotal - 1) < QuestionBank.MIN_TOTAL_QUESTIONS;
        boolean violatesDifficulty = (currentDifficultyCount - 1) < QuestionBank.MIN_QUESTIONS_PER_DIFFICULTY;
        
        // If there are violations, show simple clear error
        if (violatesTotal || violatesDifficulty) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Deletion Blocked");
            error.setHeaderText(null); // Remove header for cleaner look
            
            StringBuilder message = new StringBuilder();
            message.append("This question can't be deleted because the system requires:\n\n");
            
            if (violatesDifficulty) {
                message.append(String.format("• A minimum of %d %s questions\n", 
                    QuestionBank.MIN_QUESTIONS_PER_DIFFICULTY, 
                    q.difficulty().name()));
                message.append(String.format("  (Currently: %d, After deletion: %d)\n\n",
                    currentDifficultyCount,
                    currentDifficultyCount - 1));
            }
            
            if (violatesTotal) {
                message.append(String.format("• A minimum of %d total questions\n", 
                    QuestionBank.MIN_TOTAL_QUESTIONS));
                message.append(String.format("  (Currently: %d, After deletion: %d)\n\n",
                    currentTotal,
                    currentTotal - 1));
            }
            
            message.append("To delete this question, first add more questions of this difficulty level.");
            
            error.setContentText(message.toString());
            error.initOwner(primaryStage);
            styleAlert(error);
            error.showAndWait();
            return; // Don't proceed with deletion
        }
        
        // If no violations, ask for confirmation
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Question");
        confirm.setHeaderText("Delete question " + q.id() + "?");
        confirm.setContentText(String.format(
            "Difficulty: %s\n" +
            "Question: %s\n\n" +
            "After deletion: %d %s questions, %d total questions\n\n" +
            "This cannot be undone unless you don't save changes.",
            q.difficulty().name(), 
            q.prompt().length() > 80 ? q.prompt().substring(0, 80) + "..." : q.prompt(),
            currentDifficultyCount - 1,
            q.difficulty().name(),
            currentTotal - 1));
        confirm.initOwner(primaryStage);
        styleAlert(confirm);
        Optional<ButtonType> result = confirm.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            sysData.getQuestionBank().removeQuestion(q.id());
            markAsChanged();
            refreshDashboard();
        }
    }

    private void handleSaveChanges() {
        try {
            sysData.saveQuestions();
            markAsSaved();
            
            // Show success with file location
            String filePath = sysData.getExternalQuestionsPath();
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Save Successful");
            info.setHeaderText("Questions saved successfully!");
            info.setContentText("File saved to:\n" + filePath);
            info.initOwner(primaryStage);
            styleAlert(info);
            info.showAndWait();
        } catch (Exception e) {
            String msg = e.getMessage();
            LOGGER.log(Level.SEVERE, "Save failed", e);
            Alert err = new Alert(Alert.AlertType.ERROR);
            err.setTitle("Save Failed");
            err.setHeaderText("Could not save questions");
            err.setContentText(msg);
            err.initOwner(primaryStage);
            styleAlert(err);
            err.showAndWait();
        }
    }
    private void handleResetQuestions() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Reset to Defaults");
        confirm.setHeaderText("Reset Question Bank?");
        confirm.setContentText("This will permanently DELETE all custom edits and restore the original default questions.\n\nThis action cannot be undone.");
        confirm.initOwner(primaryStage);
        styleAlert(confirm);
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = sysData.resetCustomQuestions();
            if (success) {
                markAsSaved(); // Reset means we are back to a "clean" state matches default
                refreshDashboard();
                
                Alert info = new Alert(Alert.AlertType.INFORMATION);
                info.setTitle("Reset Successful");
                info.setHeaderText(null);
                info.setContentText("Question bank has been reset to defaults.");
                info.initOwner(primaryStage);
                styleAlert(info);
                info.showAndWait();
            } else {
                Alert err = new Alert(Alert.AlertType.ERROR);
                err.setTitle("Reset Failed");
                err.setHeaderText("Could not reset questions");
                err.setContentText("Failed to delete the custom questions file.");
                err.initOwner(primaryStage);
                styleAlert(err);
                err.showAndWait();
            }
        }
    }
}
