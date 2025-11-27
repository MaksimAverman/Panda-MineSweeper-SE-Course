package com.minesweeper.view;

import com.minesweeper.model.Difficulty;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * GameSetupView provides the interface for configuring a new game.
 * Allows users to enter player names and select difficulty.
 * Implements FR-UI-004: Game Setup Input.
 * Implements FR-INIT-001A: Setup dialog display.
 */
public class GameSetupView extends JPanel {
    private final JTextField player1NameField;
    private final JTextField player2NameField;
    private final JComboBox<Difficulty> difficultyComboBox;
    private final JButton startButton;
    private final JButton backButton;

    public GameSetupView() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Game Setup", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Player 1 Name
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        add(new JLabel("Player 1 Name:"), gbc);

        player1NameField = new JTextField(15);
        gbc.gridx = 1;
        add(player1NameField, gbc);

        // Player 2 Name
        gbc.gridy = 2;
        gbc.gridx = 0;
        add(new JLabel("Player 2 Name:"), gbc);

        player2NameField = new JTextField(15);
        gbc.gridx = 1;
        add(player2NameField, gbc);

        // Difficulty
        gbc.gridy = 3;
        gbc.gridx = 0;
        add(new JLabel("Difficulty:"), gbc);

        difficultyComboBox = new JComboBox<>(Difficulty.values());
        gbc.gridx = 1;
        add(difficultyComboBox, gbc);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        backButton = new JButton("Back");
        startButton = new JButton("Start Game");
        buttonPanel.add(backButton);
        buttonPanel.add(startButton);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);
    }

    public String getPlayer1Name() {
        return player1NameField.getText().trim();
    }

    public String getPlayer2Name() {
        return player2NameField.getText().trim();
    }

    public Difficulty getSelectedDifficulty() {
        return (Difficulty) difficultyComboBox.getSelectedItem();
    }

    public void addStartListener(ActionListener listener) {
        startButton.addActionListener(listener);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }
    
    public void displayError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE);
    }
}
