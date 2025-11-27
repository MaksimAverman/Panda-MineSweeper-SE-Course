package com.minesweeper.controller;

import com.minesweeper.model.GameManager;
import com.minesweeper.view.GameSetupView;

import javax.swing.*;
import java.awt.*;

/**
 * SetupController handles the game configuration process.
 * Validates input and triggers game start via GameManager.
 * Implements FR-INIT-002: Game creation with parameters.
 */
public class SetupController {
    private final GameSetupView view;
    private final GameManager gameManager;
    private final JPanel mainContainer;
    private final CardLayout cardLayout;

    public SetupController(GameSetupView view, GameManager gameManager, JPanel mainContainer, CardLayout cardLayout) {
        this.view = view;
        this.gameManager = gameManager;
        this.mainContainer = mainContainer;
        this.cardLayout = cardLayout;
        initController();
    }

    private void initController() {
        view.addBackListener(e -> cardLayout.show(mainContainer, "MENU"));
        
        view.addStartListener(e -> {
            String p1Name = view.getPlayer1Name();
            String p2Name = view.getPlayer2Name();
            
            if (p1Name.isEmpty() || p2Name.isEmpty()) {
                view.displayError("Player names cannot be empty!");
                return;
            }
            
            try {
                gameManager.startNewGame(view.getSelectedDifficulty(), p1Name, p2Name);
                // TODO: Switch to Game View (Arbel's task)
                // For now, show a placeholder message
                JOptionPane.showMessageDialog(view, 
                    "Game Started!\nPlayer 1: " + p1Name + "\nPlayer 2: " + p2Name + "\nDifficulty: " + view.getSelectedDifficulty(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                    
                // In the future: cardLayout.show(mainContainer, "GAME");
                
            } catch (IllegalArgumentException ex) {
                view.displayError(ex.getMessage());
            }
        });
    }
}
