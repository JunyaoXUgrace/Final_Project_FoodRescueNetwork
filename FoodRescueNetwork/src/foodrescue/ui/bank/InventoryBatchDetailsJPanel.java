package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.PickupRequest;
import foodrescue.service.FoodBankService;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.function.Consumer;
import javax.swing.JOptionPane;

public final class InventoryBatchDetailsJPanel extends javax.swing.JPanel {

    private FoodBankService bank;
    private UserAccount account;
    private InventoryBatch batch;
    private Runnable onBack;
    private Consumer<String> onResult;

    public InventoryBatchDetailsJPanel() {
        initComponents();
    }

    public InventoryBatchDetailsJPanel(EcoSystem system, UserAccount account, InventoryBatch batch,
            Runnable onBack, Consumer<String> onResult) {
        this();
        this.bank = new FoodBankService(system);
        this.account = account;
        this.batch = batch;
        this.onBack = onBack;
        this.onResult = onResult;

        boolean inventory = account.getRole().getType() == RoleType.INVENTORY_STAFF;
        if (!(inventory ? bank.getInventoryBatches(account) : bank.getDistributableBatches(account)).contains(batch)) {
            throw new IllegalStateException("This batch is no longer in your list.");
        }

        FoodListing food = batch.getListing();
        PickupRequest pickup = batch.getSourcePickup();
        boolean expired = food.isExpiredAt(Instant.now());
        boolean blocked = food.isBlocked() || new SafetyService(system)
                .isCategoryProhibited(account.getEnterprise().getNetwork(), food.getCategory());

        lblRole.setText(account.getRole().getName());
        lblRecordHeading.setText(food.getName() + " (" + batch.getId() + ")");
        txtBatchId.setText(batch.getId());
        txtFood.setText(food.getName());
        txtCategory.setText(food.getCategory());
        txtReceived.setText(batch.getReceivedLbs().toPlainString());
        txtRemaining.setText(batch.getRemainingLbs().toPlainString());
        txtReserved.setText(batch.getReservedLbs().toPlainString());
        txtAvailable.setText(batch.getAvailableLbs().toPlainString());
        txtSafety.setText(blocked ? "Blocked" : "Clear");
        txtExpiration.setText(expired ? "Expired" : "Not expired");
        txtExpires.setText(BostonTime.formatQueueTime(batch.getExpiresAt()));
        txtPickupId.setText(pickup == null ? "N/A" : pickup.getId());

        // [Junyao] The pickup gets updated when staff confirm receipt.
        txtReceivedDate.setText(pickup != null && pickup.isReceiptConfirmed()
                ? BostonTime.formatQueueTime(pickup.getUpdatedAt()) : "N/A");

        // [Junyao] Each role gets its own set of buttons for the same batch.
        ((CardLayout) pnlActions.getLayout()).show(pnlActions, inventory ? "inventory" : "distribution");
        boolean canDiscard = inventory && expired && batch.getWasteRecord() == null
                && batch.getRemainingLbs().signum() > 0 && batch.getReservedLbs().signum() == 0;
        txtWasteReason.setEditable(canDiscard);
        btnRecordWaste.setEnabled(canDiscard);
        btnSubmitRequest.setEnabled(!inventory);
        lblValidation.setText("Available to request: " + txtAvailable.getText() + " lb");
        btnBack.setEnabled(true);
    }

    private void goBack() {
        if (onBack != null) {
            onBack.run();
        }
    }

    private void finish(String status, String next) {
        JOptionPane.showMessageDialog(this, status + "\n" + next, account.getRole().getName(),
                JOptionPane.INFORMATION_MESSAGE);
        goBack();
        if (onResult != null) {
            onResult.accept(status);
        }
    }

    private void recordWaste() {
        if (!btnRecordWaste.isEnabled()) {
            return;
        }

        String reason = txtWasteReason.getText().strip();
        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a waste reason.", "Inventory Staff",
                    JOptionPane.WARNING_MESSAGE);
            txtWasteReason.requestFocusInWindow();
            return;
        }

        // [Junyao] Show the pounds and the reason before staff confirm the discard.
        String food = batch.getListing().getName();
        String prompt = food + " (" + batch.getId() + ")\nDiscard the remaining "
                + batch.getRemainingLbs().toPlainString() + " lb?\nReason: " + reason;
        if (JOptionPane.showConfirmDialog(this, prompt, "Record Expired Waste",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            var waste = bank.recordWaste(account, batch, reason);
            btnRecordWaste.setEnabled(false);
            finish(food + " (" + waste.getId() + "): Recorded " + waste.getQuantityLbs().toPlainString()
                    + " lb as expired waste.", "Open Waste history to view the record.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Inventory Staff", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void submitRequest() {
        if (!btnSubmitRequest.isEnabled()) {
            return;
        }

        String program = txtProgram.getText().strip();
        if (program.isEmpty()) {
            lblValidation.setText("Enter a program name.");
            txtProgram.requestFocusInWindow();
            return;
        }

        try {
            BigDecimal pounds = new BigDecimal(txtPounds.getText().strip());
            if (pounds.signum() <= 0) {
                throw new IllegalArgumentException("Pounds must be greater than zero.");
            }
            var request = bank.requestDistribution(account, batch, program, pounds);
            btnSubmitRequest.setEnabled(false);
            finish(batch.getListing().getName() + " (" + request.getId() + "): Requested "
                    + pounds.toPlainString() + " lb for " + program + ".", "Awaiting Inventory Staff approval.");
        } catch (NumberFormatException ex) {
            lblValidation.setText("Enter a number for pounds, such as 2.5.");
            txtPounds.requestFocusInWindow();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            lblValidation.setText(ex.getMessage());
            lblValidation.setToolTipText(ex.getMessage());
        }
    }


    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        btnBack = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        scrRecord = new javax.swing.JScrollPane();
        pnlRecord = new javax.swing.JPanel();
        lblRecordHeading = new javax.swing.JLabel();
        lblBatchId = new javax.swing.JLabel();
        txtBatchId = new javax.swing.JTextField();
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblReceived = new javax.swing.JLabel();
        txtReceived = new javax.swing.JTextField();
        lblRemaining = new javax.swing.JLabel();
        txtRemaining = new javax.swing.JTextField();
        lblReserved = new javax.swing.JLabel();
        txtReserved = new javax.swing.JTextField();
        lblAvailable = new javax.swing.JLabel();
        txtAvailable = new javax.swing.JTextField();
        lblSafety = new javax.swing.JLabel();
        txtSafety = new javax.swing.JTextField();
        lblExpiration = new javax.swing.JLabel();
        txtExpiration = new javax.swing.JTextField();
        lblExpires = new javax.swing.JLabel();
        txtExpires = new javax.swing.JTextField();
        lblPickupId = new javax.swing.JLabel();
        txtPickupId = new javax.swing.JTextField();
        lblCategory = new javax.swing.JLabel();
        txtCategory = new javax.swing.JTextField();
        lblReceivedDate = new javax.swing.JLabel();
        txtReceivedDate = new javax.swing.JTextField();
        pnlFooter = new javax.swing.JPanel();
        sepActions = new javax.swing.JSeparator();
        pnlActions = new javax.swing.JPanel();
        pnlInventoryActions = new javax.swing.JPanel();
        lblWasteReason = new javax.swing.JLabel();
        scrWasteReason = new javax.swing.JScrollPane();
        txtWasteReason = new javax.swing.JTextArea();
        btnRecordWaste = new javax.swing.JButton();
        pnlDistributionActions = new javax.swing.JPanel();
        lblProgram = new javax.swing.JLabel();
        scrProgram = new javax.swing.JScrollPane();
        txtProgram = new javax.swing.JTextArea();
        lblPounds = new javax.swing.JLabel();
        txtPounds = new javax.swing.JTextField();
        lblValidation = new javax.swing.JLabel();
        btnSubmitRequest = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        setLayout(new java.awt.BorderLayout());

        btnBack.setText("Back");
        btnBack.setEnabled(false);
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        lblTitle.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblTitle.setText("Inventory Batch Details");

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(btnBack)
                .addGap(12, 12, 12)
                .addComponent(lblTitle)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblRole))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitle)
                    .addComponent(lblRole))
                .addGap(13, 13, 13))
        );

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        scrRecord.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        lblRecordHeading.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N

        lblBatchId.setLabelFor(txtBatchId);
        lblBatchId.setText("Batch ID");

        txtBatchId.setEditable(false);

        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setEditable(false);

        lblReceived.setLabelFor(txtReceived);
        lblReceived.setText("Received (lb)");

        txtReceived.setEditable(false);

        lblRemaining.setLabelFor(txtRemaining);
        lblRemaining.setText("Remaining (lb)");

        txtRemaining.setEditable(false);

        lblReserved.setLabelFor(txtReserved);
        lblReserved.setText("Reserved (lb)");

        txtReserved.setEditable(false);

        lblAvailable.setLabelFor(txtAvailable);
        lblAvailable.setText("Available (lb)");

        txtAvailable.setEditable(false);

        lblSafety.setLabelFor(txtSafety);
        lblSafety.setText("Safety");

        txtSafety.setEditable(false);

        lblExpiration.setLabelFor(txtExpiration);
        lblExpiration.setText("Expiration");

        txtExpiration.setEditable(false);

        lblExpires.setLabelFor(txtExpires);
        lblExpires.setText("Expires");

        txtExpires.setEditable(false);

        lblPickupId.setLabelFor(txtPickupId);
        lblPickupId.setText("Pickup ID");

        txtPickupId.setEditable(false);

        lblCategory.setLabelFor(txtCategory);
        lblCategory.setText("Category");

        txtCategory.setEditable(false);

        lblReceivedDate.setLabelFor(txtReceivedDate);
        lblReceivedDate.setText("Received date");

        txtReceivedDate.setEditable(false);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchId)
                    .addComponent(lblReceived)
                    .addComponent(lblReserved)
                    .addComponent(lblSafety)
                    .addComponent(lblExpires)
                    .addComponent(lblCategory))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBatchId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtReceived, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtReserved, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtSafety, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtExpires, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtCategory, 42, 76, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFood)
                    .addComponent(lblRemaining)
                    .addComponent(lblAvailable)
                    .addComponent(lblExpiration)
                    .addComponent(lblPickupId)
                    .addComponent(lblReceivedDate))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFood, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtRemaining, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtAvailable, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtExpiration, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtPickupId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtReceivedDate, 42, 76, Short.MAX_VALUE)))
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblBatchId)
                    .addComponent(txtBatchId, 26, 26, 26)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblReceived)
                    .addComponent(txtReceived, 26, 26, 26)
                    .addComponent(lblRemaining)
                    .addComponent(txtRemaining, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblReserved)
                    .addComponent(txtReserved, 26, 26, 26)
                    .addComponent(lblAvailable)
                    .addComponent(txtAvailable, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblSafety)
                    .addComponent(txtSafety, 26, 26, 26)
                    .addComponent(lblExpiration)
                    .addComponent(txtExpiration, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblExpires)
                    .addComponent(txtExpires, 26, 26, 26)
                    .addComponent(lblPickupId)
                    .addComponent(txtPickupId, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCategory)
                    .addComponent(txtCategory, 26, 26, 26)
                    .addComponent(lblReceivedDate)
                    .addComponent(txtReceivedDate, 26, 26, 26))
                .addGap(5, 114, Short.MAX_VALUE))
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);

        pnlActions.setLayout(new java.awt.CardLayout());

        lblWasteReason.setLabelFor(txtWasteReason);
        lblWasteReason.setText("Waste reason");

        scrWasteReason.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtWasteReason.setRows(2);
        txtWasteReason.setLineWrap(true);
        txtWasteReason.setWrapStyleWord(true);
        scrWasteReason.setViewportView(txtWasteReason);

        btnRecordWaste.setText("Record expired waste");
        btnRecordWaste.setEnabled(false);
        btnRecordWaste.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRecordWasteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlInventoryActionsLayout = new javax.swing.GroupLayout(pnlInventoryActions);
        pnlInventoryActions.setLayout(pnlInventoryActionsLayout);
        pnlInventoryActionsLayout.setHorizontalGroup(
            pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addComponent(lblWasteReason)
                .addGap(8, 8, 8)
                .addComponent(scrWasteReason, 50, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addComponent(btnRecordWaste)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlInventoryActionsLayout.setVerticalGroup(
            pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addGroup(pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWasteReason)
                    .addComponent(scrWasteReason, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addComponent(btnRecordWaste, 30, 30, 30)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlInventoryActions, "inventory");

        lblProgram.setLabelFor(txtProgram);
        lblProgram.setText("Program name");

        scrProgram.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtProgram.setRows(2);
        txtProgram.setLineWrap(true);
        txtProgram.setWrapStyleWord(true);
        scrProgram.setViewportView(txtProgram);

        lblPounds.setLabelFor(txtPounds);
        lblPounds.setText("Pounds");

        btnSubmitRequest.setText("Submit request");
        btnSubmitRequest.setEnabled(false);
        btnSubmitRequest.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitRequestActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDistributionActionsLayout = new javax.swing.GroupLayout(pnlDistributionActions);
        pnlDistributionActions.setLayout(pnlDistributionActionsLayout);
        pnlDistributionActionsLayout.setHorizontalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblProgram)
                    .addComponent(lblPounds))
                .addGap(8, 8, 8)
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrProgram, 50, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPounds, 50, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
            .addComponent(lblValidation, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addComponent(btnSubmitRequest)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlDistributionActionsLayout.setVerticalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblProgram)
                    .addComponent(scrProgram, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPounds)
                    .addComponent(txtPounds, 28, 28, 28))
                .addGap(3, 3, 3)
                .addComponent(lblValidation, 16, 16, 16)
                .addGap(7, 7, 7)
                .addComponent(btnSubmitRequest, 30, 30, 30)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlDistributionActions, "distribution");

        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sepActions, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlActions, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFooterLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(sepActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        add(pnlFooter, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        goBack();
        
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnRecordWasteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRecordWasteActionPerformed
        // TODO add your handling code here:
        recordWaste();
        
    }//GEN-LAST:event_btnRecordWasteActionPerformed

    private void btnSubmitRequestActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitRequestActionPerformed
        // TODO add your handling code here:
        submitRequest();
        
    }//GEN-LAST:event_btnSubmitRequestActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRecordWaste;
    private javax.swing.JButton btnSubmitRequest;
    private javax.swing.JLabel lblAvailable;
    private javax.swing.JLabel lblBatchId;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblExpiration;
    private javax.swing.JLabel lblExpires;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblPickupId;
    private javax.swing.JLabel lblPounds;
    private javax.swing.JLabel lblProgram;
    private javax.swing.JLabel lblReceived;
    private javax.swing.JLabel lblReceivedDate;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRemaining;
    private javax.swing.JLabel lblReserved;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSafety;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblValidation;
    private javax.swing.JLabel lblWasteReason;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlDistributionActions;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInventoryActions;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrProgram;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JScrollPane scrWasteReason;
    private javax.swing.JSeparator sepActions;
    private javax.swing.JTextField txtAvailable;
    private javax.swing.JTextField txtBatchId;
    private javax.swing.JTextField txtCategory;
    private javax.swing.JTextField txtExpiration;
    private javax.swing.JTextField txtExpires;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextField txtPickupId;
    private javax.swing.JTextField txtPounds;
    private javax.swing.JTextArea txtProgram;
    private javax.swing.JTextField txtReceived;
    private javax.swing.JTextField txtReceivedDate;
    private javax.swing.JTextField txtRemaining;
    private javax.swing.JTextField txtReserved;
    private javax.swing.JTextField txtSafety;
    private javax.swing.JTextArea txtWasteReason;
    // End of variables declaration//GEN-END:variables
}
