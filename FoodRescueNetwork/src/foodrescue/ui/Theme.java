package foodrescue.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.JTableHeader;

/**
 * Soft Sage colors shared by the screens. Call {@link #apply(Container)} once
 * after a screen is built. It only recolors plain panels, tables, scroll panes,
 * tabs and buttons, so a component that already has its own color keeps it.
 */
public final class Theme {

    public static final Color PRIMARY = new Color(0x285447);
    public static final Color SAGE = new Color(0x6F947F);
    public static final Color BACKGROUND = new Color(0xEEF2EA);
    public static final Color SIDEBAR = new Color(0xDDE7DD);
    public static final Color BORDER = new Color(0xC7D5C9);
    public static final Color MUTED = new Color(0x687A70);
    public static final Color WHITE = Color.WHITE;

    private Theme() {
    }

    public static void apply(Container root) {
        Color defaultPanel = UIManager.getColor("Panel.background");
        paint(root, defaultPanel);
    }

    private static void paint(Component c, Color defaultPanel) {
        if (c instanceof JTabbedPane tabs) {
            tabs.setBackground(SIDEBAR);
            tabs.setForeground(PRIMARY);
        } else if (c instanceof JScrollPane scroll) {
            scroll.setBorder(BorderFactory.createLineBorder(BORDER));
            scroll.getViewport().setBackground(WHITE);
        } else if (c instanceof JTable table) {
            table.setGridColor(BORDER);
            table.setSelectionBackground(SAGE);
            table.setSelectionForeground(WHITE);
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.setBackground(SIDEBAR);
                header.setForeground(PRIMARY);
            }
        } else if (c instanceof JButton button) {
            button.setBackground(PRIMARY);
            button.setForeground(WHITE);
            button.setFocusPainted(false);
        } else if (c instanceof JPanel panel) {
            Color current = panel.getBackground();
            if (current == null || current.equals(defaultPanel)) {
                panel.setBackground(BACKGROUND);
            }
        }
        if (c instanceof Container container) {
            for (Component child : container.getComponents()) {
                paint(child, defaultPanel);
            }
        }
    }
}
