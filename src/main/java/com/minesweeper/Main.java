package com.minesweeper;

import com.minesweeper.controller.GameController;
import com.minesweeper.controller.MainMenuController;
import com.minesweeper.controller.SetupController;
import com.minesweeper.model.GameManager;
import com.minesweeper.view.GameSetupView;
import com.minesweeper.view.MainMenuView;

import javax.swing.*;
import java.awt.*;

/**
 * Main entry point for the Minesweeper application.
 * Initializes the GameManager and GameController following MVC architecture.
 * Implements FR-INIT-001: Application launch with main menu.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Initialize Model
            GameManager gameManager = new GameManager();

            // Main Frame Setup
            JFrame frame = new JFrame("Panda Minesweeper");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(800, 600);
            frame.setLocationRelativeTo(null);

            // Main Container with CardLayout
            CardLayout cardLayout = new CardLayout();
            JPanel mainContainer = new JPanel(cardLayout);

            // Initialize Views
            MainMenuView mainMenuView = new MainMenuView();
            GameSetupView gameSetupView = new GameSetupView();

            // Add Views to Container
            mainContainer.add(mainMenuView, "MENU");
            mainContainer.add(gameSetupView, "SETUP");

            // Initialize Controllers
            new MainMenuController(mainMenuView, mainContainer, cardLayout);
            new SetupController(gameSetupView, gameManager, mainContainer, cardLayout);
            
            // Initialize GameController (for later use)
            new GameController(gameManager);

            // Show Frame
            frame.add(mainContainer);
            frame.setVisible(true);
        });
    }
}

