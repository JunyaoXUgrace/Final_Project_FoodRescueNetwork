package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.time.Instant;
import java.util.function.Consumer;
import javax.swing.JOptionPane;

public final class DistributionRequestDetailsJPanel extends javax.swing.JPanel {

    private FoodBankService bank;
    private SafetyService safety;
    private UserAccount account;
    private DistributionRequest request;
    private Runnable back;
    private Consumer<String> onResult;

    public DistributionRequestDetailsJPanel() {
        initComponents();
    }

    public DistributionRequestDetailsJPanel(EcoSystem system, UserAccount account,
            DistributionRequest request, Runnable back, Consumer<String> onResult) {
        this();
        bank = new FoodBankService(system);
        safety = new SafetyService(system);
        if (!bank.getDistributionRequests(account).contains(request)) {
            throw new IllegalArgumentException("This request is outside your work area.");
        }
        this.account = account;
        this.request = request;
        this.back = back;
        this.onResult = onResult;
        showRequest();
        btnBack.setEnabled(true);
    }

    private void showRequest() {
        InventoryBatch batch = request.getBatch();
        String food = batch.getListing().getName();
        lblRole.setText(account.getRole().getName());
        lblRecordHeading.setText(food + " (" + request.getId() + ")");
        txtFood.setText(food);
        txtRequestId.setText(request.getId());
        txtBatchId.setText(batch.getId());
        txtStatus.setText(request.getStatus().toString());
        txtRequested.setText(request.getQuantityLbs().toPlainString());
        txtCurrentAvailable.setText(batch.getAvailableLbs().toPlainString());
        txtCreated.setText(BostonTime.formatQueueTime(request.getCreatedAt()));
        txtUpdated.setText(BostonTime.formatQueueTime(request.getUpdatedAt()));

        // [Junyao] Start long program names and notes at the first line.
        txtProgram.setText(request.getProgramName());
        txtProgram.setCaretPosition(0);
        String note = request.getDecisionNote();
        txtCurrentDecisionNote.setText(note == null || note.isBlank() ? "No decision yet" : note);
        txtCurrentDecisionNote.setCaretPosition(0);

        boolean inventory = account.getRole().getType() == RoleType.INVENTORY_STAFF;
        boolean pending = request.getStatus() == RequestStatus.PENDING;
        boolean approved = request.getStatus() == RequestStatus.APPROVED;
        Instant now = Instant.now();
        boolean usable = safety.isUsable(account.getEnterprise().getNetwork(), batch.getListing(), now);
        txtSafety.setText(batch.getListing().isExpiredAt(now) ? "Expired" : usable ? "Clear" : "Blocked");
        ((CardLayout) pnlActions.getLayout()).show(pnlActions, inventory ? "inventory" : "distribution");

        // [Junyao] Rejecting an approved request releases the pounds we reserved.
        txtNewDecisionNote.setEditable(inventory && (pending || approved));
        btnReject.setEnabled(inventory && (pending || approved));
        btnApprove.setEnabled(inventory && pending && usable
                && request.getQuantityLbs().compareTo(batch.getAvailableLbs()) <= 0);
        btnConfirmDistribution.setEnabled(!inventory && approved && usable);
    }

    private void decide(boolean approve) {
        if (!(approve ? btnApprove : btnReject).isEnabled()) {
            return;
        }

        String note = txtNewDecisionNote.getText().trim();
        if (note.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a decision note.", "Inventory Staff",
                    JOptionPane.WARNING_MESSAGE);
            txtNewDecisionNote.requestFocusInWindow();
            return;
        }

        RequestStatus previous = request.getStatus();
        boolean release = !approve && previous == RequestStatus.APPROVED;
        String lbs = request.getQuantityLbs().toPlainString() + " lb";
        String action = approve ? "Approve" : "Reject";
        String question = lblRecordHeading.getText() + "\n" + action + " " + lbs + " for "
                + request.getProgramName() + "?"
                + (release ? "\nThis releases " + lbs + " of reserved inventory." : "");
        if (JOptionPane.showConfirmDialog(this, question, action + " Distribution Request",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            if (request.getStatus() != previous) {
                throw new IllegalStateException("The request status has changed. Review it again.");
            }
            if (approve) {
                bank.reserve(account, request, note);
            } else {
                bank.release(account, request, note);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(ex.getMessage());
            return;
        }

        finish(approve ? "Approved. " + lbs + " reserved for " + request.getProgramName()
                + ". Awaiting confirmation from Distribution Staff."
                : release ? "Rejected. " + lbs + " released." : "Rejected.");
    }

    private void confirmDistribution() {
        if (!btnConfirmDistribution.isEnabled()) {
            return;
        }

        try {
            bank.deduct(account, request);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(ex.getMessage());
            return;
        }
        finish("Distribution completed. " + request.getQuantityLbs().toPlainString()
                + " lb distributed to " + request.getProgramName() + ".");
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, account.getRole().getName(), JOptionPane.ERROR_MESSAGE);
        goBack();
    }

    private void finish(String message) {
        String status = lblRecordHeading.getText() + ": " + message;
        showRequest();
        JOptionPane.showMessageDialog(this, status, account.getRole().getName(),
                JOptionPane.INFORMATION_MESSAGE);
        goBack();
        if (onResult != null) {
            onResult.accept(status);
        }
    }

    private void goBack() {
        if (back != null) {
            back.run();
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
        lblRequestId = new javax.swing.JLabel();
        txtRequestId = new javax.swing.JTextField();
        lblBatchId = new javax.swing.JLabel();
        txtBatchId = new javax.swing.JTextField();
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        txtStatus = new javax.swing.JTextField();
        lblRequested = new javax.swing.JLabel();
        txtRequested = new javax.swing.JTextField();
        lblCreated = new javax.swing.JLabel();
        txtCreated = new javax.swing.JTextField();
        lblUpdated = new javax.swing.JLabel();
        txtUpdated = new javax.swing.JTextField();
        lblProgram = new javax.swing.JLabel();
        scrProgram = new javax.swing.JScrollPane();
        txtProgram = new javax.swing.JTextArea();
        lblCurrentDecisionNote = new javax.swing.JLabel();
        scrCurrentDecisionNote = new javax.swing.JScrollPane();
        txtCurrentDecisionNote = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        sepActions = new javax.swing.JSeparator();
        pnlActions = new javax.swing.JPanel();
        pnlInventoryActions = new javax.swing.JPanel();
        lblCurrentAvailable = new javax.swing.JLabel();
        txtCurrentAvailable = new javax.swing.JTextField();
        lblNewDecisionNote = new javax.swing.JLabel();
        scrNewDecisionNote = new javax.swing.JScrollPane();
        txtNewDecisionNote = new javax.swing.JTextArea();
        btnApprove = new javax.swing.JButton();
        btnReject = new javax.swing.JButton();
        pnlDistributionActions = new javax.swing.JPanel();
        lblSafety = new javax.swing.JLabel();
        txtSafety = new javax.swing.JTextField();
        btnConfirmDistribution = new javax.swing.JButton();
        pnlReadOnly = new javax.swing.JPanel();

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
        lblTitle.setText("Distribution Request Details");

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

        lblRequestId.setLabelFor(txtRequestId);
        lblRequestId.setText("Request ID");

        txtRequestId.setEditable(false);

        lblBatchId.setLabelFor(txtBatchId);
        lblBatchId.setText("Batch ID");

        txtBatchId.setEditable(false);

        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setEditable(false);

        lblStatus.setLabelFor(txtStatus);
        lblStatus.setText("Status");

        txtStatus.setEditable(false);

        lblRequested.setLabelFor(txtRequested);
        lblRequested.setText("Requested (lb)");

        txtRequested.setEditable(false);

        lblCreated.setLabelFor(txtCreated);
        lblCreated.setText("Created date");

        txtCreated.setEditable(false);

        lblUpdated.setLabelFor(txtUpdated);
        lblUpdated.setText("Last updated");

        txtUpdated.setEditable(false);

        lblProgram.setLabelFor(txtProgram);
        lblProgram.setText("Program");

        scrProgram.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtProgram.setEditable(false);
        txtProgram.setRows(2);
        txtProgram.setLineWrap(true);
        txtProgram.setWrapStyleWord(true);
        scrProgram.setViewportView(txtProgram);

        lblCurrentDecisionNote.setLabelFor(txtCurrentDecisionNote);
        lblCurrentDecisionNote.setText("Current decision note");

        scrCurrentDecisionNote.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtCurrentDecisionNote.setEditable(false);
        txtCurrentDecisionNote.setRows(3);
        txtCurrentDecisionNote.setLineWrap(true);
        txtCurrentDecisionNote.setWrapStyleWord(true);
        scrCurrentDecisionNote.setViewportView(txtCurrentDecisionNote);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRequestId)
                    .addComponent(lblFood)
                    .addComponent(lblRequested)
                    .addComponent(lblUpdated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtRequestId, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtFood, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtRequested, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtUpdated, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchId)
                    .addComponent(lblStatus)
                    .addComponent(lblCreated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBatchId, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtStatus, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCreated, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
            .addComponent(lblProgram)
            .addComponent(scrProgram, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblCurrentDecisionNote)
            .addComponent(scrCurrentDecisionNote, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblRequestId)
                    .addComponent(txtRequestId, 26, 26, 26)
                    .addComponent(lblBatchId)
                    .addComponent(txtBatchId, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26)
                    .addComponent(lblStatus)
                    .addComponent(txtStatus, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblRequested)
                    .addComponent(txtRequested, 26, 26, 26)
                    .addComponent(lblCreated)
                    .addComponent(txtCreated, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblUpdated)
                    .addComponent(txtUpdated, 26, 26, 26))
                .addGap(10, 10, 10)
                .addComponent(lblProgram)
                .addGap(4, 4, 4)
                .addComponent(scrProgram, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblCurrentDecisionNote)
                .addGap(4, 4, 4)
                .addComponent(scrCurrentDecisionNote, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);

        pnlActions.setLayout(new java.awt.CardLayout());

        lblCurrentAvailable.setLabelFor(txtCurrentAvailable);
        lblCurrentAvailable.setText("Current available (lb)");

        txtCurrentAvailable.setEditable(false);

        lblNewDecisionNote.setLabelFor(txtNewDecisionNote);
        lblNewDecisionNote.setText("New decision note");

        scrNewDecisionNote.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtNewDecisionNote.setRows(2);
        txtNewDecisionNote.setLineWrap(true);
        txtNewDecisionNote.setWrapStyleWord(true);
        scrNewDecisionNote.setViewportView(txtNewDecisionNote);

        btnApprove.setText("Approve");
        btnApprove.setEnabled(false);
        btnApprove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnApproveActionPerformed(evt);
            }
        });

        btnReject.setText("Reject / Release");
        btnReject.setEnabled(false);
        btnReject.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRejectActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlInventoryActionsLayout = new javax.swing.GroupLayout(pnlInventoryActions);
        pnlInventoryActions.setLayout(pnlInventoryActionsLayout);
        pnlInventoryActionsLayout.setHorizontalGroup(
            pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addGroup(pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblCurrentAvailable)
                    .addComponent(lblNewDecisionNote))
                .addGap(8, 8, 8)
                .addGroup(pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtCurrentAvailable, 50, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrNewDecisionNote, 50, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addComponent(btnApprove)
                .addGap(8, 8, 8)
                .addComponent(btnReject)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlInventoryActionsLayout.setVerticalGroup(
            pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addGroup(pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCurrentAvailable)
                    .addComponent(txtCurrentAvailable, 28, 28, 28))
                .addGap(5, 5, 5)
                .addGroup(pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblNewDecisionNote)
                    .addComponent(scrNewDecisionNote, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnApprove, 30, 30, 30)
                    .addComponent(btnReject, 30, 30, 30))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlInventoryActions, "inventory");

        lblSafety.setLabelFor(txtSafety);
        lblSafety.setText("Safety");

        txtSafety.setEditable(false);

        btnConfirmDistribution.setText("Confirm distribution");
        btnConfirmDistribution.setEnabled(false);
        btnConfirmDistribution.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmDistributionActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlDistributionActionsLayout = new javax.swing.GroupLayout(pnlDistributionActions);
        pnlDistributionActions.setLayout(pnlDistributionActionsLayout);
        pnlDistributionActionsLayout.setHorizontalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addComponent(lblSafety)
                .addGap(8, 8, 8)
                .addComponent(txtSafety, 50, 170, Short.MAX_VALUE))
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addComponent(btnConfirmDistribution)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlDistributionActionsLayout.setVerticalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblSafety)
                    .addComponent(txtSafety, 28, 28, 28))
                .addGap(7, 7, 7)
                .addComponent(btnConfirmDistribution, 30, 30, 30)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlDistributionActions, "distribution");

        pnlReadOnly.setLayout(new java.awt.BorderLayout());
        pnlActions.add(pnlReadOnly, "readOnly");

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

    private void btnApproveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveActionPerformed
        // TODO add your handling code here:
        decide(true);
        
    }//GEN-LAST:event_btnApproveActionPerformed

    private void btnRejectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectActionPerformed
        // TODO add your handling code here:
        decide(false);
        
    }//GEN-LAST:event_btnRejectActionPerformed

    private void btnConfirmDistributionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmDistributionActionPerformed
        // TODO add your handling code here:
        confirmDistribution();
        
    }//GEN-LAST:event_btnConfirmDistributionActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApprove;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnConfirmDistribution;
    private javax.swing.JButton btnReject;
    private javax.swing.JLabel lblBatchId;
    private javax.swing.JLabel lblCreated;
    private javax.swing.JLabel lblCurrentAvailable;
    private javax.swing.JLabel lblCurrentDecisionNote;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblNewDecisionNote;
    private javax.swing.JLabel lblProgram;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRequestId;
    private javax.swing.JLabel lblRequested;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSafety;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblUpdated;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlDistributionActions;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInventoryActions;
    private javax.swing.JPanel pnlReadOnly;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrCurrentDecisionNote;
    private javax.swing.JScrollPane scrNewDecisionNote;
    private javax.swing.JScrollPane scrProgram;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JSeparator sepActions;
    private javax.swing.JTextField txtBatchId;
    private javax.swing.JTextField txtCreated;
    private javax.swing.JTextField txtCurrentAvailable;
    private javax.swing.JTextArea txtCurrentDecisionNote;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextArea txtNewDecisionNote;
    private javax.swing.JTextArea txtProgram;
    private javax.swing.JTextField txtRequestId;
    private javax.swing.JTextField txtRequested;
    private javax.swing.JTextField txtSafety;
    private javax.swing.JTextField txtStatus;
    private javax.swing.JTextField txtUpdated;
    // End of variables declaration//GEN-END:variables
}
