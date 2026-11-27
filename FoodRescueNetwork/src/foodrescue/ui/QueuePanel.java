package foodrescue.ui;

import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.work.WorkQueue;
import foodrescue.model.work.WorkRequest;
import java.awt.*;
import foodrescue.util.BostonTime;
import java.util.Comparator;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

final class QueuePanel extends JPanel {
    private final UserAccount account;
    private final JComboBox<String> folder = new JComboBox<>(new String[]{"Inbox", "Sent"});
    private final DefaultTableModel rows = Theme.tableModel(
            "Request", "Type", "Record", "Status", "From", "Initial destination", "Updated (Boston)");
    private final JLabel count = Theme.label("", 13, false, Theme.MUTED);

    QueuePanel(UserAccount account) {
        super(new BorderLayout(0, 10));
        this.account = account;
        setOpaque(false);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        toolbar.setOpaque(false);
        folder.setToolTipText("Select incoming requests or your sent requests");
        folder.getAccessibleContext().setAccessibleName("Queue folder");
        toolbar.add(folder);
        toolbar.add(Box.createHorizontalStrut(8));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        folder.addActionListener(e -> refresh());
        toolbar.add(refresh);
        add(toolbar, BorderLayout.NORTH);
        JTable table = Theme.table(rows);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {76, 120, 90, 85, 120, 148, 118};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        add(new JScrollPane(table), BorderLayout.CENTER);
        count.setBorder(new EmptyBorder(2, 0, 0, 0));
        add(count, BorderLayout.SOUTH);
        refresh();
    }

    void refresh() {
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
}
