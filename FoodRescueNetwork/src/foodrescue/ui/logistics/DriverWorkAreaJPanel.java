package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.PickupRequest;
import foodrescue.service.LogisticsService;
import foodrescue.ui.Dialogs;
import foodrescue.ui.Theme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import foodrescue.ui.MapLinks;
import foodrescue.ui.ItemTrackerDialog;

// Primary Owner: Neelaveni Ambati. Driver: assigned trips, pickup, delivery and failure reports.
// Route new business actions through LogisticsService using the signed-in system and account.
public final class DriverWorkAreaJPanel extends JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final LogisticsService logistics;
    private List<PickupRequest> trips = List.of();

    private final JTable tblTrips = new JTable();
    private final JButton btnPickedUp = new JButton("Mark Picked Up");
    private final JButton btnDelivered = new JButton("Mark Delivered");
    private final JButton btnReportFailure = new JButton("Report Failure");
    private final JButton btnManageProfile = new JButton("Manage Profile");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnViewMap = new JButton("View on map");
    private final JButton btnTrackItem = new JButton("Track item");
    private final JTextField txtFailureReason = new JTextField(28);

    public DriverWorkAreaJPanel() {
        this(null, null);
    }

    public DriverWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        this.logistics = system == null ? null : new LogisticsService(system);
        buildScreen();
        tblTrips.setModel(new DefaultTableModel(
                new Object[]{"Pickup ID", "Food", "Lbs", "Pickup address", "Status", "Failure reason"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        refreshTable();
        Theme.apply(this);
    }

    // ------------------------------------------------------------------ layout
    private void buildScreen() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout());
        JPanel words = new JPanel();
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("My Trips");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = new JLabel("Mark a trip picked up or delivered, or report why it failed.");
        subtitle.setForeground(Theme.MUTED);
        words.add(title);
        words.add(subtitle);
        header.add(words, BorderLayout.WEST);
        btnRefresh.setToolTipText("Reload the trips and clear the selection");
        btnRefresh.addActionListener(e -> {
            refreshTable();
            tblTrips.clearSelection();
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(btnRefresh);
        right.add(btnManageProfile);
        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setBorder(BorderFactory.createTitledBorder("Assigned trips"));
        tblTrips.setRowHeight(24);
        tblTrips.setFillsViewportHeight(true);
        tblTrips.setAutoCreateRowSorter(true);
        tblTrips.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tblTrips);
        scroll.setPreferredSize(new Dimension(600, 160));
        scroll.setMinimumSize(new Dimension(200, 80));
        section.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 3;
        JPanel trip = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        trip.add(btnPickedUp);
        trip.add(btnDelivered);
        trip.add(btnViewMap);
        trip.add(btnTrackItem);
        actions.add(trip, c);

        c.gridy = 1;
        c.gridwidth = 1;
        actions.add(new JLabel("Failure reason:"), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        actions.add(txtFailureReason, c);
        c.gridx = 2;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        actions.add(btnReportFailure, c);
        section.add(actions, BorderLayout.SOUTH);
        add(section, BorderLayout.CENTER);

        btnPickedUp.addActionListener(e -> markPickedUp());
        btnDelivered.addActionListener(e -> markDelivered());
        btnReportFailure.addActionListener(e -> reportFailure());
        btnViewMap.setToolTipText("Open the pickup address for the selected trip in Google Maps");
        btnViewMap.addActionListener(e -> viewOnMap());
        btnTrackItem.setToolTipText("Follow this food from donor to food bank on a live map");
        btnTrackItem.addActionListener(e -> trackItem());
        txtFailureReason.addActionListener(e -> reportFailure());
        btnManageProfile.addActionListener(e -> foodrescue.ui.donor.DonorProfileDialog.showDialog(this, account));
    }

    // ------------------------------------------------------------------ data
    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) tblTrips.getModel();
        model.setRowCount(0);
        trips = List.of();
        if (logistics == null) {
            return;
        }
        try {
            trips = logistics.getMyTrips(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load trips", ex.getMessage());
            return;
        }
        for (PickupRequest pickup : trips) {
            FoodListing listing = pickup.getListing();
            model.addRow(new Object[]{pickup.getId(), listing.getName(), listing.getQuantityLbs(),
                pickup.getPickupAddress(), pickup.getStatus(),
                pickup.getFailureReason() == null ? "" : pickup.getFailureReason()});
        }
    }

    private PickupRequest selectedTrip() {
        int row = tblTrips.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a trip", "Select a trip in the table first.");
            return null;
        }
        return trips.get(tblTrips.convertRowIndexToModel(row));
    }

    private void reportFailure() {
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        try {
            logistics.reportFailure(account, pickup, txtFailureReason.getText());
            txtFailureReason.setText("");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot report failure", ex.getMessage());
        }
        refreshTable();
    }

    private void markPickedUp() {
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        try {
            logistics.markPickedUp(account, pickup);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot mark picked up", ex.getMessage());
        }
        refreshTable();
    }

    private void markDelivered() {
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        try {
            logistics.markDelivered(account, pickup);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot mark delivered", ex.getMessage());
        }
        refreshTable();
    }

    private void viewOnMap() {
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        MapLinks.open(this, pickup.getPickupAddress());
    }

    private void trackItem() {
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        ItemTrackerDialog.open(this, system, pickup.getListing());
    }
}
