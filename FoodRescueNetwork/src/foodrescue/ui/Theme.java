package foodrescue.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Rectangle;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Soft Sage colors shared by the screens. Call {@link #apply(Container)} once
 * after a screen is built. It recolors plain panels, tables, scroll panes, tabs
 * and buttons, so a component that already has its own color keeps it.
 *
 * Buttons and table headers are painted by this class, not by the look and
 * feel, so they look the same on Windows, macOS and Linux. (The macOS look and
 * feel ignores a button's background color, which left white text on a white
 * button.)
 */
public final class Theme {

    public static final Color PRIMARY = new Color(0x285447);
    public static final Color SAGE = new Color(0x6F947F);
    public static final Color BACKGROUND = new Color(0xEEF2EA);
    public static final Color SIDEBAR = new Color(0xDDE7DD);
    public static final Color BORDER = new Color(0xC7D5C9);
    public static final Color MUTED = new Color(0x687A70);
    public static final Color WHITE = Color.WHITE;

    /** Row highlight: light sage with dark text, as in the Shared Work Queue. */
    public static final Color SELECTION = new Color(0xC7D5C9);
    public static final Color SELECTION_TEXT = new Color(0x1B2B24);

    private static final Color BUTTON_HOVER = new Color(0x356A58);
    private static final Color BUTTON_DISABLED = new Color(0xC7D5C9);

    private Theme() {
    }

    public static void apply(Container root) {
        Color defaultPanel = UIManager.getColor("Panel.background");
        paint(root, defaultPanel);
    }

    /** Paints one button in the theme style: dark green with white bold text. */
    public static void styleButton(JButton button) {
        button.setUI(new SageButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.addChangeListener(e -> colorFor(button));
        colorFor(button);
    }

    private static void colorFor(AbstractButton button) {
        ButtonModel model = button.getModel();
        Color background;
        Color foreground;
        if (!model.isEnabled()) {
            background = BUTTON_DISABLED;
            foreground = MUTED;
        } else if (model.isPressed()) {
            background = SAGE;
            foreground = WHITE;
        } else if (model.isRollover()) {
            background = BUTTON_HOVER;
            foreground = WHITE;
        } else {
            background = PRIMARY;
            foreground = WHITE;
        }
        if (!background.equals(button.getBackground())) {
            button.setBackground(background);
        }
        if (!foreground.equals(button.getForeground())) {
            button.setForeground(foreground);
        }
    }

    /** Button UI that always paints its own background and text color. */
    private static final class SageButtonUI extends BasicButtonUI {

        @Override
        protected void paintText(Graphics g, AbstractButton b, Rectangle textRect, String text) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(b.getForeground());
            g2.setFont(b.getFont());
            FontMetrics metrics = g2.getFontMetrics();
            g2.drawString(text, textRect.x, textRect.y + metrics.getAscent());
            g2.dispose();
        }
    }

    /** Dark green header with bold white text, like the Shared Work Queue. */
    private static final class HeaderRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(PRIMARY);
            setForeground(WHITE);
            setFont(getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, SAGE));
            return this;
        }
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
            table.setSelectionBackground(SELECTION);
            table.setSelectionForeground(SELECTION_TEXT);
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.setDefaultRenderer(new HeaderRenderer());
            }
        } else if (c instanceof JButton button) {
            styleButton(button);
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
