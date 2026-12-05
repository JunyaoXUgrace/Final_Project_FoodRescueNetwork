package foodrescue.ui.bank;

public final class DistributionRequestDetailsJPanel extends javax.swing.JPanel {

    public DistributionRequestDetailsJPanel() {
        initComponents();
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
                    .addComponent(txtRequestId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtFood, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtRequested, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtUpdated, 42, 76, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchId)
                    .addComponent(lblStatus)
                    .addComponent(lblCreated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBatchId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtStatus, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtCreated, 42, 76, Short.MAX_VALUE)))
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
                .addGap(5, 5, 5)
                .addGap(5, 5, 5)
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

        btnReject.setText("Reject / Release");
        btnReject.setEnabled(false);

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
                    .addComponent(txtCurrentAvailable, 50, 170, Short.MAX_VALUE)
                    .addComponent(scrNewDecisionNote, 50, 170, Short.MAX_VALUE)))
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

        javax.swing.GroupLayout pnlDistributionActionsLayout = new javax.swing.GroupLayout(pnlDistributionActions);
        pnlDistributionActions.setLayout(pnlDistributionActionsLayout);
        pnlDistributionActionsLayout.setHorizontalGroup(
            pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDistributionActionsLayout.createSequentialGroup()
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSafety))
                .addGap(8, 8, 8)
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtSafety, 50, 170, Short.MAX_VALUE)))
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
                .addGroup(pnlDistributionActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnConfirmDistribution, 30, 30, 30))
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
