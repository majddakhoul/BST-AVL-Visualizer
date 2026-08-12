package gui;

import binarysearchtree.BinarySearchTree;
import binarysearchtree.Node;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Interactive view of the plain, unbalanced {@link BinarySearchTree}.
 *
 * The point of this tab is to be the "before" picture: insert values in
 * sorted order here and watch the tree degrade into a stick, then switch
 * to the AVL tab and do the same thing to see the difference.
 */
public class BSTPanel extends JPanel {

    private final BinarySearchTree tree = new BinarySearchTree();
    private final TreeCanvas canvas = new TreeCanvas();
    private final ConsolePanel console = new ConsolePanel();
    private final LiveLogger liveLogger = new LiveLogger(console, this::refreshCanvas, 130);

    private final JTextField valueField = new JTextField(6);
    private final JLabel statsLabel = new JLabel();
    private Integer lastTouched = null;

    private final JButton insertBtn = new JButton("Insert");
    private final JButton deleteBtn = new JButton("Delete");
    private final JButton searchBtn = new JButton("Search");
    private final JButton clearBtn = new JButton("Clear");
    private final JButton randomBtn = new JButton("Random fill (8)");
    private final JButton rebuildBtn = new JButton("Rebuild balanced");
    private final JButton inOrderBtn = new JButton("In-order");
    private final JButton preOrderBtn = new JButton("Pre-order");
    private final JButton postOrderBtn = new JButton("Post-order");
    private final JButton minBtn = new JButton("Find min");
    private final JButton maxBtn = new JButton("Find max");
    private final JComboBox<String> speedBox = new JComboBox<>(new String[]{"Slow", "Normal", "Fast", "Instant"});

    public BSTPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tree.setLogger(liveLogger);

        add(buildTopControls(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        speedBox.setSelectedIndex(1);
        speedBox.addActionListener(e -> applySpeed());
        applySpeed();

        wireActions();
        refreshCanvas();
    }

    private JComponent buildTopControls() {
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        row1.add(new JLabel("Value:"));
        row1.add(valueField);
        row1.add(insertBtn);
        row1.add(deleteBtn);
        row1.add(searchBtn);
        row1.add(new JSeparator(SwingConstants.VERTICAL));
        row1.add(randomBtn);
        row1.add(rebuildBtn);
        row1.add(clearBtn);
        row1.add(new JLabel("  Speed:"));
        row1.add(speedBox);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row2.add(new JLabel("Traversals:"));
        row2.add(inOrderBtn);
        row2.add(preOrderBtn);
        row2.add(postOrderBtn);
        row2.add(new JSeparator(SwingConstants.VERTICAL));
        row2.add(minBtn);
        row2.add(maxBtn);
        row2.add(statsLabel);

        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.add(row1);
        wrap.add(row2);
        return wrap;
    }

    private JComponent buildCenter() {
        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(BorderFactory.createTitledBorder("Binary Search Tree (unbalanced)"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, canvasScroll, console);
        split.setResizeWeight(0.72);
        return split;
    }

    private void applySpeed() {
        int delay;
        switch ((String) speedBox.getSelectedItem()) {
            case "Slow": delay = 320; break;
            case "Fast": delay = 60; break;
            case "Instant": delay = 0; break;
            default: delay = 150;
        }
        liveLogger.setDelayMs(delay);
    }

    private void wireActions() {
        insertBtn.addActionListener(e -> withValue(v -> runOperation(() -> {
            tree.insert(v);
            lastTouched = v;
        })));
        deleteBtn.addActionListener(e -> withValue(v -> runOperation(() -> {
            tree.delete(v);
            lastTouched = null;
        })));
        searchBtn.addActionListener(e -> withValue(v -> runOperation(() -> {
            boolean found = tree.search(v);
            lastTouched = found ? v : null;
        })));
        clearBtn.addActionListener(e -> runOperation(() -> {
            tree.clear();
            lastTouched = null;
        }));
        rebuildBtn.addActionListener(e -> runOperation(() -> {
            tree.rebuildBalanced();
            lastTouched = null;
        }));
        randomBtn.addActionListener(e -> runOperation(() -> {
            java.util.Random rnd = new java.util.Random();
            console.log("Random fill: inserting 8 unique values between 1 and 99.");
            int inserted = 0;
            while (inserted < 8) {
                int v = 1 + rnd.nextInt(99);
                if (tree.insert(v)) inserted++;
            }
            lastTouched = null;
        }));
        inOrderBtn.addActionListener(e -> printTraversal("In-order", tree.inOrder()));
        preOrderBtn.addActionListener(e -> printTraversal("Pre-order", tree.preOrder()));
        postOrderBtn.addActionListener(e -> printTraversal("Post-order", tree.postOrder()));
        minBtn.addActionListener(e -> {
            Integer m = tree.findMin();
            console.log(m == null ? "Tree is empty -- no minimum." : "Minimum value: " + m);
        });
        maxBtn.addActionListener(e -> {
            Integer m = tree.findMax();
            console.log(m == null ? "Tree is empty -- no maximum." : "Maximum value: " + m);
        });
    }

    private void printTraversal(String name, List<Integer> values) {
        console.log(name + " traversal: " + values);
    }

    private interface IntConsumer {
        void accept(int value);
    }

    private void withValue(IntConsumer consumer) {
        String text = valueField.getText().trim();
        if (text.isEmpty()) {
            console.log("Please type a value first.");
            return;
        }
        try {
            int v = Integer.parseInt(text);
            consumer.accept(v);
        } catch (NumberFormatException ex) {
            console.log("\"" + text + "\" is not a valid integer.");
        }
    }

    private void setControlsEnabled(boolean enabled) {
        for (JComponent c : new JComponent[]{insertBtn, deleteBtn, searchBtn, clearBtn, randomBtn,
                rebuildBtn, inOrderBtn, preOrderBtn, postOrderBtn, minBtn, maxBtn, valueField, speedBox}) {
            c.setEnabled(enabled);
        }
    }

    private void runOperation(Runnable op) {
        setControlsEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                op.run();
                return null;
            }

            @Override
            protected void done() {
                refreshCanvas();
                setControlsEnabled(true);
            }
        }.execute();
    }

    private void refreshCanvas() {
        VisualNode visual = convert(tree.getRoot());
        canvas.setTree(visual);
        boolean valid = tree.isValidBST();
        statsLabel.setText("   size: " + tree.size() + "   height: " + tree.height()
                + "   valid BST: " + (valid ? "yes" : "NO"));
    }

    private VisualNode convert(Node node) {
        if (node == null) return null;
        VisualNode v = new VisualNode(node.value);
        v.justTouched = lastTouched != null && lastTouched == node.value;
        v.left = convert(node.left);
        v.right = convert(node.right);
        return v;
    }
}
