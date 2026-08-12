package gui;

/**
 * A drawing-only representation of a tree node.
 *
 * {@link TreeCanvas} does not know anything about
 * {@code binarysearchtree.Node} or {@code avltree.AVLNode} -- both panels
 * convert their real tree into a small graph of these before painting.
 * That keeps the canvas reusable for both trees (and any future one).
 */
public class VisualNode {
    public final int value;
    public VisualNode left;
    public VisualNode right;

    /** Small extra text drawn under the value, e.g. "h:2 bf:-2". Optional. */
    public String subLabel;

    /** Drawn with a warning color when true (e.g. |balance factor| > 1). */
    public boolean unbalanced;

    /** Drawn with a selection ring when true (the node the user picked to fix). */
    public boolean selected;

    /** Drawn with a brief highlight flash when true (the node just touched by an operation). */
    public boolean justTouched;

    public VisualNode(int value) {
        this.value = value;
    }
}
