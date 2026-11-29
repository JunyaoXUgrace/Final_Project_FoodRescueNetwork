package foodrescue.ui;

import java.awt.Component;
import javax.swing.JOptionPane;

/** Shared Component — Ownership TBD. Call from Swing's event thread with a user-facing message. */
public final class Dialogs {
    private Dialogs() {}

    public static void error(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void warning(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }
}
