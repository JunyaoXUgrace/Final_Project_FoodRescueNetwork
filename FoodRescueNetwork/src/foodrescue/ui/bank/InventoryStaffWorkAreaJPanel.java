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
        scrDeliveries = new javax.swing.JScrollPane();
        tblDeliveries = new javax.swing.JTable();
        pnlBatches = new javax.swing.JPanel();
        pnlBatchActions = new javax.swing.JPanel();
        btnRecordWaste = new javax.swing.JButton();
        scrBatches = new javax.swing.JScrollPane();
        tblBatches = new javax.swing.JTable();
        pnlRequests = new javax.swing.JPanel();
        scrRequests = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        pnlDecisionActions = new javax.swing.JPanel();
        btnApprove = new javax.swing.JButton();
        filler1 = new javax.swing.Box.Filler(new java.awt.Dimension(10, 0), new java.awt.Dimension(10, 0), new java.awt.Dimension(10, 32767));
        btnReject = new javax.swing.JButton();
        pnlWaste = new javax.swing.JPanel();
        scrWaste = new javax.swing.JScrollPane();
        tblWaste = new javax.swing.JTable();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 0));
        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 70));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 18));

        btnDeliveries.setText("Deliveries");
        btnDeliveries.setPreferredSize(new java.awt.Dimension(150, 30));
        btnDeliveries.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveriesActionPerformed(evt);
            }
        });
        pnlMenu.add(btnDeliveries);

        btnBatches.setText("Inventory batches");
        btnBatches.setPreferredSize(new java.awt.Dimension(150, 30));
        btnBatches.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesActionPerformed(evt);
            }
        });
        pnlMenu.add(btnBatches);

        btnRequests.setText("Requests");
        btnRequests.setPreferredSize(new java.awt.Dimension(150, 30));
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
        btnRefresh.setPreferredSize(new java.awt.Dimension(100, 30));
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

        pnlReceiptActions.setPreferredSize(new java.awt.Dimension(836, 48));
        pnlReceiptActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 0, 15));

        btnConfirm.setText("Confirm receipt");
        btnConfirm.setPreferredSize(new java.awt.Dimension(140, 30));
        btnConfirm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmActionPerformed(evt);
            }
        });
        pnlReceiptActions.add(btnConfirm);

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

        pnlCards.add(pnlDeliveries, "deliveries");

        pnlBatches.setLayout(new java.awt.BorderLayout());

        pnlBatchActions.setPreferredSize(new java.awt.Dimension(836, 60));
        pnlBatchActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 0, 20));

        btnRecordWaste.setText("Record expired waste");
        btnRecordWaste.setPreferredSize(new java.awt.Dimension(180, 30));
        btnRecordWaste.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecordWasteActionPerformed(evt);
            }
        });
        pnlBatchActions.add(btnRecordWaste);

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

        pnlDecisionActions.setPreferredSize(new java.awt.Dimension(830, 60));
        pnlDecisionActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 0, 20));

        btnApprove.setText("Approve");
        btnApprove.setPreferredSize(new java.awt.Dimension(120, 30));
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });
        pnlDecisionActions.add(btnApprove);
        pnlDecisionActions.add(filler1);

        btnReject.setText("Reject / Release");
        btnReject.setPreferredSize(new java.awt.Dimension(150, 30));
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });
        pnlDecisionActions.add(btnReject);

        pnlRequests.add(pnlDecisionActions, java.awt.BorderLayout.PAGE_END);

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
    private javax.swing.JButton btnConfirm;
    private javax.swing.JButton btnDeliveries;
    private javax.swing.JButton btnRecordWaste;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnReject;
    private javax.swing.JButton btnRequests;
    private javax.swing.JButton btnWaste;
    private javax.swing.Box.Filler filler1;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlBatchActions;
    private javax.swing.JPanel pnlBatches;
    private javax.swing.JPanel pnlCards;
    private javax.swing.JPanel pnlDecisionActions;
    private javax.swing.JPanel pnlDeliveries;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlReceiptActions;
    private javax.swing.JPanel pnlRequests;
    private javax.swing.JPanel pnlWaste;
    private javax.swing.JScrollPane scrBatches;
    private javax.swing.JScrollPane scrDeliveries;
    private javax.swing.JScrollPane scrRequests;
    private javax.swing.JScrollPane scrWaste;
    private javax.swing.JTable tblBatches;
    private javax.swing.JTable tblDeliveries;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTable tblWaste;
    // End of variables declaration//GEN-END:variables

}
