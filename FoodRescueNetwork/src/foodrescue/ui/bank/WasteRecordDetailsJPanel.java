package foodrescue.ui.bank;

public final class WasteRecordDetailsJPanel extends javax.swing.JPanel {

    public WasteRecordDetailsJPanel() {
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
        lblWasteId = new javax.swing.JLabel();
        txtWasteId = new javax.swing.JTextField();
        lblBatchId = new javax.swing.JLabel();
        txtBatchId = new javax.swing.JTextField();
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblDiscarded = new javax.swing.JLabel();
        txtDiscarded = new javax.swing.JTextField();
        lblExpires = new javax.swing.JLabel();
        txtExpires = new javax.swing.JTextField();
        lblRecorded = new javax.swing.JLabel();
        txtRecorded = new javax.swing.JTextField();
        lblReason = new javax.swing.JLabel();
        scrReason = new javax.swing.JScrollPane();
        txtReason = new javax.swing.JTextArea();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        setLayout(new java.awt.BorderLayout());

        btnBack.setText("Back");
        btnBack.setEnabled(false);

        lblTitle.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblTitle.setText("Waste Record Details");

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

        lblWasteId.setLabelFor(txtWasteId);
        lblWasteId.setText("Waste ID");

        txtWasteId.setEditable(false);

        lblBatchId.setLabelFor(txtBatchId);
        lblBatchId.setText("Batch ID");

        txtBatchId.setEditable(false);

        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setEditable(false);

        lblDiscarded.setLabelFor(txtDiscarded);
        lblDiscarded.setText("Discarded (lb)");

        txtDiscarded.setEditable(false);

        lblExpires.setLabelFor(txtExpires);
        lblExpires.setText("Expiration date");

        txtExpires.setEditable(false);

        lblRecorded.setLabelFor(txtRecorded);
        lblRecorded.setText("Recorded date");

        txtRecorded.setEditable(false);

        lblReason.setLabelFor(txtReason);
        lblReason.setText("Reason");

        scrReason.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtReason.setEditable(false);
        txtReason.setRows(5);
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        scrReason.setViewportView(txtReason);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblWasteId)
                    .addComponent(lblFood)
                    .addComponent(lblExpires))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtWasteId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtFood, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtExpires, 42, 76, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblBatchId)
                    .addComponent(lblDiscarded)
                    .addComponent(lblRecorded))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtBatchId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtDiscarded, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtRecorded, 42, 76, Short.MAX_VALUE)))
            .addComponent(lblReason)
            .addComponent(scrReason, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblWasteId)
                    .addComponent(txtWasteId, 26, 26, 26)
                    .addComponent(lblBatchId)
                    .addComponent(txtBatchId, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26)
                    .addComponent(lblDiscarded)
                    .addComponent(txtDiscarded, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblExpires)
                    .addComponent(txtExpires, 26, 26, 26)
                    .addComponent(lblRecorded)
                    .addComponent(txtRecorded, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGap(5, 5, 5)
                .addComponent(lblReason)
                .addGap(4, 4, 4)
                .addComponent(scrReason, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JLabel lblBatchId;
    private javax.swing.JLabel lblDiscarded;
    private javax.swing.JLabel lblExpires;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblReason;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRecorded;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblWasteId;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrReason;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JTextField txtBatchId;
    private javax.swing.JTextField txtDiscarded;
    private javax.swing.JTextField txtExpires;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextArea txtReason;
    private javax.swing.JTextField txtRecorded;
    private javax.swing.JTextField txtWasteId;
    // End of variables declaration//GEN-END:variables
}
