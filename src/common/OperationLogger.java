package common;

/**
 * A tiny callback the tree classes use to narrate what they are doing
 * step by step (comparisons, rotations, rebalancing decisions...).
 *
 * The GUI wires this to the on-screen "console" panel so the user can
 * watch the algorithm think. Keeping it as an interface (instead of just
 * calling System.out.println directly inside the trees) means the same
 * tree code can run headless, in unit tests, or in the GUI without any
 * change.
 */
public interface OperationLogger {

    /** A no-op logger, used when nobody is listening. */
    OperationLogger SILENT = message -> { };

    void log(String message);
}
