package foodrescue.ui.donor;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.service.DonationService;
import javax.swing.JOptionPane;

// Primary Owner: Eda Imer. Add this role’s feature panels here.
// Route new business actions through DonationService using the signed-in system and account.
public final class DonorManagerWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    public DonorManagerWorkAreaJPanel() {
        this(null, null);
    }

    public DonorManagerWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
        populateDonorInformation();
    }

    // Displays information for the signed-in donor enterprise.
    private void populateDonorInformation() {
        if (account == null) {
            return;
        }

        if (account.getEnterprise() instanceof FoodDonorEnterprise donor) {
            lblDonorNameValue.setText(donor.getDonorProfile().getName());
            lblNetworkValue.setText(donor.getNetwork().getName());
            lblApprovalStatusValue.setText(
                    donor.getDonorProfile().getApprovalStatus().toString());
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblDonorName = new javax.swing.JLabel();
        lblNetwork = new javax.swing.JLabel();
        lblApprovalStatus = new javax.swing.JLabel();
        lblFoodListings = new javax.swing.JLabel();
        btnSubmitApplication = new javax.swing.JButton();
        cmbName = new javax.swing.JComboBox<>();
        lblDonorNameValue = new javax.swing.JLabel();
        lblNetworkValue = new javax.swing.JLabel();
        lblApprovalStatusValue = new javax.swing.JLabel();

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setText("Donor Manager Dashboard");

        lblDonorName.setText("Donor Name:");

        lblNetwork.setText("Network:");

        lblApprovalStatus.setText("Approval Status:");

        lblFoodListings.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblFoodListings.setText("Food Listings");

        btnSubmitApplication.setText("Submit Application");
        btnSubmitApplication.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitApplicationActionPerformed(evt);
            }
        });

        cmbName.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblDonorNameValue.setText("-");

        lblNetworkValue.setText("-");

        lblApprovalStatusValue.setText("-");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(141, 141, 141)
                        .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 285, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(53, 53, 53)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblNetwork)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblNetworkValue, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblDonorName)
                                .addGap(18, 18, 18)
                                .addComponent(lblDonorNameValue, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblApprovalStatus)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblApprovalStatusValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(lblFoodListings)
                            .addComponent(btnSubmitApplication)
                            .addComponent(cmbName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(142, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(lblTitle)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDonorName)
                    .addComponent(lblDonorNameValue))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNetwork)
                    .addComponent(lblNetworkValue))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblApprovalStatus)
                    .addComponent(lblApprovalStatusValue))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSubmitApplication)
                .addGap(18, 18, 18)
                .addComponent(lblFoodListings)
                .addGap(18, 18, 18)
                .addComponent(cmbName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(245, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSubmitApplicationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitApplicationActionPerformed
        // TODO add your handling code here:
        // Submit the donor application through the donation service.
    try {
        DonationService donationService = new DonationService(system);
        donationService.submitApprovalRequest(account);

        populateDonorInformation();

        JOptionPane.showMessageDialog(this,"Donor application submitted successfully!");

    } catch (IllegalArgumentException | IllegalStateException e) {
        JOptionPane.showMessageDialog(this,e.getMessage(),"Application Error",JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnSubmitApplicationActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSubmitApplication;
    private javax.swing.JComboBox<String> cmbName;
    private javax.swing.JLabel lblApprovalStatus;
    private javax.swing.JLabel lblApprovalStatusValue;
    private javax.swing.JLabel lblDonorName;
    private javax.swing.JLabel lblDonorNameValue;
    private javax.swing.JLabel lblFoodListings;
    private javax.swing.JLabel lblNetwork;
    private javax.swing.JLabel lblNetworkValue;
    private javax.swing.JLabel lblTitle;
    // End of variables declaration//GEN-END:variables

}
