package foodrescue.ui.health;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.WorkRequest;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import foodrescue.ui.MapLinks;
import foodrescue.ui.ItemTrackerDialog;

// Primary Owner: Sonal Gabburi. Add this role’s feature panels here.
// Route new business actions through SafetyService using the signed-in system and account.
public final class InspectorWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    public InspectorWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
        populateInspections();
        populateListings();
    }

    private void populateInspections() {
        DefaultTableModel model = (DefaultTableModel) tblInspections.getModel();
        model.setRowCount(0);
        for (WorkRequest request : account.getOrganization().getWorkQueue().getInboxFor(account)) {
            if (request instanceof InspectionRequest) {
                InspectionRequest inspection = (InspectionRequest) request;
                Object row[] = new Object[6];
                row[0] = inspection;
                row[1] = inspection.getDonor().getName();
                row[2] = inspection.getDonor().getAddress();
                row[3] = BostonTime.formatQueueTime(inspection.getCreatedAt());
                row[4] = inspection.getStatus();
                if (inspection.getResult() == null) {
                    row[5] = "-";
                } else {
                    row[5] = inspection.getResult();
                }
                model.addRow(row);
            }
        }
    }

    private void populateListings() {
        DefaultTableModel model = (DefaultTableModel) tblListings.getModel();
        model.setRowCount(0);
        for (Enterprise enterprise : account.getEnterprise().getNetwork().getEnterprises()) {
            if (enterprise instanceof FoodDonorEnterprise) {
                FoodDonorEnterprise donorEnterprise = (FoodDonorEnterprise) enterprise;
                for (FoodListing listing : donorEnterprise.getListings()) {
                    Object row[] = new Object[7];
                    row[0] = listing;
                    row[1] = listing.getName();
                    row[2] = listing.getCategory();
                    row[3] = listing.getDonor().getName();
                    row[4] = listing.getQuantityLbs();
                    row[5] = BostonTime.formatQueueTime(listing.getExpiresAt());
                    if (listing.isBlocked()) {
                        row[6] = "Yes";
                    } else {
                        row[6] = "No";
                    }
                    model.addRow(row);
                }
            }
        }
    }

    private void clearInspectionDetails() {
        lblInspectionValue.setText("-");
        cmbResult.setSelectedIndex(0);
        txtNotes.setText("");
    }

    private void clearListingDetails() {
        lblListingValue.setText("-");
        txtAlertReason.setText("");
    }

    private void displaySelectedInspection() {
        int selectedRow = tblInspections.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        InspectionRequest selected = (InspectionRequest) tblInspections.getModel().getValueAt(selectedRow, 0);
        lblInspectionValue.setText(selected.getId() + " - " + selected.getDonor().getName());
        if (selected.getResult() == InspectionRequest.Result.FAIL) {
            cmbResult.setSelectedItem("Fail");
        } else {
            cmbResult.setSelectedItem("Pass");
        }
        if (selected.getNotes() == null) {
            txtNotes.setText("");
        } else {
            txtNotes.setText(selected.getNotes());
        }
    }

    private void displaySelectedListing() {
        int selectedRow = tblListings.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        FoodListing selected = (FoodListing) tblListings.getModel().getValueAt(selectedRow, 0);
        lblListingValue.setText(selected.getId() + " - " + selected.getName());
        txtAlertReason.setText("");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        headerPanel = new javax.swing.JPanel();
        titlePanel = new javax.swing.JPanel();
        lblTitle = new javax.swing.JLabel();
        lblSubtitle = new javax.swing.JLabel();
        refreshPanel = new javax.swing.JPanel();
        btnRefresh = new javax.swing.JButton();
        tablesPanel = new javax.swing.JPanel();
        inspectionsPanel = new javax.swing.JPanel();
        tblInspectionsScrollPane = new javax.swing.JScrollPane();
        tblInspections = new javax.swing.JTable();
        listingsPanel = new javax.swing.JPanel();
        tblListingsScrollPane = new javax.swing.JScrollPane();
        tblListings = new javax.swing.JTable();
        bottomPanel = new javax.swing.JPanel();
        resultPanel = new javax.swing.JPanel();
        resultInfoPanel = new javax.swing.JPanel();
        lblInspection = new javax.swing.JLabel();
        lblInspectionValue = new javax.swing.JLabel();
        lblResult = new javax.swing.JLabel();
        cmbResult = new javax.swing.JComboBox<>();
        notesPanel = new javax.swing.JPanel();
        lblNotes = new javax.swing.JLabel();
        txtNotesScrollPane = new javax.swing.JScrollPane();
        txtNotes = new javax.swing.JTextArea();
        resultActionsPanel = new javax.swing.JPanel();
        btnRecordResult = new javax.swing.JButton();
        btnViewDonorMap = new javax.swing.JButton();
        alertPanel = new javax.swing.JPanel();
        alertInfoPanel = new javax.swing.JPanel();
        lblListing = new javax.swing.JLabel();
        lblListingValue = new javax.swing.JLabel();
        alertReasonPanel = new javax.swing.JPanel();
        lblAlertReason = new javax.swing.JLabel();
        txtAlertReasonScrollPane = new javax.swing.JScrollPane();
        txtAlertReason = new javax.swing.JTextArea();
        alertActionsPanel = new javax.swing.JPanel();
        btnIssueAlert = new javax.swing.JButton();
        btnViewListingMap = new javax.swing.JButton();
        btnTrackItem = new javax.swing.JButton();

        setBackground(new java.awt.Color(238, 242, 234));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setLayout(new java.awt.BorderLayout(0, 12));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.BorderLayout());

        titlePanel.setOpaque(false);
        titlePanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(40, 84, 71));
        lblTitle.setText("Inspections and safety alerts");
        titlePanel.add(lblTitle);

        lblSubtitle.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(104, 122, 112));
        lblSubtitle.setText("Record inspection results for donors and raise safety alerts on food listings.");
        titlePanel.add(lblSubtitle);

        headerPanel.add(titlePanel, java.awt.BorderLayout.WEST);

        refreshPanel.setOpaque(false);
        refreshPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnRefresh.setBackground(new java.awt.Color(40, 84, 71));
        btnRefresh.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnRefresh.setContentAreaFilled(true);
        btnRefresh.setOpaque(true);
        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        refreshPanel.add(btnRefresh);

        headerPanel.add(refreshPanel, java.awt.BorderLayout.EAST);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        tablesPanel.setOpaque(false);
        tablesPanel.setLayout(new java.awt.GridLayout(2, 1, 0, 12));

        inspectionsPanel.setOpaque(false);
        inspectionsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Inspection requests", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        inspectionsPanel.setLayout(new java.awt.BorderLayout());

        tblInspections.setBackground(new java.awt.Color(255, 255, 255));
        tblInspections.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblInspections.setForeground(new java.awt.Color(11, 33, 24));
        tblInspections.setGridColor(new java.awt.Color(199, 213, 201));
        tblInspections.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblInspections.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblInspections.setShowHorizontalLines(true);
        tblInspections.setShowVerticalLines(true);
        tblInspections.setRowHeight(28);
        tblInspections.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Donor", "Address", "Requested (Boston)", "Status", "Result"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblInspections.setFillsViewportHeight(true);
        tblInspections.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblInspectionsMouseClicked(evt);
            }
        });
        tblInspections.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblInspectionsKeyReleased(evt);
            }
        });
        { javax.swing.JLabel headerLabel = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER); headerLabel.setOpaque(true); headerLabel.setBackground(new java.awt.Color(40, 84, 71)); headerLabel.setForeground(java.awt.Color.WHITE); headerLabel.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13)); headerLabel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4))); tblInspections.getTableHeader().setDefaultRenderer((headerTable, headerValue, headerSelected, headerFocus, headerRow, headerColumn) -> { headerLabel.setText(headerValue == null ? "" : headerValue.toString()); return headerLabel; }); }
        tblInspectionsScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        tblInspectionsScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        tblInspectionsScrollPane.setViewportView(tblInspections);
        tblInspectionsScrollPane.getViewport().setBackground(tblInspectionsScrollPane.getBackground());

        inspectionsPanel.add(tblInspectionsScrollPane, java.awt.BorderLayout.CENTER);

        tablesPanel.add(inspectionsPanel);

        listingsPanel.setOpaque(false);
        listingsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Food listings", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        listingsPanel.setLayout(new java.awt.BorderLayout());

        tblListings.setBackground(new java.awt.Color(255, 255, 255));
        tblListings.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblListings.setForeground(new java.awt.Color(11, 33, 24));
        tblListings.setGridColor(new java.awt.Color(199, 213, 201));
        tblListings.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblListings.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblListings.setShowHorizontalLines(true);
        tblListings.setShowVerticalLines(true);
        tblListings.setRowHeight(28);
        tblListings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Listing ID", "Food", "Category", "Donor", "Quantity (lbs)", "Expires (Boston)", "Blocked"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblListings.setFillsViewportHeight(true);
        tblListings.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblListingsMouseClicked(evt);
            }
        });
        tblListings.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblListingsKeyReleased(evt);
            }
        });
        { javax.swing.JLabel headerLabel = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER); headerLabel.setOpaque(true); headerLabel.setBackground(new java.awt.Color(40, 84, 71)); headerLabel.setForeground(java.awt.Color.WHITE); headerLabel.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13)); headerLabel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4))); tblListings.getTableHeader().setDefaultRenderer((headerTable, headerValue, headerSelected, headerFocus, headerRow, headerColumn) -> { headerLabel.setText(headerValue == null ? "" : headerValue.toString()); return headerLabel; }); }
        tblListingsScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        tblListingsScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        tblListingsScrollPane.setViewportView(tblListings);
        tblListingsScrollPane.getViewport().setBackground(tblListingsScrollPane.getBackground());

        listingsPanel.add(tblListingsScrollPane, java.awt.BorderLayout.CENTER);

        tablesPanel.add(listingsPanel);

        add(tablesPanel, java.awt.BorderLayout.CENTER);

        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        resultPanel.setOpaque(false);
        resultPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Record inspection result", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        resultPanel.setLayout(new java.awt.BorderLayout(0, 6));

        resultInfoPanel.setOpaque(false);
        resultInfoPanel.setLayout(new java.awt.GridLayout(2, 2, 12, 6));

        lblInspection.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblInspection.setForeground(new java.awt.Color(31, 64, 50));
        lblInspection.setText("Inspection");
        resultInfoPanel.add(lblInspection);

        lblInspectionValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblInspectionValue.setForeground(new java.awt.Color(11, 33, 24));
        lblInspectionValue.setText("-");
        resultInfoPanel.add(lblInspectionValue);

        lblResult.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblResult.setForeground(new java.awt.Color(31, 64, 50));
        lblResult.setText("Result");
        resultInfoPanel.add(lblResult);

        cmbResult.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbResult.setForeground(new java.awt.Color(11, 33, 24));
        cmbResult.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pass", "Fail" }));
        resultInfoPanel.add(cmbResult);

        resultPanel.add(resultInfoPanel, java.awt.BorderLayout.NORTH);

        notesPanel.setOpaque(false);
        notesPanel.setLayout(new java.awt.BorderLayout(0, 4));

        lblNotes.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblNotes.setForeground(new java.awt.Color(31, 64, 50));
        lblNotes.setText("Notes (required)");
        notesPanel.add(lblNotes, java.awt.BorderLayout.NORTH);

        txtNotes.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtNotes.setForeground(new java.awt.Color(11, 33, 24));
        txtNotes.setColumns(20);
        txtNotes.setLineWrap(true);
        txtNotes.setRows(3);
        txtNotes.setWrapStyleWord(true);
        txtNotesScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        txtNotesScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        txtNotesScrollPane.setViewportView(txtNotes);
        txtNotesScrollPane.getViewport().setBackground(txtNotesScrollPane.getBackground());

        notesPanel.add(txtNotesScrollPane, java.awt.BorderLayout.CENTER);

        resultPanel.add(notesPanel, java.awt.BorderLayout.CENTER);

        resultActionsPanel.setOpaque(false);
        resultActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnViewDonorMap.setBackground(new java.awt.Color(111, 148, 127));
        btnViewDonorMap.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnViewDonorMap.setForeground(new java.awt.Color(11, 33, 24));
        btnViewDonorMap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnViewDonorMap.setContentAreaFilled(true);
        btnViewDonorMap.setOpaque(true);
        btnViewDonorMap.setText("View on map");
        btnViewDonorMap.setToolTipText("Open the donor address for the selected inspection in Google Maps");
        btnViewDonorMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewDonorMapActionPerformed(evt);
            }
        });
        resultActionsPanel.add(btnViewDonorMap);

        btnRecordResult.setBackground(new java.awt.Color(40, 84, 71));
        btnRecordResult.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRecordResult.setForeground(new java.awt.Color(255, 255, 255));
        btnRecordResult.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnRecordResult.setContentAreaFilled(true);
        btnRecordResult.setOpaque(true);
        btnRecordResult.setText("Record result");
        btnRecordResult.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecordResultActionPerformed(evt);
            }
        });
        resultActionsPanel.add(btnRecordResult);

        resultPanel.add(resultActionsPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(resultPanel);

        alertPanel.setOpaque(false);
        alertPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Issue safety alert", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        alertPanel.setLayout(new java.awt.BorderLayout(0, 6));

        alertInfoPanel.setOpaque(false);
        alertInfoPanel.setLayout(new java.awt.GridLayout(1, 2, 12, 6));

        lblListing.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblListing.setForeground(new java.awt.Color(31, 64, 50));
        lblListing.setText("Listing");
        alertInfoPanel.add(lblListing);

        lblListingValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblListingValue.setForeground(new java.awt.Color(11, 33, 24));
        lblListingValue.setText("-");
        alertInfoPanel.add(lblListingValue);

        alertPanel.add(alertInfoPanel, java.awt.BorderLayout.NORTH);

        alertReasonPanel.setOpaque(false);
        alertReasonPanel.setLayout(new java.awt.BorderLayout(0, 4));

        lblAlertReason.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAlertReason.setForeground(new java.awt.Color(31, 64, 50));
        lblAlertReason.setText("Alert reason (required)");
        alertReasonPanel.add(lblAlertReason, java.awt.BorderLayout.NORTH);

        txtAlertReason.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtAlertReason.setForeground(new java.awt.Color(11, 33, 24));
        txtAlertReason.setColumns(20);
        txtAlertReason.setLineWrap(true);
        txtAlertReason.setRows(3);
        txtAlertReason.setWrapStyleWord(true);
        txtAlertReasonScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        txtAlertReasonScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        txtAlertReasonScrollPane.setViewportView(txtAlertReason);
        txtAlertReasonScrollPane.getViewport().setBackground(txtAlertReasonScrollPane.getBackground());

        alertReasonPanel.add(txtAlertReasonScrollPane, java.awt.BorderLayout.CENTER);

        alertPanel.add(alertReasonPanel, java.awt.BorderLayout.CENTER);

        alertActionsPanel.setOpaque(false);
        alertActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnTrackItem.setBackground(new java.awt.Color(40, 84, 71));
        btnTrackItem.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnTrackItem.setForeground(new java.awt.Color(255, 255, 255));
        btnTrackItem.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnTrackItem.setContentAreaFilled(true);
        btnTrackItem.setOpaque(true);
        btnTrackItem.setText("Track item");
        btnTrackItem.setToolTipText("Follow the selected food from donor to food bank on a live map");
        btnTrackItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTrackItemActionPerformed(evt);
            }
        });
        alertActionsPanel.add(btnTrackItem);

        btnViewListingMap.setBackground(new java.awt.Color(111, 148, 127));
        btnViewListingMap.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnViewListingMap.setForeground(new java.awt.Color(11, 33, 24));
        btnViewListingMap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnViewListingMap.setContentAreaFilled(true);
        btnViewListingMap.setOpaque(true);
        btnViewListingMap.setText("View on map");
        btnViewListingMap.setToolTipText("Open the pickup address for the selected listing in Google Maps");
        btnViewListingMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewListingMapActionPerformed(evt);
            }
        });
        alertActionsPanel.add(btnViewListingMap);

        btnIssueAlert.setBackground(new java.awt.Color(40, 84, 71));
        btnIssueAlert.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnIssueAlert.setForeground(new java.awt.Color(255, 255, 255));
        btnIssueAlert.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnIssueAlert.setContentAreaFilled(true);
        btnIssueAlert.setOpaque(true);
        btnIssueAlert.setText("Issue safety alert");
        btnIssueAlert.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIssueAlertActionPerformed(evt);
            }
        });
        alertActionsPanel.add(btnIssueAlert);

        alertPanel.add(alertActionsPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(alertPanel);

        add(bottomPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateInspections();
        populateListings();
        clearInspectionDetails();
        clearListingDetails();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void tblInspectionsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblInspectionsMouseClicked
        displaySelectedInspection();
    }//GEN-LAST:event_tblInspectionsMouseClicked

    private void tblInspectionsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblInspectionsKeyReleased
        displaySelectedInspection();
    }//GEN-LAST:event_tblInspectionsKeyReleased

    private void tblListingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblListingsMouseClicked
        displaySelectedListing();
    }//GEN-LAST:event_tblListingsMouseClicked

    private void tblListingsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblListingsKeyReleased
        displaySelectedListing();
    }//GEN-LAST:event_tblListingsKeyReleased

    private void btnRecordResultActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecordResultActionPerformed
        int selectedRow = tblInspections.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an inspection from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        InspectionRequest selected = (InspectionRequest) tblInspections.getModel().getValueAt(selectedRow, 0);
        if (txtNotes.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter inspection notes.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        InspectionRequest.Result result;
        if (cmbResult.getSelectedItem().equals("Fail")) {
            result = InspectionRequest.Result.FAIL;
        } else {
            result = InspectionRequest.Result.PASS;
        }
        try {
            new SafetyService(system).recordInspectionResult(account, selected, result, txtNotes.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateInspections();
        clearInspectionDetails();
        JOptionPane.showMessageDialog(this, "Inspection result recorded successfully.");
    }//GEN-LAST:event_btnRecordResultActionPerformed

    private void btnIssueAlertActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIssueAlertActionPerformed
        int selectedRow = tblListings.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a food listing from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FoodListing selected = (FoodListing) tblListings.getModel().getValueAt(selectedRow, 0);
        if (txtAlertReason.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an alert reason.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).issueSafetyAlert(account, selected, txtAlertReason.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateListings();
        clearListingDetails();
        JOptionPane.showMessageDialog(this, "Safety alert issued. The listing is now blocked.");
    }//GEN-LAST:event_btnIssueAlertActionPerformed


    private void btnViewDonorMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewDonorMapActionPerformed
        int selectedRow = tblInspections.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an inspection from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        InspectionRequest selected = (InspectionRequest) tblInspections.getModel().getValueAt(selectedRow, 0);
        MapLinks.open(this, selected.getDonor().getAddress());
    }//GEN-LAST:event_btnViewDonorMapActionPerformed

    private void btnViewListingMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewListingMapActionPerformed
        int selectedRow = tblListings.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a food listing from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FoodListing selected = (FoodListing) tblListings.getModel().getValueAt(selectedRow, 0);
        MapLinks.open(this, selected.getDonor().getAddress());
    }//GEN-LAST:event_btnViewListingMapActionPerformed

    private void btnTrackItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTrackItemActionPerformed
        int selectedRow = tblListings.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a food listing from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FoodListing selected = (FoodListing) tblListings.getModel().getValueAt(selectedRow, 0);
        ItemTrackerDialog.open(this, system, selected);
    }//GEN-LAST:event_btnTrackItemActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel alertActionsPanel;
    private javax.swing.JPanel alertInfoPanel;
    private javax.swing.JPanel alertPanel;
    private javax.swing.JPanel alertReasonPanel;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JButton btnIssueAlert;
    private javax.swing.JButton btnRecordResult;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTrackItem;
    private javax.swing.JButton btnViewDonorMap;
    private javax.swing.JButton btnViewListingMap;
    private javax.swing.JComboBox<String> cmbResult;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel inspectionsPanel;
    private javax.swing.JLabel lblAlertReason;
    private javax.swing.JLabel lblInspection;
    private javax.swing.JLabel lblInspectionValue;
    private javax.swing.JLabel lblListing;
    private javax.swing.JLabel lblListingValue;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JLabel lblResult;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel listingsPanel;
    private javax.swing.JPanel notesPanel;
    private javax.swing.JPanel refreshPanel;
    private javax.swing.JPanel resultActionsPanel;
    private javax.swing.JPanel resultInfoPanel;
    private javax.swing.JPanel resultPanel;
    private javax.swing.JPanel tablesPanel;
    private javax.swing.JTable tblInspections;
    private javax.swing.JScrollPane tblInspectionsScrollPane;
    private javax.swing.JTable tblListings;
    private javax.swing.JScrollPane tblListingsScrollPane;
    private javax.swing.JPanel titlePanel;
    private javax.swing.JTextArea txtAlertReason;
    private javax.swing.JScrollPane txtAlertReasonScrollPane;
    private javax.swing.JTextArea txtNotes;
    private javax.swing.JScrollPane txtNotesScrollPane;
    // End of variables declaration//GEN-END:variables

}
