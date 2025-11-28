package com.minesweeper.controller;

import com.minesweeper.view.MainMenuView;

/**
 * MainMenuController handles interactions within the Main Menu.
 * Manages navigation to Game Setup, History, Admin, or Exit.
 * Implements FR-MENU-001: Menu options handling.
 * 
 * JavaFX implementation using Runnable callbacks for navigation.
 */
public class MainMenuController {
    
    private final MainMenuView view;
    private final Runnable onNewGame;
    private final Runnable onHistory;
    private final Runnable onAdmin;

    /**
     * Constructor for MainMenuController.
     * 
     * @param view The MainMenuView to control
     * @param onNewGame Callback to navigate to game setup
     * @param onHistory Callback to navigate to history view
     * @param onAdmin Callback to navigate to admin/question management
     */
    public MainMenuController(MainMenuView view, Runnable onNewGame, Runnable onHistory, Runnable onAdmin) {
        this.view = view;
        this.onNewGame = onNewGame;
        this.onHistory = onHistory;
        this.onAdmin = onAdmin;
        
        initController();
    }

    /**
     * Initialize controller event handlers.
     */
    private void initController() {
        view.setOnNewGame(onNewGame);
        view.setOnHistory(onHistory);
        view.setOnAdmin(onAdmin);
        view.setOnExit(() -> System.exit(0));
    }
}
