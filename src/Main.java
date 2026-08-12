import gui.MainFrame;

import javax.swing.*;

/**
 * Launches the BST & AVL Tree Visualizer.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to the default cross-platform look and feel.
            }
            new MainFrame().setVisible(true);
        });
    }
}
