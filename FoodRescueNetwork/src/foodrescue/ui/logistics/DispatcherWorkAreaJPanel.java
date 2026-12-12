package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DriverProfile;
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
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import foodrescue.ui.MapLinks;
import foodrescue.ui.ItemTrackerDialog;

// Primary Owner: Neelaveni Ambati. Dispatcher: driver records and driver assignment.
// Route new business actions through LogisticsService using the signed-in system and account.
public final class DispatcherWorkAreaJPanel extends JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final LogisticsService logistics;
    private List<DriverProfile> drivers = List.of();
    private List<UserAccount> unregistered = List.of();
    private List<PickupRequest> pickups = List.of();
    private List<DriverProfile> assignable = List.of();

    private final JTable tblDrivers = new JTable();
    private final JTable tblPickups = new JTable();
    private final JComboBox<String> cmbDriverAccount = new JComboBox<>();
    private final JComboBox<String> cmbAssignDriver = new JComboBox<>();
    private final JTextField txtPhone = new JTextField(14);
    private final JLabel lblPhoneError = new JLabel(" ");
    private final JCheckBox chkAvailable = new JCheckBox("Available", true);
    private final JCheckBox chkActive = new JCheckBox("Active", true);
    private final JButton btnCreateDriver = new JButton("Create Driver");
    private final JButton btnUpdateDriver = new JButton("Update Driver");
    private final JButton btnAssign = new JButton("Assign Driver");
    private final JButton btnManageProfile = new JButton("Manage Profile");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnViewMap = new JButton("View on map");
    private final JButton btnTrackItem = new JButton("Track item");

    public DispatcherWorkAreaJPanel() {
        this(null, null);
    }

    public DispatcherWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        this.logistics = system == null ? null : new LogisticsService(system);
        buildScreen();
        tblDrivers.setModel(new DefaultTableModel(
                new Object[]{"Driver ID", "Name", "Username", "Phone", "Available", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblDrivers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        tblPickups.setModel(new DefaultTableModel(
                new Object[]{"Pickup ID", "Food", "Lbs", "Pickup address", "Food bank", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        refreshDrivers();
        refreshPickups();
        PhoneFieldSupport.install(txtPhone, lblPhoneError, this::updateButtons);
        updateButtons();
        Theme.apply(this);
    }

    // ------------------------------------------------------------------ layout
    private void buildScreen() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        add(buildHeader(), BorderLayout.NORTH);

        // Two equal sections. The tables take whatever height is left, so the
        // buttons under them stay visible at any window size.
        JPanel sections = new JPanel(new GridLayout(2, 1, 0, 12));
        sections.add(buildDriversSection());
        sections.add(buildAssignSection());
        add(sections, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel words = new JPanel();
        words.setLayout(new javax.swing.BoxLayout(words, javax.swing.BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Dispatch");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setForeground(Theme.PRIMARY);
        JLabel subtitle = new JLabel("Register drivers, then assign each requested pickup to an available driver.");
        subtitle.setForeground(Theme.MUTED);
        words.add(title);
        words.add(subtitle);
        header.add(words, BorderLayout.WEST);
        btnManageProfile.addActionListener(e -> foodrescue.ui.donor.DonorProfileDialog.showDialog(this, account));
        btnRefresh.setToolTipText("Reload both tables and clear the selection");
        btnRefresh.addActionListener(e -> refreshAll());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.add(btnRefresh);
        right.add(btnManageProfile);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel buildDriversSection() {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setBorder(BorderFactory.createTitledBorder("Drivers"));
        section.add(tableScroll(tblDrivers), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Driver login:"), c);
        c.gridx = 1;
        cmbDriverAccount.setPrototypeDisplayValue("Driver Name Here (driver.username)");
        form.add(cmbDriverAccount, c);
        c.gridx = 2;
        form.add(new JLabel("Phone:"), c);
        c.gridx = 3;
        form.add(txtPhone, c);
        c.gridx = 4;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        lblPhoneError.setForeground(Theme.MUTED);
        form.add(lblPhoneError, c);

        c.gridx = 0;
        c.gridy = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.gridwidth = 5;
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.add(chkAvailable);
        row.add(chkActive);
        row.add(btnCreateDriver);
        row.add(btnUpdateDriver);
        form.add(row, c);
        section.add(form, BorderLayout.SOUTH);

        btnCreateDriver.addActionListener(e -> createDriver());
        btnUpdateDriver.addActionListener(e -> updateDriver());
        return section;
    }

    private JPanel buildAssignSection() {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setBorder(BorderFactory.createTitledBorder("Pickups waiting for a driver"));
        section.add(tableScroll(tblPickups), BorderLayout.CENTER);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        row.add(new JLabel("Assign selected pickup to:"));
        cmbAssignDriver.setPrototypeDisplayValue("Driver Name Here (617-555-0100)");
        row.add(cmbAssignDriver);
        row.add(btnAssign);
        JPanel mapRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        mapRow.add(btnViewMap);
        mapRow.add(btnTrackItem);
        JPanel actions = new JPanel(new GridLayout(2, 1, 0, 4));
        actions.add(row);
        actions.add(mapRow);
        section.add(actions, BorderLayout.SOUTH);

        btnAssign.addActionListener(e -> assignDriver());
        btnViewMap.setToolTipText("Show the pickup address for the selected pickup on a map");
        btnViewMap.addActionListener(e -> viewOnMap());
        btnTrackItem.setToolTipText("Follow this food from donor to food bank on a live map");
        btnTrackItem.addActionListener(e -> trackItem());
        return section;
    }

    private static JScrollPane tableScroll(JTable table) {
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(600, 90));
        scroll.setMinimumSize(new Dimension(200, 60));
        return scroll;
    }

    // ------------------------------------------------------------------ data
    private void refreshDrivers() {
        DefaultTableModel model = (DefaultTableModel) tblDrivers.getModel();
        model.setRowCount(0);
        drivers = List.of();
        unregistered = List.of();
        if (logistics == null) {
            return;
        }
        try {
            drivers = logistics.getDrivers(account);
            unregistered = logistics.getUnregisteredDriverAccounts(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load drivers", ex.getMessage());
            return;
        }
        for (DriverProfile driver : drivers) {
            UserAccount login = driver.getAccount();
            model.addRow(new Object[]{driver.getId(), login.getDisplayName(), login.getUsername(),
                driver.getPhone(), driver.isAvailable(), driver.isActive()});
        }
        String[] names = unregistered.stream()
                .map(login -> login.getDisplayName() + " (" + login.getUsername() + ")")
                .toArray(String[]::new);
        cmbDriverAccount.setModel(new DefaultComboBoxModel<>(names));
    }

    /** Reloads both tables, clears any selected rows and resets the driver form. */
    private void refreshAll() {
        refreshDrivers();
        refreshPickups();
        tblDrivers.clearSelection();
        tblPickups.clearSelection();
        txtPhone.setText("");
        chkAvailable.setSelected(true);
        chkActive.setSelected(true);
        updateButtons();
    }

    private void fillFormFromSelection() {
        int row = tblDrivers.getSelectedRow();
        if (row < 0) {
            return;
        }
        DriverProfile driver = drivers.get(tblDrivers.convertRowIndexToModel(row));
        txtPhone.setText(driver.getPhone());
        chkAvailable.setSelected(driver.isAvailable());
        chkActive.setSelected(driver.isActive());
    }

    private void updateButtons() {
        boolean valid = PhoneFieldSupport.isValid(txtPhone.getText());
        btnCreateDriver.setEnabled(valid);
        btnUpdateDriver.setEnabled(valid);
    }

    private void refreshPickups() {
        DefaultTableModel model = (DefaultTableModel) tblPickups.getModel();
        model.setRowCount(0);
        pickups = List.of();
        assignable = List.of();
        if (logistics == null) {
            return;
        }
        try {
            pickups = logistics.getRequestedPickups(account);
            assignable = logistics.getAssignableDrivers(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load pickups", ex.getMessage());
            return;
        }
        for (PickupRequest pickup : pickups) {
            FoodListing listing = pickup.getListing();
            model.addRow(new Object[]{pickup.getId(), listing.getName(), listing.getQuantityLbs(),
                pickup.getPickupAddress(), pickup.getFoodBank().getName(), pickup.getStatus()});
        }
        String[] names = assignable.stream()
                .map(driver -> driver.getAccount().getDisplayName() + " (" + driver.getPhone() + ")")
                .toArray(String[]::new);
        cmbAssignDriver.setModel(new DefaultComboBoxModel<>(names));

    }

    // ------------------------------------------------------------------ actions
    private void updateDriver() {
        int row = tblDrivers.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a driver", "Select a driver in the table first.");
            return;
        }
        DriverProfile driver = drivers.get(tblDrivers.convertRowIndexToModel(row));
        try {
            logistics.updateDriver(account, driver, txtPhone.getText(),
                    chkAvailable.isSelected(), chkActive.isSelected());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot update driver", ex.getMessage());
        }
        refreshDrivers();
        refreshPickups();
    }

    private void createDriver() {
        int index = cmbDriverAccount.getSelectedIndex();
        if (index < 0) {
            Dialogs.error(this, "No driver login", "There is no driver login left to register.");
            return;
        }
        try {
            logistics.createDriver(account, unregistered.get(index), txtPhone.getText(),
                    chkAvailable.isSelected(), chkActive.isSelected());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot create driver", ex.getMessage());
        }
        refreshDrivers();
        refreshPickups();
    }

    private void assignDriver() {
        int row = tblPickups.getSelectedRow();
        int index = cmbAssignDriver.getSelectedIndex();
        if (row < 0) {
            Dialogs.error(this, "Select a pickup", "Select a pickup in the table first.");
            return;
        }
        if (index < 0) {
            Dialogs.error(this, "No driver available", "No active, available driver to assign.");
            return;
        }
        try {
            logistics.assignDriver(account, pickups.get(tblPickups.convertRowIndexToModel(row)),
                    assignable.get(index));
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot assign driver", ex.getMessage());
        }
        refreshPickups();
        refreshDrivers();
    }

    private void viewOnMap() {
        int row = tblPickups.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a pickup", "Select a pickup in the table first.");
            return;
        }
        MapLinks.open(this, pickups.get(tblPickups.convertRowIndexToModel(row)).getPickupAddress());
    }

    private void trackItem() {
        int row = tblPickups.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a pickup", "Select a pickup in the table first.");
            return;
        }
        ItemTrackerDialog.open(this, system, pickups.get(tblPickups.convertRowIndexToModel(row)).getListing());
    }
}
