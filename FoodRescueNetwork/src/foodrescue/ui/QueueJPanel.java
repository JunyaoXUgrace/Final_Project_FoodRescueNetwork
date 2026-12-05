package foodrescue.ui;

import foodrescue.model.UserAccount;
import foodrescue.model.work.WorkRequest;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.GridBagLayout;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

public final class QueueJPanel extends JPanel {

    private final UserAccount account;
    private final QueueModel model = new QueueModel();
    private final TableRowSorter<QueueModel> sorter = new TableRowSorter<>(model);
    private final CardLayout cards = new CardLayout();
    private WorkRequestDetailsJPanel details;
    private String query = "";

    public QueueJPanel() {
        this(null);
    }

    public QueueJPanel(UserAccount account) {
        this.account = account;
        initComponents();
        prepareCards();

        requestsTable.setModel(model);
        requestsTable.setRowSorter(sorter);
        requestsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        requestsTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : BostonTime.formatQueueTime((Instant) value));
            }
        });

        folder.getAccessibleContext().setAccessibleName("Queue folder");
        folder.addActionListener(e -> refresh());
        refreshButton.addActionListener(e -> refresh());
        txtQueueSearch.addActionListener(e -> search());
        cmbQueueType.addActionListener(e -> filterRows(selectedRequest()));
        cmbQueueStatus.addActionListener(e -> filterRows(selectedRequest()));
        cmbQueueSort.addActionListener(e -> sortRows());

        requestsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnQueueViewDetails.setEnabled(selectedRequest() != null);
            }
        });

        btnQueueSearch.setEnabled(account != null);
        btnQueueClear.setEnabled(account != null);
        sortRows();
        refresh();
    }

    // [Junyao] Keep the layout from Design and give the details page its own card.
    private void prepareCards() {
        GridBagLayout original = (GridBagLayout) getLayout();
        JPanel list = new JPanel(new GridBagLayout());
        list.setBorder(getBorder());

        for (Component item : getComponents()) {
            list.add(item, original.getConstraints(item));
        }

        setBorder(null);
        setLayout(cards);
        add(list, "list");
    }

    private boolean isInbox() {
        return folder.getSelectedIndex() == 0;
    }

    // [Junyao] The table and the details page use the same Inbox and Sent rules.
    void refresh() {
        WorkRequest previous = selectedRequest();

        if (details != null) {
            cards.show(this, "list");
            remove(details);
            details = null;
            revalidate();
            repaint();
        }

        requestsTable.clearSelection();
        model.records = WorkRequestDetailsJPanel.visibleRequests(account, isInbox());
        model.fireTableDataChanged();
        filterRows(previous);
    }

    private void search() {
        query = txtQueueSearch.getText().strip().toLowerCase(Locale.ROOT);
        filterRows(selectedRequest());
    }

    private void clearSearch() {
        WorkRequest previous = selectedRequest();
        txtQueueSearch.setText("");
        query = "";
        cmbQueueType.setSelectedIndex(0);
        cmbQueueStatus.setSelectedIndex(0);
        cmbQueueSort.setSelectedIndex(0);
        sortRows();
        filterRows(previous);
    }

    private void sortRows() {
        SortOrder order = cmbQueueSort.getSelectedIndex() == 0
                ? SortOrder.DESCENDING : SortOrder.ASCENDING;
        sorter.setSortKeys(List.of(new RowSorter.SortKey(7, order)));
    }

    private void filterRows(WorkRequest previous) {
        String type = (String) cmbQueueType.getSelectedItem();
        String status = (String) cmbQueueStatus.getSelectedItem();

        sorter.setRowFilter(new RowFilter<QueueModel, Integer>() {
            @Override
            public boolean include(Entry<? extends QueueModel, ? extends Integer> row) {
                if (!"All".equals(type) && !row.getStringValue(1).equals(type)) {
                    return false;
                }
                if (!"All".equals(status) && !row.getStringValue(4).equals(status)) {
                    return false;
                }
                if (query.isEmpty()) {
                    return true;
                }

                // [Junyao] Search the request ID, record ID, food, sender, and destination.
                return contains(row.getStringValue(0))
                        || contains(row.getStringValue(2))
                        || contains(row.getStringValue(3))
                        || contains(row.getStringValue(5))
                        || contains(row.getStringValue(6));
            }
        });

        requestsTable.clearSelection();
        int index = previous == null ? -1 : model.records.indexOf(previous);
        if (index >= 0) {
            int visible = requestsTable.convertRowIndexToView(index);
            if (visible >= 0) {
                requestsTable.setRowSelectionInterval(visible, visible);
            }
        }

        btnQueueViewDetails.setEnabled(selectedRequest() != null);
        count.setText("Showing " + requestsTable.getRowCount() + " of " + model.getRowCount()
                + (model.getRowCount() == 1 ? " request" : " requests")
                + (isInbox() ? " in your inbox" : " sent by you"));
    }

    private boolean contains(String value) {
        return value.toLowerCase(Locale.ROOT).contains(query);
    }

    private WorkRequest selectedRequest() {
        int view = requestsTable.getSelectedRow();
        if (view < 0 || view >= requestsTable.getRowCount()) {
            return null;
        }

        int index = requestsTable.convertRowIndexToModel(view);
        return index < 0 || index >= model.records.size() ? null : model.records.get(index);
    }

    private void openDetails() {
        WorkRequest request = selectedRequest();
        if (request == null || details != null) {
            return;
        }

        try {
            details = new WorkRequestDetailsJPanel(account, request, isInbox(), this::refresh);
            add(details, "details");
            cards.show(this, "details");
            revalidate();
            repaint();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            refresh();
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Work Queue",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private static final class QueueModel extends AbstractTableModel {

        private final String[] columns = {
            "Request", "Type", "Record", "Food", "Status",
            "From", "Initial destination", "Updated (Boston)"
        };
        private List<WorkRequest> records = List.of();

        @Override
        public int getRowCount() {
            return records.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == 7 ? Instant.class : String.class;
        }

        @Override
        public Object getValueAt(int row, int column) {
            WorkRequest request = records.get(row);

            switch (column) {
                case 0:return request.getId();
                case 1:return request.getType().toString();
                case 2:return request.getSubjectId();
                case 3:return WorkRequestDetailsJPanel.foodName(request);
                case 4:return request.getStatus().toString();
                case 5:return request.getSenderUsername();
                case 6:return request.getReceiverOrganization().getName();
                case 7:return request.getUpdatedAt();
                default:throw new IndexOutOfBoundsException("Column " + column);
            }
        }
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

        lblQueueSearch.setText("Search:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 8);
        add(lblQueueSearch, gridBagConstraints);

        txtQueueSearch.setToolTipText("Search by request ID, record ID, food name, sender, or destination");
        txtQueueSearch.setMinimumSize(new java.awt.Dimension(200, 30));
        txtQueueSearch.setPreferredSize(new java.awt.Dimension(400, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        add(txtQueueSearch, gridBagConstraints);

        pnlQueueSearchActions.setLayout(new java.awt.GridBagLayout());

        btnQueueSearch.setText("Search");
        btnQueueSearch.setEnabled(false);
        btnQueueSearch.setMinimumSize(new java.awt.Dimension(80, 30));
        btnQueueSearch.setPreferredSize(new java.awt.Dimension(80, 30));
        btnQueueSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQueueSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        pnlQueueSearchActions.add(btnQueueSearch, gridBagConstraints);

        btnQueueClear.setText("Clear");
        btnQueueClear.setEnabled(false);
        btnQueueClear.setMinimumSize(new java.awt.Dimension(80, 30));
        btnQueueClear.setPreferredSize(new java.awt.Dimension(80, 30));
        btnQueueClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQueueClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        pnlQueueSearchActions.add(btnQueueClear, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 0, 0);
        add(pnlQueueSearchActions, gridBagConstraints);

        lblQueueType.setText("Type:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 8);
        add(lblQueueType, gridBagConstraints);

        cmbQueueType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Food Claim", "Pickup", "Distribution", "Donor Approval", "Inspection", "Safety Alert" }));
        cmbQueueType.setMinimumSize(new java.awt.Dimension(200, 30));
        cmbQueueType.setPreferredSize(new java.awt.Dimension(400, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(cmbQueueType, gridBagConstraints);

        lblQueueStatus.setText("Status:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 8);
        add(lblQueueStatus, gridBagConstraints);

        cmbQueueStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Approved", "Rejected", "Confirmed", "Requested", "Assigned", "Picked Up", "Delivered", "Failed", "Completed", "Open", "Resolved" }));
        cmbQueueStatus.setMinimumSize(new java.awt.Dimension(200, 30));
        cmbQueueStatus.setPreferredSize(new java.awt.Dimension(400, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        add(cmbQueueStatus, gridBagConstraints);

        lblQueueSort.setText("Sort by:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 8);
        add(lblQueueSort, gridBagConstraints);

        cmbQueueSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Recently updated", "Oldest update first" }));
        cmbQueueSort.setMinimumSize(new java.awt.Dimension(200, 30));
        cmbQueueSort.setPreferredSize(new java.awt.Dimension(400, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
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
        gridBagConstraints.gridy = 5;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 0, 0);
        add(scrollPane, gridBagConstraints);

        btnQueueViewDetails.setText("View details");
        btnQueueViewDetails.setEnabled(false);
        btnQueueViewDetails.setMinimumSize(new java.awt.Dimension(116, 30));
        btnQueueViewDetails.setPreferredSize(new java.awt.Dimension(116, 30));
        btnQueueViewDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQueueViewDetailsActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 0, 0);
        add(btnQueueViewDetails, gridBagConstraints);

        count.setText("Showing … of … requests");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 0, 0);
        add(count, gridBagConstraints);
    }// </editor-fold>//GEN-END:initComponents

    private void btnQueueSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQueueSearchActionPerformed
        // TODO add your handling code here:
        search();
        
    }//GEN-LAST:event_btnQueueSearchActionPerformed

    private void btnQueueClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQueueClearActionPerformed
        // TODO add your handling code here:
        clearSearch();
        
    }//GEN-LAST:event_btnQueueClearActionPerformed

    private void btnQueueViewDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQueueViewDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnQueueViewDetailsActionPerformed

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
