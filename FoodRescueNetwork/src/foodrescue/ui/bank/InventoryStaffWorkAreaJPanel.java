package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.WasteRecord;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public final class InventoryStaffWorkAreaJPanel extends JPanel implements ListSelectionListener {

    private final EcoSystem system;
    private final UserAccount account;
    private final FoodBankService bank;
    private final SafetyService safety;
    private final Tab<PickupRequest> deliveries;
    private final Tab<InventoryBatch> batches;
    private final Tab<DistributionRequest> requests;
    private final Tab<WasteRecord> waste;
    private final Map<String, Tab<?>> tabs;
    private String page = "deliveries";
    private JPanel details;
    private boolean updating;

    public InventoryStaffWorkAreaJPanel() {
        this(null, null);
    }

    public InventoryStaffWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        bank = system == null || account == null ? null : new FoodBankService(system);
        safety = bank == null ? null : new SafetyService(system);
        initComponents();

        // [Junyao] Show the food from the batch linked to each request.
        tblRequests.setModel(new DefaultTableModel(new String[]{"Request ID", "Program", "Batch ID", "Food",
            "Requested (lb)", "Available (lb)", "Status", "Decision note", "Updated"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        deliveries = new Tab<>("deliveries", tblDeliveries, txtDeliveriesSearch, cmbDeliveriesSort,
                lblDeliveriesShowing, btnDeliveries, btnDeliveriesDetails);
        batches = new Tab<>("inventory batches", tblBatches, txtBatchesSearch, cmbBatchesSort,
                lblBatchesShowing, btnBatches, btnBatchesDetails, cmbBatchesSafety, cmbBatchesExpiration);
        requests = new Tab<>("distribution requests", tblRequests, txtRequestsSearch, cmbRequestsSort,
                lblRequestsShowing, btnRequests, btnRequestsDetails, cmbRequestsStatus);
        waste = new Tab<>("waste records", tblWaste, txtWasteSearch, cmbWasteSort,
                lblWasteShowing, btnWaste, btnWasteDetails);
        tabs = Map.of("deliveries", deliveries, "batches", batches, "requests", requests, "waste", waste);
        showCard("deliveries");
    }

    // [Junyao] Each tab keeps its own search, filters, and rows.
    private final class Tab<T> {

        final String noun;
        final JTable table;
        final JTextField input;
        final JComboBox<?> sort;
        final JComboBox<?>[] filters;
        final JLabel count;
        final JButton nav, view;
        final Font normalFont;
        List<T> all = List.of(), rows = List.of();
        String query = "";

        Tab(String noun, JTable table, JTextField input, JComboBox<?> sort, JLabel count,
                JButton nav, JButton view, JComboBox<?>... filters) {
            this.noun = noun;
            this.table = table;
            this.input = input;
            this.sort = sort;
            this.count = count;
            this.nav = nav;
            this.view = view;
            this.filters = filters;
            normalFont = nav.getFont();

            configureTable(table);
            input.addActionListener(e -> search());
            sort.addActionListener(e -> {
                if (!updating) {
                    table.getRowSorter().setSortKeys(List.of());
                    render();
                }
            });
            for (JComboBox<?> box : filters) {
                box.addActionListener(e -> render());
            }
        }

        void search() {
            query = input.getText().trim().toLowerCase(Locale.ROOT);
            render();
        }

        void clear() {
            updating = true;
            try {
                input.setText("");
                sort.setSelectedIndex(0);
                for (JComboBox<?> box : filters) {
                    box.setSelectedIndex(0);
                }
                table.getRowSorter().setSortKeys(List.of());
            } finally {
                updating = false;
            }
            search();
        }

        boolean matches(String... fields) {
            if (query.isEmpty()) {
                return true;
            }
            for (String field : fields) {
                if (field != null && field.toLowerCase(Locale.ROOT).contains(query)) {
                    return true;
                }
            }
            return false;
        }

        T selected() {
            // [Junyao] A table header click can change which record is on the first row.
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                return null;
            }
            int row = table.convertRowIndexToModel(viewRow);
            return row >= 0 && row < rows.size() ? rows.get(row) : null;
        }

        void fill(Predicate<T> keep, Function<T, Instant> date, Function<T, Object[]> cells) {
            T previous = selected();
            Comparator<Instant> order = sort.getSelectedIndex() == 0
                    ? Comparator.reverseOrder() : Comparator.naturalOrder();
            rows = all.stream().filter(keep)
                    .sorted(Comparator.comparing(date, Comparator.nullsLast(order))).toList();

            DefaultTableModel model = (DefaultTableModel) table.getModel();
            table.clearSelection();
            table.getSelectionModel().setAnchorSelectionIndex(-1);
            table.getSelectionModel().setLeadSelectionIndex(-1);
            model.setRowCount(0);
            for (T record : rows) {
                model.addRow(cells.apply(record));
            }

            int index = previous == null ? -1 : rows.indexOf(previous);
            if (index >= 0) {
                int visible = table.convertRowIndexToView(index);
                if (visible >= 0) {
                    table.setRowSelectionInterval(visible, visible);
                }
            }
            count.setText(all.isEmpty() && this == waste ? "No waste records."
                    : "Showing " + rows.size() + " of " + all.size() + " " + noun);
        }
    }

    private void configureTable(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this);
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();

        DefaultTableCellRenderer time = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : BostonTime.formatQueueTime((Instant) value));
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            String title = table.getColumnName(i);
            if (title.endsWith("(lb)")) {
                sorter.setComparator(i, Comparator.naturalOrder());
            }
            if (List.of("Delivered", "Expires", "Updated", "Recorded").contains(title)) {
                sorter.setComparator(i, Comparator.naturalOrder());
                table.getColumnModel().getColumn(i).setCellRenderer(time);
            }
        }
    }

    private static String sourceId(InventoryBatch b) {
        return b.getSourcePickup() == null ? "N/A" : b.getSourcePickup().getId();
    }

    private boolean blocked(InventoryBatch b) {
        return b.isBlocked() || safety.isCategoryProhibited(
                account.getEnterprise().getNetwork(), b.getListing().getCategory());
    }

    private static boolean accepts(JComboBox<?> filter, String value) {
        return filter.getSelectedIndex() <= 0 || value.equals(filter.getSelectedItem());
    }

    private void render() {
        if (updating) {
            return;
        }
        updating = true;
        try {
            Instant now = Instant.now();

            deliveries.fill(p -> deliveries.matches(p.getId(), p.getListing().getId(), p.getListing().getName(),
                    p.getListing().getDonor().getName()), PickupRequest::getDeliveredAt, p -> {
                FoodListing f = p.getListing();
                return new Object[]{p.getId(), f.getName(), f.getDonor().getName(), f.getQuantityLbs(),
                    p.getDeliveredAt(), f.getExpiresAt()};
            });

            batches.fill(b -> batches.matches(b.getId(), b.getListing().getName(), sourceId(b))
                    && accepts(cmbBatchesSafety, blocked(b) ? "Blocked" : "Clear")
                    && accepts(cmbBatchesExpiration, b.getListing().isExpiredAt(now) ? "Expired" : "Not expired"),
                    b -> b.getSourcePickup() == null ? null : b.getSourcePickup().getUpdatedAt(), b -> {
                        String state = blocked(b) ? "Blocked" : "Clear";
                        if (b.getListing().isExpiredAt(now)) {
                            state = blocked(b) ? "Expired / Blocked" : "Expired";
                        }
                        return new Object[]{b.getId(), b.getListing().getName(), b.getReceivedLbs(), b.getRemainingLbs(),
                            b.getReservedLbs(), b.getAvailableLbs(), b.getExpiresAt(), state, sourceId(b)};
                    });

            requests.fill(r -> requests.matches(r.getId(), r.getBatch().getId(), r.getBatch().getListing().getName(),
                    r.getProgramName()) && accepts(cmbRequestsStatus, r.getStatus().toString()),
                    DistributionRequest::getUpdatedAt, r -> new Object[]{r.getId(), r.getProgramName(),
                        r.getBatch().getId(), r.getBatch().getListing().getName(), r.getQuantityLbs(),
                        r.getBatch().getAvailableLbs(), r.getStatus().toString(), r.getDecisionNote(), r.getUpdatedAt()});

            waste.fill(w -> waste.matches(w.getId(), w.getBatch().getId(), w.getBatch().getListing().getName(),
                    w.getReason()), WasteRecord::getRecordedAt, w -> new Object[]{w.getId(), w.getBatch().getId(),
                w.getBatch().getListing().getName(), w.getQuantityLbs(), w.getReason(), w.getRecordedAt()});
        } finally {
            updating = false;
        }
        updateButtons();
    }

    private void refreshPage() {
        if (details != null) {
            showCard(page);
            return;
        }
        if (bank == null) {
            render();
            lblStatus.setText("Sign in as Inventory Staff to view records.");
            return;
        }
        String message = "";
        try {
            deliveries.all = bank.getReceivablePickups(account);
            batches.all = bank.getInventoryBatches(account);
            requests.all = bank.getDistributionRequests(account);
            waste.all = bank.getWasteRecords(account);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            deliveries.all = List.of();
            batches.all = List.of();
            requests.all = List.of();
            waste.all = List.of();
            message = ex.getMessage();
        }
        render();
        status(message);
    }

    private void status(String message) {
        String totals = "Awaiting receipt: " + deliveries.all.size() + "    Batches: " + batches.all.size()
                + "    Requests: " + requests.all.size() + "    Waste records: " + waste.all.size();
        String safe = message.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        lblStatus.setText(message.isEmpty() ? totals : "<html>" + safe + "<br>" + totals + "</html>");
        lblStatus.setToolTipText(message.isEmpty() ? totals : message + " | " + totals);
    }

    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!updating && !event.getValueIsAdjusting()) {
            updateButtons();
        }
    }

    private void updateButtons() {
        for (Tab<?> tab : tabs.values()) {
            tab.view.setEnabled(tab.selected() != null);
        }

        PickupRequest p = deliveries.selected();
        btnConfirm.setEnabled(p != null && !p.isReceiptConfirmed()
                && safety.isUsable(account.getEnterprise().getNetwork(), p.getListing(), Instant.now()));

        InventoryBatch b = batches.selected();
        btnRecordWaste.setEnabled(b != null && b.getListing().isExpiredAt(Instant.now())
                && b.getRemainingLbs().signum() > 0 && b.getReservedLbs().signum() == 0
                && b.getWasteRecord() == null);

        DistributionRequest r = requests.selected();
        boolean pending = r != null && r.getStatus() == RequestStatus.PENDING;
        btnApprove.setEnabled(pending && r.getQuantityLbs().compareTo(r.getBatch().getAvailableLbs()) <= 0
                && safety.isUsable(account.getEnterprise().getNetwork(), r.getBatch().getListing(), Instant.now()));
        btnReject.setEnabled(pending || (r != null && r.getStatus() == RequestStatus.APPROVED));
    }

    private void showCard(String name) {
        page = name;
        if (details != null) {
            pnlCards.remove(details);
            details = null;
        }
        pnlMenu.setVisible(true);
        lblStatus.setVisible(true);
        ((CardLayout) pnlCards.getLayout()).show(pnlCards, page);

        for (Tab<?> tab : tabs.values()) {
            boolean active = tab == tabs.get(page);
            tab.nav.setSelected(active);
            tab.nav.setFont(active ? tab.normalFont.deriveFont(Map.of(TextAttribute.UNDERLINE,
                    TextAttribute.UNDERLINE_ON, TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD)) : tab.normalFont);
        }
        refreshPage();
        revalidate();
        repaint();
    }

    private void openDetails() {
        if (tabs.get(page).selected() == null) {
            return;
        }

        // [Junyao] Back brings staff to the same tab with their search still there.
        Runnable back = () -> showCard(page);
        try {
            details = switch (page) {
                case "deliveries" ->
                    new PickupRequestDetailsJPanel(
                    system, account, deliveries.selected(), back, this::status);
                case "batches" ->
                    new InventoryBatchDetailsJPanel(
                    system, account, batches.selected(), back, this::status);
                case "requests" ->
                    new DistributionRequestDetailsJPanel(
                    system, account, requests.selected(), back, this::status);
                case "waste" ->
                    new WasteRecordDetailsJPanel(system, account, waste.selected(), back);
                default ->
                    throw new IllegalStateException("Unknown inventory page.");
            };
            pnlCards.add(details, "details");
            pnlMenu.setVisible(false);
            lblStatus.setVisible(false);
            ((CardLayout) pnlCards.getLayout()).show(pnlCards, "details");
            revalidate();
            repaint();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report("Could not open details: " + ex.getMessage(), true);
        }
    }

    private void report(String message, boolean error) {
        refreshPage();
        status(message);
        JOptionPane.showMessageDialog(this, message, "Inventory Staff",
                error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmReceipt() {
        PickupRequest p = deliveries.selected();
        if (p == null || !btnConfirm.isEnabled()) {
            return;
        }

        try {
            InventoryBatch b = bank.confirmReceipt(account, p);
            report(b.getListing().getName() + " (" + b.getId() + "): Receipt confirmed. "
                    + b.getReceivedLbs() + " lb added. See Inventory batches.", false);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report(ex.getMessage(), true);
        }
    }

    private void decideRequest(boolean approve) {
        DistributionRequest r = requests.selected();
        if (r == null || !(approve ? btnApprove : btnReject).isEnabled()) {
            return;
        }

        String record = r.getBatch().getListing().getName() + " (" + r.getId() + ")";
        boolean release = !approve && r.getStatus() == RequestStatus.APPROVED;
        String prompt = record + "\nProgram: " + r.getProgramName() + "\nRequested quantity: "
                + r.getQuantityLbs() + " lb."
                + (release ? "\nRejecting releases " + r.getQuantityLbs() + " lb of reserved inventory." : "")
                + "\nEnter a decision note:";
        String note = JOptionPane.showInputDialog(this, prompt,
                approve ? "Approve Distribution Request" : "Reject Distribution Request",
                JOptionPane.QUESTION_MESSAGE);
        if (note == null) {
            return;
        }

        try {
            if (approve) {
                bank.reserve(account, r, note.trim());
            } else {
                bank.release(account, r, note.trim());
            }

            String result = approve ? "Approved. " + r.getQuantityLbs() + " lb reserved for " + r.getProgramName()
                    + ". Awaiting confirmation from Distribution Staff." : "Rejected."
                    + (release ? " " + r.getQuantityLbs() + " lb released." : "");
            report(record + ": " + result, false);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report(ex.getMessage(), true);
        }
    }

    private void recordWaste() {
        InventoryBatch b = batches.selected();
        if (b == null || !btnRecordWaste.isEnabled()) {
            return;
        }

        String reason = JOptionPane.showInputDialog(this, b.getListing().getName() + " (" + b.getId()
                + ")\nRecord all " + b.getRemainingLbs() + " lb of expired food as waste?\nEnter the reason:",
                "Record Expired Waste", JOptionPane.QUESTION_MESSAGE);
        if (reason == null) {
            return;
        }

        try {
            WasteRecord w = bank.recordWaste(account, b, reason.trim());
            report(b.getListing().getName() + " (" + w.getId() + "): " + w.getQuantityLbs()
                    + " lb recorded as waste. See Waste history.", false);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report(ex.getMessage(), true);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlMenu = new javax.swing.JPanel();
        btnDeliveries = new javax.swing.JButton();
        btnBatches = new javax.swing.JButton();
        btnRequests = new javax.swing.JButton();
        btnWaste = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlCards = new javax.swing.JPanel();
        pnlDeliveries = new javax.swing.JPanel();
        pnlReceiptActions = new javax.swing.JPanel();
        btnConfirm = new javax.swing.JButton();
        btnDeliveriesDetails = new javax.swing.JButton();
        lblDeliveriesShowing = new javax.swing.JLabel();
        scrDeliveries = new javax.swing.JScrollPane();
        tblDeliveries = new javax.swing.JTable();
        pnlDeliveriesFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrDeliveriesFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlDeliveriesFilterGrid = new javax.swing.JPanel();
        txtDeliveriesSearch = new javax.swing.JTextField();
        lblDeliveriesSearch = new javax.swing.JLabel();
        btnDeliveriesSearch = new javax.swing.JButton();
        btnDeliveriesClear = new javax.swing.JButton();
        lblDeliveriesSort = new javax.swing.JLabel();
        cmbDeliveriesSort = new javax.swing.JComboBox<>();
        pnlBatches = new javax.swing.JPanel();
        pnlBatchActions = new javax.swing.JPanel();
        btnRecordWaste = new javax.swing.JButton();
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
        lblBatchesSafety = new javax.swing.JLabel();
        cmbBatchesSafety = new javax.swing.JComboBox<>();
        lblBatchesExpiration = new javax.swing.JLabel();
        cmbBatchesExpiration = new javax.swing.JComboBox<>();
        lblBatchesSort = new javax.swing.JLabel();
        cmbBatchesSort = new javax.swing.JComboBox<>();
        pnlRequests = new javax.swing.JPanel();
        scrRequests = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        pnlDecisionActions = new javax.swing.JPanel();
        btnApprove = new javax.swing.JButton();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(10, 0), new java.awt.Dimension(10, 0), new java.awt.Dimension(10, 32767));
        btnReject = new javax.swing.JButton();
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
        pnlWaste = new javax.swing.JPanel();
        scrWaste = new javax.swing.JScrollPane();
        tblWaste = new javax.swing.JTable();
        pnlWasteFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrWasteFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlWasteFilterGrid = new javax.swing.JPanel();
        txtWasteSearch = new javax.swing.JTextField();
        lblWasteSearch = new javax.swing.JLabel();
        btnWasteSearch = new javax.swing.JButton();
        btnWasteClear = new javax.swing.JButton();
        lblWasteSort = new javax.swing.JLabel();
        cmbWasteSort = new javax.swing.JComboBox<>();
        pnlWasteActions = new javax.swing.JPanel();
        btnWasteDetails = new javax.swing.JButton();
        lblWasteShowing = new javax.swing.JLabel();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 16, 0, 12));
        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 80));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 4, 4));

        btnDeliveries.setText("Deliveries");
        btnDeliveries.setPreferredSize(new java.awt.Dimension(110, 30));
        btnDeliveries.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveriesActionPerformed(evt);
            }
        });
        pnlMenu.add(btnDeliveries);

        btnBatches.setText("Inventory batches");
        btnBatches.setPreferredSize(new java.awt.Dimension(160, 30));
        btnBatches.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesActionPerformed(evt);
            }
        });
        pnlMenu.add(btnBatches);

        btnRequests.setText("Requests");
        btnRequests.setPreferredSize(new java.awt.Dimension(105, 30));
        btnRequests.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRequests);

        btnWaste.setText("Waste history");
        btnWaste.setPreferredSize(new java.awt.Dimension(150, 30));
        btnWaste.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWasteActionPerformed(evt);
            }
        });
        pnlMenu.add(btnWaste);

        btnRefresh.setText("Refresh");
        btnRefresh.setPreferredSize(new java.awt.Dimension(96, 30));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRefresh);

        add(pnlMenu, java.awt.BorderLayout.PAGE_START);

        lblStatus.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblStatus.setText("Awaiting receipt: 0          Batches: 0          Requests: 0          Waste records: 0");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        lblStatus.setPreferredSize(new java.awt.Dimension(836, 36));
        add(lblStatus, java.awt.BorderLayout.PAGE_END);

        pnlCards.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        pnlCards.setLayout(new java.awt.CardLayout());

        pnlDeliveries.setLayout(new java.awt.BorderLayout());

        btnConfirm.setText("Confirm receipt");
        btnConfirm.setPreferredSize(new java.awt.Dimension(140, 30));
        btnConfirm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmActionPerformed(evt);
            }
        });

        btnDeliveriesDetails.setText("View details");
        btnDeliveriesDetails.setEnabled(false);
        btnDeliveriesDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveriesDetailsActionPerformed(evt);
            }
        });

        lblDeliveriesShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlReceiptActionsLayout = new javax.swing.GroupLayout(pnlReceiptActions);
        pnlReceiptActions.setLayout(pnlReceiptActionsLayout);
        pnlReceiptActionsLayout.setHorizontalGroup(
            pnlReceiptActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlReceiptActionsLayout.createSequentialGroup()
                .addComponent(btnConfirm, 146, 146, 146)
                .addGap(8, 8, 8)
                .addComponent(btnDeliveriesDetails, 124, 124, 124)
                .addGap(0, 555, Short.MAX_VALUE))
            .addComponent(lblDeliveriesShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlReceiptActionsLayout.setVerticalGroup(
            pnlReceiptActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlReceiptActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlReceiptActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnConfirm, 30, 30, 30)
                    .addComponent(btnDeliveriesDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblDeliveriesShowing, 16, 16, 16))
        );

        pnlDeliveries.add(pnlReceiptActions, java.awt.BorderLayout.PAGE_END);

        tblDeliveries.setAutoCreateRowSorter(true);
        tblDeliveries.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Pickup ID", "Food", "Donor", "Quantity (lb)", "Delivered", "Expires"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDeliveries.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblDeliveries.setFillsViewportHeight(true);
        tblDeliveries.setRowHeight(28);
        scrDeliveries.setViewportView(tblDeliveries);

        pnlDeliveries.add(scrDeliveries, java.awt.BorderLayout.CENTER);

        pnlDeliveriesFilters.setLayout(new java.awt.BorderLayout());

        scrDeliveriesFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrDeliveriesFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlDeliveriesFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtDeliveriesSearch.setToolTipText("Search by food name, pickup ID, listing ID, or donor.");
        txtDeliveriesSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtDeliveriesSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlDeliveriesFilterGrid.add(txtDeliveriesSearch, gridBagConstraints);

        lblDeliveriesSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDeliveriesSearch.setLabelFor(txtDeliveriesSearch);
        lblDeliveriesSearch.setText("Search:");
        lblDeliveriesSearch.setMinimumSize(new java.awt.Dimension(50, 30));
        lblDeliveriesSearch.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlDeliveriesFilterGrid.add(lblDeliveriesSearch, gridBagConstraints);

        btnDeliveriesSearch.setText("Search");
        btnDeliveriesSearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnDeliveriesSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnDeliveriesSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveriesSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlDeliveriesFilterGrid.add(btnDeliveriesSearch, gridBagConstraints);

        btnDeliveriesClear.setText("Clear");
        btnDeliveriesClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnDeliveriesClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnDeliveriesClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveriesClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlDeliveriesFilterGrid.add(btnDeliveriesClear, gridBagConstraints);

        lblDeliveriesSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDeliveriesSort.setLabelFor(cmbDeliveriesSort);
        lblDeliveriesSort.setText("Sort by:");
        lblDeliveriesSort.setMinimumSize(new java.awt.Dimension(50, 30));
        lblDeliveriesSort.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlDeliveriesFilterGrid.add(lblDeliveriesSort, gridBagConstraints);

        cmbDeliveriesSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Latest delivered first", "Earliest delivered first" }));
        cmbDeliveriesSort.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbDeliveriesSort.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 18, 0);
        pnlDeliveriesFilterGrid.add(cmbDeliveriesSort, gridBagConstraints);

        scrDeliveriesFilterLayout.setViewportView(pnlDeliveriesFilterGrid);

        pnlDeliveriesFilters.add(scrDeliveriesFilterLayout, java.awt.BorderLayout.CENTER);

        pnlDeliveries.add(pnlDeliveriesFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlDeliveries, "deliveries");

        pnlBatches.setLayout(new java.awt.BorderLayout());

        btnRecordWaste.setText("Record expired waste");
        btnRecordWaste.setPreferredSize(new java.awt.Dimension(180, 30));
        btnRecordWaste.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecordWasteActionPerformed(evt);
            }
        });

        btnBatchesDetails.setText("View details");
        btnBatchesDetails.setEnabled(false);
        btnBatchesDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesDetailsActionPerformed(evt);
            }
        });

        lblBatchesShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlBatchActionsLayout = new javax.swing.GroupLayout(pnlBatchActions);
        pnlBatchActions.setLayout(pnlBatchActionsLayout);
        pnlBatchActionsLayout.setHorizontalGroup(
            pnlBatchActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBatchActionsLayout.createSequentialGroup()
                .addComponent(btnRecordWaste, 180, 180, 180)
                .addGap(8, 8, 8)
                .addComponent(btnBatchesDetails, 124, 124, 124)
                .addGap(0, 521, Short.MAX_VALUE))
            .addComponent(lblBatchesShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlBatchActionsLayout.setVerticalGroup(
            pnlBatchActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBatchActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlBatchActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRecordWaste, 30, 30, 30)
                    .addComponent(btnBatchesDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblBatchesShowing, 16, 16, 16))
        );

        pnlBatches.add(pnlBatchActions, java.awt.BorderLayout.PAGE_END);

        tblBatches.setAutoCreateRowSorter(true);
        tblBatches.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Batch ID", "Food", "Received (lb)", "Remaining (lb)", "Reserved (lb)", "Available (lb)", "Expires", "Safety", "Pickup ID"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBatches.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblBatches.setFillsViewportHeight(true);
        tblBatches.setRowHeight(28);
        scrBatches.setViewportView(tblBatches);
        if (tblBatches.getColumnModel().getColumnCount() > 0) {
            tblBatches.getColumnModel().getColumn(2).setPreferredWidth(90);
            tblBatches.getColumnModel().getColumn(3).setPreferredWidth(100);
            tblBatches.getColumnModel().getColumn(4).setPreferredWidth(90);
            tblBatches.getColumnModel().getColumn(5).setPreferredWidth(90);
        }

        pnlBatches.add(scrBatches, java.awt.BorderLayout.CENTER);

        pnlBatchesFilters.setLayout(new java.awt.BorderLayout());

        scrBatchesFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrBatchesFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlBatchesFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtBatchesSearch.setToolTipText("Search by food name, batch ID, or pickup ID.");
        txtBatchesSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtBatchesSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlBatchesFilterGrid.add(txtBatchesSearch, gridBagConstraints);

        lblBatchesSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesSearch.setLabelFor(txtBatchesSearch);
        lblBatchesSearch.setText("Search:");
        lblBatchesSearch.setMinimumSize(new java.awt.Dimension(68, 30));
        lblBatchesSearch.setPreferredSize(new java.awt.Dimension(68, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlBatchesFilterGrid.add(lblBatchesSearch, gridBagConstraints);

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
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlBatchesFilterGrid.add(btnBatchesSearch, gridBagConstraints);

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

        lblBatchesSafety.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesSafety.setLabelFor(cmbBatchesSafety);
        lblBatchesSafety.setText("Safety:");
        lblBatchesSafety.setMinimumSize(new java.awt.Dimension(68, 30));
        lblBatchesSafety.setPreferredSize(new java.awt.Dimension(68, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlBatchesFilterGrid.add(lblBatchesSafety, gridBagConstraints);

        cmbBatchesSafety.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Clear", "Blocked" }));
        cmbBatchesSafety.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbBatchesSafety.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlBatchesFilterGrid.add(cmbBatchesSafety, gridBagConstraints);

        lblBatchesExpiration.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesExpiration.setLabelFor(cmbBatchesExpiration);
        lblBatchesExpiration.setText("Expiration:");
        lblBatchesExpiration.setMinimumSize(new java.awt.Dimension(68, 30));
        lblBatchesExpiration.setPreferredSize(new java.awt.Dimension(68, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlBatchesFilterGrid.add(lblBatchesExpiration, gridBagConstraints);

        cmbBatchesExpiration.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Not expired", "Expired" }));
        cmbBatchesExpiration.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbBatchesExpiration.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 18, 0);
        pnlBatchesFilterGrid.add(cmbBatchesExpiration, gridBagConstraints);

        lblBatchesSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblBatchesSort.setLabelFor(cmbBatchesSort);
        lblBatchesSort.setText("Sort by:");
        lblBatchesSort.setMinimumSize(new java.awt.Dimension(68, 30));
        lblBatchesSort.setPreferredSize(new java.awt.Dimension(68, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlBatchesFilterGrid.add(lblBatchesSort, gridBagConstraints);

        cmbBatchesSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first" }));
        cmbBatchesSort.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbBatchesSort.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlBatchesFilterGrid.add(cmbBatchesSort, gridBagConstraints);

        scrBatchesFilterLayout.setViewportView(pnlBatchesFilterGrid);

        pnlBatchesFilters.add(scrBatchesFilterLayout, java.awt.BorderLayout.CENTER);

        pnlBatches.add(pnlBatchesFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlBatches, "batches");

        pnlRequests.setLayout(new java.awt.BorderLayout());

        tblRequests.setAutoCreateRowSorter(true);
        tblRequests.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Program", "Batch ID", "Requested (lb)", "Available (lb)", "Status", "Decision note", "Updated"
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
        if (tblRequests.getColumnModel().getColumnCount() > 0) {
            tblRequests.getColumnModel().getColumn(3).setPreferredWidth(100);
        }

        pnlRequests.add(scrRequests, java.awt.BorderLayout.CENTER);

        btnApprove.setText("Approve");
        btnApprove.setPreferredSize(new java.awt.Dimension(120, 30));
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });

        btnReject.setText("Reject / Release");
        btnReject.setPreferredSize(new java.awt.Dimension(150, 30));
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });

        btnRequestsDetails.setText("View details");
        btnRequestsDetails.setEnabled(false);
        btnRequestsDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsDetailsActionPerformed(evt);
            }
        });

        lblRequestsShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlDecisionActionsLayout = new javax.swing.GroupLayout(pnlDecisionActions);
        pnlDecisionActions.setLayout(pnlDecisionActionsLayout);
        pnlDecisionActionsLayout.setHorizontalGroup(
            pnlDecisionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDecisionActionsLayout.createSequentialGroup()
                .addComponent(btnApprove, 120, 120, 120)
                .addGap(0, 0, 0)
                .addComponent(filler1, 10, 10, 10)
                .addGap(0, 0, 0)
                .addComponent(btnReject, 150, 150, 150)
                .addGap(8, 8, 8)
                .addComponent(btnRequestsDetails, 124, 124, 124)
                .addGap(0, 421, Short.MAX_VALUE))
            .addComponent(lblRequestsShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlDecisionActionsLayout.setVerticalGroup(
            pnlDecisionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDecisionActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlDecisionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnApprove, 30, 30, 30)
                    .addComponent(filler1, 0, 0, 0)
                    .addComponent(btnReject, 30, 30, 30)
                    .addComponent(btnRequestsDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblRequestsShowing, 16, 16, 16))
        );

        pnlRequests.add(pnlDecisionActions, java.awt.BorderLayout.PAGE_END);

        pnlRequestsFilters.setLayout(new java.awt.BorderLayout());

        scrRequestsFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrRequestsFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlRequestsFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtRequestsSearch.setToolTipText("Search by food name, request ID, batch ID, or program.");
        txtRequestsSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtRequestsSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlRequestsFilterGrid.add(txtRequestsSearch, gridBagConstraints);

        lblRequestsSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsSearch.setLabelFor(txtRequestsSearch);
        lblRequestsSearch.setText("Search:");
        lblRequestsSearch.setMinimumSize(new java.awt.Dimension(50, 30));
        lblRequestsSearch.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlRequestsFilterGrid.add(lblRequestsSearch, gridBagConstraints);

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
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlRequestsFilterGrid.add(btnRequestsSearch, gridBagConstraints);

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

        lblRequestsStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsStatus.setLabelFor(cmbRequestsStatus);
        lblRequestsStatus.setText("Status:");
        lblRequestsStatus.setMinimumSize(new java.awt.Dimension(50, 30));
        lblRequestsStatus.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlRequestsFilterGrid.add(lblRequestsStatus, gridBagConstraints);

        cmbRequestsStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Approved", "Rejected", "Completed" }));
        cmbRequestsStatus.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbRequestsStatus.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlRequestsFilterGrid.add(cmbRequestsStatus, gridBagConstraints);

        lblRequestsSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblRequestsSort.setLabelFor(cmbRequestsSort);
        lblRequestsSort.setText("Sort by:");
        lblRequestsSort.setMinimumSize(new java.awt.Dimension(50, 30));
        lblRequestsSort.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlRequestsFilterGrid.add(lblRequestsSort, gridBagConstraints);

        cmbRequestsSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Recently updated", "Least recently updated" }));
        cmbRequestsSort.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbRequestsSort.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 18, 0);
        pnlRequestsFilterGrid.add(cmbRequestsSort, gridBagConstraints);

        scrRequestsFilterLayout.setViewportView(pnlRequestsFilterGrid);

        pnlRequestsFilters.add(scrRequestsFilterLayout, java.awt.BorderLayout.CENTER);

        pnlRequests.add(pnlRequestsFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlRequests, "requests");

        pnlWaste.setLayout(new java.awt.BorderLayout());

        tblWaste.setAutoCreateRowSorter(true);
        tblWaste.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Waste ID", "Batch ID", "Food", "Discarded (lb)", "Reason", "Recorded"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblWaste.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblWaste.setFillsViewportHeight(true);
        tblWaste.setRowHeight(28);
        scrWaste.setViewportView(tblWaste);

        pnlWaste.add(scrWaste, java.awt.BorderLayout.CENTER);

        pnlWasteFilters.setLayout(new java.awt.BorderLayout());

        scrWasteFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrWasteFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlWasteFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtWasteSearch.setToolTipText("Search by food name, waste ID, batch ID, or reason.");
        txtWasteSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtWasteSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlWasteFilterGrid.add(txtWasteSearch, gridBagConstraints);

        lblWasteSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblWasteSearch.setLabelFor(txtWasteSearch);
        lblWasteSearch.setText("Search:");
        lblWasteSearch.setMinimumSize(new java.awt.Dimension(50, 30));
        lblWasteSearch.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlWasteFilterGrid.add(lblWasteSearch, gridBagConstraints);

        btnWasteSearch.setText("Search");
        btnWasteSearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnWasteSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnWasteSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWasteSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlWasteFilterGrid.add(btnWasteSearch, gridBagConstraints);

        btnWasteClear.setText("Clear");
        btnWasteClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnWasteClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnWasteClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWasteClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlWasteFilterGrid.add(btnWasteClear, gridBagConstraints);

        lblWasteSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblWasteSort.setLabelFor(cmbWasteSort);
        lblWasteSort.setText("Sort by:");
        lblWasteSort.setMinimumSize(new java.awt.Dimension(50, 30));
        lblWasteSort.setPreferredSize(new java.awt.Dimension(50, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlWasteFilterGrid.add(lblWasteSort, gridBagConstraints);

        cmbWasteSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first" }));
        cmbWasteSort.setMinimumSize(new java.awt.Dimension(280, 30));
        cmbWasteSort.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 18, 0);
        pnlWasteFilterGrid.add(cmbWasteSort, gridBagConstraints);

        scrWasteFilterLayout.setViewportView(pnlWasteFilterGrid);

        pnlWasteFilters.add(scrWasteFilterLayout, java.awt.BorderLayout.CENTER);

        pnlWaste.add(pnlWasteFilters, java.awt.BorderLayout.PAGE_START);

        btnWasteDetails.setText("View details");
        btnWasteDetails.setEnabled(false);
        btnWasteDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWasteDetailsActionPerformed(evt);
            }
        });

        lblWasteShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlWasteActionsLayout = new javax.swing.GroupLayout(pnlWasteActions);
        pnlWasteActions.setLayout(pnlWasteActionsLayout);
        pnlWasteActionsLayout.setHorizontalGroup(
            pnlWasteActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWasteActionsLayout.createSequentialGroup()
                .addComponent(btnWasteDetails, 124, 124, 124)
                .addGap(0, 709, Short.MAX_VALUE))
            .addComponent(lblWasteShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlWasteActionsLayout.setVerticalGroup(
            pnlWasteActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWasteActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(btnWasteDetails, 30, 30, 30)
                .addGap(6, 6, 6)
                .addComponent(lblWasteShowing, 16, 16, 16))
        );

        pnlWaste.add(pnlWasteActions, java.awt.BorderLayout.PAGE_END);

        pnlCards.add(pnlWaste, "waste");

        add(pnlCards, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnDeliveriesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveriesActionPerformed
        // TODO add your handling code here:
        showCard("deliveries");

    }//GEN-LAST:event_btnDeliveriesActionPerformed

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

    private void btnConfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmActionPerformed
        // TODO add your handling code here:
        confirmReceipt();
      
    }//GEN-LAST:event_btnConfirmActionPerformed

    private void btnRecordWasteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecordWasteActionPerformed
        // TODO add your handling code here:
        recordWaste();
       
    }//GEN-LAST:event_btnRecordWasteActionPerformed

    private void btnWasteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWasteActionPerformed
        // TODO add your handling code here:
        showCard("waste");
        
    }//GEN-LAST:event_btnWasteActionPerformed

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        // TODO add your handling code here:
        decideRequest(true);
        
    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        // TODO add your handling code here:
        decideRequest(false);
        
    }//GEN-LAST:event_btnRejectActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        refreshPage();
        
    }//GEN-LAST:event_formComponentShown

    private void btnDeliveriesSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveriesSearchActionPerformed
        // TODO add your handling code here:
        deliveries.search();
        
    }//GEN-LAST:event_btnDeliveriesSearchActionPerformed

    private void btnDeliveriesClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveriesClearActionPerformed
        // TODO add your handling code here:
        deliveries.clear();
        
    }//GEN-LAST:event_btnDeliveriesClearActionPerformed

    private void btnDeliveriesDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveriesDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnDeliveriesDetailsActionPerformed

    private void btnBatchesSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesSearchActionPerformed
        // TODO add your handling code here:
        batches.search();
        
    }//GEN-LAST:event_btnBatchesSearchActionPerformed

    private void btnBatchesClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesClearActionPerformed
        // TODO add your handling code here:
        batches.clear();
        
    }//GEN-LAST:event_btnBatchesClearActionPerformed

    private void btnBatchesDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatchesDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnBatchesDetailsActionPerformed

    private void btnRequestsSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsSearchActionPerformed
        // TODO add your handling code here:
        requests.search();
        
    }//GEN-LAST:event_btnRequestsSearchActionPerformed

    private void btnRequestsClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsClearActionPerformed
        // TODO add your handling code here:
        requests.clear();
        
    }//GEN-LAST:event_btnRequestsClearActionPerformed

    private void btnRequestsDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestsDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnRequestsDetailsActionPerformed

    private void btnWasteSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWasteSearchActionPerformed
        // TODO add your handling code here:
        waste.search();
        
    }//GEN-LAST:event_btnWasteSearchActionPerformed

    private void btnWasteClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWasteClearActionPerformed
        // TODO add your handling code here:
        waste.clear();
        
    }//GEN-LAST:event_btnWasteClearActionPerformed

    private void btnWasteDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWasteDetailsActionPerformed
        // TODO add your handling code here:
        openDetails();
        
    }//GEN-LAST:event_btnWasteDetailsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnBatches;
    private javax.swing.JButton btnBatchesClear;
    private javax.swing.JButton btnBatchesDetails;
    private javax.swing.JButton btnBatchesSearch;
    private javax.swing.JButton btnConfirm;
    private javax.swing.JButton btnDeliveries;
    private javax.swing.JButton btnDeliveriesClear;
    private javax.swing.JButton btnDeliveriesDetails;
    private javax.swing.JButton btnDeliveriesSearch;
    private javax.swing.JButton btnRecordWaste;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnRequests;
    private javax.swing.JButton btnRequestsClear;
    private javax.swing.JButton btnRequestsDetails;
    private javax.swing.JButton btnRequestsSearch;
    private javax.swing.JButton btnWaste;
    private javax.swing.JButton btnWasteClear;
    private javax.swing.JButton btnWasteDetails;
    private javax.swing.JButton btnWasteSearch;
    private javax.swing.JComboBox<String> cmbBatchesExpiration;
    private javax.swing.JComboBox<String> cmbBatchesSafety;
    private javax.swing.JComboBox<String> cmbBatchesSort;
    private javax.swing.JComboBox<String> cmbDeliveriesSort;
    private javax.swing.JComboBox<String> cmbRequestsSort;
    private javax.swing.JComboBox<String> cmbRequestsStatus;
    private javax.swing.JComboBox<String> cmbWasteSort;
    private javax.swing.Box.Filler filler1;
    private javax.swing.JLabel lblBatchesExpiration;
    private javax.swing.JLabel lblBatchesSafety;
    private javax.swing.JLabel lblBatchesSearch;
    private javax.swing.JLabel lblBatchesShowing;
    private javax.swing.JLabel lblBatchesSort;
    private javax.swing.JLabel lblDeliveriesSearch;
    private javax.swing.JLabel lblDeliveriesShowing;
    private javax.swing.JLabel lblDeliveriesSort;
    private javax.swing.JLabel lblRequestsSearch;
    private javax.swing.JLabel lblRequestsShowing;
    private javax.swing.JLabel lblRequestsSort;
    private javax.swing.JLabel lblRequestsStatus;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblWasteSearch;
    private javax.swing.JLabel lblWasteShowing;
    private javax.swing.JLabel lblWasteSort;
    private javax.swing.JPanel pnlBatchActions;
    private javax.swing.JPanel pnlBatches;
    private javax.swing.JPanel pnlBatchesFilters;
    private javax.swing.JPanel pnlCards;
    private javax.swing.JPanel pnlDecisionActions;
    private javax.swing.JPanel pnlDeliveries;
    private javax.swing.JPanel pnlDeliveriesFilters;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlReceiptActions;
    private javax.swing.JPanel pnlRequests;
    private javax.swing.JPanel pnlRequestsFilters;
    private javax.swing.JPanel pnlWaste;
    private javax.swing.JPanel pnlWasteActions;
    private javax.swing.JPanel pnlWasteFilters;
    private javax.swing.JScrollPane scrBatches;
    private javax.swing.JScrollPane scrDeliveries;
    private javax.swing.JScrollPane scrRequests;
    private javax.swing.JScrollPane scrWaste;
    private javax.swing.JTable tblBatches;
    private javax.swing.JTable tblDeliveries;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTable tblWaste;
    private javax.swing.JTextField txtBatchesSearch;
    private javax.swing.JTextField txtDeliveriesSearch;
    private javax.swing.JTextField txtRequestsSearch;
    private javax.swing.JTextField txtWasteSearch;
    // End of variables declaration//GEN-END:variables

}
