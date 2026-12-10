package com.escaperoom;

import com.escaperoom.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the 2D Single-Player Mini Escape Room (Java Swing).
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing look and feel
            }
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
