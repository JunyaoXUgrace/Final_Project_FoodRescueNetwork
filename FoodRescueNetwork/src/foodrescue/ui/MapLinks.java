package foodrescue.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Shared "View on map" popup used by every screen that shows an address.
 * Shows the address on a real OpenStreetMap street map inside the app,
 * with a button to open the same place in Google Maps.
 */
public final class MapLinks {

    private static final String SEARCH_URL = "https://www.google.com/maps/search/?api=1&query=";
    private static final Color PRIMARY = new Color(40, 84, 71);
    private static final Color SAGE = new Color(111, 148, 127);
    private static final Color BORDER = new Color(199, 213, 201);
    private static final Color DARK = new Color(11, 33, 24);
    private static final Color RED = new Color(184, 58, 52);
    private static final String FONT = "Helvetica Neue";

    private MapLinks() {
    }

    public static void open(Component parent, String address) {
        if (address == null || address.isBlank()) {
            JOptionPane.showMessageDialog(parent, "This record has no address to show on the map.", "View on map", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        createDialog(owner, address.strip()).setVisible(true);
    }

    public static void openInBrowser(Component parent, String address) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            JOptionPane.showMessageDialog(parent, "This computer cannot open a web browser.", "View on map", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Desktop.getDesktop().browse(new URI(SEARCH_URL + URLEncoder.encode(address.strip(), StandardCharsets.UTF_8)));
        } catch (IOException | URISyntaxException | UnsupportedOperationException | SecurityException e) {
            JOptionPane.showMessageDialog(parent, "The map could not be opened. Check the internet connection and try again.", "View on map", JOptionPane.ERROR_MESSAGE);
        }
    }

    static JDialog createDialog(Window owner, String address) {
        JDialog dialog = new JDialog(owner, "View on map", JDialog.ModalityType.APPLICATION_MODAL);
        AddressMap map = new AddressMap(address);
        map.setPreferredSize(new Dimension(860, 520));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JLabel title = new JLabel(address);
        title.setFont(new Font(FONT, Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.CENTER);
        JLabel status = new JLabel("Finding the address...");
        status.setFont(new Font(FONT, Font.PLAIN, 13));
        status.setForeground(new Color(214, 228, 218));
        header.add(status, BorderLayout.SOUTH);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(new Color(238, 242, 234));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));
        JLabel hint = new JLabel("Drag to move, scroll to zoom, Reset view to go back.");
        hint.setFont(new Font(FONT, Font.PLAIN, 12));
        hint.setForeground(new Color(104, 122, 112));
        footer.add(hint, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton btnReset = button("Reset view", SAGE, DARK);
        btnReset.addActionListener(e -> map.resetView());
        JButton btnGoogle = button("Open in Google Maps", SAGE, DARK);
        btnGoogle.addActionListener(e -> openInBrowser(dialog, address));
        JButton btnClose = button("Close", PRIMARY, Color.WHITE);
        btnClose.addActionListener(e -> dialog.dispose());
        buttons.add(btnReset);
        buttons.add(btnGoogle);
        buttons.add(btnClose);
        footer.add(buttons, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(map, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.pack();
        dialog.setLocationRelativeTo(owner);

        new SwingWorker<double[], Void>() {
            @Override
            protected double[] doInBackground() {
                return GeoService.geocode(address);
            }

            @Override
            protected void done() {
                double[] point = null;
                try {
                    point = get();
                } catch (Exception e) {
                    point = null;
                }
                if (point == null) {
                    status.setText("This address could not be found on the map. Try Open in Google Maps.");
                    map.setPoint(null);
                } else {
                    status.setText(String.format("Found at %.5f, %.5f", point[0], point[1]));
                    map.setPoint(point);
                }
            }
        }.execute();
        return dialog;
    }

    static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font(FONT, Font.BOLD, 13));
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setFocusPainted(false);
        return button;
    }

    private static final class AddressMap extends RealMapPanel {
        private final String address;
        private double[] point;

        AddressMap(String address) {
            this.address = address;
        }

        void setPoint(double[] point) {
            this.point = point;
            if (point != null) {
                setCenter(point[0], point[1], 16);
            } else {
                setCenter(42.3601, -71.0589, 12);
            }
            repaint();
        }

        @Override
        protected void paintOverlay(Graphics2D g2) {
            if (point == null) {
                return;
            }
            Point2D p = toScreen(point[0], point[1]);
            double x = p.getX();
            double y = p.getY();
            g2.setColor(new Color(184, 58, 52, 50));
            g2.fill(new Ellipse2D.Double(x - 26, y - 13, 52, 26));
            Path2D pin = new Path2D.Double();
            pin.moveTo(x, y);
            pin.curveTo(x - 6, y - 12, x - 16, y - 18, x - 16, y - 30);
            pin.curveTo(x - 16, y - 40, x - 9, y - 46, x, y - 46);
            pin.curveTo(x + 9, y - 46, x + 16, y - 40, x + 16, y - 30);
            pin.curveTo(x + 16, y - 18, x + 6, y - 12, x, y);
            g2.setColor(RED);
            g2.fill(pin);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(pin);
            g2.fill(new Ellipse2D.Double(x - 5, y - 35, 10, 10));
            g2.setFont(new Font(FONT, Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(address) + 16;
            g2.setColor(new Color(255, 255, 255, 240));
            g2.fill(new RoundRectangle2D.Double(x - tw / 2.0, y + 6, tw, 22, 10, 10));
            g2.setColor(BORDER);
            g2.draw(new RoundRectangle2D.Double(x - tw / 2.0, y + 6, tw, 22, 10, 10));
            g2.setColor(DARK);
            g2.drawString(address, (float) (x - tw / 2.0 + 8), (float) (y + 21));
        }
    }
}
