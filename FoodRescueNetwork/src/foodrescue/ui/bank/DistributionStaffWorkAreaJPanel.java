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
import java.math.BigDecimal;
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

// [Junyao Xu] Community Distribution requests food for a program and confirms its handoff.
public final class DistributionStaffWorkAreaJPanel extends javax.swing.JPanel
        implements ListSelectionListener {

    private final UserAccount account;
    private FoodBankService service;
    private SafetyService safety;

    private List<InventoryBatch> batches = new ArrayList<>();
    private List<DistributionRequest> requests = new ArrayList<>();

    public DistributionStaffWorkAreaJPanel() {
        this(null, null);
    }

    public DistributionStaffWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.account = account;

        if (system != null && account != null) {
            service = new FoodBankService(system);
            safety = new SafetyService(system);
        }

        initComponents();

        configureTable(tblBatches, 3, 4);
        configureTable(tblRequests, 4, 7);
        tblBatches.getSelectionModel().addListSelectionListener(this);
        tblRequests.getSelectionModel().addListSelectionListener(this);

        showCard("batches");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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
        scrBatches = new javax.swing.JScrollPane();
        tblBatches = new javax.swing.JTable();
        pnlRequests = new javax.swing.JPanel();
        scrRequests = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        pnlDistributionActions = new javax.swing.JPanel();
        btnConfirmDistribution = new javax.swing.JButton();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 0));
        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 70));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 8, 18));

        btnBatches.setText("Available batches");
        btnBatches.setPreferredSize(new java.awt.Dimension(150, 30));
        btnBatches.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBatchesActionPerformed(evt);
            }
        });
        pnlMenu.add(btnBatches);

        btnRequests.setText("Distribution requests");
        btnRequests.setPreferredSize(new java.awt.Dimension(180, 30));
        btnRequests.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestsActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRequests);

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
        lblStatus.setText("Available batches: 0          Distribution requests: 0");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        lblStatus.setPreferredSize(new java.awt.Dimension(836, 36));
        add(lblStatus, java.awt.BorderLayout.PAGE_END);

        pnlCards.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        pnlCards.setLayout(new java.awt.CardLayout());

        pnlBatches.setLayout(new java.awt.BorderLayout());

        pnlSubmitActions.setPreferredSize(new java.awt.Dimension(836, 60));
        pnlSubmitActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 0, 20));

        lblProgram.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        lblProgram.setText("Program");
        pnlSubmitActions.add(lblProgram);
        pnlSubmitActions.add(filler2);

        txtProgram.setPreferredSize(new java.awt.Dimension(200, 30));
        pnlSubmitActions.add(txtProgram);
        pnlSubmitActions.add(filler3);

        lblPounds.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        lblPounds.setText("Pounds");
        pnlSubmitActions.add(lblPounds);
        pnlSubmitActions.add(filler4);

        txtPounds.setPreferredSize(new java.awt.Dimension(90, 30));
        pnlSubmitActions.add(txtPounds);
        pnlSubmitActions.add(filler5);

        btnSubmitRequest.setText("Submit request");
        btnSubmitRequest.setPreferredSize(new java.awt.Dimension(120, 30));
        btnSubmitRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitRequestActionPerformed(evt);
            }
        });
        pnlSubmitActions.add(btnSubmitRequest);

        pnlBatches.add(pnlSubmitActions, java.awt.BorderLayout.PAGE_END);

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

        pnlCards.add(pnlBatches, "batches");

        pnlRequests.setLayout(new java.awt.BorderLayout());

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

        pnlDistributionActions.setPreferredSize(new java.awt.Dimension(830, 60));
        pnlDistributionActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 0, 20));

        btnConfirmDistribution.setText("Confirm distribution");
        btnConfirmDistribution.setPreferredSize(new java.awt.Dimension(180, 30));
        btnConfirmDistribution.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmDistributionActionPerformed(evt);
            }
        });
        pnlDistributionActions.add(btnConfirmDistribution);

        pnlRequests.add(pnlDistributionActions, java.awt.BorderLayout.PAGE_END);

        pnlCards.add(pnlRequests, "requests");

        add(pnlCards, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void configureTable(JTable table, int poundsColumn, int timeColumn) {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
        sorter.setComparator(poundsColumn, Comparator.naturalOrder());
        sorter.setComparator(timeColumn, Comparator.naturalOrder());

        DefaultTableCellRenderer timeDisplay = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : BostonTime.formatQueueTime((Instant) value));
            }
        };
        table.getColumnModel().getColumn(timeColumn).setCellRenderer(timeDisplay);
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
        DefaultTableModel stockRows = clearTable(tblBatches);
        DefaultTableModel requestRows = clearTable(tblRequests);

        if (service == null) {
            lblStatus.setText("Sign in as Distribution Staff to view records.");
            updateButtons();
            return;
        }

        try {
            batches = service.getDistributableBatches(account);
            requests = service.getDistributionRequests(account);

            for (InventoryBatch batch : batches) {
                FoodListing food = batch.getListing();
                stockRows.addRow(new Object[]{
                    batch.getId(),
                    food.getName(),
                    food.getCategory(),
                    batch.getAvailableLbs(),
                    batch.getExpiresAt()
                });
            }

            for (DistributionRequest request : requests) {
                InventoryBatch batch = request.getBatch();
                requestRows.addRow(new Object[]{
                    request.getId(),
                    request.getProgramName(),
                    batch.getId(),
                    batch.getListing().getName(),
                    request.getQuantityLbs(),
                    request.getStatus().toString(),
                    request.getDecisionNote(),
                    request.getUpdatedAt()
                });
            }

            lblStatus.setText("Available batches: " + batches.size()
                    + "          Distribution requests: " + requests.size());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            clearTable(tblBatches);
            clearTable(tblRequests);
            lblStatus.setText("Could not load distribution records: " + ex.getMessage());
        }

        updateButtons();
    }

    // [Junyao Xu] Match the selected row to its original record after sorting.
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
        btnSubmitRequest.setEnabled(selectedRow(tblBatches) >= 0);

        int row = selectedRow(tblRequests);
        boolean canComplete = false;

        if (row >= 0) {
            DistributionRequest request = requests.get(row);
            FoodListing food = request.getBatch().getListing();

            canComplete = request.getStatus() == RequestStatus.APPROVED
                    && safety.isUsable(account.getEnterprise().getNetwork(), food, Instant.now());
        }

        btnConfirmDistribution.setEnabled(canComplete);
    }

    private void submitRequest() {
        int row = selectedRow(tblBatches);
        if (row < 0) {
            return;
        }

        String program = txtProgram.getText().trim();
        String amount = txtPounds.getText().trim();

        if (program.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a program name.");
            txtProgram.requestFocusInWindow();
            return;
        }

        if (!amount.matches("[0-9]*\\.?[0-9]+")) {
            JOptionPane.showMessageDialog(this, "Enter the quantity in pounds, for example 2.5.");
            txtPounds.requestFocusInWindow();
            return;
        }

        try {
            BigDecimal pounds = new BigDecimal(amount);
            DistributionRequest request = service.requestDistribution(
                    account, batches.get(row), program, pounds);

            txtProgram.setText("");
            txtPounds.setText("");
            showCard("requests");

            JOptionPane.showMessageDialog(this,
                    "Request " + request.getId() + " was sent to Food Intake.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    // [Junyao Xu] The approved request already has its pounds reserved for this program.
    private void completeDistribution() {
        int row = selectedRow(tblRequests);
        if (row < 0) {
            return;
        }

        DistributionRequest request = requests.get(row);

        try {
            service.deduct(account, request);
            refreshPage();

            JOptionPane.showMessageDialog(this, "Distributed " + request.getQuantityLbs()
                    + " lb to " + request.getProgramName() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        refreshPage();
        JOptionPane.showMessageDialog(this, message, "Distribution Staff",
                JOptionPane.ERROR_MESSAGE);
    }
    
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatches;
    private javax.swing.JButton btnConfirmDistribution;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequests;
    private javax.swing.JButton btnSubmitRequest;
    private javax.swing.Box.Filler filler2;
    private javax.swing.Box.Filler filler3;
    private javax.swing.Box.Filler filler4;
    private javax.swing.Box.Filler filler5;
    private javax.swing.JLabel lblPounds;
    private javax.swing.JLabel lblProgram;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlBatches;
    private javax.swing.JPanel pnlCards;
    private javax.swing.JPanel pnlDistributionActions;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlRequests;
    private javax.swing.JPanel pnlSubmitActions;
    private javax.swing.JScrollPane scrBatches;
    private javax.swing.JScrollPane scrRequests;
    private javax.swing.JTable tblBatches;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTextField txtPounds;
    private javax.swing.JTextField txtProgram;
    // End of variables declaration//GEN-END:variables

}
