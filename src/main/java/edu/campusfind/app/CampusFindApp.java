package edu.campusfind.app;

import edu.campusfind.store.ItemRepository;
import edu.campusfind.ui.MainFrame;

import javax.swing.*;

public final class CampusFindApp {
    public static void main(String[] args) {
        // Smooth text rendering on every platform (must be set before any Swing class loads).
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("apple.awt.application.name", "CampusFind");
        SwingUtilities.invokeLater(() -> {
            try {
                // Same base look everywhere; all visuals are custom painted on top of it.
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainFrame(new ItemRepository()).setVisible(true);
        });
    }
}
