package foodrescue.ui.health;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.WorkRequest;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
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
        lblStatusValue.setText(selected.getStatus().toString());
        if (selected.getDecisionReason() == null) {
            txtReason.setText("");
        } else {
            txtReason.setText(selected.getDecisionReason());
        }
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
        inspectionPanel = new javax.swing.JPanel();
        btnRequestInspection = new javax.swing.JButton();
        decisionPanel = new javax.swing.JPanel();
        lblReason = new javax.swing.JLabel();
        reasonScrollPane = new javax.swing.JScrollPane();
        txtReason = new javax.swing.JTextArea();
        actionsPanel = new javax.swing.JPanel();
        btnReject = new javax.swing.JButton();
        btnApprove = new javax.swing.JButton();

        setBackground(new java.awt.Color(253, 232, 238));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setLayout(new java.awt.BorderLayout(0, 12));

        headerPanel.setOpaque(false);
        headerPanel.setLayout(new java.awt.BorderLayout());

        titlePanel.setOpaque(false);
        titlePanel.setLayout(new java.awt.GridLayout(2, 1, 0, 2));

        lblTitle.setFont(lblTitle.getFont().deriveFont(lblTitle.getFont().getStyle() | java.awt.Font.BOLD, lblTitle.getFont().getSize()+6));
        lblTitle.setText("Donor approvals");
        titlePanel.add(lblTitle);

        lblSubtitle.setText("Review donor applications, record a decision, or request an inspection.");
        titlePanel.add(lblSubtitle);

        headerPanel.add(titlePanel, java.awt.BorderLayout.WEST);

        refreshPanel.setOpaque(false);
        refreshPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        refreshPanel.add(btnRefresh);

        headerPanel.add(refreshPanel, java.awt.BorderLayout.EAST);

        add(headerPanel, java.awt.BorderLayout.NORTH);

        listPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Donor applications"));
        listPanel.setOpaque(false);
        listPanel.setLayout(new java.awt.BorderLayout());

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
        tblApprovals.setRowHeight(26);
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
        tableScrollPane.setViewportView(tblApprovals);

        listPanel.add(tableScrollPane, java.awt.BorderLayout.CENTER);

        add(listPanel, java.awt.BorderLayout.CENTER);

        bottomPanel.setOpaque(false);
        bottomPanel.setLayout(new java.awt.BorderLayout(12, 0));

        detailsPanel.setOpaque(false);
        detailsPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Selected application"));
        detailsPanel.setLayout(new java.awt.BorderLayout(0, 8));

        infoPanel.setOpaque(false);
        infoPanel.setLayout(new java.awt.GridLayout(3, 2, 12, 6));

        lblDonor.setText("Donor");
        infoPanel.add(lblDonor);

        lblDonorValue.setText("-");
        infoPanel.add(lblDonorValue);

        lblAddress.setText("Address");
        infoPanel.add(lblAddress);

        lblAddressValue.setText("-");
        infoPanel.add(lblAddressValue);

        lblStatus.setText("Status");
        infoPanel.add(lblStatus);

        lblStatusValue.setText("-");
        infoPanel.add(lblStatusValue);

        detailsPanel.add(infoPanel, java.awt.BorderLayout.CENTER);

        inspectionPanel.setOpaque(false);
        inspectionPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING));

        btnRequestInspection.setText("Request inspection");
        btnRequestInspection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestInspectionActionPerformed(evt);
            }
        });
        inspectionPanel.add(btnRequestInspection);

        detailsPanel.add(inspectionPanel, java.awt.BorderLayout.SOUTH);

        bottomPanel.add(detailsPanel, java.awt.BorderLayout.WEST);

        decisionPanel.setOpaque(false);
        decisionPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Decision"));
        decisionPanel.setLayout(new java.awt.BorderLayout(0, 6));

        lblReason.setText("Reason (required to approve or reject)");
        decisionPanel.add(lblReason, java.awt.BorderLayout.NORTH);

        txtReason.setColumns(24);
        txtReason.setLineWrap(true);
        txtReason.setRows(4);
        txtReason.setWrapStyleWord(true);
        reasonScrollPane.setViewportView(txtReason);

        decisionPanel.add(reasonScrollPane, java.awt.BorderLayout.CENTER);

        actionsPanel.setOpaque(false);
        actionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.TRAILING));

        btnReject.setText("Reject");
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        actionsPanel.add(btnReject);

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
        JOptionPane.showMessageDialog(this, "Donor rejected successfully.");
    }//GEN-LAST:event_btnRejectActionPerformed
    private void tblApprovalsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblApprovalsMouseClicked
        // TODO add your handling code here:
        displaySelectedApplication();
    }//GEN-LAST:event_tblApprovalsMouseClicked

    private void tblApprovalsKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tblApprovalsKeyReleased
        // TODO add your handling code here:
        displaySelectedApplication();
    }//GEN-LAST:event_tblApprovalsKeyReleased


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel actionsPanel;
    private javax.swing.JPanel bottomPanel;
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnRequestInspection;
    private javax.swing.JPanel decisionPanel;
    private javax.swing.JPanel detailsPanel;
    private javax.swing.JPanel headerPanel;
    private javax.swing.JPanel infoPanel;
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
