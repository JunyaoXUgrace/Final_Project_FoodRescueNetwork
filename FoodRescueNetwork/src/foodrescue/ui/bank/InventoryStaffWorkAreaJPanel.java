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
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// [Junyao Xu] Food Intake receives deliveries, reserves stock, and records discarded food.
public final class InventoryStaffWorkAreaJPanel extends javax.swing.JPanel
        implements ListSelectionListener {

    private final UserAccount account;
    private FoodBankService service;
    private SafetyService safety;

    private List<PickupRequest> pickups = new ArrayList<>();
    private List<InventoryBatch> batches = new ArrayList<>();
    private List<DistributionRequest> requests = new ArrayList<>();

    public InventoryStaffWorkAreaJPanel() {
        this(null, null);
    }

    public InventoryStaffWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.account = account;

        if (system != null && account != null) {
            service = new FoodBankService(system);
            safety = new SafetyService(system);
        }

        initComponents();

        configureTable(tblDeliveries);
        configureTable(tblBatches);
        configureTable(tblRequests);
        configureTable(tblWaste);

        tblDeliveries.getSelectionModel().addListSelectionListener(this);
        tblBatches.getSelectionModel().addListSelectionListener(this);
        tblRequests.getSelectionModel().addListSelectionListener(this);

        showCard("deliveries");
    }

    // [Junyao Xu] Sort pounds and dates by value and show times in Boston local time.
    private void configureTable(JTable table) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();

        DefaultTableCellRenderer timeDisplay = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : BostonTime.formatQueueTime((Instant) value));
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            String title = table.getColumnName(i);

            if (title.endsWith("(lb)")) {
                sorter.setComparator(i, Comparator.naturalOrder());
            } else if (title.equals("Delivered") || title.equals("Expires")
                    || title.equals("Updated") || title.equals("Recorded")) {
                sorter.setComparator(i, Comparator.naturalOrder());
                table.getColumnModel().getColumn(i).setCellRenderer(timeDisplay);
            }
        }
    }

    private void showCard(String name) {
        CardLayout layout = (CardLayout) pnlCards.getLayout();
        layout.show(pnlCards, name);
        refreshPage();
    }

    private DefaultTableModel clearTable(JTable table) {
        table.clearSelection();
        table.getSelectionModel().setAnchorSelectionIndex(-1);
        table.getSelectionModel().setLeadSelectionIndex(-1);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        return model;
    }

    private void refreshPage() {
        DefaultTableModel deliveryRows = clearTable(tblDeliveries);
        DefaultTableModel batchRows = clearTable(tblBatches);
        DefaultTableModel requestRows = clearTable(tblRequests);
        DefaultTableModel wasteRows = clearTable(tblWaste);

        if (service == null) {
            lblStatus.setText("Sign in as Inventory Staff to view records.");
            updateButtons();
            return;
        }

        try {
            pickups = service.getReceivablePickups(account);
            batches = service.getInventoryBatches(account);
            requests = service.getDistributionRequests(account);
            List<WasteRecord> waste = service.getWasteRecords(account);
            Instant now = Instant.now();

            for (PickupRequest pickup : pickups) {
                FoodListing food = pickup.getListing();
                deliveryRows.addRow(new Object[]{
                    pickup.getId(), food.getName(), food.getDonor().getName(),
                    food.getQuantityLbs(), pickup.getDeliveredAt(), food.getExpiresAt()
                });
            }

            for (InventoryBatch batch : batches) {
                batchRows.addRow(new Object[]{
                    batch.getId(), batch.getListing().getName(),
                    batch.getReceivedLbs(), batch.getRemainingLbs(), batch.getReservedLbs(),
                    batch.getAvailableLbs(), batch.getExpiresAt(), safetyLabel(batch, now),
                    batch.getSourcePickup().getId()
                });
            }

            for (DistributionRequest request : requests) {
                InventoryBatch batch = request.getBatch();
                requestRows.addRow(new Object[]{
                    request.getId(), request.getProgramName(), batch.getId(),
                    request.getQuantityLbs(), batch.getAvailableLbs(),
                    request.getStatus().toString(), request.getDecisionNote(), request.getUpdatedAt()
                });
            }

            for (WasteRecord record : waste) {
                InventoryBatch batch = record.getBatch();
                wasteRows.addRow(new Object[]{
                    record.getId(), batch.getId(), batch.getListing().getName(),
                    record.getQuantityLbs(), record.getReason(), record.getRecordedAt()
                });
            }

            lblStatus.setText("Awaiting receipt: " + pickups.size() + "    Batches: " + batches.size()
                    + "    Requests: " + requests.size() + "    Waste records: " + waste.size());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            clearTable(tblDeliveries);
            clearTable(tblBatches);
            clearTable(tblRequests);
            clearTable(tblWaste);
            lblStatus.setText("Could not load inventory: " + ex.getMessage());
        }

        updateButtons();
    }

    private String safetyLabel(InventoryBatch batch, Instant now) {
        FoodListing food = batch.getListing();
        boolean held = food.isBlocked()
                || safety.isCategoryProhibited(account.getEnterprise().getNetwork(), food.getCategory());

        if (food.isExpiredAt(now)) {
            return held ? "Expired / Blocked" : "Expired";
        }
        return held ? "Blocked" : "Clear";
    }

    // [Junyao Xu] Match the selected row to the original record after the user sorts a table.
    private int selectedRow(JTable table) {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : table.convertRowIndexToModel(row);
    }

    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting()) {
            updateButtons();
        }
    }

    private void updateButtons() {
        btnConfirm.setEnabled(selectedRow(tblDeliveries) >= 0);

        int row = selectedRow(tblBatches);
        boolean canDiscard = false;

        if (row >= 0) {
            InventoryBatch batch = batches.get(row);
            canDiscard = batch.getListing().isExpiredAt(Instant.now())
                    && batch.getRemainingLbs().signum() > 0
                    && batch.getReservedLbs().signum() == 0
                    && batch.getWasteRecord() == null;
        }
        btnRecordWaste.setEnabled(canDiscard);

        row = selectedRow(tblRequests);
        boolean canApprove = false;
        boolean canReject = false;

        if (row >= 0) {
            DistributionRequest request = requests.get(row);
            InventoryBatch batch = request.getBatch();
            boolean pending = request.getStatus() == RequestStatus.PENDING;

            canReject = pending || request.getStatus() == RequestStatus.APPROVED;
            canApprove = pending
                    && request.getQuantityLbs().compareTo(batch.getAvailableLbs()) <= 0
                    && safety.isUsable(account.getEnterprise().getNetwork(), batch.getListing(), Instant.now());
        }

        btnApprove.setEnabled(canApprove);
        btnReject.setEnabled(canReject);
    }

    private void confirmReceipt() {
        int row = selectedRow(tblDeliveries);
        if (row < 0) {
            return;
        }

        PickupRequest pickup = pickups.get(row);
        try {
            InventoryBatch batch = service.confirmReceipt(account, pickup);
            showResult("Receipt confirmed. Created batch " + batch.getId() + ".", false);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showResult(ex.getMessage(), true);
        }
    }

    private void decideRequest(boolean approve) {
        int row = selectedRow(tblRequests);
        if (row < 0) {
            return;
        }

        DistributionRequest request = requests.get(row);
        String action = approve ? "Approve" : "Reject";
        String note = JOptionPane.showInputDialog(this, action + " " + request.getId()
                + " for " + request.getProgramName() + "? Enter a decision note:");

        if (note == null) {
            return;
        }

        try {
            if (approve) {
                service.reserve(account, request, note);
                showResult("Request approved. Stock has been reserved.", false);
            } else {
                service.release(account, request, note);
                showResult("Request rejected. Any reserved stock has been released.", false);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showResult(ex.getMessage(), true);
        }
    }

    private void recordWaste() {
        int row = selectedRow(tblBatches);
        if (row < 0) {
            return;
        }

        InventoryBatch batch = batches.get(row);
        String reason = JOptionPane.showInputDialog(this, "Record all " + batch.getRemainingLbs()
                + " lb from expired batch " + batch.getId() + " as discarded? Enter the reason:");

        if (reason == null) {
            return;
        }

        try {
            WasteRecord record = service.recordWaste(account, batch, reason);
            showResult("Recorded " + record.getQuantityLbs() + " lb as waste.", false);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showResult(ex.getMessage(), true);
        }
    }

    private void showResult(String message, boolean error) {
        refreshPage();
        int type = error ? JOptionPane.ERROR_MESSAGE : JOptionPane.INFORMATION_MESSAGE;
        JOptionPane.showMessageDialog(this, message, "Inventory Staff", type);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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

        txtDeliveriesSearch.setToolTipText("Search by food name, pickup ID, listing ID, or donor.");

        lblDeliveriesSearch.setText("Search:");
        lblDeliveriesSearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDeliveriesSearch.setLabelFor(txtDeliveriesSearch);

        btnDeliveriesSearch.setText("Search");

        btnDeliveriesClear.setText("Clear");

        lblDeliveriesSort.setText("Sort by:");
        lblDeliveriesSort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblDeliveriesSort.setLabelFor(cmbDeliveriesSort);

        cmbDeliveriesSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Latest delivered first", "Earliest delivered first" }));

        javax.swing.GroupLayout pnlDeliveriesFiltersLayout = new javax.swing.GroupLayout(pnlDeliveriesFilters);
        pnlDeliveriesFilters.setLayout(pnlDeliveriesFiltersLayout);
        pnlDeliveriesFiltersLayout.setHorizontalGroup(
            pnlDeliveriesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDeliveriesFiltersLayout.createSequentialGroup()
                .addGroup(pnlDeliveriesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDeliveriesFiltersLayout.createSequentialGroup()
                        .addComponent(lblDeliveriesSearch, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(txtDeliveriesSearch, 64, 260, 260)
                        .addGap(8, 8, 8)
                        .addComponent(btnDeliveriesSearch, 85, 85, 85)
                        .addGap(8, 8, 8)
                        .addComponent(btnDeliveriesClear, 85, 85, 85))
                    .addGroup(pnlDeliveriesFiltersLayout.createSequentialGroup()
                        .addComponent(lblDeliveriesSort, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(cmbDeliveriesSort, 217, 217, 217)))
                .addGap(0, 315, Short.MAX_VALUE))
        );
        pnlDeliveriesFiltersLayout.setVerticalGroup(
            pnlDeliveriesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDeliveriesFiltersLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlDeliveriesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDeliveriesSearch, 30, 30, 30)
                    .addComponent(txtDeliveriesSearch, 30, 30, 30)
                    .addComponent(btnDeliveriesSearch, 30, 30, 30)
                    .addComponent(btnDeliveriesClear, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlDeliveriesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDeliveriesSort, 30, 30, 30)
                    .addComponent(cmbDeliveriesSort, 30, 30, 30))
                .addGap(12, 12, 12))
        );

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

        txtBatchesSearch.setToolTipText("Search by food name, batch ID, or pickup ID.");

        lblBatchesSearch.setText("Search:");
        lblBatchesSearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblBatchesSearch.setLabelFor(txtBatchesSearch);

        btnBatchesSearch.setText("Search");

        btnBatchesClear.setText("Clear");

        lblBatchesSafety.setText("Safety:");
        lblBatchesSafety.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblBatchesSafety.setLabelFor(cmbBatchesSafety);

        cmbBatchesSafety.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Clear", "Blocked" }));

        lblBatchesExpiration.setText("Expiration:");
        lblBatchesExpiration.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblBatchesExpiration.setLabelFor(cmbBatchesExpiration);

        cmbBatchesExpiration.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Not expired", "Expired" }));

        lblBatchesSort.setText("Sort by:");
        lblBatchesSort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblBatchesSort.setLabelFor(cmbBatchesSort);

        cmbBatchesSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first" }));

        javax.swing.GroupLayout pnlBatchesFiltersLayout = new javax.swing.GroupLayout(pnlBatchesFilters);
        pnlBatchesFilters.setLayout(pnlBatchesFiltersLayout);
        pnlBatchesFiltersLayout.setHorizontalGroup(
            pnlBatchesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBatchesFiltersLayout.createSequentialGroup()
                .addGroup(pnlBatchesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBatchesFiltersLayout.createSequentialGroup()
                        .addComponent(lblBatchesSearch, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(txtBatchesSearch, 64, 260, 260)
                        .addGap(8, 8, 8)
                        .addComponent(btnBatchesSearch, 85, 85, 85)
                        .addGap(8, 8, 8)
                        .addComponent(btnBatchesClear, 85, 85, 85))
                    .addGroup(pnlBatchesFiltersLayout.createSequentialGroup()
                        .addComponent(lblBatchesSafety, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(cmbBatchesSafety, 92, 155, 155)
                        .addGap(16, 16, 16)
                        .addComponent(lblBatchesExpiration, 79, 79, 79)
                        .addGap(8, 8, 8)
                        .addComponent(cmbBatchesExpiration, 114, 155, 155))
                    .addGroup(pnlBatchesFiltersLayout.createSequentialGroup()
                        .addComponent(lblBatchesSort, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(cmbBatchesSort, 168, 178, 178)))
                .addGap(0, 315, Short.MAX_VALUE))
        );
        pnlBatchesFiltersLayout.setVerticalGroup(
            pnlBatchesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBatchesFiltersLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlBatchesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchesSearch, 30, 30, 30)
                    .addComponent(txtBatchesSearch, 30, 30, 30)
                    .addComponent(btnBatchesSearch, 30, 30, 30)
                    .addComponent(btnBatchesClear, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlBatchesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchesSafety, 30, 30, 30)
                    .addComponent(cmbBatchesSafety, 30, 30, 30)
                    .addComponent(lblBatchesExpiration, 30, 30, 30)
                    .addComponent(cmbBatchesExpiration, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlBatchesFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchesSort, 30, 30, 30)
                    .addComponent(cmbBatchesSort, 30, 30, 30))
                .addGap(12, 12, 12))
        );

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

        txtRequestsSearch.setToolTipText("Search by food name, request ID, batch ID, or program.");

        lblRequestsSearch.setText("Search:");
        lblRequestsSearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblRequestsSearch.setLabelFor(txtRequestsSearch);

        btnRequestsSearch.setText("Search");

        btnRequestsClear.setText("Clear");

        lblRequestsStatus.setText("Status:");
        lblRequestsStatus.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblRequestsStatus.setLabelFor(cmbRequestsStatus);

        cmbRequestsStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Pending", "Approved", "Rejected", "Completed" }));

        lblRequestsSort.setText("Sort by:");
        lblRequestsSort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblRequestsSort.setLabelFor(cmbRequestsSort);

        cmbRequestsSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Recently updated", "Least recently updated" }));

        javax.swing.GroupLayout pnlRequestsFiltersLayout = new javax.swing.GroupLayout(pnlRequestsFilters);
        pnlRequestsFilters.setLayout(pnlRequestsFiltersLayout);
        pnlRequestsFiltersLayout.setHorizontalGroup(
            pnlRequestsFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRequestsFiltersLayout.createSequentialGroup()
                .addGroup(pnlRequestsFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRequestsFiltersLayout.createSequentialGroup()
                        .addComponent(lblRequestsSearch, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(txtRequestsSearch, 64, 260, 260)
                        .addGap(8, 8, 8)
                        .addComponent(btnRequestsSearch, 85, 85, 85)
                        .addGap(8, 8, 8)
                        .addComponent(btnRequestsClear, 85, 85, 85))
                    .addGroup(pnlRequestsFiltersLayout.createSequentialGroup()
                        .addComponent(lblRequestsStatus, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(cmbRequestsStatus, 100, 180, 180)
                        .addGap(20, 20, 20)
                        .addComponent(lblRequestsSort, 55, 55, 55)
                        .addGap(8, 8, 8)
                        .addComponent(cmbRequestsSort, 203, 203, 203)))
                .addGap(0, 295, Short.MAX_VALUE))
        );
        pnlRequestsFiltersLayout.setVerticalGroup(
            pnlRequestsFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRequestsFiltersLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlRequestsFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRequestsSearch, 30, 30, 30)
                    .addComponent(txtRequestsSearch, 30, 30, 30)
                    .addComponent(btnRequestsSearch, 30, 30, 30)
                    .addComponent(btnRequestsClear, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlRequestsFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRequestsStatus, 30, 30, 30)
                    .addComponent(cmbRequestsStatus, 30, 30, 30)
                    .addComponent(lblRequestsSort, 30, 30, 30)
                    .addComponent(cmbRequestsSort, 30, 30, 30))
                .addGap(12, 12, 12))
        );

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

        txtWasteSearch.setToolTipText("Search by food name, waste ID, batch ID, or reason.");

        lblWasteSearch.setText("Search:");
        lblWasteSearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblWasteSearch.setLabelFor(txtWasteSearch);

        btnWasteSearch.setText("Search");

        btnWasteClear.setText("Clear");

        lblWasteSort.setText("Sort by:");
        lblWasteSort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblWasteSort.setLabelFor(cmbWasteSort);

        cmbWasteSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first" }));

        javax.swing.GroupLayout pnlWasteFiltersLayout = new javax.swing.GroupLayout(pnlWasteFilters);
        pnlWasteFilters.setLayout(pnlWasteFiltersLayout);
        pnlWasteFiltersLayout.setHorizontalGroup(
            pnlWasteFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWasteFiltersLayout.createSequentialGroup()
                .addGroup(pnlWasteFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlWasteFiltersLayout.createSequentialGroup()
                        .addComponent(lblWasteSearch, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(txtWasteSearch, 64, 260, 260)
                        .addGap(8, 8, 8)
                        .addComponent(btnWasteSearch, 85, 85, 85)
                        .addGap(8, 8, 8)
                        .addComponent(btnWasteClear, 85, 85, 85))
                    .addGroup(pnlWasteFiltersLayout.createSequentialGroup()
                        .addComponent(lblWasteSort, 64, 64, 64)
                        .addGap(8, 8, 8)
                        .addComponent(cmbWasteSort, 168, 178, 178)))
                .addGap(0, 315, Short.MAX_VALUE))
        );
        pnlWasteFiltersLayout.setVerticalGroup(
            pnlWasteFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlWasteFiltersLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlWasteFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWasteSearch, 30, 30, 30)
                    .addComponent(txtWasteSearch, 30, 30, 30)
                    .addComponent(btnWasteSearch, 30, 30, 30)
                    .addComponent(btnWasteClear, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlWasteFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWasteSort, 30, 30, 30)
                    .addComponent(cmbWasteSort, 30, 30, 30))
                .addGap(12, 12, 12))
        );

        pnlWaste.add(pnlWasteFilters, java.awt.BorderLayout.PAGE_START);

        btnWasteDetails.setText("View details");
        btnWasteDetails.setEnabled(false);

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
