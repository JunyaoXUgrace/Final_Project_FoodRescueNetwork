package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.awt.image.BufferedImage;

public final class DistributionStaffWorkAreaJPanel extends JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final FoodBankService bank;
    private final SafetyService safety;
    private final TableRowSorter<TableModel> batchSorter;
    private final TableRowSorter<TableModel> requestSorter;
    private final Font batchFont;
    private final Font requestFont;

    private List<InventoryBatch> batches = List.of();
    private List<DistributionRequest> requests = List.of();
    private String page = "batches";
    private String batchQuery = "";
    private String requestQuery = "";
    private JPanel details;
    private boolean updating;

    public DistributionStaffWorkAreaJPanel() {
        this(null, null);
    }

    public DistributionStaffWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        bank = system == null || account == null ? null : new FoodBankService(system);
        safety = bank == null ? null : new SafetyService(system);
        initComponents();
        styleAvailability(true, btnSubmitRequest, btnConfirmDistribution);
        styleAvailability(false, btnBatchesDetails, btnRequestsDetails);

        batchFont = btnBatches.getFont();
        requestFont = btnRequests.getFont();
        batchSorter = configureTable(tblBatches, 3, 4);
        requestSorter = configureTable(tblRequests, 4, 7);

        txtBatchesSearch.addActionListener(e -> search());
        txtRequestsSearch.addActionListener(e -> search());
        cmbBatchesCategory.addActionListener(e -> filterRows());
        cmbRequestsStatus.addActionListener(e -> filterRows());
        cmbBatchesSort.addActionListener(e -> sortBatches());
        cmbRequestsSort.addActionListener(e -> sortRequests());

        sortBatches();
        sortRequests();
        showCard("batches");
    }

    private TableRowSorter<TableModel> configureTable(JTable table, int pounds, int date) {
        styleTableHeader(table);
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
        sorter.setComparator(pounds, Comparator.naturalOrder());
        sorter.setComparator(date, Comparator.naturalOrder());
        table.setRowSorter(sorter);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!updating && !e.getValueIsAdjusting()) {
                updateButtons();
            }
        });

        table.getColumnModel().getColumn(date).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : BostonTime.formatQueueTime((Instant) value));
            }
        });
        return sorter;
    }

    private void sortBatches() {
        if (updating) {
            return;
        }
        SortOrder order = cmbBatchesSort.getSelectedIndex() == 0
                ? SortOrder.ASCENDING : SortOrder.DESCENDING;
        batchSorter.setSortKeys(List.of(new RowSorter.SortKey(4, order)));
    }

    private void sortRequests() {
        if (updating) {
            return;
        }
        SortOrder order = cmbRequestsSort.getSelectedIndex() == 0
                ? SortOrder.DESCENDING : SortOrder.ASCENDING;
        requestSorter.setSortKeys(List.of(new RowSorter.SortKey(7, order)));
    }

    // [Junyao] Each page remembers the last search the user actually ran.
    private void search() {
        if (page.equals("batches")) {
            batchQuery = txtBatchesSearch.getText().strip().toLowerCase(Locale.ROOT);
        } else {
            requestQuery = txtRequestsSearch.getText().strip().toLowerCase(Locale.ROOT);
        }
        filterRows();
    }

    private void clearSearch() {
        boolean stock = page.equals("batches");
        updating = true;
        try {
            if (stock) {
                txtBatchesSearch.setText("");
                cmbBatchesCategory.setSelectedIndex(0);
                loadCategories();
                cmbBatchesSort.setSelectedIndex(0);
            } else {
                txtRequestsSearch.setText("");
                cmbRequestsStatus.setSelectedIndex(0);
                cmbRequestsSort.setSelectedIndex(0);
            }
        } finally {
            updating = false;
        }

        if (stock) {
            sortBatches();
        } else {
            sortRequests();
        }
        search();
    }

    private static RowFilter<TableModel, Integer> filter(String query, JComboBox<String> box,
            int filterColumn, int... searchColumns) {
        String choice = box.getSelectedIndex() > 0 ? (String) box.getSelectedItem() : null;

        return new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends TableModel, ? extends Integer> row) {
                if (choice != null && !choice.equals(row.getStringValue(filterColumn))) {
                    return false;
                }
                if (query.isEmpty()) {
                    return true;
                }

                for (int column : searchColumns) {
                    if (row.getStringValue(column).toLowerCase(Locale.ROOT).contains(query)) {
                        return true;
                    }
                }
                return false;
            }
        };
    }

    private void filterRows() {
        if (updating) {
            return;
        }
        applyFilters(selected(tblBatches, batches), selected(tblRequests, requests));
    }

    private void applyFilters(InventoryBatch oldBatch, DistributionRequest oldRequest) {
        updating = true;
        try {
            batchSorter.setRowFilter(filter(batchQuery, cmbBatchesCategory, 2, 0, 1, 2));
            requestSorter.setRowFilter(filter(requestQuery, cmbRequestsStatus, 5, 0, 1, 2, 3));
            restore(tblBatches, batches, oldBatch);
            restore(tblRequests, requests, oldRequest);
        } finally {
            updating = false;
        }

        lblBatchesShowing.setText("Showing " + tblBatches.getRowCount() + " of "
                + batches.size() + " available batches");
        lblRequestsShowing.setText("Showing " + tblRequests.getRowCount() + " of "
                + requests.size() + " distribution requests");
        updateButtons();
    }

    // [Junyao] After a search or a header click, find the record behind the visible row.
    private static <T> T selected(JTable table, List<T> records) {
        int view = table.getSelectedRow();
        if (view < 0) {
            return null;
        }

        int model = table.convertRowIndexToModel(view);
        return model >= 0 && model < records.size() ? records.get(model) : null;
    }

    private static <T> void restore(JTable table, List<T> records, T previous) {
        table.clearSelection();
        int model = previous == null ? -1 : records.indexOf(previous);
        if (model >= 0) {
            int view = table.convertRowIndexToView(model);
            if (view >= 0) {
                table.setRowSelectionInterval(view, view);
            }
        }
    }

    private void loadCategories() {
        String previous = (String) cmbBatchesCategory.getSelectedItem();
        DefaultComboBoxModel<String> choices = new DefaultComboBoxModel<>();
        choices.addElement("All");
        batches.stream()
                .map(b -> b.getListing().getCategory())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(choices::addElement);

        // [Junyao] Keep the selected category if its last batch disappears during Refresh.
        if (previous != null && choices.getIndexOf(previous) < 0) {
            choices.addElement(previous);
        }
        cmbBatchesCategory.setModel(choices);
        if (previous != null) {
            cmbBatchesCategory.setSelectedItem(previous);
        }
    }

    private void refreshPage() {
        if (details != null) {
            showCard(page);
            return;
        }

        InventoryBatch oldBatch = selected(tblBatches, batches);
        DistributionRequest oldRequest = selected(tblRequests, requests);
        String message = "";

        if (bank == null) {
            message = "Sign in as Distribution Staff to view records.";
        } else {
            try {
                batches = bank.getDistributableBatches(account);
                requests = bank.getDistributionRequests(account);
            } catch (IllegalArgumentException | IllegalStateException ex) {
                batches = List.of();
                requests = List.of();
                message = ex.getMessage();
            }
        }

        updating = true;
        try {
            DefaultTableModel stock = (DefaultTableModel) tblBatches.getModel();
            DefaultTableModel orders = (DefaultTableModel) tblRequests.getModel();
            stock.setRowCount(0);
            orders.setRowCount(0);

            for (InventoryBatch batch : batches) {
                FoodListing food = batch.getListing();
                stock.addRow(new Object[]{
                    batch.getId(), food.getName(), food.getCategory(),
                    batch.getAvailableLbs(), batch.getExpiresAt()
                });
            }

            for (DistributionRequest r : requests) {
                InventoryBatch batch = r.getBatch();
                orders.addRow(new Object[]{
                    r.getId(), r.getProgramName(), batch.getId(), batch.getListing().getName(),
                    r.getQuantityLbs(), r.getStatus().toString(), r.getDecisionNote(), r.getUpdatedAt()
                });
            }
            loadCategories();
        } finally {
            updating = false;
        }

        applyFilters(oldBatch, oldRequest);
        status(message);
    }

    private void status(String message) {
        String totals = "Available batches: " + batches.size()
                + "     Distribution requests: " + requests.size();

        if (message == null || message.isBlank()) {
            lblStatus.setText(totals);
            lblStatus.setToolTipText(totals);
        } else {
            String safe = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
            lblStatus.setText("<html>" + safe + "<br>" + totals + "</html>");
            lblStatus.setToolTipText(message + " | " + totals);
        }
    }

    private void updateButtons() {
        InventoryBatch batch = selected(tblBatches, batches);
        DistributionRequest request = selected(tblRequests, requests);
        btnBatchesDetails.setEnabled(batch != null);
        btnRequestsDetails.setEnabled(request != null);

        btnSubmitRequest.setEnabled(batch != null && batch.getAvailableLbs().signum() > 0
                && safety.isUsable(account.getEnterprise().getNetwork(),
                        batch.getListing(), Instant.now()));

        btnConfirmDistribution.setEnabled(request != null && request.getStatus() == RequestStatus.APPROVED
                && safety.isUsable(account.getEnterprise().getNetwork(),
                        request.getBatch().getListing(), Instant.now()));
    }

    private static Font activeFont(Font font) {
        return font.deriveFont(Map.of(TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD,
                TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON));
    }

    private void showCard(String name) {
        page = name;
        if (details != null) {
            pnlCards.remove(details);
            details = null;
        }

        boolean stock = page.equals("batches");
        btnBatches.setSelected(stock);
        btnRequests.setSelected(!stock);
        for (JButton tab : new JButton[]{btnBatches, btnRequests}) {
            tab.setBackground(new Color(tab.isSelected() ? 0x285447 : 0x6F947F));
            tab.setForeground(new Color(tab.isSelected() ? 0xFFFFFF : 0x0B2118));
        }
        btnBatches.setFont(stock ? activeFont(batchFont) : batchFont);
        btnRequests.setFont(stock ? requestFont : activeFont(requestFont));

        pnlMenu.setVisible(true);
        lblStatus.setVisible(true);
        ((CardLayout) pnlCards.getLayout()).show(pnlCards, page);
        refreshPage();
        revalidate();
        repaint();
    }

    private void openDetails() {
        Runnable back = () -> showCard(page);
        try {
            if (page.equals("batches")) {
                InventoryBatch batch = selected(tblBatches, batches);
                if (batch == null) {
                    return;
                }
                details = new InventoryBatchDetailsJPanel(system, account, batch, back, this::status);
            } else {
                DistributionRequest r = selected(tblRequests, requests);
                if (r == null) {
                    return;
                }
                details = new DistributionRequestDetailsJPanel(system, account, r, back, this::status);
            }

            pnlCards.add(details, "details");
            pnlMenu.setVisible(false);
            lblStatus.setVisible(false);
            ((CardLayout) pnlCards.getLayout()).show(pnlCards, "details");
            revalidate();
            repaint();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            refreshPage();
            notice(ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void notice(String message, int kind) {
        status(message);
        JOptionPane.showMessageDialog(this, message, "Distribution Staff", kind);
    }

    private void submitRequest() {
        InventoryBatch batch = selected(tblBatches, batches);
        if (!page.equals("batches") || details != null || batch == null) {
            return;
        }

        String program = txtProgram.getText().strip();
        if (program.isEmpty()) {
            notice("Enter a program name.", JOptionPane.WARNING_MESSAGE);
            txtProgram.requestFocusInWindow();
            return;
        }

        BigDecimal pounds;
        try {
            pounds = new BigDecimal(txtPounds.getText().strip());
        } catch (NumberFormatException ex) {
            notice("Enter a number for pounds, such as 2.5.", JOptionPane.WARNING_MESSAGE);
            txtPounds.requestFocusInWindow();
            return;
        }
        if (pounds.signum() <= 0) {
            notice("Pounds must be greater than zero.", JOptionPane.WARNING_MESSAGE);
            txtPounds.requestFocusInWindow();
            return;
        }

        try {
            DistributionRequest r = bank.requestDistribution(account, batch, program, pounds);
            txtProgram.setText("");
            txtPounds.setText("");
            showCard("requests");
            notice(batch.getListing().getName() + " (" + r.getId() + "): Requested "
                    + r.getQuantityLbs().toPlainString() + " lb for " + r.getProgramName()
                    + ". Awaiting approval from Inventory Staff.", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            refreshPage();
            notice(ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void completeDistribution() {
        DistributionRequest r = selected(tblRequests, requests);
        if (!page.equals("requests") || details != null
                || r == null || !btnConfirmDistribution.isEnabled()) {
            return;
        }

        try {
            // [Junyao] Check the request again before deducting the reserved pounds.
            bank.deduct(account, r);
            refreshPage();
            notice(r.getBatch().getListing().getName() + " (" + r.getId() + "): Distributed "
                    + r.getQuantityLbs().toPlainString() + " lb to " + r.getProgramName() + ".",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            refreshPage();
            notice(ex.getMessage(), JOptionPane.ERROR_MESSAGE);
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

        pnlMenu = new javax.swing.JPanel();
        btnBatches = new javax.swing.JButton();
        btnRequests = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlCards = new javax.swing.JPanel();
        pnlBatches = new javax.swing.JPanel();
        pnlSubmitActions = new javax.swing.JPanel();
        lblProgram = new javax.swing.JLabel();
        filler2 = new javax.swing.Box.Filler(new java.awt.Dimension(5, 0), new java.awt.Dimension(5, 0), new java.awt.Dimension(5, 32767));
        txtProgram = new javax.swing.JTextField();
        filler3 = new javax.swing.Box.Filler(new java.awt.Dimension(20, 0), new java.awt.Dimension(20, 0), new java.awt.Dimension(20, 32767));
        lblPounds = new javax.swing.JLabel();
        filler4 = new javax.swing.Box.Filler(new java.awt.Dimension(5, 0), new java.awt.Dimension(5, 0), new java.awt.Dimension(5, 32767));
        txtPounds = new javax.swing.JTextField();
        filler5 = new javax.swing.Box.Filler(new java.awt.Dimension(20, 0), new java.awt.Dimension(20, 0), new java.awt.Dimension(20, 32767));
        btnSubmitRequest = new javax.swing.JButton();
        btnBatchesDetails = new javax.swing.JButton();
        lblBatchesShowing = new javax.swing.JLabel();
        scrBatches = new javax.swing.JScrollPane();
        tblBatches = new javax.swing.JTable();
        pnlBatchesFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrBatchesFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlBatchesFilterGrid = new javax.swing.JPanel();
        txtBatchesSearch = new javax.swing.JTextField();
        lblBatchesSearch = new javax.swing.JLabel();
        btnBatchesSearch = new javax.swing.JButton();
        btnBatchesClear = new javax.swing.JButton();
        lblBatchesCategory = new javax.swing.JLabel();
        cmbBatchesCategory = new javax.swing.JComboBox<>();
        lblBatchesSort = new javax.swing.JLabel();
        cmbBatchesSort = new javax.swing.JComboBox<>();
        pnlRequests = new javax.swing.JPanel();
        scrRequests = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        pnlDistributionActions = new javax.swing.JPanel();
        btnConfirmDistribution = new javax.swing.JButton();
        btnRequestsDetails = new javax.swing.JButton();
        lblRequestsShowing = new javax.swing.JLabel();
        pnlRequestsFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrRequestsFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlRequestsFilterGrid = new javax.swing.JPanel();
        txtRequestsSearch = new javax.swing.JTextField();
        lblRequestsSearch = new javax.swing.JLabel();
        btnRequestsSearch = new javax.swing.JButton();
        btnRequestsClear = new javax.swing.JButton();
        lblRequestsStatus = new javax.swing.JLabel();
        cmbRequestsStatus = new javax.swing.JComboBox<>();
        lblRequestsSort = new javax.swing.JLabel();
        cmbRequestsSort = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(238, 242, 234));
        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setBackground(new java.awt.Color(238, 242, 234));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 16, 0, 12));
        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 50));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 4, 4));

        btnBatches.setBackground(new java.awt.Color(40, 84, 71));
        btnBatches.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnBatches.setForeground(new java.awt.Color(255, 255, 255));
        btnBatches.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnBatches.setOpaque(true);
        btnBatches.setText("Available batches");
        btnBatches.setPreferredSize(new java.awt.Dimension(158, 30));
        btnBatches.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesActionPerformed(evt);
            }
        });
        pnlMenu.add(btnBatches);

        btnRequests.setBackground(new java.awt.Color(111, 148, 127));
        btnRequests.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRequests.setForeground(new java.awt.Color(11, 33, 24));
        btnRequests.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRequests.setOpaque(true);
        btnRequests.setText("Distribution requests");
        btnRequests.setPreferredSize(new java.awt.Dimension(180, 30));
        btnRequests.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRequests);

        btnRefresh.setBackground(new java.awt.Color(40, 84, 71));
        btnRefresh.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRefresh.setOpaque(true);
        btnRefresh.setText("Refresh");
        btnRefresh.setPreferredSize(new java.awt.Dimension(100, 30));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRefresh);

        add(pnlMenu, java.awt.BorderLayout.PAGE_START);

        lblStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblStatus.setText("Available batches: 0          Distribution requests: 0");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        lblStatus.setPreferredSize(new java.awt.Dimension(836, 36));
        add(lblStatus, java.awt.BorderLayout.PAGE_END);

        pnlCards.setBackground(new java.awt.Color(238, 242, 234));
        pnlCards.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        pnlCards.setLayout(new java.awt.CardLayout());

        pnlBatches.setBackground(new java.awt.Color(238, 242, 234));
        pnlBatches.setLayout(new java.awt.BorderLayout());

        pnlSubmitActions.setBackground(new java.awt.Color(238, 242, 234));

        lblProgram.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblProgram.setForeground(new java.awt.Color(31, 64, 50));
        lblProgram.setText("Program");

        txtProgram.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtProgram.setForeground(new java.awt.Color(11, 33, 24));
        txtProgram.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtProgram.setPreferredSize(new java.awt.Dimension(200, 30));

        lblPounds.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblPounds.setForeground(new java.awt.Color(31, 64, 50));
        lblPounds.setText("Pounds");

        txtPounds.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtPounds.setForeground(new java.awt.Color(11, 33, 24));
        txtPounds.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtPounds.setPreferredSize(new java.awt.Dimension(90, 30));

        btnSubmitRequest.setBackground(new java.awt.Color(40, 84, 71));
        btnSubmitRequest.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnSubmitRequest.setForeground(new java.awt.Color(255, 255, 255));
        btnSubmitRequest.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnSubmitRequest.setOpaque(true);
        btnSubmitRequest.setText("Submit request");
        btnSubmitRequest.setPreferredSize(new java.awt.Dimension(120, 30));
        btnSubmitRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitRequestActionPerformed(evt);
            }
        });

        btnBatchesDetails.setBackground(new java.awt.Color(224, 231, 223));
        btnBatchesDetails.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnBatchesDetails.setForeground(new java.awt.Color(102, 115, 107));
        btnBatchesDetails.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnBatchesDetails.setOpaque(true);
        btnBatchesDetails.setText("View details");
        btnBatchesDetails.setEnabled(false);
        btnBatchesDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesDetailsActionPerformed(evt);
            }
        });

        lblBatchesShowing.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblBatchesShowing.setForeground(new java.awt.Color(31, 64, 50));
        lblBatchesShowing.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlSubmitActionsLayout = new javax.swing.GroupLayout(pnlSubmitActions);
        pnlSubmitActions.setLayout(pnlSubmitActionsLayout);
        pnlSubmitActionsLayout.setHorizontalGroup(
            pnlSubmitActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblBatchesShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlSubmitActionsLayout.createSequentialGroup()
                .addGroup(pnlSubmitActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSubmitActionsLayout.createSequentialGroup()
                        .addComponent(lblProgram, 60, 60, 60)
                        .addGap(0, 0, 0)
                        .addComponent(filler2, 5, 5, 5)
                        .addGap(0, 0, 0)
                        .addComponent(txtProgram, 90, 200, 200)
                        .addGap(0, 0, 0)
                        .addComponent(filler3, 20, 20, 20)
                        .addGap(0, 0, 0)
                        .addComponent(lblPounds, 52, 52, 52)
                        .addGap(0, 0, 0)
                        .addComponent(filler4, 5, 5, 5)
                        .addGap(0, 0, 0)
                        .addComponent(txtPounds, 70, 90, 90)
                        .addGap(0, 0, 0)
                        .addComponent(filler5, 20, 20, 20))
                    .addGroup(pnlSubmitActionsLayout.createSequentialGroup()
                        .addComponent(btnSubmitRequest, 144, 144, 144)
                        .addGap(8, 8, 8)
                        .addComponent(btnBatchesDetails, 124, 124, 124)))
                .addGap(0, 367, Short.MAX_VALUE))
        );
        pnlSubmitActionsLayout.setVerticalGroup(
            pnlSubmitActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSubmitActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlSubmitActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblProgram, 30, 30, 30)
                    .addComponent(filler2, 0, 0, 0)
                    .addComponent(txtProgram, 30, 30, 30)
                    .addComponent(filler3, 0, 0, 0)
                    .addComponent(lblPounds, 30, 30, 30)
                    .addComponent(filler4, 0, 0, 0)
                    .addComponent(txtPounds, 30, 30, 30)
                    .addComponent(filler5, 0, 0, 0))
                .addGap(6, 6, 6)
                .addGroup(pnlSubmitActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSubmitRequest, 30, 30, 30)
                    .addComponent(btnBatchesDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblBatchesShowing, 16, 16, 16))
        );

        pnlBatches.add(pnlSubmitActions, java.awt.BorderLayout.PAGE_END);

        scrBatches.setBackground(new java.awt.Color(255, 255, 255));
        scrBatches.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrBatches.getViewport().setBackground(scrBatches.getBackground());

        tblBatches.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblBatches.setForeground(new java.awt.Color(11, 33, 24));
        tblBatches.setGridColor(new java.awt.Color(199, 213, 201));
        tblBatches.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblBatches.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblBatches.setShowHorizontalLines(true);
        tblBatches.setShowVerticalLines(true);
        tblBatches.setAutoCreateRowSorter(true);
        tblBatches.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Batch ID", "Food", "Category", "Available (lb)", "Expires"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBatches.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblBatches.setFillsViewportHeight(true);
        tblBatches.setRowHeight(28);
        scrBatches.setViewportView(tblBatches);

        pnlBatches.add(scrBatches, java.awt.BorderLayout.CENTER);

        pnlBatchesFilters.setBackground(new java.awt.Color(238, 242, 234));
        pnlBatchesFilters.setLayout(new java.awt.BorderLayout());

        scrBatchesFilterLayout.setBackground(new java.awt.Color(238, 242, 234));
        scrBatchesFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrBatchesFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrBatchesFilterLayout.getViewport().setBackground(scrBatchesFilterLayout.getBackground());

        pnlBatchesFilterGrid.setBackground(new java.awt.Color(238, 242, 234));
        pnlBatchesFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtBatchesSearch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtBatchesSearch.setForeground(new java.awt.Color(11, 33, 24));
        txtBatchesSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtBatchesSearch.setToolTipText("Search by food name, batch ID, or category.");
        txtBatchesSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtBatchesSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlBatchesFilterGrid.add(txtBatchesSearch, gridBagConstraints);

        lblBatchesSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblBatchesSearch.setForeground(new java.awt.Color(31, 64, 50));
        lblBatchesSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesSearch.setLabelFor(txtBatchesSearch);
        lblBatchesSearch.setText("Search:");
        lblBatchesSearch.setMinimumSize(new java.awt.Dimension(95, 30));
        lblBatchesSearch.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlBatchesFilterGrid.add(lblBatchesSearch, gridBagConstraints);

        btnBatchesSearch.setBackground(new java.awt.Color(40, 84, 71));
        btnBatchesSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnBatchesSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnBatchesSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnBatchesSearch.setOpaque(true);
        btnBatchesSearch.setText("Search");
        btnBatchesSearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnBatchesSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnBatchesSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 8, 0);
        pnlBatchesFilterGrid.add(btnBatchesSearch, gridBagConstraints);

        btnBatchesClear.setBackground(new java.awt.Color(111, 148, 127));
        btnBatchesClear.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnBatchesClear.setForeground(new java.awt.Color(11, 33, 24));
        btnBatchesClear.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnBatchesClear.setOpaque(true);
        btnBatchesClear.setText("Clear");
        btnBatchesClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnBatchesClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnBatchesClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlBatchesFilterGrid.add(btnBatchesClear, gridBagConstraints);

        lblBatchesCategory.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblBatchesCategory.setForeground(new java.awt.Color(31, 64, 50));
        lblBatchesCategory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesCategory.setLabelFor(cmbBatchesCategory);
        lblBatchesCategory.setText("Category:");
        lblBatchesCategory.setMinimumSize(new java.awt.Dimension(95, 30));
        lblBatchesCategory.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlBatchesFilterGrid.add(lblBatchesCategory, gridBagConstraints);

        cmbBatchesCategory.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbBatchesCategory.setForeground(new java.awt.Color(11, 33, 24));
        cmbBatchesCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All" }));
        cmbBatchesCategory.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbBatchesCategory.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlBatchesFilterGrid.add(cmbBatchesCategory, gridBagConstraints);

        lblBatchesSort.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblBatchesSort.setForeground(new java.awt.Color(31, 64, 50));
        lblBatchesSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesSort.setLabelFor(cmbBatchesSort);
        lblBatchesSort.setText("Sort by:");
        lblBatchesSort.setMinimumSize(new java.awt.Dimension(95, 30));
        lblBatchesSort.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlBatchesFilterGrid.add(lblBatchesSort, gridBagConstraints);

        cmbBatchesSort.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbBatchesSort.setForeground(new java.awt.Color(11, 33, 24));
        cmbBatchesSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Expires soonest", "Expires latest" }));
        cmbBatchesSort.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbBatchesSort.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 18, 0);
        pnlBatchesFilterGrid.add(cmbBatchesSort, gridBagConstraints);

        scrBatchesFilterLayout.setViewportView(pnlBatchesFilterGrid);

        pnlBatchesFilters.add(scrBatchesFilterLayout, java.awt.BorderLayout.CENTER);

        pnlBatches.add(pnlBatchesFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlBatches, "batches");

        pnlRequests.setBackground(new java.awt.Color(238, 242, 234));
        pnlRequests.setLayout(new java.awt.BorderLayout());

        scrRequests.setBackground(new java.awt.Color(255, 255, 255));
        scrRequests.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrRequests.getViewport().setBackground(scrRequests.getBackground());

        tblRequests.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblRequests.setForeground(new java.awt.Color(11, 33, 24));
        tblRequests.setGridColor(new java.awt.Color(199, 213, 201));
        tblRequests.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblRequests.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblRequests.setShowHorizontalLines(true);
        tblRequests.setShowVerticalLines(true);
        tblRequests.setAutoCreateRowSorter(true);
        tblRequests.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Program", "Batch ID", "Food", "Requested (lb)", "Status", "Decision note", "Updated"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblRequests.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblRequests.setFillsViewportHeight(true);
        tblRequests.setRowHeight(28);
        scrRequests.setViewportView(tblRequests);

        pnlRequests.add(scrRequests, java.awt.BorderLayout.CENTER);

        pnlDistributionActions.setBackground(new java.awt.Color(238, 242, 234));

        btnConfirmDistribution.setBackground(new java.awt.Color(40, 84, 71));
        btnConfirmDistribution.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnConfirmDistribution.setForeground(new java.awt.Color(255, 255, 255));
        btnConfirmDistribution.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnConfirmDistribution.setOpaque(true);
        btnConfirmDistribution.setText("Confirm distribution");
        btnConfirmDistribution.setPreferredSize(new java.awt.Dimension(180, 30));
        btnConfirmDistribution.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmDistributionActionPerformed(evt);
            }
        });

        btnRequestsDetails.setBackground(new java.awt.Color(224, 231, 223));
        btnRequestsDetails.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRequestsDetails.setForeground(new java.awt.Color(102, 115, 107));
        btnRequestsDetails.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRequestsDetails.setOpaque(true);
        btnRequestsDetails.setText("View details");
        btnRequestsDetails.setEnabled(false);
        btnRequestsDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsDetailsActionPerformed(evt);
            }
        });

        lblRequestsShowing.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblRequestsShowing.setForeground(new java.awt.Color(31, 64, 50));
        lblRequestsShowing.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlDistributionActionsLayout = new javax.swing.GroupLayout(pnlDistributionActions);
        pnlDistributionActions.setLayout(pnlDistributionActionsLayout);
        pnlDistributionActionsLayout.setHorizontalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addComponent(btnConfirmDistribution, 180, 180, 180)
                .addGap(8, 8, 8)
                .addComponent(btnRequestsDetails, 124, 124, 124)
                .addGap(0, 507, Short.MAX_VALUE))
            .addComponent(lblRequestsShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlDistributionActionsLayout.setVerticalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnConfirmDistribution, 30, 30, 30)
                    .addComponent(btnRequestsDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblRequestsShowing, 16, 16, 16))
        );

        pnlRequests.add(pnlDistributionActions, java.awt.BorderLayout.PAGE_END);

        pnlRequestsFilters.setBackground(new java.awt.Color(238, 242, 234));
        pnlRequestsFilters.setLayout(new java.awt.BorderLayout());

        scrRequestsFilterLayout.setBackground(new java.awt.Color(238, 242, 234));
        scrRequestsFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrRequestsFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrRequestsFilterLayout.getViewport().setBackground(scrRequestsFilterLayout.getBackground());

        pnlRequestsFilterGrid.setBackground(new java.awt.Color(238, 242, 234));
        pnlRequestsFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtRequestsSearch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtRequestsSearch.setForeground(new java.awt.Color(11, 33, 24));
        txtRequestsSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtRequestsSearch.setToolTipText("Search by food name, request ID, batch ID, or program.");
        txtRequestsSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtRequestsSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlRequestsFilterGrid.add(txtRequestsSearch, gridBagConstraints);

        lblRequestsSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblRequestsSearch.setForeground(new java.awt.Color(31, 64, 50));
        lblRequestsSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsSearch.setLabelFor(txtRequestsSearch);
        lblRequestsSearch.setText("Search:");
        lblRequestsSearch.setMinimumSize(new java.awt.Dimension(95, 30));
        lblRequestsSearch.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlRequestsFilterGrid.add(lblRequestsSearch, gridBagConstraints);

        btnRequestsSearch.setBackground(new java.awt.Color(40, 84, 71));
        btnRequestsSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRequestsSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnRequestsSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRequestsSearch.setOpaque(true);
        btnRequestsSearch.setText("Search");
        btnRequestsSearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnRequestsSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnRequestsSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 8, 0);
        pnlRequestsFilterGrid.add(btnRequestsSearch, gridBagConstraints);

        btnRequestsClear.setBackground(new java.awt.Color(111, 148, 127));
        btnRequestsClear.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRequestsClear.setForeground(new java.awt.Color(11, 33, 24));
        btnRequestsClear.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRequestsClear.setOpaque(true);
        btnRequestsClear.setText("Clear");
        btnRequestsClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnRequestsClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnRequestsClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlRequestsFilterGrid.add(btnRequestsClear, gridBagConstraints);

        lblRequestsStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblRequestsStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblRequestsStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsStatus.setLabelFor(cmbRequestsStatus);
        lblRequestsStatus.setText("Status:");
        lblRequestsStatus.setMinimumSize(new java.awt.Dimension(95, 30));
        lblRequestsStatus.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlRequestsFilterGrid.add(lblRequestsStatus, gridBagConstraints);

        cmbRequestsStatus.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbRequestsStatus.setForeground(new java.awt.Color(11, 33, 24));
        cmbRequestsStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Approved", "Rejected", "Completed" }));
        cmbRequestsStatus.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbRequestsStatus.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlRequestsFilterGrid.add(cmbRequestsStatus, gridBagConstraints);

        lblRequestsSort.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblRequestsSort.setForeground(new java.awt.Color(31, 64, 50));
        lblRequestsSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsSort.setLabelFor(cmbRequestsSort);
        lblRequestsSort.setText("Sort by:");
        lblRequestsSort.setMinimumSize(new java.awt.Dimension(95, 30));
        lblRequestsSort.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlRequestsFilterGrid.add(lblRequestsSort, gridBagConstraints);

        cmbRequestsSort.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbRequestsSort.setForeground(new java.awt.Color(11, 33, 24));
        cmbRequestsSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Recently updated", "Least recently updated" }));
        cmbRequestsSort.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbRequestsSort.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 18, 0);
        pnlRequestsFilterGrid.add(cmbRequestsSort, gridBagConstraints);

        scrRequestsFilterLayout.setViewportView(pnlRequestsFilterGrid);

        pnlRequestsFilters.add(scrRequestsFilterLayout, java.awt.BorderLayout.CENTER);

        pnlRequests.add(pnlRequestsFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlRequests, "requests");

        add(pnlCards, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents
    
    private void btnBatchesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesActionPerformed
        // TODO add your handling code here:
        showCard("batches");
        
    }//GEN-LAST:event_btnBatchesActionPerformed

    private void btnRequestsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsActionPerformed
        // TODO add your handling code here:
        showCard("requests");

    }//GEN-LAST:event_btnRequestsActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        refreshPage();

    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnSubmitRequestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitRequestActionPerformed
        // TODO add your handling code here:
        submitRequest();
        
    }//GEN-LAST:event_btnSubmitRequestActionPerformed

    private void btnConfirmDistributionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmDistributionActionPerformed
        // TODO add your handling code here:
        completeDistribution();

    }//GEN-LAST:event_btnConfirmDistributionActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        refreshPage();
        
    }//GEN-LAST:event_formComponentShown

    private void btnBatchesSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesSearchActionPerformed
        // TODO add your handling code here:
        search();
        
    }//GEN-LAST:event_btnBatchesSearchActionPerformed

    private void btnBatchesClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesClearActionPerformed
        // TODO add your handling code here:
        clearSearch();
        
    }//GEN-LAST:event_btnBatchesClearActionPerformed

    private void btnBatchesDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnBatchesDetailsActionPerformed

    private void btnRequestsSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsSearchActionPerformed
        // TODO add your handling code here:
        search();
        
    }//GEN-LAST:event_btnRequestsSearchActionPerformed

    private void btnRequestsClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsClearActionPerformed
        // TODO add your handling code here:
        clearSearch();
    }//GEN-LAST:event_btnRequestsClearActionPerformed

    private void btnRequestsDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnRequestsDetailsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatches;
    private javax.swing.JButton btnBatchesClear;
    private javax.swing.JButton btnBatchesDetails;
    private javax.swing.JButton btnBatchesSearch;
    private javax.swing.JButton btnConfirmDistribution;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequests;
    private javax.swing.JButton btnRequestsClear;
    private javax.swing.JButton btnRequestsDetails;
    private javax.swing.JButton btnRequestsSearch;
    private javax.swing.JButton btnSubmitRequest;
    private javax.swing.JComboBox<String> cmbBatchesCategory;
    private javax.swing.JComboBox<String> cmbBatchesSort;
    private javax.swing.JComboBox<String> cmbRequestsSort;
    private javax.swing.JComboBox<String> cmbRequestsStatus;
    private javax.swing.Box.Filler filler2;
    private javax.swing.Box.Filler filler3;
    private javax.swing.Box.Filler filler4;
    private javax.swing.Box.Filler filler5;
    private javax.swing.JLabel lblBatchesCategory;
    private javax.swing.JLabel lblBatchesSearch;
    private javax.swing.JLabel lblBatchesShowing;
    private javax.swing.JLabel lblBatchesSort;
    private javax.swing.JLabel lblPounds;
    private javax.swing.JLabel lblProgram;
    private javax.swing.JLabel lblRequestsSearch;
    private javax.swing.JLabel lblRequestsShowing;
    private javax.swing.JLabel lblRequestsSort;
    private javax.swing.JLabel lblRequestsStatus;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlBatches;
    private javax.swing.JPanel pnlBatchesFilters;
    private javax.swing.JPanel pnlCards;
    private javax.swing.JPanel pnlDistributionActions;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlRequests;
    private javax.swing.JPanel pnlRequestsFilters;
    private javax.swing.JPanel pnlSubmitActions;
    private javax.swing.JScrollPane scrBatches;
    private javax.swing.JScrollPane scrRequests;
    private javax.swing.JTable tblBatches;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTextField txtBatchesSearch;
    private javax.swing.JTextField txtPounds;
    private javax.swing.JTextField txtProgram;
    private javax.swing.JTextField txtRequestsSearch;
    // End of variables declaration//GEN-END:variables

}
