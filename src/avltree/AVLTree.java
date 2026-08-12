package avltree;

import common.OperationLogger;

import java.util.ArrayList;
import java.util.List;

/**
 * An AVL (Adelson-Velsky and Landis) self-balancing binary search tree.
 *
 * This class supports two very different ways of building the tree, on
 * purpose, because the GUI is meant to teach the rotation logic rather
 * than just show a finished, always-balanced tree:
 *
 *  1. {@link #insertAuto(int)} / {@link #deleteAuto(int)} -- the textbook
 *     AVL behaviour: every insert/delete rebalances the whole path back
 *     up to the root automatically, so the tree is *always* height
 *     balanced.
 *
 *  2. {@link #insertRaw(int)} -- inserts exactly like a plain BST (no
 *     rotations at all), which lets the tree become unbalanced on
 *     purpose. Combined with {@link #fixNode(int)}, the user can click a
 *     node in the GUI and manually trigger the rotation(s) needed to
 *     restore the AVL property *at that node*, watching it happen live.
 */
public class AVLTree {

    private AVLNode root;
    private OperationLogger logger = OperationLogger.SILENT;

    public void setLogger(OperationLogger logger) {
        this.logger = (logger != null) ? logger : OperationLogger.SILENT;
    }

    public AVLNode getRoot() {
        return root;
    }

    public void clear() {
        root = null;
        logger.log("Tree cleared.");
    }

    public boolean isEmpty() {
        return root == null;
    }

    // ------------------------------------------------------------------
    // Height / balance helpers
    // ------------------------------------------------------------------

    private int heightOf(AVLNode node) {
        return (node == null) ? -1 : node.height;
    }

    private void updateHeight(AVLNode node) {
        node.height = 1 + Math.max(heightOf(node.left), heightOf(node.right));
    }

    public int balanceFactor(AVLNode node) {
        return (node == null) ? 0 : heightOf(node.left) - heightOf(node.right);
    }

    public int height() {
        return heightOf(root);
    }

    public int size() {
        return sizeRec(root);
    }

    private int sizeRec(AVLNode node) {
        return (node == null) ? 0 : 1 + sizeRec(node.left) + sizeRec(node.right);
    }

    /** True only if every node in the tree satisfies |balance factor| <= 1. */
    public boolean isBalanced() {
        return isBalancedRec(root);
    }

    private boolean isBalancedRec(AVLNode node) {
        if (node == null) return true;
        if (Math.abs(balanceFactor(node)) > 1) return false;
        return isBalancedRec(node.left) && isBalancedRec(node.right);
    }

    // ------------------------------------------------------------------
    // Rotations (shared by both auto and manual paths)
    // ------------------------------------------------------------------

    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.left;
        AVLNode t2 = x.right;
        logger.log("  Rotate RIGHT around " + y.value + " (left child " + x.value + " comes up).");
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.right;
        AVLNode t2 = y.left;
        logger.log("  Rotate LEFT around " + x.value + " (right child " + y.value + " comes up).");
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    /** Rebalances a single node (assumes both children are already balanced). */
    private AVLNode rebalance(AVLNode node) {
        updateHeight(node);
        int bf = balanceFactor(node);

        if (bf > 1) { // left-heavy
            if (balanceFactor(node.left) < 0) {
                logger.log("  " + node.value + " is Left-Right heavy -> rotate left child first.");
                node.left = rotateLeft(node.left);
            } else {
                logger.log("  " + node.value + " is Left-Left heavy.");
            }
            node = rotateRight(node);
        } else if (bf < -1) { // right-heavy
            if (balanceFactor(node.right) > 0) {
                logger.log("  " + node.value + " is Right-Left heavy -> rotate right child first.");
                node.right = rotateRight(node.right);
            } else {
                logger.log("  " + node.value + " is Right-Right heavy.");
            }
            node = rotateLeft(node);
        }
        return node;
    }

    // ------------------------------------------------------------------
    // Automatic (textbook) insert / delete -- always stays balanced
    // ------------------------------------------------------------------

    public boolean insertAuto(int value) {
        if (contains(value)) {
            logger.log("Insert " + value + ": already present, skipped.");
            return false;
        }
        logger.log("Insert " + value + " (auto-balancing).");
        root = insertAutoRec(root, value);
        logger.log("Insert " + value + ": done, tree is AVL-balanced.");
        return true;
    }

    private AVLNode insertAutoRec(AVLNode node, int value) {
        if (node == null) {
            logger.log("  Creating node " + value + ".");
            return new AVLNode(value);
        }
        if (value < node.value) {
            node.left = insertAutoRec(node.left, value);
        } else {
            node.right = insertAutoRec(node.right, value);
        }
        return rebalance(node);
    }

    public boolean deleteAuto(int value) {
        if (!contains(value)) {
            logger.log("Delete " + value + ": not found.");
            return false;
        }
        logger.log("Delete " + value + " (auto-balancing).");
        root = deleteAutoRec(root, value);
        logger.log("Delete " + value + ": done, tree is AVL-balanced.");
        return true;
    }

    private AVLNode deleteAutoRec(AVLNode node, int value) {
        if (node == null) return null;
        if (value < node.value) {
            node.left = deleteAutoRec(node.left, value);
        } else if (value > node.value) {
            node.right = deleteAutoRec(node.right, value);
        } else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                AVLNode successor = node.right;
                while (successor.left != null) successor = successor.left;
                node.value = successor.value;
                node.right = deleteAutoRec(node.right, successor.value);
            }
        }
        if (node == null) return null;
        return rebalance(node);
    }

    // ------------------------------------------------------------------
    // Manual / "raw" path -- lets the tree become unbalanced on purpose
    // ------------------------------------------------------------------

    /** Plain BST insert: no rotations, but heights are still kept accurate. */
    public boolean insertRaw(int value) {
        if (contains(value)) {
            logger.log("Insert " + value + ": already present, skipped.");
            return false;
        }
        logger.log("Insert " + value + " (manual mode -- no auto rebalancing).");
        root = insertRawRec(root, value);
        return true;
    }

    private AVLNode insertRawRec(AVLNode node, int value) {
        if (node == null) {
            logger.log("  Creating node " + value + ".");
            return new AVLNode(value);
        }
        if (value < node.value) {
            logger.log("  " + value + " < " + node.value + " -> go left.");
            node.left = insertRawRec(node.left, value);
        } else {
            logger.log("  " + value + " > " + node.value + " -> go right.");
            node.right = insertRawRec(node.right, value);
        }
        updateHeight(node);
        int bf = balanceFactor(node);
        if (Math.abs(bf) > 1) {
            logger.log("  Node " + node.value + " is now unbalanced (balance factor " + bf + ").");
        }
        return node;
    }

    /** Plain BST delete: no rotations, but heights are kept accurate. */
    public boolean deleteRaw(int value) {
        if (!contains(value)) {
            logger.log("Delete " + value + ": not found.");
            return false;
        }
        logger.log("Delete " + value + " (manual mode -- no auto rebalancing).");
        root = deleteRawRec(root, value);
        return true;
    }

    private AVLNode deleteRawRec(AVLNode node, int value) {
        if (node == null) return null;
        if (value < node.value) {
            node.left = deleteRawRec(node.left, value);
        } else if (value > node.value) {
            node.right = deleteRawRec(node.right, value);
        } else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                AVLNode successor = node.right;
                while (successor.left != null) successor = successor.left;
                node.value = successor.value;
                node.right = deleteRawRec(node.right, successor.value);
            }
        }
        if (node != null) {
            updateHeight(node);
        }
        return node;
    }

    /**
     * The core of the interactive demo: walk down to the node holding
     * {@code value} and, if it is unbalanced, rotate it back into shape
     * -- and only that node. Ancestors' heights are refreshed on the way
     * back up (a rotation changes subtree height), but ancestors are
     * NOT themselves rotated. That is what makes this "fix this one
     * node" instead of "re-balance the whole tree".
     *
     * Returns true if a rotation was actually performed.
     */
    public boolean fixNode(int value) {
        if (!contains(value)) {
            logger.log("Fix " + value + ": node not found.");
            return false;
        }
        int bfBefore = balanceFactorOf(value);
        if (Math.abs(bfBefore) <= 1) {
            logger.log("Node " + value + " is already balanced (balance factor " + bfBefore + "). Nothing to fix.");
            root = fixNodeRec(root, value); // still refresh heights, harmless
            return false;
        }
        logger.log("Fixing node " + value + " (balance factor " + bfBefore + ")...");
        root = fixNodeRec(root, value);
        logger.log("Node " + value + " fixed.");
        return true;
    }

    private AVLNode fixNodeRec(AVLNode node, int value) {
        if (node == null) return null;
        if (node.value == value) {
            return rebalance(node);
        }
        if (value < node.value) {
            node.left = fixNodeRec(node.left, value);
        } else {
            node.right = fixNodeRec(node.right, value);
        }
        updateHeight(node);
        return node;
    }

    /**
     * Repeatedly fixes every unbalanced node, bottom-up, until the whole
     * tree satisfies the AVL property. Used by the "Balance Whole Tree"
     * button as a convenient "fix everything" shortcut.
     */
    public void fixWholeTree() {
        logger.log("Balancing the whole tree, bottom-up...");
        root = fixWholeTreeRec(root);
        logger.log("Whole tree is now AVL-balanced.");
    }

    private AVLNode fixWholeTreeRec(AVLNode node) {
        if (node == null) return null;
        node.left = fixWholeTreeRec(node.left);
        node.right = fixWholeTreeRec(node.right);
        return rebalance(node);
    }

    // ------------------------------------------------------------------
    // Search / min / max
    // ------------------------------------------------------------------

    public boolean contains(int value) {
        AVLNode current = root;
        while (current != null) {
            if (current.value == value) return true;
            current = (value < current.value) ? current.left : current.right;
        }
        return false;
    }

    public boolean search(int value) {
        AVLNode current = root;
        while (current != null) {
            if (current.value == value) {
                logger.log("Search " + value + ": found it!");
                return true;
            }
            if (value < current.value) {
                logger.log("  " + value + " < " + current.value + " -> go left.");
                current = current.left;
            } else {
                logger.log("  " + value + " > " + current.value + " -> go right.");
                current = current.right;
            }
        }
        logger.log("Search " + value + ": not found.");
        return false;
    }

    public int balanceFactorOf(int value) {
        AVLNode current = root;
        while (current != null) {
            if (current.value == value) return balanceFactor(current);
            current = (value < current.value) ? current.left : current.right;
        }
        return 0;
    }

    public Integer findMin() {
        if (root == null) return null;
        AVLNode current = root;
        while (current.left != null) current = current.left;
        return current.value;
    }

    public Integer findMax() {
        if (root == null) return null;
        AVLNode current = root;
        while (current.right != null) current = current.right;
        return current.value;
    }

    // ------------------------------------------------------------------
    // Traversals
    // ------------------------------------------------------------------

    public List<Integer> inOrder() {
        List<Integer> out = new ArrayList<>();
        inOrderRec(root, out);
        return out;
    }

    private void inOrderRec(AVLNode node, List<Integer> out) {
        if (node == null) return;
        inOrderRec(node.left, out);
        out.add(node.value);
        inOrderRec(node.right, out);
    }
}
