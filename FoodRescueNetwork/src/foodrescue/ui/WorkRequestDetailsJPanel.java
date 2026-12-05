package foodrescue.ui;

public final class WorkRequestDetailsJPanel extends javax.swing.JPanel {

    public WorkRequestDetailsJPanel() {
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
        lblType = new javax.swing.JLabel();
        txtType = new javax.swing.JTextField();
        lblRelatedId = new javax.swing.JLabel();
        txtRelatedId = new javax.swing.JTextField();
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblSender = new javax.swing.JLabel();
        txtSender = new javax.swing.JTextField();
        lblDestination = new javax.swing.JLabel();
        txtDestination = new javax.swing.JTextField();
        lblStatus = new javax.swing.JLabel();
        txtStatus = new javax.swing.JTextField();
        lblUpdated = new javax.swing.JLabel();
        txtUpdated = new javax.swing.JTextField();
        lblCreated = new javax.swing.JLabel();
        txtCreated = new javax.swing.JTextField();
        lblCurrentRole = new javax.swing.JLabel();
        txtCurrentRole = new javax.swing.JTextField();
        lblNotes = new javax.swing.JLabel();
        scrNotes = new javax.swing.JScrollPane();
        txtNotes = new javax.swing.JTextArea();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        setLayout(new java.awt.BorderLayout());

        btnBack.setText("Back");
        btnBack.setEnabled(false);

        lblTitle.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblTitle.setText("Work Request Details");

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

        lblType.setLabelFor(txtType);
        lblType.setText("Type");

        txtType.setEditable(false);

        lblRelatedId.setLabelFor(txtRelatedId);
        lblRelatedId.setText("Related record ID");

        txtRelatedId.setEditable(false);

        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setEditable(false);

        lblSender.setLabelFor(txtSender);
        lblSender.setText("Sender");

        txtSender.setEditable(false);

        lblDestination.setLabelFor(txtDestination);
        lblDestination.setText("Initial destination");

        txtDestination.setEditable(false);

        lblStatus.setLabelFor(txtStatus);
        lblStatus.setText("Status");

        txtStatus.setEditable(false);

        lblUpdated.setLabelFor(txtUpdated);
        lblUpdated.setText("Last updated");

        txtUpdated.setEditable(false);

        lblCreated.setLabelFor(txtCreated);
        lblCreated.setText("Created date");

        txtCreated.setEditable(false);

        lblCurrentRole.setLabelFor(txtCurrentRole);
        lblCurrentRole.setText("Current role");

        txtCurrentRole.setEditable(false);

        lblNotes.setLabelFor(txtNotes);
        lblNotes.setText("Additional details / Notes");

        scrNotes.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtNotes.setEditable(false);
        txtNotes.setRows(7);
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        scrNotes.setViewportView(txtNotes);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblRequestId)
                    .addComponent(lblRelatedId)
                    .addComponent(lblSender)
                    .addComponent(lblStatus)
                    .addComponent(lblCreated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtRequestId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtRelatedId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtSender, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtStatus, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtCreated, 42, 76, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblType)
                    .addComponent(lblFood)
                    .addComponent(lblDestination)
                    .addComponent(lblUpdated)
                    .addComponent(lblCurrentRole))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtType, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtFood, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtDestination, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtUpdated, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtCurrentRole, 42, 76, Short.MAX_VALUE)))
            .addComponent(lblNotes)
            .addComponent(scrNotes, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblRequestId)
                    .addComponent(txtRequestId, 26, 26, 26)
                    .addComponent(lblType)
                    .addComponent(txtType, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblRelatedId)
                    .addComponent(txtRelatedId, 26, 26, 26)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblSender)
                    .addComponent(txtSender, 26, 26, 26)
                    .addComponent(lblDestination)
                    .addComponent(txtDestination, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblStatus)
                    .addComponent(txtStatus, 26, 26, 26)
                    .addComponent(lblUpdated)
                    .addComponent(txtUpdated, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCreated)
                    .addComponent(txtCreated, 26, 26, 26)
                    .addComponent(lblCurrentRole)
                    .addComponent(txtCurrentRole, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGap(5, 5, 5)
                .addComponent(lblNotes)
                .addGap(4, 4, 4)
                .addComponent(scrNotes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JLabel lblCreated;
    private javax.swing.JLabel lblCurrentRole;
    private javax.swing.JLabel lblDestination;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblNotes;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRelatedId;
    private javax.swing.JLabel lblRequestId;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSender;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblType;
    private javax.swing.JLabel lblUpdated;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrNotes;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JTextField txtCreated;
    private javax.swing.JTextField txtCurrentRole;
    private javax.swing.JTextField txtDestination;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextArea txtNotes;
    private javax.swing.JTextField txtRelatedId;
    private javax.swing.JTextField txtRequestId;
    private javax.swing.JTextField txtSender;
    private javax.swing.JTextField txtStatus;
    private javax.swing.JTextField txtType;
    private javax.swing.JTextField txtUpdated;
    // End of variables declaration//GEN-END:variables
}
