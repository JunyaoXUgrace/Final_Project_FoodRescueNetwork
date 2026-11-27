package foodrescue.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

final class Theme {
    static final Color INK = new Color(32, 49, 43);
    static final Color MUTED = new Color(76, 94, 85);
    static final Color GREEN = new Color(32, 91, 70);
    static final Color PAPER = new Color(247, 248, 244);
    static final Color SIDEBAR = new Color(232, 240, 232);
    static final Color LINE = new Color(202, 215, 205);

    private Theme() {}

    static JPanel column(Color bg) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(bg);
        return panel;
    }

    static JLabel label(String value, int size, boolean bold, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static JButton primary(String title) {
        JButton button = new JButton(title);
        button.setBackground(GREEN);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(10, 17, 10, 17));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(29);
        table.setGridColor(LINE);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }
}
