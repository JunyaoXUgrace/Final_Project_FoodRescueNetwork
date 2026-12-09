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
import java.awt.Color;
import java.awt.Font;
import java.awt.image.BufferedImage;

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
        styleAvailability(true, btnQueueSearch);
        styleAvailability(false, btnQueueClear, btnQueueViewDetails);
        styleTableHeader(requestsTable);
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
        Theme.apply(this);
    }

    // [Junyao] Keep the layout from Design and give the details page its own card.
    private void prepareCards() {
        GridBagLayout original = (GridBagLayout) getLayout();
        JPanel list = new JPanel(new GridBagLayout());
        list.setBackground(getBackground());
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
            Theme.apply(details);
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

    // Swing normally paints disabled text in the system gray. Use our disabled colors
    // while the action is unavailable, then give it its usual button behavior back.
    private static void styleAvailability(boolean primary, JButton... buttons) {
        Color enabledBackground = new Color(primary ? 0x285447 : 0x6F947F);
        Color enabledText = new Color(primary ? 0xFFFFFF : 0x0B2118);
        for (JButton button : buttons) {
            var normalUI = button.getUI();
            var font = button.getFont();
            var border = button.getBorder();
            var disabledUI = new javax.swing.plaf.metal.MetalButtonUI() {
                @Override
                protected Color getDisabledTextColor() {
                    return button.getForeground();
                }
            };
            Runnable update = () -> {
                boolean enabled = button.isEnabled();
                var ui = enabled ? normalUI : disabledUI;
                if (button.getUI() != ui) {
                    button.setUI(ui);
                    button.setFont(font);
                    button.setBorder(border);
                }
                button.setBackground(enabled ? enabledBackground : new Color(0xE0E7DF));
                button.setForeground(enabled ? enabledText : new Color(0x66736B));
            };
            button.addPropertyChangeListener("enabled", event -> update.run());
            update.run();
        }
    }

    // Aqua paints its own header even when the table has custom colors. Keep the
    // sorter in charge of the order and show its current direction on the green header.
    private static void styleTableHeader(JTable table) {
        var header = table.getTableHeader();
        header.setBackground(new Color(0x285447));
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 13f));
        var label = new JLabel("", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(header.getBackground());
        label.setForeground(header.getForeground());
        label.setFont(header.getFont());
        label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(0xC7D5C9)));
        label.setHorizontalTextPosition(SwingConstants.LEADING);
        var up = headerArrow(true);
        var down = headerArrow(false);

        header.setDefaultRenderer((source, value, selected, focus, row, column) -> {
            label.setText(value == null ? "" : value.toString());
            label.setIcon(null);
            var sorter = source.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()) {
                var key = sorter.getSortKeys().get(0);
                if (key.getColumn() == source.convertColumnIndexToModel(column)) {
                    if (key.getSortOrder() == SortOrder.ASCENDING) label.setIcon(up);
                    if (key.getSortOrder() == SortOrder.DESCENDING) label.setIcon(down);
                }
            }
            // Leave the column widths alone. A long heading can use a little less
            // space between letters, especially when it also has the sort arrow.
            Font font = header.getFont();
            label.setFont(font);
            int available = source.getColumnModel().getColumn(column).getWidth() - 2;
            if (label.getIcon() != null) {
                available -= label.getIcon().getIconWidth() + label.getIconTextGap();
            }
            int needed = label.getFontMetrics(font).stringWidth(label.getText());
            if (available > 0 && needed > available) {
                double scale = (double) (available - 1) / needed;
                label.setFont(font.deriveFont(java.awt.geom.AffineTransform
                        .getScaleInstance(Math.max(0.70, scale), 1)));
            }
            return label;
        });
    }

    private static Icon headerArrow(boolean ascending) {
        var image = new BufferedImage(9, 5, BufferedImage.TYPE_INT_ARGB);
        var pen = image.createGraphics();
        pen.setColor(Color.WHITE);
        int[] heights = ascending ? new int[]{5, 0, 5} : new int[]{0, 5, 0};
        pen.fillPolygon(new int[]{0, 4, 9}, heights, 3);
        pen.dispose();
        return new ImageIcon(image);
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

        setBackground(new java.awt.Color(238, 242, 234));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 20, 14, 20));
        setLayout(new java.awt.GridBagLayout());

        toolbar.setBackground(new java.awt.Color(238, 242, 234));
        toolbar.setLayout(new java.awt.GridBagLayout());

        folder.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        folder.setForeground(new java.awt.Color(11, 33, 24));
        folder.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Inbox", "Sent" }));
        folder.setToolTipText("Select incoming requests or your sent requests");
        folder.setPreferredSize(new java.awt.Dimension(110, 30));
        folder.setMinimumSize(new java.awt.Dimension(110, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        toolbar.add(folder, gridBagConstraints);

        refreshButton.setBackground(new java.awt.Color(40, 84, 71));
        refreshButton.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        refreshButton.setForeground(new java.awt.Color(255, 255, 255));
        refreshButton.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        refreshButton.setContentAreaFilled(true);
        refreshButton.setOpaque(true);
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

        lblQueueSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblQueueSearch.setForeground(new java.awt.Color(31, 64, 50));
        lblQueueSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblQueueSearch.setText("Search:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 3);
        add(lblQueueSearch, gridBagConstraints);

        txtQueueSearch.setBackground(new java.awt.Color(255, 255, 255));
        txtQueueSearch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtQueueSearch.setForeground(new java.awt.Color(11, 33, 24));
        txtQueueSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtQueueSearch.setToolTipText("Search by request ID, record ID, food name, sender, or destination");
        txtQueueSearch.setMinimumSize(new java.awt.Dimension(200, 30));
        txtQueueSearch.setPreferredSize(new java.awt.Dimension(400, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 5, 0, 6);
        add(txtQueueSearch, gridBagConstraints);

        pnlQueueSearchActions.setBackground(new java.awt.Color(238, 242, 234));
        pnlQueueSearchActions.setLayout(new java.awt.GridBagLayout());

        btnQueueSearch.setBackground(new java.awt.Color(224, 231, 223));
        btnQueueSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnQueueSearch.setForeground(new java.awt.Color(102, 115, 107));
        btnQueueSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnQueueSearch.setContentAreaFilled(true);
        btnQueueSearch.setOpaque(true);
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

        btnQueueClear.setBackground(new java.awt.Color(224, 231, 223));
        btnQueueClear.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnQueueClear.setForeground(new java.awt.Color(102, 115, 107));
        btnQueueClear.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnQueueClear.setContentAreaFilled(true);
        btnQueueClear.setOpaque(true);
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
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 0, 0);
        add(pnlQueueSearchActions, gridBagConstraints);

        lblQueueType.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblQueueType.setForeground(new java.awt.Color(31, 64, 50));
        lblQueueType.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblQueueType.setText("Type:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 3);
        add(lblQueueType, gridBagConstraints);

        cmbQueueType.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbQueueType.setForeground(new java.awt.Color(11, 33, 24));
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

        lblQueueStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblQueueStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblQueueStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblQueueStatus.setText("Status:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 3);
        add(lblQueueStatus, gridBagConstraints);

        cmbQueueStatus.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbQueueStatus.setForeground(new java.awt.Color(11, 33, 24));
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

        lblQueueSort.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblQueueSort.setForeground(new java.awt.Color(31, 64, 50));
        lblQueueSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblQueueSort.setText("Sort by:");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 3);
        add(lblQueueSort, gridBagConstraints);

        cmbQueueSort.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbQueueSort.setForeground(new java.awt.Color(11, 33, 24));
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

        scrollPane.setBackground(new java.awt.Color(255, 255, 255));
        scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrollPane.setMinimumSize(new java.awt.Dimension(80, 46));
        scrollPane.setPreferredSize(new java.awt.Dimension(430, 200));

        requestsTable.setBackground(new java.awt.Color(255, 255, 255));
        requestsTable.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        requestsTable.setForeground(new java.awt.Color(11, 33, 24));
        requestsTable.setGridColor(new java.awt.Color(199, 213, 201));
        requestsTable.setSelectionBackground(new java.awt.Color(221, 231, 221));
        requestsTable.setSelectionForeground(new java.awt.Color(11, 33, 24));
        requestsTable.setFillsViewportHeight(true);
        requestsTable.setShowHorizontalLines(true);
        requestsTable.setShowVerticalLines(true);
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
        scrollPane.getViewport().setBackground(scrollPane.getBackground());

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

        btnQueueViewDetails.setBackground(new java.awt.Color(224, 231, 223));
        btnQueueViewDetails.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnQueueViewDetails.setForeground(new java.awt.Color(102, 115, 107));
        btnQueueViewDetails.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnQueueViewDetails.setContentAreaFilled(true);
        btnQueueViewDetails.setOpaque(true);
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

        count.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        count.setForeground(new java.awt.Color(31, 64, 50));
        count.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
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
