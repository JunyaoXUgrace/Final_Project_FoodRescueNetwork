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

        toolbar = new javax.swing.JPanel();
        folder = new javax.swing.JComboBox<>();
        refreshButton = new javax.swing.JButton();
        scrollPane = new javax.swing.JScrollPane();
        requestsTable = new javax.swing.JTable();
        count = new javax.swing.JLabel();

        setLayout(new java.awt.BorderLayout());

        toolbar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING));

        folder.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Inbox", "Sent" }));
        folder.setToolTipText("Select incoming requests or your sent requests");
        toolbar.add(folder);

        refreshButton.setText("Refresh");
        toolbar.add(refreshButton);

        add(toolbar, java.awt.BorderLayout.NORTH);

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

        add(scrollPane, java.awt.BorderLayout.CENTER);
        add(count, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel count;
    private javax.swing.JComboBox<String> folder;
    private javax.swing.JButton refreshButton;
    private javax.swing.JTable requestsTable;
    private javax.swing.JScrollPane scrollPane;
    private javax.swing.JPanel toolbar;
    // End of variables declaration//GEN-END:variables
}
