package foodrescue.ui.bank;

public final class FoodListingDetailsJPanel extends javax.swing.JPanel {

    public FoodListingDetailsJPanel() {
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
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblListingId = new javax.swing.JLabel();
        txtListingId = new javax.swing.JTextField();
        lblCategory = new javax.swing.JLabel();
        txtCategory = new javax.swing.JTextField();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblDonor = new javax.swing.JLabel();
        txtDonor = new javax.swing.JTextField();
        lblSafety = new javax.swing.JLabel();
        txtSafety = new javax.swing.JTextField();
        lblPreparation = new javax.swing.JLabel();
        txtPreparation = new javax.swing.JTextField();
        lblTripStatus = new javax.swing.JLabel();
        txtTripStatus = new javax.swing.JTextField();
        lblCreated = new javax.swing.JLabel();
        txtCreated = new javax.swing.JTextField();
        lblExpires = new javax.swing.JLabel();
        txtExpires = new javax.swing.JTextField();
        lblPickupAddress = new javax.swing.JLabel();
        scrPickupAddress = new javax.swing.JScrollPane();
        txtPickupAddress = new javax.swing.JTextArea();
        lblClaimInformation = new javax.swing.JLabel();
        scrClaimInformation = new javax.swing.JScrollPane();
        txtClaimInformation = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        sepActions = new javax.swing.JSeparator();
        pnlActions = new javax.swing.JPanel();
        pnlCoordinatorActions = new javax.swing.JPanel();
        lblDispatch = new javax.swing.JLabel();
        cmbDispatch = new javax.swing.JComboBox<>();
        btnClaim = new javax.swing.JButton();
        btnRequestPickup = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        setLayout(new java.awt.BorderLayout());

        btnBack.setText("Back");
        btnBack.setEnabled(false);

        lblTitle.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblTitle.setText("Food Listing Details");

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

        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setEditable(false);

        lblListingId.setLabelFor(txtListingId);
        lblListingId.setText("Listing ID");

        txtListingId.setEditable(false);

        lblCategory.setLabelFor(txtCategory);
        lblCategory.setText("Category");

        txtCategory.setEditable(false);

        lblQuantity.setLabelFor(txtQuantity);
        lblQuantity.setText("Quantity (lb)");

        txtQuantity.setEditable(false);

        lblDonor.setLabelFor(txtDonor);
        lblDonor.setText("Donor");

        txtDonor.setEditable(false);

        lblSafety.setLabelFor(txtSafety);
        lblSafety.setText("Safety");

        txtSafety.setEditable(false);

        lblPreparation.setLabelFor(txtPreparation);
        lblPreparation.setText("Preparation");

        txtPreparation.setEditable(false);

        lblTripStatus.setLabelFor(txtTripStatus);
        lblTripStatus.setText("Trip status");

        txtTripStatus.setEditable(false);

        lblCreated.setLabelFor(txtCreated);
        lblCreated.setText("Created date");

        txtCreated.setEditable(false);

        lblExpires.setLabelFor(txtExpires);
        lblExpires.setText("Expires");

        txtExpires.setEditable(false);

        lblPickupAddress.setLabelFor(txtPickupAddress);
        lblPickupAddress.setText("Pickup address");

        scrPickupAddress.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtPickupAddress.setEditable(false);
        txtPickupAddress.setRows(2);
        txtPickupAddress.setLineWrap(true);
        txtPickupAddress.setWrapStyleWord(true);
        scrPickupAddress.setViewportView(txtPickupAddress);

        lblClaimInformation.setLabelFor(txtClaimInformation);
        lblClaimInformation.setText("Claim information");

        scrClaimInformation.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        txtClaimInformation.setEditable(false);
        txtClaimInformation.setRows(2);
        txtClaimInformation.setLineWrap(true);
        txtClaimInformation.setWrapStyleWord(true);
        scrClaimInformation.setViewportView(txtClaimInformation);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFood)
                    .addComponent(lblCategory)
                    .addComponent(lblDonor)
                    .addComponent(lblPreparation)
                    .addComponent(lblCreated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFood, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtCategory, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtDonor, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtPreparation, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtCreated, 42, 76, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblListingId)
                    .addComponent(lblQuantity)
                    .addComponent(lblSafety)
                    .addComponent(lblTripStatus)
                    .addComponent(lblExpires))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtListingId, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtQuantity, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtSafety, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtTripStatus, 42, 76, Short.MAX_VALUE)
                    .addComponent(txtExpires, 42, 76, Short.MAX_VALUE)))
            .addComponent(lblPickupAddress)
            .addComponent(scrPickupAddress, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblClaimInformation)
            .addComponent(scrClaimInformation, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26)
                    .addComponent(lblListingId)
                    .addComponent(txtListingId, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCategory)
                    .addComponent(txtCategory, 26, 26, 26)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDonor)
                    .addComponent(txtDonor, 26, 26, 26)
                    .addComponent(lblSafety)
                    .addComponent(txtSafety, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPreparation)
                    .addComponent(txtPreparation, 26, 26, 26)
                    .addComponent(lblTripStatus)
                    .addComponent(txtTripStatus, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCreated)
                    .addComponent(txtCreated, 26, 26, 26)
                    .addComponent(lblExpires)
                    .addComponent(txtExpires, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGap(5, 5, 5)
                .addComponent(lblPickupAddress)
                .addGap(4, 4, 4)
                .addComponent(scrPickupAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblClaimInformation)
                .addGap(4, 4, 4)
                .addComponent(scrClaimInformation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);

        pnlActions.setLayout(new java.awt.CardLayout());

        lblDispatch.setLabelFor(cmbDispatch);
        lblDispatch.setText("Dispatch office");

        btnClaim.setText("Claim entire listing");
        btnClaim.setEnabled(false);

        btnRequestPickup.setText("Request pickup");
        btnRequestPickup.setEnabled(false);

        javax.swing.GroupLayout pnlCoordinatorActionsLayout = new javax.swing.GroupLayout(pnlCoordinatorActions);
        pnlCoordinatorActions.setLayout(pnlCoordinatorActionsLayout);
        pnlCoordinatorActionsLayout.setHorizontalGroup(
            pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCoordinatorActionsLayout.createSequentialGroup()
                .addGroup(pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDispatch))
                .addGap(8, 8, 8)
                .addGroup(pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbDispatch, 50, 170, Short.MAX_VALUE)))
            .addGroup(pnlCoordinatorActionsLayout.createSequentialGroup()
                .addComponent(btnClaim)
                .addGap(8, 8, 8)
                .addComponent(btnRequestPickup)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlCoordinatorActionsLayout.setVerticalGroup(
            pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCoordinatorActionsLayout.createSequentialGroup()
                .addGroup(pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDispatch)
                    .addComponent(cmbDispatch, 28, 28, 28))
                .addGap(7, 7, 7)
                .addGroup(pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnClaim, 30, 30, 30)
                    .addComponent(btnRequestPickup, 30, 30, 30))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlCoordinatorActions, "coordinator");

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
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClaim;
    private javax.swing.JButton btnRequestPickup;
    private javax.swing.JComboBox<String> cmbDispatch;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblClaimInformation;
    private javax.swing.JLabel lblCreated;
    private javax.swing.JLabel lblDispatch;
    private javax.swing.JLabel lblDonor;
    private javax.swing.JLabel lblExpires;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblListingId;
    private javax.swing.JLabel lblPickupAddress;
    private javax.swing.JLabel lblPreparation;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSafety;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTripStatus;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlCoordinatorActions;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrClaimInformation;
    private javax.swing.JScrollPane scrPickupAddress;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JSeparator sepActions;
    private javax.swing.JTextField txtCategory;
    private javax.swing.JTextArea txtClaimInformation;
    private javax.swing.JTextField txtCreated;
    private javax.swing.JTextField txtDonor;
    private javax.swing.JTextField txtExpires;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextField txtListingId;
    private javax.swing.JTextArea txtPickupAddress;
    private javax.swing.JTextField txtPreparation;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtSafety;
    private javax.swing.JTextField txtTripStatus;
    // End of variables declaration//GEN-END:variables
}
