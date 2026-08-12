package gui;

import common.OperationLogger;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A scrolling, terminal-styled log that shows the user exactly what the
 * algorithm is doing, step by step, as it does it. Wired to the tree
 * classes via {@link OperationLogger} so the trees never need to know a
 * GUI exists.
 */
public class ConsolePanel extends JPanel implements OperationLogger {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextArea textArea = new JTextArea();

    public ConsolePanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Console"));

        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        textArea.setBackground(new Color(15, 23, 42));
        textArea.setForeground(new Color(226, 232, 240));
        textArea.setCaretColor(Color.WHITE);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(320, 200));
        add(scroll, BorderLayout.CENTER);

        JButton clearButton = new JButton("Clear console");
        clearButton.addActionListener(e -> textArea.setText(""));
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(clearButton);
        add(south, BorderLayout.SOUTH);

        log("Ready.");
    }

    @Override
    public void log(String message) {
        String line = "[" + LocalTime.now().format(TIME_FORMAT) + "] " + message + "\n";
        if (SwingUtilities.isEventDispatchThread()) {
            appendLine(line);
        } else {
            SwingUtilities.invokeLater(() -> appendLine(line));
        }
    }

    private void appendLine(String line) {
        textArea.append(line);
        textArea.setCaretPosition(textArea.getDocument().getLength());
    }
}
