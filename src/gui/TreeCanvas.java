package gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Draws a {@link VisualNode} tree and lets the host panel know when the
 * user clicks a node (used by the AVL panel to pick which node to fix).
 *
 * The layout is a very small self-contained algorithm: it assigns every
 * node an x-slot equal to its in-order rank, and a y equal to its depth.
 * That guarantees no two subtrees ever overlap, which matters once the
 * tree becomes lopsided (exactly the situation this project wants to show
 * off).
 */
public class TreeCanvas extends JPanel {

    /** Fired when the user clicks directly on a node circle. */
    public interface NodeClickListener {
        void onNodeClicked(int value);
    }

    private static final int NODE_RADIUS = 20;
    private static final int H_GAP = 52;   // horizontal distance between adjacent in-order slots
    private static final int V_GAP = 70;   // vertical distance between depths
    private static final int MARGIN = 40;

    private static final Color EDGE_COLOR = new Color(148, 163, 184);
    private static final Color NODE_FILL = new Color(219, 234, 254);
    private static final Color NODE_STROKE = new Color(37, 99, 235);
    private static final Color UNBALANCED_FILL = new Color(254, 226, 226);
    private static final Color UNBALANCED_STROKE = new Color(220, 38, 38);
    private static final Color SELECTED_RING = new Color(217, 119, 6);
    private static final Color TOUCHED_RING = new Color(22, 163, 74);
    private static final Color TEXT_COLOR = new Color(15, 23, 42);
    private static final Color SUBLABEL_COLOR = new Color(71, 85, 105);
    private static final Color EMPTY_TEXT = new Color(148, 163, 184);

    private VisualNode root;
    private NodeClickListener clickListener;

    private final Map<VisualNode, Point> positions = new IdentityHashMap<>();
    private int nextSlot;

    public TreeCanvas() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 420));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (clickListener == null) return;
                for (Map.Entry<VisualNode, Point> entry : positions.entrySet()) {
                    Point p = entry.getValue();
                    if (p.distance(e.getPoint()) <= NODE_RADIUS) {
                        clickListener.onNodeClicked(entry.getKey().value);
                        return;
                    }
                }
            }
        });
    }

    public void setNodeClickListener(NodeClickListener listener) {
        this.clickListener = listener;
    }

    /** Replaces the tree being displayed and repaints immediately. */
    public void setTree(VisualNode root) {
        this.root = root;
        recomputeLayout();
        revalidate();
        repaint();
    }

    private void recomputeLayout() {
        positions.clear();
        nextSlot = 0;
        if (root != null) {
            assignPositions(root, 0);
        }
        int width = Math.max(getParent() != null ? getParent().getWidth() : 600,
                nextSlot * H_GAP + 2 * MARGIN);
        int depth = maxDepth(root);
        int height = Math.max(300, (depth + 1) * V_GAP + 2 * MARGIN);
        setPreferredSize(new Dimension(width, height));
    }

    private void assignPositions(VisualNode node, int depth) {
        if (node == null) return;
        assignPositions(node.left, depth + 1);
        int x = MARGIN + nextSlot * H_GAP;
        int y = MARGIN + depth * V_GAP;
        positions.put(node, new Point(x, y));
        nextSlot++;
        assignPositions(node.right, depth + 1);
    }

    private int maxDepth(VisualNode node) {
        if (node == null) return -1;
        return 1 + Math.max(maxDepth(node.left), maxDepth(node.right));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (root == null) {
            g2.setColor(EMPTY_TEXT);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14f));
            g2.drawString("Tree is empty -- insert a value to get started.", MARGIN, MARGIN);
            return;
        }

        g2.setStroke(new BasicStroke(1.6f));
        drawEdges(g2, root);
        drawNodes(g2, root);
    }

    private void drawEdges(Graphics2D g2, VisualNode node) {
        if (node == null) return;
        Point p = positions.get(node);
        if (node.left != null) {
            Point c = positions.get(node.left);
            g2.setColor(EDGE_COLOR);
            g2.drawLine(p.x, p.y, c.x, c.y);
            drawEdges(g2, node.left);
        }
        if (node.right != null) {
            Point c = positions.get(node.right);
            g2.setColor(EDGE_COLOR);
            g2.drawLine(p.x, p.y, c.x, c.y);
            drawEdges(g2, node.right);
        }
    }

    private void drawNodes(Graphics2D g2, VisualNode node) {
        if (node == null) return;
        Point p = positions.get(node);

        Color fill = node.unbalanced ? UNBALANCED_FILL : NODE_FILL;
        Color stroke = node.unbalanced ? UNBALANCED_STROKE : NODE_STROKE;

        if (node.selected) {
            g2.setColor(SELECTED_RING);
            g2.setStroke(new BasicStroke(3.2f));
            g2.drawOval(p.x - NODE_RADIUS - 4, p.y - NODE_RADIUS - 4, (NODE_RADIUS + 4) * 2, (NODE_RADIUS + 4) * 2);
        } else if (node.justTouched) {
            g2.setColor(TOUCHED_RING);
            g2.setStroke(new BasicStroke(3.2f));
            g2.drawOval(p.x - NODE_RADIUS - 4, p.y - NODE_RADIUS - 4, (NODE_RADIUS + 4) * 2, (NODE_RADIUS + 4) * 2);
        }

        g2.setColor(fill);
        g2.fillOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
        g2.setColor(stroke);
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawOval(p.x - NODE_RADIUS, p.y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);

        g2.setColor(TEXT_COLOR);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 13f));
        String text = String.valueOf(node.value);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, p.x - fm.stringWidth(text) / 2, p.y + fm.getAscent() / 2 - 2);

        if (node.subLabel != null && !node.subLabel.isEmpty()) {
            g2.setColor(SUBLABEL_COLOR);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 10.5f));
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(node.subLabel, p.x - fm2.stringWidth(node.subLabel) / 2, p.y + NODE_RADIUS + 13);
        }

        drawNodes(g2, node.left);
        drawNodes(g2, node.right);
    }
}
