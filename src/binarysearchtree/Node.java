package binarysearchtree;

/**
 * A single node of a plain Binary Search Tree.
 *
 * Kept intentionally simple (no height / balance bookkeeping) so it stays
 * a clean contrast against {@link avltree.AVLNode}, which needs the extra
 * fields for self-balancing.
 */
public class Node {
    public int value;
    public Node left;
    public Node right;

    public Node(int value) {
        this.value = value;
        this.left = null;
        this.right = null;
    }
}
