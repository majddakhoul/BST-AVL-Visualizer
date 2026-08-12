package gui;

import common.OperationLogger;

import javax.swing.*;

/**
 * Bridges a tree's {@link OperationLogger} calls to the GUI: every logged
 * step (1) is printed to the {@link ConsolePanel} and (2) triggers a
 * canvas repaint, with a short pause, so the user watches the structure
 * change step by step instead of only seeing the final result.
 *
 * The pause only happens when this is called from a background thread
 * (see the *_WORKER usage in {@code BSTPanel} / {@code AVLPanel}) --
 * never on the Event Dispatch Thread, or the whole UI would freeze.
 */
public class LiveLogger implements OperationLogger {

    private final ConsolePanel console;
    private final Runnable onStep;
    private volatile int delayMs;

    public LiveLogger(ConsolePanel console, Runnable onStep, int delayMs) {
        this.console = console;
        this.onStep = onStep;
        this.delayMs = delayMs;
    }

    public void setDelayMs(int delayMs) {
        this.delayMs = delayMs;
    }

    @Override
    public void log(String message) {
        console.log(message);
        if (onStep != null) {
            SwingUtilities.invokeLater(onStep);
        }
        if (delayMs > 0 && !SwingUtilities.isEventDispatchThread()) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
