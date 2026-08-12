package avltree;

/**
 * A node of the AVL tree. Unlike the plain {@link binarysearchtree.Node},
 * this one caches its own height so balance factors can be computed in
 * O(1) instead of walking the subtree every time.
 */
public class AVLNode {
    public int value;
    public AVLNode left;
    public AVLNode right;
    public int height;

    public AVLNode(int value) {
        this.value = value;
        this.left = null;
        this.right = null;
        this.height = 0; // a fresh node is its own leaf -> height 0
    }
}
