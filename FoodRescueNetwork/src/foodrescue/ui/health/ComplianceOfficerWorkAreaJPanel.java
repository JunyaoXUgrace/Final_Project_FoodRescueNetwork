package foodrescue.ui.health;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.SafetyAlert;
import foodrescue.model.work.WorkRequest;
import foodrescue.service.SafetyService;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import foodrescue.ui.MapLinks;
import foodrescue.ui.ItemTrackerDialog;

// Primary Owner: Sonal Gabburi. Add this role’s feature panels here.
// Route new business actions through SafetyService using the signed-in system and account.
public final class ComplianceOfficerWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    public ComplianceOfficerWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
        populateAlerts();
        populateCategories();
    }

    private void populateAlerts() {
        DefaultTableModel model = (DefaultTableModel) tblAlerts.getModel();
        model.setRowCount(0);
        for (WorkRequest request : account.getOrganization().getWorkQueue().getInboxFor(account)) {
            if (request instanceof SafetyAlert) {
                SafetyAlert alert = (SafetyAlert) request;
                Object row[] = new Object[7];
                row[0] = alert;
                row[1] = alert.getListing().getId();
                row[2] = alert.getListing().getName();
                row[3] = alert.getListing().getDonor().getName();
                row[4] = alert.getReason();
                row[5] = alert.getStatus();
                if (alert.getOutcome() == null) {
                    row[6] = "-";
                } else {
                    row[6] = alert.getOutcome();
                }
                model.addRow(row);
            }
        }
    }

    private void populateCategories() {
        DefaultTableModel model = (DefaultTableModel) tblCategories.getModel();
        model.setRowCount(0);
        CityHealthDepartmentEnterprise health = (CityHealthDepartmentEnterprise) account.getEnterprise();
        for (String category : health.getSafetyPolicy().getProhibitedCategories()) {
            Object row[] = new Object[2];
            row[0] = category;
            row[1] = countListings(category);
            model.addRow(row);
        }
    }

    private int countListings(String category) {
        int count = 0;
        for (Enterprise enterprise : account.getEnterprise().getNetwork().getEnterprises()) {
            if (enterprise instanceof FoodDonorEnterprise) {
                FoodDonorEnterprise donorEnterprise = (FoodDonorEnterprise) enterprise;
                for (FoodListing listing : donorEnterprise.getListings()) {
                    if (listing.getCategory().equalsIgnoreCase(category)) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private void clearAlertDetails() {
        lblAlertValue.setText("-");
        lblAlertListingValue.setText("-");
        txtResolution.setText("");
    }

    private void clearCategoryDetails() {
        lblSelectedCategoryValue.setText("-");
        txtCategory.setText("");
    }

    private void displaySelectedAlert() {
        int selectedRow = tblAlerts.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        SafetyAlert selected = (SafetyAlert) tblAlerts.getModel().getValueAt(selectedRow, 0);
        lblAlertValue.setText(selected.getId() + " - " + selected.getReason());
        lblAlertListingValue.setText(selected.getListing().getId() + " - " + selected.getListing().getName());
        if (selected.getResolution() == null) {
            txtResolution.setText("");
        } else {
            txtResolution.setText(selected.getResolution());
        }
    }

    private void displaySelectedCategory() {
        int selectedRow = tblCategories.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        String selected = (String) tblCategories.getModel().getValueAt(selectedRow, 0);
        lblSelectedCategoryValue.setText(selected);
        txtCategory.setText(selected);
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
        alertsPanel = new javax.swing.JPanel();
        tblAlertsScrollPane = new javax.swing.JScrollPane();
        tblAlerts = new javax.swing.JTable();
        categoriesPanel = new javax.swing.JPanel();
        tblCategoriesScrollPane = new javax.swing.JScrollPane();
        tblCategories = new javax.swing.JTable();
        bottomPanel = new javax.swing.JPanel();
        resolvePanel = new javax.swing.JPanel();
        resolveInfoPanel = new javax.swing.JPanel();
        lblAlert = new javax.swing.JLabel();
        lblAlertValue = new javax.swing.JLabel();
        lblAlertListing = new javax.swing.JLabel();
        lblAlertListingValue = new javax.swing.JLabel();
        resolutionPanel = new javax.swing.JPanel();
        lblResolution = new javax.swing.JLabel();
        txtResolutionScrollPane = new javax.swing.JScrollPane();
        txtResolution = new javax.swing.JTextArea();
        resolveActionsPanel = new javax.swing.JPanel();
        btnReject = new javax.swing.JButton();
        btnTrackItem = new javax.swing.JButton();
        btnRelease = new javax.swing.JButton();
        categoryPanel = new javax.swing.JPanel();
        categoryInfoPanel = new javax.swing.JPanel();
        lblSelectedCategory = new javax.swing.JLabel();
        lblSelectedCategoryValue = new javax.swing.JLabel();
        lblCategoryName = new javax.swing.JLabel();
        txtCategory = new javax.swing.JTextField();
        lblCategoryHint = new javax.swing.JLabel();
        categoryActionsPanel = new javax.swing.JPanel();
        btnRemove = new javax.swing.JButton();
        btnUpdate = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();

        setBackground(new java.awt.Color(238, 242, 234));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setLayout(new java.awt.BorderLayout(0, 12));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.BorderLayout());

        titlePanel.setOpaque(false);
        titlePanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(40, 84, 71));
        lblTitle.setText("Food safety compliance");
        titlePanel.add(lblTitle);

        lblSubtitle.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(104, 122, 112));
        lblSubtitle.setText("Resolve safety alerts from Inspectors and maintain the prohibited-food list.");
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

        alertsPanel.setOpaque(false);
        alertsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Safety alerts", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        alertsPanel.setLayout(new java.awt.BorderLayout());

        tblAlerts.setBackground(new java.awt.Color(255, 255, 255));
        tblAlerts.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblAlerts.setForeground(new java.awt.Color(11, 33, 24));
        tblAlerts.setGridColor(new java.awt.Color(199, 213, 201));
        tblAlerts.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblAlerts.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblAlerts.setShowHorizontalLines(true);
        tblAlerts.setShowVerticalLines(true);
        tblAlerts.setRowHeight(28);
        tblAlerts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Alert ID", "Listing ID", "Food", "Donor", "Reason", "Status", "Outcome"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAlerts.setFillsViewportHeight(true);
        tblAlerts.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblAlertsMouseClicked(evt);
            }
        });
        tblAlerts.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblAlertsKeyReleased(evt);
            }
        });
        { javax.swing.JLabel headerLabel = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER); headerLabel.setOpaque(true); headerLabel.setBackground(new java.awt.Color(40, 84, 71)); headerLabel.setForeground(java.awt.Color.WHITE); headerLabel.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13)); headerLabel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4))); tblAlerts.getTableHeader().setDefaultRenderer((headerTable, headerValue, headerSelected, headerFocus, headerRow, headerColumn) -> { headerLabel.setText(headerValue == null ? "" : headerValue.toString()); return headerLabel; }); }
        tblAlertsScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        tblAlertsScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        tblAlertsScrollPane.setViewportView(tblAlerts);
        tblAlertsScrollPane.getViewport().setBackground(tblAlertsScrollPane.getBackground());

        alertsPanel.add(tblAlertsScrollPane, java.awt.BorderLayout.CENTER);

        tablesPanel.add(alertsPanel);

        categoriesPanel.setOpaque(false);
        categoriesPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Prohibited food categories", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        categoriesPanel.setLayout(new java.awt.BorderLayout());

        tblCategories.setBackground(new java.awt.Color(255, 255, 255));
        tblCategories.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblCategories.setForeground(new java.awt.Color(11, 33, 24));
        tblCategories.setGridColor(new java.awt.Color(199, 213, 201));
        tblCategories.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblCategories.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblCategories.setShowHorizontalLines(true);
        tblCategories.setShowVerticalLines(true);
        tblCategories.setRowHeight(28);
        tblCategories.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Prohibited category", "Listings in this category"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblCategories.setFillsViewportHeight(true);
        tblCategories.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblCategoriesMouseClicked(evt);
            }
        });
        tblCategories.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblCategoriesKeyReleased(evt);
            }
        });
        { javax.swing.JLabel headerLabel = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER); headerLabel.setOpaque(true); headerLabel.setBackground(new java.awt.Color(40, 84, 71)); headerLabel.setForeground(java.awt.Color.WHITE); headerLabel.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13)); headerLabel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4))); tblCategories.getTableHeader().setDefaultRenderer((headerTable, headerValue, headerSelected, headerFocus, headerRow, headerColumn) -> { headerLabel.setText(headerValue == null ? "" : headerValue.toString()); return headerLabel; }); }
        tblCategoriesScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        tblCategoriesScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        tblCategoriesScrollPane.setViewportView(tblCategories);
        tblCategoriesScrollPane.getViewport().setBackground(tblCategoriesScrollPane.getBackground());

        categoriesPanel.add(tblCategoriesScrollPane, java.awt.BorderLayout.CENTER);

        tablesPanel.add(categoriesPanel);

        add(tablesPanel, java.awt.BorderLayout.CENTER);

        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new java.awt.GridLayout(1, 2, 12, 0));

        resolvePanel.setOpaque(false);
        resolvePanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Resolve safety alert", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        resolvePanel.setLayout(new java.awt.BorderLayout(0, 6));

        resolveInfoPanel.setOpaque(false);
        resolveInfoPanel.setLayout(new java.awt.GridLayout(2, 2, 12, 6));

        lblAlert.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAlert.setForeground(new java.awt.Color(31, 64, 50));
        lblAlert.setText("Alert");
        resolveInfoPanel.add(lblAlert);

        lblAlertValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblAlertValue.setForeground(new java.awt.Color(11, 33, 24));
        lblAlertValue.setText("-");
        resolveInfoPanel.add(lblAlertValue);

        lblAlertListing.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAlertListing.setForeground(new java.awt.Color(31, 64, 50));
        lblAlertListing.setText("Listing");
        resolveInfoPanel.add(lblAlertListing);

        lblAlertListingValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblAlertListingValue.setForeground(new java.awt.Color(11, 33, 24));
        lblAlertListingValue.setText("-");
        resolveInfoPanel.add(lblAlertListingValue);

        resolvePanel.add(resolveInfoPanel, java.awt.BorderLayout.NORTH);

        resolutionPanel.setOpaque(false);
        resolutionPanel.setLayout(new java.awt.BorderLayout(0, 4));

        lblResolution.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblResolution.setForeground(new java.awt.Color(31, 64, 50));
        lblResolution.setText("Resolution note (required)");
        resolutionPanel.add(lblResolution, java.awt.BorderLayout.NORTH);

        txtResolution.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtResolution.setForeground(new java.awt.Color(11, 33, 24));
        txtResolution.setColumns(20);
        txtResolution.setLineWrap(true);
        txtResolution.setRows(3);
        txtResolution.setWrapStyleWord(true);
        txtResolutionScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        txtResolutionScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        txtResolutionScrollPane.setViewportView(txtResolution);
        txtResolutionScrollPane.getViewport().setBackground(txtResolutionScrollPane.getBackground());

        resolutionPanel.add(txtResolutionScrollPane, java.awt.BorderLayout.CENTER);

        resolvePanel.add(resolutionPanel, java.awt.BorderLayout.CENTER);

        resolveActionsPanel.setOpaque(false);
        resolveActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnTrackItem.setBackground(new java.awt.Color(40, 84, 71));
        btnTrackItem.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnTrackItem.setForeground(new java.awt.Color(255, 255, 255));
        btnTrackItem.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnTrackItem.setContentAreaFilled(true);
        btnTrackItem.setOpaque(true);
        btnTrackItem.setText("Track item");
        btnTrackItem.setToolTipText("Follow the food in this alert from donor to food bank on a live map");
        btnTrackItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTrackItemActionPerformed(evt);
            }
        });
        resolveActionsPanel.add(btnTrackItem);

        btnReject.setBackground(new java.awt.Color(111, 148, 127));
        btnReject.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnReject.setForeground(new java.awt.Color(11, 33, 24));
        btnReject.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnReject.setContentAreaFilled(true);
        btnReject.setOpaque(true);
        btnReject.setText("Reject food");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        resolveActionsPanel.add(btnReject);

        btnRelease.setBackground(new java.awt.Color(40, 84, 71));
        btnRelease.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRelease.setForeground(new java.awt.Color(255, 255, 255));
        btnRelease.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnRelease.setContentAreaFilled(true);
        btnRelease.setOpaque(true);
        btnRelease.setText("Release food");
        btnRelease.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReleaseActionPerformed(evt);
            }
        });
        resolveActionsPanel.add(btnRelease);

        resolvePanel.add(resolveActionsPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(resolvePanel);

        categoryPanel.setOpaque(false);
        categoryPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Manage prohibited category", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        categoryPanel.setLayout(new java.awt.BorderLayout(0, 6));

        categoryInfoPanel.setOpaque(false);
        categoryInfoPanel.setLayout(new java.awt.GridLayout(2, 2, 12, 6));

        lblSelectedCategory.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblSelectedCategory.setForeground(new java.awt.Color(31, 64, 50));
        lblSelectedCategory.setText("Selected category");
        categoryInfoPanel.add(lblSelectedCategory);

        lblSelectedCategoryValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblSelectedCategoryValue.setForeground(new java.awt.Color(11, 33, 24));
        lblSelectedCategoryValue.setText("-");
        categoryInfoPanel.add(lblSelectedCategoryValue);

        lblCategoryName.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblCategoryName.setForeground(new java.awt.Color(31, 64, 50));
        lblCategoryName.setText("Category name");
        categoryInfoPanel.add(lblCategoryName);

        txtCategory.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtCategory.setForeground(new java.awt.Color(11, 33, 24));
        txtCategory.setColumns(16);
        categoryInfoPanel.add(txtCategory);

        categoryPanel.add(categoryInfoPanel, java.awt.BorderLayout.NORTH);

        lblCategoryHint.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblCategoryHint.setForeground(new java.awt.Color(104, 122, 112));
        lblCategoryHint.setText("Prohibited food cannot be claimed, picked up or distributed.");
        categoryPanel.add(lblCategoryHint, java.awt.BorderLayout.CENTER);

        categoryActionsPanel.setOpaque(false);
        categoryActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnRemove.setBackground(new java.awt.Color(111, 148, 127));
        btnRemove.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRemove.setForeground(new java.awt.Color(11, 33, 24));
        btnRemove.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnRemove.setContentAreaFilled(true);
        btnRemove.setOpaque(true);
        btnRemove.setText("Remove");
        btnRemove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRemoveActionPerformed(evt);
            }
        });
        categoryActionsPanel.add(btnRemove);

        btnUpdate.setBackground(new java.awt.Color(111, 148, 127));
        btnUpdate.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnUpdate.setForeground(new java.awt.Color(11, 33, 24));
        btnUpdate.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnUpdate.setContentAreaFilled(true);
        btnUpdate.setOpaque(true);
        btnUpdate.setText("Update");
        btnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateActionPerformed(evt);
            }
        });
        categoryActionsPanel.add(btnUpdate);

        btnAdd.setBackground(new java.awt.Color(40, 84, 71));
        btnAdd.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnAdd.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnAdd.setContentAreaFilled(true);
        btnAdd.setOpaque(true);
        btnAdd.setText("Add");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        categoryActionsPanel.add(btnAdd);

        categoryPanel.add(categoryActionsPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(categoryPanel);

        add(bottomPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        populateAlerts();
        populateCategories();
        clearAlertDetails();
        clearCategoryDetails();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void tblAlertsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblAlertsMouseClicked
        displaySelectedAlert();
    }//GEN-LAST:event_tblAlertsMouseClicked

    private void tblAlertsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblAlertsKeyReleased
        displaySelectedAlert();
    }//GEN-LAST:event_tblAlertsKeyReleased

    private void tblCategoriesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblCategoriesMouseClicked
        displaySelectedCategory();
    }//GEN-LAST:event_tblCategoriesMouseClicked

    private void tblCategoriesKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblCategoriesKeyReleased
        displaySelectedCategory();
    }//GEN-LAST:event_tblCategoriesKeyReleased

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        int selectedRow = tblAlerts.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an alert from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SafetyAlert selected = (SafetyAlert) tblAlerts.getModel().getValueAt(selectedRow, 0);
        if (txtResolution.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a resolution note.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).resolveSafetyAlert(account, selected, SafetyAlert.Outcome.REJECT, txtResolution.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateAlerts();
        clearAlertDetails();
        JOptionPane.showMessageDialog(this, "Alert resolved. The food has been rejected and stays blocked.");
    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnReleaseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReleaseActionPerformed
        int selectedRow = tblAlerts.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an alert from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SafetyAlert selected = (SafetyAlert) tblAlerts.getModel().getValueAt(selectedRow, 0);
        if (txtResolution.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a resolution note.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).resolveSafetyAlert(account, selected, SafetyAlert.Outcome.RELEASE, txtResolution.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateAlerts();
        clearAlertDetails();
        JOptionPane.showMessageDialog(this, "Alert resolved. The food has been released.");
    }//GEN-LAST:event_btnReleaseActionPerformed

    private void btnRemoveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoveActionPerformed
        int selectedRow = tblCategories.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a category from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String selected = (String) tblCategories.getModel().getValueAt(selectedRow, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Remove " + selected + " from the prohibited list?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            new SafetyService(system).removeProhibitedCategory(account, selected);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateCategories();
        clearCategoryDetails();
        JOptionPane.showMessageDialog(this, "Category removed from the prohibited list.");
    }//GEN-LAST:event_btnRemoveActionPerformed

    private void btnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateActionPerformed
        int selectedRow = tblCategories.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a category from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String selected = (String) tblCategories.getModel().getValueAt(selectedRow, 0);
        if (txtCategory.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a category name.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).updateProhibitedCategory(account, selected, txtCategory.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateCategories();
        clearCategoryDetails();
        JOptionPane.showMessageDialog(this, "Category updated successfully.");
    }//GEN-LAST:event_btnUpdateActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        if (txtCategory.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a category name.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).addProhibitedCategory(account, txtCategory.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateCategories();
        clearCategoryDetails();
        JOptionPane.showMessageDialog(this, "Category added to the prohibited list.");
    }//GEN-LAST:event_btnAddActionPerformed


    private void btnTrackItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTrackItemActionPerformed
        int selectedRow = tblAlerts.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an alert from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        SafetyAlert selected = (SafetyAlert) tblAlerts.getModel().getValueAt(selectedRow, 0);
        ItemTrackerDialog.open(this, system, selected.getListing());
    }//GEN-LAST:event_btnTrackItemActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel alertsPanel;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnRelease;
    private javax.swing.JButton btnRemove;
    private javax.swing.JButton btnTrackItem;
    private javax.swing.JButton btnUpdate;
    private javax.swing.JPanel categoriesPanel;
    private javax.swing.JPanel categoryActionsPanel;
    private javax.swing.JPanel categoryInfoPanel;
    private javax.swing.JPanel categoryPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JLabel lblAlert;
    private javax.swing.JLabel lblAlertListing;
    private javax.swing.JLabel lblAlertListingValue;
    private javax.swing.JLabel lblAlertValue;
    private javax.swing.JLabel lblCategoryHint;
    private javax.swing.JLabel lblCategoryName;
    private javax.swing.JLabel lblResolution;
    private javax.swing.JLabel lblSelectedCategory;
    private javax.swing.JLabel lblSelectedCategoryValue;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel refreshPanel;
    private javax.swing.JPanel resolutionPanel;
    private javax.swing.JPanel resolveActionsPanel;
    private javax.swing.JPanel resolveInfoPanel;
    private javax.swing.JPanel resolvePanel;
    private javax.swing.JPanel tablesPanel;
    private javax.swing.JTable tblAlerts;
    private javax.swing.JScrollPane tblAlertsScrollPane;
    private javax.swing.JTable tblCategories;
    private javax.swing.JScrollPane tblCategoriesScrollPane;
    private javax.swing.JPanel titlePanel;
    private javax.swing.JTextField txtCategory;
    private javax.swing.JTextArea txtResolution;
    private javax.swing.JScrollPane txtResolutionScrollPane;
    // End of variables declaration//GEN-END:variables

}
