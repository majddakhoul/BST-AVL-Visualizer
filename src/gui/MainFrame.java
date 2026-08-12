package gui;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("BST & AVL Tree Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Binary Search Tree", new BSTPanel());
        tabs.addTab("AVL Tree", new AVLPanel());
        setContentPane(tabs);

        setSize(1080, 720);
        setMinimumSize(new java.awt.Dimension(820, 560));
        setLocationRelativeTo(null);
    }
}
