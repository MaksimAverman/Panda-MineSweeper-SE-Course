package com.minesweeper.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * MainMenuView represents the main menu screen of the application.
 * Provides options to start a new game, view history, manage questions, or exit.
 * Implements FR-UI-002: Game Control options.
 * Implements FR-MENU-001: Main menu navigation.
 */
public class MainMenuView extends JPanel {
    private final JButton newGameButton;
    private final JButton statsButton;
    private final JButton adminButton;
    private final JButton exitButton;

    public MainMenuView() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Panda Minesweeper", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(titleLabel, gbc);

        // New Game Button
        newGameButton = new JButton("New Game");
        gbc.gridy = 1;
        add(newGameButton, gbc);

        // Stats Button (Placeholder)
        statsButton = new JButton("Game History");
        gbc.gridy = 2;
        add(statsButton, gbc);

        // Admin Button (Placeholder)
        adminButton = new JButton("Question Management");
        gbc.gridy = 3;
        add(adminButton, gbc);

        // Exit Button
        exitButton = new JButton("Exit");
        gbc.gridy = 4;
        add(exitButton, gbc);
    }

    public void addNewGameListener(ActionListener listener) {
        newGameButton.addActionListener(listener);
    }

    public void addStatsListener(ActionListener listener) {
        statsButton.addActionListener(listener);
    }

    public void addAdminListener(ActionListener listener) {
        adminButton.addActionListener(listener);
    }

    public void addExitListener(ActionListener listener) {
        exitButton.addActionListener(listener);
    }
}
