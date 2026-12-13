package foodrescue.ui.health;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.WorkRequest;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import foodrescue.ui.MapLinks;
// Primary Owner: Sonal Gabburi. Add this role’s feature panels here.
// Route new business actions through SafetyService using the signed-in system and account.
public final class ApprovalOfficerWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    public ApprovalOfficerWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents(); 
        populateTable();
       }
    private void populateTable() {
        DefaultTableModel model = (DefaultTableModel) tblApprovals.getModel();
        model.setRowCount(0);
        for (WorkRequest request : account.getOrganization().getWorkQueue().getInboxFor(account)) {
            if (request instanceof DonorApprovalRequest) {
                DonorApprovalRequest approval = (DonorApprovalRequest) request;
                Object row[] = new Object[5];
                row[0] = approval;
                row[1] = approval.getDonor().getName();
                row[2] = approval.getDonor().getAddress();
                row[3] = BostonTime.formatQueueTime(approval.getCreatedAt());
                row[4] = approval.getStatus();
                model.addRow(row);
            }
        }
    }
    private void clearDetails() {
        lblDonorValue.setText("-");
        lblAddressValue.setText("-");
        lblStatusValue.setText("-");
        lblInspectionValue.setText("-");
        txtReason.setText("");
    }
    private void displaySelectedApplication() {
        int selectedRow = tblApprovals.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }
        DonorApprovalRequest selected = (DonorApprovalRequest) tblApprovals.getModel().getValueAt(selectedRow, 0);
        lblDonorValue.setText(selected.getDonor().getName());
        lblAddressValue.setText(selected.getDonor().getAddress());
        if (selected.getDecisionReason() == null) {
            lblStatusValue.setText(selected.getStatus().toString());
        } else {
            lblStatusValue.setText(selected.getStatus() + " - " + selected.getDecisionReason());
        }
        txtReason.setText("");
        InspectionRequest inspection = new SafetyService(system).findLatestInspection(account, selected.getDonor());
        if (inspection == null) {
            lblInspectionValue.setText("No inspection requested");
        } else if (inspection.getStatus() == RequestStatus.REQUESTED) {
            lblInspectionValue.setText("Waiting for Inspector (requested " + BostonTime.formatQueueTime(inspection.getCreatedAt()) + ")");
        } else if (inspection.getResult() == InspectionRequest.Result.FAIL) {
            lblInspectionValue.setText("FAILED " + BostonTime.formatQueueTime(inspection.getUpdatedAt()) + " - " + inspection.getNotes());
        } else {
            lblInspectionValue.setText("PASSED " + BostonTime.formatQueueTime(inspection.getUpdatedAt()) + " - " + inspection.getNotes());
        }
        lblInspectionValue.setToolTipText(lblInspectionValue.getText());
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
        listPanel = new javax.swing.JPanel();
        tableScrollPane = new javax.swing.JScrollPane();
        tblApprovals = new javax.swing.JTable();
        bottomPanel = new javax.swing.JPanel();
        detailsPanel = new javax.swing.JPanel();
        infoPanel = new javax.swing.JPanel();
        lblDonor = new javax.swing.JLabel();
        lblDonorValue = new javax.swing.JLabel();
        lblAddress = new javax.swing.JLabel();
        lblAddressValue = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        lblStatusValue = new javax.swing.JLabel();
        lblInspection = new javax.swing.JLabel();
        lblInspectionValue = new javax.swing.JLabel();
        inspectionPanel = new javax.swing.JPanel();
        btnRequestInspection = new javax.swing.JButton();
        btnViewMap = new javax.swing.JButton();
        decisionPanel = new javax.swing.JPanel();
        lblReason = new javax.swing.JLabel();
        reasonScrollPane = new javax.swing.JScrollPane();
        txtReason = new javax.swing.JTextArea();
        actionsPanel = new javax.swing.JPanel();
        btnReject = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();

        setBackground(new java.awt.Color(238, 242, 234));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setLayout(new java.awt.BorderLayout(0, 12));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.BorderLayout());

        titlePanel.setOpaque(false);
        titlePanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(40, 84, 71));
        lblTitle.setText("Donor approvals");
        titlePanel.add(lblTitle);

        lblSubtitle.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblSubtitle.setForeground(new java.awt.Color(104, 122, 112));
        lblSubtitle.setText("Review donor applications, record a decision, or request an inspection.");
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

        listPanel.setOpaque(false);
        listPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Donor applications", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        listPanel.setLayout(new java.awt.BorderLayout());

        tblApprovals.setBackground(new java.awt.Color(255, 255, 255));
        tblApprovals.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblApprovals.setForeground(new java.awt.Color(11, 33, 24));
        tblApprovals.setGridColor(new java.awt.Color(199, 213, 201));
        tblApprovals.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblApprovals.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblApprovals.setShowHorizontalLines(true);
        tblApprovals.setShowVerticalLines(true);
        tblApprovals.setRowHeight(28);
        tblApprovals.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Donor", "Address", "Submitted (Boston)", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblApprovals.setFillsViewportHeight(true);
        tblApprovals.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblApprovalsMouseClicked(evt);
            }
        });
        tblApprovals.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                tblApprovalsKeyReleased(evt);
            }
        });
        { javax.swing.JLabel headerLabel = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER); headerLabel.setOpaque(true); headerLabel.setBackground(new java.awt.Color(40, 84, 71)); headerLabel.setForeground(java.awt.Color.WHITE); headerLabel.setFont(new java.awt.Font("Helvetica Neue", java.awt.Font.BOLD, 13)); headerLabel.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 1, new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4))); tblApprovals.getTableHeader().setDefaultRenderer((headerTable, headerValue, headerSelected, headerFocus, headerRow, headerColumn) -> { headerLabel.setText(headerValue == null ? "" : headerValue.toString()); return headerLabel; }); }
        tableScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        tableScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        tableScrollPane.setViewportView(tblApprovals);
        tableScrollPane.getViewport().setBackground(tableScrollPane.getBackground());

        listPanel.add(tableScrollPane, java.awt.BorderLayout.CENTER);

        add(listPanel, java.awt.BorderLayout.CENTER);

        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new java.awt.BorderLayout(12, 0));

        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Selected application", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        detailsPanel.setLayout(new java.awt.BorderLayout(0, 8));

        infoPanel.setOpaque(false);
        infoPanel.setLayout(new java.awt.GridLayout(4, 2, 12, 6));

        lblDonor.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblDonor.setForeground(new java.awt.Color(31, 64, 50));
        lblDonor.setText("Donor");
        infoPanel.add(lblDonor);

        lblDonorValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblDonorValue.setForeground(new java.awt.Color(11, 33, 24));
        lblDonorValue.setText("-");
        infoPanel.add(lblDonorValue);

        lblAddress.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAddress.setForeground(new java.awt.Color(31, 64, 50));
        lblAddress.setText("Address");
        infoPanel.add(lblAddress);

        lblAddressValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblAddressValue.setForeground(new java.awt.Color(11, 33, 24));
        lblAddressValue.setText("-");
        infoPanel.add(lblAddressValue);

        lblStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblStatus.setText("Status");
        infoPanel.add(lblStatus);

        lblStatusValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblStatusValue.setForeground(new java.awt.Color(11, 33, 24));
        lblStatusValue.setText("-");
        infoPanel.add(lblStatusValue);

        lblInspection.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblInspection.setForeground(new java.awt.Color(31, 64, 50));
        lblInspection.setText("Latest inspection");
        infoPanel.add(lblInspection);

        lblInspectionValue.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        lblInspectionValue.setForeground(new java.awt.Color(11, 33, 24));
        lblInspectionValue.setText("-");
        infoPanel.add(lblInspectionValue);

        detailsPanel.add(infoPanel, java.awt.BorderLayout.CENTER);

        inspectionPanel.setOpaque(false);
        inspectionPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING));

        btnRequestInspection.setBackground(new java.awt.Color(111, 148, 127));
        btnRequestInspection.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRequestInspection.setForeground(new java.awt.Color(11, 33, 24));
        btnRequestInspection.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnRequestInspection.setContentAreaFilled(true);
        btnRequestInspection.setOpaque(true);
        btnRequestInspection.setText("Request inspection");
        btnRequestInspection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestInspectionActionPerformed(evt);
            }
        });
        inspectionPanel.add(btnRequestInspection);

        btnViewMap.setBackground(new java.awt.Color(111, 148, 127));
        btnViewMap.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnViewMap.setForeground(new java.awt.Color(11, 33, 24));
        btnViewMap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnViewMap.setContentAreaFilled(true);
        btnViewMap.setOpaque(true);
        btnViewMap.setText("View on map");
        btnViewMap.setToolTipText("Show the selected donor address on a map");
        btnViewMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewMapActionPerformed(evt);
            }
        });
        inspectionPanel.add(btnViewMap);

        detailsPanel.add(inspectionPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(detailsPanel, java.awt.BorderLayout.WEST);

        decisionPanel.setOpaque(false);
        decisionPanel.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), "Decision", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Helvetica Neue", 1, 14), new java.awt.Color(40, 84, 71))); // NOI18N
        decisionPanel.setLayout(new java.awt.BorderLayout(0, 6));

        lblReason.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblReason.setForeground(new java.awt.Color(31, 64, 50));
        lblReason.setText("Reason (required to approve or reject)");
        decisionPanel.add(lblReason, java.awt.BorderLayout.NORTH);

        txtReason.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtReason.setForeground(new java.awt.Color(11, 33, 24));
        txtReason.setColumns(24);
        txtReason.setLineWrap(true);
        txtReason.setRows(4);
        txtReason.setWrapStyleWord(true);
        reasonScrollPane.setBackground(new java.awt.Color(255, 255, 255));
        reasonScrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        reasonScrollPane.setViewportView(txtReason);
        reasonScrollPane.getViewport().setBackground(reasonScrollPane.getBackground());

        decisionPanel.add(reasonScrollPane, java.awt.BorderLayout.CENTER);

        actionsPanel.setOpaque(false);
        actionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnReject.setBackground(new java.awt.Color(111, 148, 127));
        btnReject.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnReject.setForeground(new java.awt.Color(11, 33, 24));
        btnReject.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnReject.setContentAreaFilled(true);
        btnReject.setOpaque(true);
        btnReject.setText("Reject");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        actionsPanel.add(btnReject);

        btnApprove.setBackground(new java.awt.Color(40, 84, 71));
        btnApprove.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnApprove.setForeground(new java.awt.Color(255, 255, 255));
        btnApprove.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(4, 12, 4, 12)));
        btnApprove.setContentAreaFilled(true);
        btnApprove.setOpaque(true);
        btnApprove.setText("Approve");
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });
        actionsPanel.add(btnApprove);

        decisionPanel.add(actionsPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(decisionPanel, java.awt.BorderLayout.CENTER);

        add(bottomPanel, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        populateTable();
        clearDetails();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnRequestInspectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestInspectionActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblApprovals.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an application from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DonorApprovalRequest selected = (DonorApprovalRequest) tblApprovals.getModel().getValueAt(selectedRow, 0);
        try {
            new SafetyService(system).requestInspection(account, selected);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        displaySelectedApplication();
        JOptionPane.showMessageDialog(this, "Inspection requested successfully.");
    }//GEN-LAST:event_btnRequestInspectionActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblApprovals.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an application from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DonorApprovalRequest selected = (DonorApprovalRequest) tblApprovals.getModel().getValueAt(selectedRow, 0);
        if (selected.getStatus() == RequestStatus.APPROVED) {
            JOptionPane.showMessageDialog(this, "This donor is already approved.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selected.getStatus() == RequestStatus.REJECTED) {
            JOptionPane.showMessageDialog(this, "This application was rejected and cannot be approved. The donor must submit a new application.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (txtReason.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a decision reason.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).decideDonorApproval(account, selected, true, txtReason.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateTable();
        clearDetails();
        JOptionPane.showMessageDialog(this, "Donor approved successfully.");
    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblApprovals.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an application from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DonorApprovalRequest selected = (DonorApprovalRequest) tblApprovals.getModel().getValueAt(selectedRow, 0);
        if (selected.getStatus() == RequestStatus.REJECTED) {
            JOptionPane.showMessageDialog(this, "This application has already been rejected.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean revoking = selected.getStatus() == RequestStatus.APPROVED;
        if (revoking) {
            InspectionRequest inspection = new SafetyService(system).findLatestInspection(account, selected.getDonor());
            if (inspection == null || inspection.getStatus() == RequestStatus.REQUESTED
                    || inspection.getResult() != InspectionRequest.Result.FAIL) {
                JOptionPane.showMessageDialog(this, "This donor is already approved. Approval can only be revoked after a failed inspection.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        if (txtReason.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a decision reason.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            new SafetyService(system).decideDonorApproval(account, selected, false, txtReason.getText());
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        populateTable();
        clearDetails();
        if (revoking) {
            JOptionPane.showMessageDialog(this, "Approval revoked. The donor can no longer publish food.");
        } else {
            JOptionPane.showMessageDialog(this, "Donor rejected successfully.");
        }
    }//GEN-LAST:event_btnRejectActionPerformed
    private void tblApprovalsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblApprovalsMouseClicked
        // TODO add your handling code here:
        displaySelectedApplication();
    }//GEN-LAST:event_tblApprovalsMouseClicked

    private void tblApprovalsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblApprovalsKeyReleased
        // TODO add your handling code here:
        displaySelectedApplication();
    }//GEN-LAST:event_tblApprovalsKeyReleased


    private void btnViewMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewMapActionPerformed
        int selectedRow = tblApprovals.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an application from the table.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        DonorApprovalRequest selected = (DonorApprovalRequest) tblApprovals.getModel().getValueAt(selectedRow, 0);
        MapLinks.open(this, selected.getDonor().getAddress());
    }//GEN-LAST:event_btnViewMapActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel actionsPanel;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnRequestInspection;
    private javax.swing.JButton btnViewMap;
    private javax.swing.JPanel decisionPanel;
    private javax.swing.JPanel detailsPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel infoPanel;
    private javax.swing.JLabel lblInspection;
    private javax.swing.JLabel lblInspectionValue;
    private javax.swing.JPanel inspectionPanel;
    private javax.swing.JLabel lblAddress;
    private javax.swing.JLabel lblAddressValue;
    private javax.swing.JLabel lblDonor;
    private javax.swing.JLabel lblDonorValue;
    private javax.swing.JLabel lblReason;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusValue;
    private javax.swing.JLabel lblSubtitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JPanel listPanel;
    private javax.swing.JScrollPane reasonScrollPane;
    private javax.swing.JPanel refreshPanel;
    private javax.swing.JScrollPane tableScrollPane;
    private javax.swing.JTable tblApprovals;
    private javax.swing.JPanel titlePanel;
    private javax.swing.JTextArea txtReason;
    // End of variables declaration//GEN-END:variables

}
