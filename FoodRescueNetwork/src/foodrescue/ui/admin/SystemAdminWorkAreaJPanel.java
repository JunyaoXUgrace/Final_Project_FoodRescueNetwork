package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.EnterpriseType;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.UserAccount;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.AdministrationService;
import foodrescue.service.NetworkReportingService;
import foodrescue.service.ReportingService.Summary;
import foodrescue.ui.Dialogs;
import java.awt.BorderLayout;
import foodrescue.ui.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Primary Owner: Neelaveni Ambati. System Administration: networks, enterprises
 * and the system report. Every action goes through AdministrationService or
 * NetworkReportingService; this class only shows the results and reports
 * errors.
 */
public final class SystemAdminWorkAreaJPanel extends JPanel {

    // One place to change the look. The team can agree on a final palette later.
    private static final Color HEADER_BACKGROUND = Theme.SIDEBAR;
    private static final Color HEADING = Theme.PRIMARY;
    private static final Color MUTED = Theme.MUTED;
    private static final Color GOOD = new Color(0x1B6E3C);

    private final EcoSystem system;
    private final UserAccount account;
    private final AdministrationService admin;
    private final NetworkReportingService reports = new NetworkReportingService();

    private List<Network> networks = List.of();
    private List<Enterprise> enterprises = List.of();

    private final JLabel status = new JLabel(" ");
    private final javax.swing.Timer statusTimer
            = new javax.swing.Timer(6000, e -> {
                status.setText(" ");
                status.setForeground(MUTED);
            });

    // Networks tab
    private final JTable tblNetworks = readOnlyTable("Network ID", "Name", "Enterprises");
    private final JLabel lblNetworkCount = mutedLabel(" ");
    private final JTextField txtNetworkName = new JTextField(24);

    // Enterprises tab
    private final JComboBox<String> cmbNetwork = new JComboBox<>();
    private final JTable tblEnterprises = readOnlyTable("Enterprise ID", "Name", "Type", "Organizations", "Pickup address");
    private final JLabel lblEnterpriseCount = mutedLabel(" ");
    private final JComboBox<String> cmbEnterpriseType = new JComboBox<>();
    private final JTextField txtEnterpriseName = new JTextField(20);
    private final JTextField txtDonorAddress = new JTextField(28);

    // Report tab
    private final JLabel[] cardValues = {new JLabel(), new JLabel(), new JLabel(), new JLabel(), new JLabel()};
    private final JTable tblPickupStatus = readOnlyTable("Pickup status", "Number of pickups");
    private final JTable tblFoodBanks = readOnlyTable("Food bank", "Received", "Distributed",
            "Discarded", "Remaining");
    private final JLabel lblReportTime = mutedLabel(" ");

    public SystemAdminWorkAreaJPanel() {
        this(null, null);
    }

    public SystemAdminWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        this.admin = system == null ? null : new AdministrationService(system);
        buildScreen();
        refreshAll();
        Theme.apply(this);
    }

    // ------------------------------------------------------------------ layout
    private void buildScreen() {
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        statusTimer.setRepeats(false);
        tabs.addTab("Networks", buildNetworksTab());
        tabs.addTab("Enterprises", buildEnterprisesTab());
        tabs.addTab("Enterprise Admins",
                new EnterpriseAdminsJPanel(system, account, this::setStatus)
        );
        tabs.addTab("System Report", buildReportTab());
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 3) {
                refreshReport();
            }
        });
        add(tabs, BorderLayout.CENTER);

        status.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        status.setForeground(MUTED);
        add(status, BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JPanel words = new JPanel();
        words.setOpaque(false);
        words.setLayout(new BoxLayout(words, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("System Administration");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(HEADING);
        JLabel subtitle = new JLabel("Manage the networks and enterprises of the Food Rescue ecosystem, and review "
                + "system-wide food totals.");
        subtitle.setForeground(MUTED);
        words.add(title);
        words.add(Box.createVerticalStrut(4));
        words.add(subtitle);
        header.add(words, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(button("Manage Profile", e -> foodrescue.ui.donor.DonorProfileDialog.showDialog(this, account)));
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildNetworksTab() {
        JPanel tab = tabPanel();

        JPanel listing = titled("Networks");
        listing.setLayout(new BorderLayout(0, 6));
        listing.add(new JScrollPane(tblNetworks), BorderLayout.CENTER);
        listing.add(lblNetworkCount, BorderLayout.SOUTH);
        tab.add(listing, BorderLayout.CENTER);

        JPanel form = titled("Network details");
        form.setLayout(new BorderLayout(8, 6));

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        fields.add(new JLabel("Network name:"));
        fields.add(txtNetworkName);

        JPanel actions = new JPanel(new GridLayout(2, 2, 8, 6));
        actions.add(button("Add Network", e -> addNetwork()));
        actions.add(button("Update Selected", e -> renameNetwork()));
        actions.add(button("Delete Selected", e -> deleteNetwork()));
        actions.add(button("Refresh", e -> refreshAll()));

        form.add(fields, BorderLayout.NORTH);
        form.add(actions, BorderLayout.CENTER);

        tab.add(form, BorderLayout.SOUTH);

        tblNetworks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillNetworkForm();
            }
        });

        return tab;
    }

    private JPanel buildEnterprisesTab() {
        JPanel tab = tabPanel();

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        picker.add(new JLabel("Network:"));
        picker.add(cmbNetwork);
        cmbNetwork.addActionListener(e -> refreshEnterprises());
        tab.add(picker, BorderLayout.NORTH);

        JPanel listing = titled("Enterprises in the selected network");
        listing.setLayout(new BorderLayout(0, 6));
        listing.add(new JScrollPane(tblEnterprises), BorderLayout.CENTER);
        listing.add(lblEnterpriseCount, BorderLayout.SOUTH);
        tab.add(listing, BorderLayout.CENTER);

        cmbEnterpriseType.setModel(new DefaultComboBoxModel<>(Arrays.stream(EnterpriseType.values())
                .map(SystemAdminWorkAreaJPanel::typeLabel).toArray(String[]::new)));
        cmbEnterpriseType.addActionListener(e -> updateAddressField());

        JPanel form = titled("Enterprise details");
        form.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Type:"), c);
        c.gridx = 1;
        form.add(cmbEnterpriseType, c);
        c.gridx = 2;
        form.add(new JLabel("Name:"), c);
        c.gridx = 3;
        form.add(txtEnterpriseName, c);
        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Pickup address:"), c);
        c.gridx = 1;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(txtDonorAddress, c);
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 4;
        c.fill = GridBagConstraints.NONE;
        JLabel hint = mutedLabel("The pickup address is only needed for a Food Donor enterprise; drivers collect food there.");
        form.add(hint, c);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        buttons.add(button("Add Enterprise", e -> addEnterprise()));
        buttons.add(button("Update Selected", e -> renameEnterprise()));
        buttons.add(button("Delete Selected", e -> deleteEnterprise()));
        buttons.add(button("Refresh", e -> refreshAll()));
        c.gridy = 3;
        form.add(buttons, c);
        c.gridx = 4;
        c.gridy = 0;
        c.gridwidth = 1;
        c.weightx = 1;
        form.add(Box.createHorizontalGlue(), c); // keeps the form left-aligned
        tab.add(form, BorderLayout.SOUTH);

        tblEnterprises.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillEnterpriseForm();
            }
        });
        updateAddressField();
        return tab;
    }

    private JPanel buildReportTab() {
        JPanel tab = tabPanel();

        JPanel top = new JPanel(new BorderLayout());
        JLabel heading = new JLabel("Food moved through the network");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 16f));
        top.add(heading, BorderLayout.WEST);
        JPanel refresh = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        refresh.add(lblReportTime);
        refresh.add(button("Refresh Report", e -> refreshReport()));
        top.add(refresh, BorderLayout.EAST);
        top.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        tab.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JPanel cards = new JPanel(new GridLayout(2, 3, 10, 8));
        String[] captions = {"Food donated (lbs)", "Food delivered (lbs)", "Food distributed (lbs)",
            "Food discarded (lbs)", "Completed pickups"};
        for (int i = 0; i < captions.length; i++) {
            cards.add(card(cardValues[i], captions[i]));
        }
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        body.add(cards);
        body.add(Box.createVerticalStrut(10));

        JPanel tables = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel pickups = titled("Pickups by status");
        pickups.setLayout(new BorderLayout());
        pickups.add(new JScrollPane(tblPickupStatus), BorderLayout.CENTER);
        tblFoodBanks.getColumnModel().getColumn(0).setPreferredWidth(240); // keeps the food bank name readable
        JPanel banks = titled("Food banks (pounds)");
        banks.setLayout(new BorderLayout());
        banks.add(new JScrollPane(tblFoodBanks), BorderLayout.CENTER);
        tables.add(pickups);
        tables.add(banks);
        tables.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(tables);
        tab.add(body, BorderLayout.CENTER);

        javax.swing.JTextArea note = new javax.swing.JTextArea("How the totals are counted: donated food counts when the "
                + "food bank confirms receipt; delivered food and completed pickups count each delivered trip once; "
                + "distributed counts completed distributions; discarded counts recorded waste.");
        note.setEditable(false);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setOpaque(false);
        note.setForeground(MUTED);
        note.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        tab.add(note, BorderLayout.SOUTH);
        return tab;
    }

    // ------------------------------------------------------------------ data
    private void refreshAll() {
        refreshNetworks();
        refreshEnterprises();
        refreshReport();
    }

    private void refreshNetworks() {
        Network previous = selectedNetworkQuiet();
        Network shown = shownNetwork();
        DefaultTableModel model = (DefaultTableModel) tblNetworks.getModel();
        model.setRowCount(0);
        networks = List.of();
        if (admin == null) {
            return;
        }
        try {
            networks = admin.visibleNetworks(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load networks", ex.getMessage());
            return;
        }
        for (Network network : networks) {
            model.addRow(new Object[]{network.getId(), network.getName(), network.getEnterprises().size()});
        }
        lblNetworkCount.setText(networks.size() + (networks.size() == 1 ? " network" : " networks"));
        int keep = previous == null ? -1 : networks.indexOf(previous);
        if (keep >= 0) {
            tblNetworks.setRowSelectionInterval(keep, keep);
        }

        cmbNetwork.removeAllItems();
        for (Network network : networks) {
            cmbNetwork.addItem(network.getName() + " (" + network.getId() + ")");
        }
        int index = shown == null ? 0 : Math.max(0, networks.indexOf(shown));
        if (!networks.isEmpty()) {
            cmbNetwork.setSelectedIndex(Math.min(index, networks.size() - 1));
        }
    }

    private void refreshEnterprises() {
        DefaultTableModel model = (DefaultTableModel) tblEnterprises.getModel();
        model.setRowCount(0);
        enterprises = List.of();
        Network network = shownNetwork();
        if (admin == null || network == null) {
            lblEnterpriseCount.setText("Choose a network to see its enterprises.");
            return;
        }
        try {
            enterprises = admin.visibleEnterprises(account, network);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load enterprises", ex.getMessage());
            return;
        }
        for (Enterprise enterprise : enterprises) {
            model.addRow(new Object[]{enterprise.getId(), enterprise.getName(), typeLabel(enterprise.getType()),
                enterprise.getOrganizations().size(),
                enterprise instanceof FoodDonorEnterprise donor ? donor.getDonorProfile().getAddress() : "-"});
        }
        lblEnterpriseCount.setText(enterprises.size() + (enterprises.size() == 1 ? " enterprise" : " enterprises")
                + " in " + network.getName());
    }

    private void refreshReport() {
        if (system == null) {
            return;
        }
        Summary summary = reports.summarize(system);
        cardValues[0].setText(lbs(summary.donatedLbs()));
        cardValues[1].setText(lbs(summary.deliveredLbs()));
        cardValues[2].setText(lbs(summary.distributedLbs()));
        cardValues[3].setText(lbs(summary.wasteLbs()));
        cardValues[4].setText(String.valueOf(summary.completedPickups()));

        DefaultTableModel pickups = (DefaultTableModel) tblPickupStatus.getModel();
        pickups.setRowCount(0);
        for (Map.Entry<RequestStatus, Long> entry : reports.pickupsByStatus(system).entrySet()) {
            pickups.addRow(new Object[]{entry.getKey(), entry.getValue()});
        }
        DefaultTableModel banks = (DefaultTableModel) tblFoodBanks.getModel();
        banks.setRowCount(0);
        for (NetworkReportingService.BankRow row : reports.foodBankRows(system)) {
            banks.addRow(new Object[]{row.foodBank(), lbs(row.receivedLbs()), lbs(row.distributedLbs()),
                lbs(row.wasteLbs()), lbs(row.remainingLbs())});
        }
        lblReportTime.setText("Updated " + java.time.LocalTime.now().withNano(0));
    }

    // ------------------------------------------------------------------ network actions
    private Network selectedNetworkQuiet() {
        int row = tblNetworks.getSelectedRow();
        return row < 0 || row >= networks.size() ? null : networks.get(tblNetworks.convertRowIndexToModel(row));
    }

    private Network selectedNetwork() {
        Network network = selectedNetworkQuiet();
        if (network == null) {
            Dialogs.error(this, "Select a network", "Select a network in the table first.");
        }
        return network;
    }

    private void fillNetworkForm() {
        Network network = selectedNetworkQuiet();
        if (network != null) {
            txtNetworkName.setText(network.getName());
        }
    }

    private void addNetwork() {
        try {
            Network created = admin.createNetwork(account, txtNetworkName.getText());
            txtNetworkName.setText("");
            tblNetworks.clearSelection();
            setStatus("Added network " + created.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot add network", ex.getMessage());
        }
        refreshAll();
    }

    private void renameNetwork() {
        Network network = selectedNetwork();
        if (network == null) {
            return;
        }
        try {
            admin.renameNetwork(account, network, txtNetworkName.getText());
            setStatus("Renamed the network to " + network.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot rename network", ex.getMessage());
        }
        refreshAll();
    }

    private void deleteNetwork() {
        Network network = selectedNetwork();
        if (network == null) {
            return;
        }
        if (!confirm("Delete network " + network.getName() + "?")) {
            return;
        }
        try {
            admin.deleteNetwork(account, network);
            txtNetworkName.setText("");
            setStatus("Deleted network " + network.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot delete network", ex.getMessage());
        }
        refreshAll();
    }

    // ------------------------------------------------------------------ enterprise actions
    private Network shownNetwork() {
        int index = cmbNetwork.getSelectedIndex();
        return index < 0 || index >= networks.size() ? null : networks.get(index);
    }

    private Enterprise selectedEnterpriseQuiet() {
        int row = tblEnterprises.getSelectedRow();
        return row < 0 || row >= enterprises.size() ? null : enterprises.get(tblEnterprises.convertRowIndexToModel(row));
    }

    private Enterprise selectedEnterprise() {
        Enterprise enterprise = selectedEnterpriseQuiet();
        if (enterprise == null) {
            Dialogs.error(this, "Select an enterprise", "Select an enterprise in the table first.");
        }
        return enterprise;
    }

    private void fillEnterpriseForm() {
        Enterprise enterprise = selectedEnterpriseQuiet();

        if (enterprise == null) {
            txtEnterpriseName.setText("");
            txtDonorAddress.setText("");
            updateAddressField();
            return;
        }

        txtEnterpriseName.setText(enterprise.getName());

        if (enterprise instanceof FoodDonorEnterprise donor) {
            cmbEnterpriseType.setSelectedItem(typeLabel(enterprise.getType()));
            txtDonorAddress.setEnabled(true);
            txtDonorAddress.setText(donor.getDonorProfile().getAddress());
        } else {
            cmbEnterpriseType.setSelectedItem(typeLabel(enterprise.getType()));
            txtDonorAddress.setText("");
            txtDonorAddress.setEnabled(false);
        }
    }

    private void updateAddressField() {
        int index = cmbEnterpriseType.getSelectedIndex();
        boolean donor = index >= 0 && EnterpriseType.values()[index] == EnterpriseType.FOOD_DONOR;
        txtDonorAddress.setEnabled(donor);
        if (!donor) {
            txtDonorAddress.setText("");
        }
    }

    private void addEnterprise() {
        Network network = shownNetwork();
        if (network == null) {
            Dialogs.error(this, "Choose a network", "Choose the network that will hold the new enterprise.");
            return;
        }
        try {
            Enterprise created = admin.createEnterprise(account, network,
                    EnterpriseType.values()[cmbEnterpriseType.getSelectedIndex()],
                    txtEnterpriseName.getText(), txtDonorAddress.getText());
            txtEnterpriseName.setText("");
            txtDonorAddress.setText("");
            tblEnterprises.clearSelection();
            setStatus("Added " + typeLabel(created.getType()) + " enterprise " + created.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot add enterprise", ex.getMessage());
        }
        refreshAll();
    }

    private void renameEnterprise() {
        Enterprise enterprise = selectedEnterprise();
        if (enterprise == null) {
            return;
        }
        try {
            admin.updateEnterpriseDetails(
                    account,
                    enterprise,
                    txtEnterpriseName.getText(),
                    txtDonorAddress.getText()
            );

            setStatus("Updated enterprise details for " + enterprise.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot update enterprise", ex.getMessage());
        }
        refreshAll();
    }

    private void deleteEnterprise() {
        Enterprise enterprise = selectedEnterprise();
        if (enterprise == null) {
            return;
        }
        if (!confirm("Delete enterprise " + enterprise.getName() + "?")) {
            return;
        }
        try {
            admin.deleteEnterprise(account, enterprise);
            txtEnterpriseName.setText("");
            setStatus("Deleted enterprise " + enterprise.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot delete enterprise", ex.getMessage());
        }
        refreshAll();
    }

    // ------------------------------------------------------------------ small helpers
    private boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirm delete", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private void setStatus(String message) {
        status.setForeground(GOOD);
        status.setText(message);
        statusTimer.restart();
    }

    private static String typeLabel(EnterpriseType type) {
        String[] words = type.name().toLowerCase().split("_");
        StringBuilder label = new StringBuilder();
        for (String word : words) {
            if (label.length() > 0) {
                label.append(' ');
            }
            label.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return label.toString();
    }

    private static String lbs(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private static JPanel tabPanel() {
        JPanel tab = new JPanel(new BorderLayout(0, 10));
        tab.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return tab;
    }

    private static JPanel titled(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        return panel;
    }

    private static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    private static JButton button(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        return button;
    }

    private static JTable readOnlyTable(String... columns) {
        JTable table = new JTable(new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(true);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    private static JPanel card(JLabel value, String caption) {
        value.setFont(value.getFont().deriveFont(Font.BOLD, 24f));
        value.setForeground(HEADING);
        value.setHorizontalAlignment(SwingConstants.LEFT);
        JLabel text = mutedLabel(caption);
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(HEADER_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        card.add(value);
        card.add(Box.createVerticalStrut(2));
        card.add(text);
        return card;
    }
}