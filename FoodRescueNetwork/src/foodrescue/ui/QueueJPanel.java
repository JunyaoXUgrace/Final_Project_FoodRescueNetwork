package foodrescue.ui;

import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.work.WorkQueue;
import foodrescue.model.work.WorkRequest;
import foodrescue.util.BostonTime;
import java.util.Comparator;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public final class QueueJPanel extends javax.swing.JPanel {
    private final UserAccount account;

    public QueueJPanel() {
        this(null);
    }

    public QueueJPanel(UserAccount account) {
        this.account = account;
        initComponents();
        folder.getAccessibleContext().setAccessibleName("Queue folder");
        folder.addActionListener(event -> refresh());
        refreshButton.addActionListener(event -> refresh());
        refresh();
    }

    void refresh() {
        if (account == null) return;
        DefaultTableModel rows = (DefaultTableModel) requestsTable.getModel();
        rows.setRowCount(0);
        boolean inbox = folder.getSelectedIndex() == 0;
        // Delivery staff share one organization. Each driver opens their personal assignment inbox.
        WorkQueue receivingQueue = account.getRole().getType() == RoleType.DRIVER
                ? account.getWorkQueue() : account.getOrganization().getWorkQueue();
        List<WorkRequest> requests = inbox
                ? receivingQueue.getInboxFor(account)
                : account.getWorkQueue().getRequests().stream()
                        .filter(request -> request.getSender() == account).toList();
        requests.stream().sorted(Comparator.comparing(WorkRequest::getUpdatedAt).reversed())
                .forEach(request -> rows.addRow(new Object[]{
                    request.getId(), request.getType(), request.getSubjectId(), request.getStatus(),
                    request.getSenderUsername(), request.getReceiverOrganization().getName(),
                    BostonTime.formatQueueTime(request.getUpdatedAt())
                }));
        String location = inbox ? " in your inbox" : " sent by you";
        count.setText(rows.getRowCount() + (rows.getRowCount() == 1 ? " request" : " requests") + location);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        toolbar = new javax.swing.JPanel();
        folder = new javax.swing.JComboBox<>();
        refreshButton = new javax.swing.JButton();
        lblQueueSearch = new javax.swing.JLabel();
        txtQueueSearch = new javax.swing.JTextField();
        pnlQueueSearchActions = new javax.swing.JPanel();
        btnQueueSearch = new javax.swing.JButton();
        btnQueueClear = new javax.swing.JButton();
        lblQueueType = new javax.swing.JLabel();
        cmbQueueType = new javax.swing.JComboBox<>();
        lblQueueStatus = new javax.swing.JLabel();
        cmbQueueStatus = new javax.swing.JComboBox<>();
        lblQueueSort = new javax.swing.JLabel();
        cmbQueueSort = new javax.swing.JComboBox<>();
        scrollPane = new javax.swing.JScrollPane();
        requestsTable = new javax.swing.JTable();
        btnQueueViewDetails = new javax.swing.JButton();
        count = new javax.swing.JLabel();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 20, 14, 20));
        setLayout(new java.awt.GridBagLayout());

        toolbar.setLayout(new java.awt.GridBagLayout());

        folder.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Inbox", "Sent" }));
        folder.setToolTipText("Select incoming requests or your sent requests");
        folder.setPreferredSize(new java.awt.Dimension(110, 30));
        folder.setMinimumSize(new java.awt.Dimension(110, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        toolbar.add(folder, gridBagConstraints);

        refreshButton.setText("Refresh");
        refreshButton.setPreferredSize(new java.awt.Dimension(88, 30));
        refreshButton.setMinimumSize(new java.awt.Dimension(88, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        toolbar.add(refreshButton, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        add(toolbar, gridBagConstraints);

        lblQueueSearch.setText("Search");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 8);
        add(lblQueueSearch, gridBagConstraints);

        txtQueueSearch.setToolTipText("Search by request ID, record ID, food name, sender, or destination");
        txtQueueSearch.setPreferredSize(new java.awt.Dimension(150, 30));
        txtQueueSearch.setMinimumSize(new java.awt.Dimension(48, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        add(txtQueueSearch, gridBagConstraints);

        pnlQueueSearchActions.setLayout(new java.awt.GridBagLayout());

        btnQueueSearch.setText("Search");
        btnQueueSearch.setEnabled(false);
        btnQueueSearch.setPreferredSize(new java.awt.Dimension(80, 30));
        btnQueueSearch.setMinimumSize(new java.awt.Dimension(80, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        pnlQueueSearchActions.add(btnQueueSearch, gridBagConstraints);

        btnQueueClear.setText("Clear");
        btnQueueClear.setEnabled(false);
        btnQueueClear.setPreferredSize(new java.awt.Dimension(80, 30));
        btnQueueClear.setMinimumSize(new java.awt.Dimension(80, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        pnlQueueSearchActions.add(btnQueueClear, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        add(pnlQueueSearchActions, gridBagConstraints);

        lblQueueType.setText("Type");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 8);
        add(lblQueueType, gridBagConstraints);

        cmbQueueType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Food Claim", "Pickup", "Distribution", "Donor Approval", "Inspection", "Safety Alert" }));
        cmbQueueType.setPreferredSize(new java.awt.Dimension(156, 30));
        cmbQueueType.setMinimumSize(new java.awt.Dimension(130, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(cmbQueueType, gridBagConstraints);

        lblQueueStatus.setText("Status");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 16, 0, 8);
        add(lblQueueStatus, gridBagConstraints);

        cmbQueueStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Approved", "Rejected", "Confirmed", "Requested", "Assigned", "Picked Up", "Delivered", "Failed", "Completed", "Open", "Resolved" }));
        cmbQueueStatus.setPreferredSize(new java.awt.Dimension(132, 30));
        cmbQueueStatus.setMinimumSize(new java.awt.Dimension(109, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.45;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(cmbQueueStatus, gridBagConstraints);

        lblQueueSort.setText("Sort by");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 8);
        add(lblQueueSort, gridBagConstraints);

        cmbQueueSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Recently updated", "Oldest update first" }));
        cmbQueueSort.setPreferredSize(new java.awt.Dimension(160, 30));
        cmbQueueSort.setMinimumSize(new java.awt.Dimension(154, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(cmbQueueSort, gridBagConstraints);

        scrollPane.setMinimumSize(new java.awt.Dimension(80, 46));
        scrollPane.setPreferredSize(new java.awt.Dimension(430, 200));

        requestsTable.setAutoCreateRowSorter(true);
        requestsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request", "Type", "Record", "Status", "From", "Initial destination", "Updated (Boston)"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPane.setViewportView(requestsTable);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 0, 0);
        add(scrollPane, gridBagConstraints);

        btnQueueViewDetails.setText("View details");
        btnQueueViewDetails.setEnabled(false);
        btnQueueViewDetails.setPreferredSize(new java.awt.Dimension(116, 30));
        btnQueueViewDetails.setMinimumSize(new java.awt.Dimension(116, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 0, 0);
        add(btnQueueViewDetails, gridBagConstraints);

        count.setText("Showing … of … requests");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 0, 0);
        add(count, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnQueueClear;
    private javax.swing.JButton btnQueueSearch;
    private javax.swing.JButton btnQueueViewDetails;
    private javax.swing.JComboBox<String> cmbQueueSort;
    private javax.swing.JComboBox<String> cmbQueueStatus;
    private javax.swing.JComboBox<String> cmbQueueType;
    private javax.swing.JLabel count;
    private javax.swing.JComboBox<String> folder;
    private javax.swing.JLabel lblQueueSearch;
    private javax.swing.JLabel lblQueueSort;
    private javax.swing.JLabel lblQueueStatus;
    private javax.swing.JLabel lblQueueType;
    private javax.swing.JPanel pnlQueueSearchActions;
    private javax.swing.JButton refreshButton;
    private javax.swing.JTable requestsTable;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel toolbar;
    private javax.swing.JTextField txtQueueSearch;
    // End of variables declaration//GEN-END:variables
}
