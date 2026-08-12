package gui;

import avltree.AVLNode;
import avltree.AVLTree;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Interactive view of the {@link AVLTree}.
 *
 * The headline feature lives here: with "Auto-balance" switched off,
 * inserts behave like a plain BST and the tree is allowed to become
 * unbalanced. Click any node to select it (it gets an amber ring), then
 * press "Fix selected node" -- the tree performs exactly the rotation(s)
 * needed at that node and the canvas updates live.
 */
public class AVLPanel extends JPanel {

    private final AVLTree tree = new AVLTree();
    private final TreeCanvas canvas = new TreeCanvas();
    private final ConsolePanel console = new ConsolePanel();
    private final LiveLogger liveLogger = new LiveLogger(console, this::refreshCanvas, 130);

    private final JTextField valueField = new JTextField(6);
    private final JLabel statsLabel = new JLabel();
    private final JCheckBox autoBalanceBox = new JCheckBox("Auto-balance on insert/delete");
    private Integer selectedValue = null;
    private Integer lastTouched = null;

    private final JButton insertBtn = new JButton("Insert");
    private final JButton deleteBtn = new JButton("Delete");
    private final JButton searchBtn = new JButton("Search");
    private final JButton clearBtn = new JButton("Clear");
    private final JButton randomBtn = new JButton("Random fill (8)");
    private final JButton fixSelectedBtn = new JButton("Fix selected node \u2192 AVL");
    private final JButton fixWholeBtn = new JButton("Balance whole tree");
    private final JButton inOrderBtn = new JButton("In-order");
    private final JButton minBtn = new JButton("Find min");
    private final JButton maxBtn = new JButton("Find max");
    private final JComboBox<String> speedBox = new JComboBox<>(new String[]{"Slow", "Normal", "Fast", "Instant"});
    private final JLabel selectionLabel = new JLabel("Selected node: none (click a node below)");

    public AVLPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tree.setLogger(liveLogger);

        add(buildTopControls(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);

        speedBox.setSelectedIndex(1);
        speedBox.addActionListener(e -> applySpeed());
        applySpeed();

        canvas.setNodeClickListener(value -> {
            selectedValue = value;
            selectionLabel.setText("Selected node: " + value + "   (balance factor: " + tree.balanceFactorOf(value) + ")");
            refreshCanvas();
        });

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
        row1.add(clearBtn);
        row1.add(new JLabel("  Speed:"));
        row1.add(speedBox);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row2.add(autoBalanceBox);
        row2.add(new JSeparator(SwingConstants.VERTICAL));
        row2.add(fixSelectedBtn);
        row2.add(fixWholeBtn);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row3.add(new JLabel("Traversal:"));
        row3.add(inOrderBtn);
        row3.add(new JSeparator(SwingConstants.VERTICAL));
        row3.add(minBtn);
        row3.add(maxBtn);
        row3.add(statsLabel);

        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        selectionLabel.setFont(selectionLabel.getFont().deriveFont(Font.ITALIC));
        row4.add(selectionLabel);

        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.add(row1);
        wrap.add(row2);
        wrap.add(row3);
        wrap.add(row4);
        return wrap;
    }

    private JComponent buildCenter() {
        JScrollPane canvasScroll = new JScrollPane(canvas);
        canvasScroll.setBorder(BorderFactory.createTitledBorder(
                "AVL Tree  (red ring = unbalanced node, amber ring = selected node)"));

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
            if (autoBalanceBox.isSelected()) {
                tree.insertAuto(v);
            } else {
                tree.insertRaw(v);
            }
            lastTouched = v;
        })));
        deleteBtn.addActionListener(e -> withValue(v -> runOperation(() -> {
            if (autoBalanceBox.isSelected()) {
                tree.deleteAuto(v);
            } else {
                tree.deleteRaw(v);
            }
            lastTouched = null;
            if (selectedValue != null && selectedValue == v) selectedValue = null;
        })));
        searchBtn.addActionListener(e -> withValue(v -> runOperation(() -> {
            boolean found = tree.search(v);
            lastTouched = found ? v : null;
        })));
        clearBtn.addActionListener(e -> runOperation(() -> {
            tree.clear();
            lastTouched = null;
            selectedValue = null;
        }));
        randomBtn.addActionListener(e -> runOperation(() -> {
            java.util.Random rnd = new java.util.Random();
            console.log("Random fill: inserting 8 unique values (manual mode -- tree may end up unbalanced on purpose).");
            int inserted = 0;
            while (inserted < 8) {
                int v = 1 + rnd.nextInt(99);
                boolean ok = autoBalanceBox.isSelected() ? tree.insertAuto(v) : tree.insertRaw(v);
                if (ok) inserted++;
            }
            lastTouched = null;
        }));
        fixSelectedBtn.addActionListener(e -> {
            if (selectedValue == null) {
                console.log("Click a node in the tree first, then press \"Fix selected node\".");
                return;
            }
            int v = selectedValue;
            runOperation(() -> {
                tree.fixNode(v);
                lastTouched = v;
            });
        });
        fixWholeBtn.addActionListener(e -> runOperation(() -> {
            tree.fixWholeTree();
            lastTouched = null;
        }));
        inOrderBtn.addActionListener(e -> {
            List<Integer> values = tree.inOrder();
            console.log("In-order traversal: " + values);
        });
        minBtn.addActionListener(e -> {
            Integer m = tree.findMin();
            console.log(m == null ? "Tree is empty -- no minimum." : "Minimum value: " + m);
        });
        maxBtn.addActionListener(e -> {
            Integer m = tree.findMax();
            console.log(m == null ? "Tree is empty -- no maximum." : "Maximum value: " + m);
        });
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
                fixSelectedBtn, fixWholeBtn, inOrderBtn, minBtn, maxBtn, valueField, speedBox, autoBalanceBox}) {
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
        statsLabel.setText("   size: " + tree.size() + "   height: " + tree.height()
                + "   AVL-balanced: " + (tree.isBalanced() ? "yes" : "NO"));
        if (selectedValue != null) {
            if (tree.contains(selectedValue)) {
                selectionLabel.setText("Selected node: " + selectedValue
                        + "   (balance factor: " + tree.balanceFactorOf(selectedValue) + ")");
            } else {
                selectedValue = null;
                selectionLabel.setText("Selected node: none (click a node below)");
            }
        }
    }

    private VisualNode convert(AVLNode node) {
        if (node == null) return null;
        VisualNode v = new VisualNode(node.value);
        int bf = tree.balanceFactor(node);
        v.subLabel = "h:" + node.height + " bf:" + bf;
        v.unbalanced = Math.abs(bf) > 1;
        v.selected = selectedValue != null && selectedValue == node.value;
        v.justTouched = !v.selected && lastTouched != null && lastTouched == node.value;
        v.left = convert(node.left);
        v.right = convert(node.right);
        return v;
    }
}
