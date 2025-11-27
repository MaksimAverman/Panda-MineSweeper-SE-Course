package com.minesweeper.controller;

import com.minesweeper.view.MainMenuView;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * MainMenuController handles interactions within the Main Menu.
 * Manages navigation to Game Setup, History, Admin, or Exit.
 * Implements FR-MENU-001: Menu options handling.
 */
public class MainMenuController {
    private final MainMenuView view;
    private final JPanel mainContainer;
    private final CardLayout cardLayout;

    public MainMenuController(MainMenuView view, JPanel mainContainer, CardLayout cardLayout) {
        this.view = view;
        this.mainContainer = mainContainer;
        this.cardLayout = cardLayout;
        initController();
    }

    private void initController() {
        view.addNewGameListener(e -> cardLayout.show(mainContainer, "SETUP"));
        view.addStatsListener(e -> JOptionPane.showMessageDialog(view, "Game History feature coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE));
        view.addAdminListener(e -> JOptionPane.showMessageDialog(view, "Question Management feature coming soon!", "Info", JOptionPane.INFORMATION_MESSAGE));
        view.addExitListener(e -> System.exit(0));
    }
}
