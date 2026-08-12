package binarysearchtree;

import common.OperationLogger;

import java.util.ArrayList;
import java.util.List;

/**
 * A classic, unbalanced Binary Search Tree.
 *
 * This is deliberately the "naive" tree: insert always walks left/right by
 * comparison and never rebalances, so repeated ascending/descending inserts
 * degrade it into a linked list. That's the whole point of putting it next
 * to {@link avltree.AVLTree} in this project -- the visualizer lets you see
 * the two behave differently on the exact same input.
 */
public class BinarySearchTree {

    private Node root;
    private OperationLogger logger = OperationLogger.SILENT;

    public BinarySearchTree() {
    }

    public BinarySearchTree(Node root) {
        this.root = root;
    }

    public void setLogger(OperationLogger logger) {
        this.logger = (logger != null) ? logger : OperationLogger.SILENT;
    }

    public Node getRoot() {
        return root;
    }

    public void setRoot(Node root) {
        this.root = root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public void clear() {
        root = null;
        logger.log("Tree cleared.");
    }

    // ------------------------------------------------------------------
    // Insert
    // ------------------------------------------------------------------

    /** Returns true if the value was inserted, false if it already existed. */
    public boolean insert(int value) {
        if (contains(value)) {
            logger.log("Insert " + value + ": already present, skipped (no duplicates).");
            return false;
        }
        logger.log("Insert " + value + ": starting from the root.");
        root = insertRec(root, value);
        logger.log("Insert " + value + ": done.");
        return true;
    }

    private Node insertRec(Node node, int value) {
        if (node == null) {
            logger.log("  Found an empty spot -> creating node " + value + ".");
            return new Node(value);
        }
        if (value < node.value) {
            logger.log("  " + value + " < " + node.value + " -> go left.");
            node.left = insertRec(node.left, value);
        } else {
            logger.log("  " + value + " > " + node.value + " -> go right.");
            node.right = insertRec(node.right, value);
        }
        return node;
    }

    // ------------------------------------------------------------------
    // Search
    // ------------------------------------------------------------------

    public boolean contains(int value) {
        return containsRec(root, value);
    }

    private boolean containsRec(Node node, int value) {
        if (node == null) {
            return false;
        }
        if (node.value == value) {
            return true;
        }
        return value < node.value ? containsRec(node.left, value) : containsRec(node.right, value);
    }

    /** Same as {@link #contains(int)} but narrates the walk into the logger. */
    public boolean search(int value) {
        Node current = root;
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

    // ------------------------------------------------------------------
    // Delete
    // ------------------------------------------------------------------

    public boolean delete(int value) {
        if (!contains(value)) {
            logger.log("Delete " + value + ": not found, nothing to do.");
            return false;
        }
        logger.log("Delete " + value + ": starting.");
        root = deleteRec(root, value);
        logger.log("Delete " + value + ": done.");
        return true;
    }

    private Node deleteRec(Node node, int value) {
        if (node == null) {
            return null;
        }
        if (value < node.value) {
            node.left = deleteRec(node.left, value);
        } else if (value > node.value) {
            node.right = deleteRec(node.right, value);
        } else {
            logger.log("  Found " + value + ".");
            if (node.left == null && node.right == null) {
                logger.log("  Leaf node -> simply remove it.");
                return null;
            }
            if (node.left == null) {
                logger.log("  Only a right child -> promote it.");
                return node.right;
            }
            if (node.right == null) {
                logger.log("  Only a left child -> promote it.");
                return node.left;
            }
            logger.log("  Two children -> find in-order successor (min of right subtree).");
            Node successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            logger.log("  Successor is " + successor.value + "; copy its value up.");
            node.value = successor.value;
            node.right = deleteRec(node.right, successor.value);
        }
        return node;
    }

    // ------------------------------------------------------------------
    // Min / Max / Height / Size
    // ------------------------------------------------------------------

    public Integer findMin() {
        if (root == null) {
            return null;
        }
        Node current = root;
        while (current.left != null) {
            current = current.left;
        }
        return current.value;
    }

    public Integer findMax() {
        if (root == null) {
            return null;
        }
        Node current = root;
        while (current.right != null) {
            current = current.right;
        }
        return current.value;
    }

    public int height() {
        return heightRec(root);
    }

    private int heightRec(Node node) {
        if (node == null) {
            return -1;
        }
        return 1 + Math.max(heightRec(node.left), heightRec(node.right));
    }

    public int size() {
        return sizeRec(root);
    }

    private int sizeRec(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + sizeRec(node.left) + sizeRec(node.right);
    }

    // ------------------------------------------------------------------
    // Traversals (used by the GUI to list/export the tree)
    // ------------------------------------------------------------------

    public List<Integer> inOrder() {
        List<Integer> out = new ArrayList<>();
        inOrderRec(root, out);
        return out;
    }

    private void inOrderRec(Node node, List<Integer> out) {
        if (node == null) return;
        inOrderRec(node.left, out);
        out.add(node.value);
        inOrderRec(node.right, out);
    }

    public List<Integer> preOrder() {
        List<Integer> out = new ArrayList<>();
        preOrderRec(root, out);
        return out;
    }

    private void preOrderRec(Node node, List<Integer> out) {
        if (node == null) return;
        out.add(node.value);
        preOrderRec(node.left, out);
        preOrderRec(node.right, out);
    }

    public List<Integer> postOrder() {
        List<Integer> out = new ArrayList<>();
        postOrderRec(root, out);
        return out;
    }

    private void postOrderRec(Node node, List<Integer> out) {
        if (node == null) return;
        postOrderRec(node.left, out);
        postOrderRec(node.right, out);
        out.add(node.value);
    }

    // ------------------------------------------------------------------
    // Validation & rebuild-balanced (handy "one click fix" for plain BST)
    // ------------------------------------------------------------------

    public boolean isValidBST() {
        return validate(root, null, null);
    }

    private boolean validate(Node node, Integer lower, Integer upper) {
        if (node == null) {
            return true;
        }
        if ((lower != null && node.value <= lower) || (upper != null && node.value >= upper)) {
            return false;
        }
        return validate(node.left, lower, node.value) && validate(node.right, node.value, upper);
    }

    /**
     * Rebuilds the tree from its sorted (in-order) values into a
     * perfectly balanced shape. This is *not* an AVL tree (no rotations,
     * no self-maintaining invariant) -- it is a one-shot reconstruction,
     * useful for a "balance now" button on the plain BST view.
     */
    public void rebuildBalanced() {
        List<Integer> sorted = inOrder();
        logger.log("Rebuilding a balanced shape from " + sorted.size() + " values (pick the middle each time).");
        root = buildBalanced(sorted, 0, sorted.size() - 1);
        logger.log("Rebuild complete.");
    }

    private Node buildBalanced(List<Integer> sorted, int start, int end) {
        if (start > end) {
            return null;
        }
        int mid = (start + end) / 2;
        Node node = new Node(sorted.get(mid));
        node.left = buildBalanced(sorted, start, mid - 1);
        node.right = buildBalanced(sorted, mid + 1, end);
        return node;
    }
}
