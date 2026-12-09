package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.PickupRequest;
import foodrescue.service.LogisticsService;
import foodrescue.ui.Dialogs;
import foodrescue.ui.Theme;
import java.util.List;
import javax.swing.table.DefaultTableModel;

// Primary Owner: Neelaveni Ambati. Driver: assigned trips, pickup, delivery and failure reports.
// Route new business actions through LogisticsService using the signed-in system and account.
public final class DriverWorkAreaJPanel extends javax.swing.JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final LogisticsService logistics;
    private List<PickupRequest> trips = List.of();

    public DriverWorkAreaJPanel() {
        this(null, null);
    }

    public DriverWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        this.logistics = system == null ? null : new LogisticsService(system);   // NEW
        initComponents();
        tblTrips.setModel(new DefaultTableModel( // NEW
                new Object[]{"Pickup ID", "Food", "Lbs", "Pickup address", "Status", "Failure reason"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        refreshTable();                                                           // NEW
        Theme.apply(this);
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) tblTrips.getModel();
        model.setRowCount(0);
        trips = List.of();
        if (logistics == null) {
            return;
        }
        try {
            trips = logistics.getMyTrips(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load trips", ex.getMessage());
            return;
        }
        for (PickupRequest pickup : trips) {
            FoodListing listing = pickup.getListing();
            model.addRow(new Object[]{pickup.getId(), listing.getName(), listing.getQuantityLbs(),
                pickup.getPickupAddress(), pickup.getStatus(),
                pickup.getFailureReason() == null ? "" : pickup.getFailureReason()});
        }
    }

    private PickupRequest selectedTrip() {
        int row = tblTrips.getSelectedRow();
        if (row < 0) {
            Dialogs.error(this, "Select a trip", "Select a trip in the table first.");
            return null;
        }
        return trips.get(tblTrips.convertRowIndexToModel(row));
    }

    private void reportFailure() {
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        try {
            logistics.reportFailure(account, pickup, txtFailureReason.getText());
            txtFailureReason.setText("");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot report failure", ex.getMessage());
        }
        refreshTable();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        tblTrips = new javax.swing.JTable();
        btnPickedUp = new javax.swing.JButton();
        btnDelivered = new javax.swing.JButton();
        btnReportFailure = new javax.swing.JButton();
        txtFailureReason = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        btnManageProfile = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();

        tblTrips.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblTrips);

        btnPickedUp.setText("Mark Pickedup");
        btnPickedUp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPickedUpActionPerformed(evt);
            }
        });

        btnDelivered.setText("Mark Delivered");
        btnDelivered.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeliveredActionPerformed(evt);
            }
        });

        btnReportFailure.setText("Report Failure");
        btnReportFailure.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportFailureActionPerformed(evt);
            }
        });

        txtFailureReason.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFailureReasonActionPerformed(evt);
            }
        });

        jLabel1.setText("Failure reason:");

        btnManageProfile.setText("Manage Profile");
        btnManageProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageProfileActionPerformed(evt);
            }
        });

        jLabel2.setText("Driver ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnManageProfile)
                        .addGap(229, 229, 229))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnPickedUp)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnDelivered))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtFailureReason, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnReportFailure)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 203, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 605, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 187, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnManageProfile)
                    .addComponent(jLabel2))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPickedUp)
                    .addComponent(btnDelivered))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtFailureReason, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReportFailure))
                .addContainerGap(20, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnPickedUpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPickedUpActionPerformed
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        try {
            logistics.markPickedUp(account, pickup);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot mark picked up", ex.getMessage());
        }
        refreshTable();
    }//GEN-LAST:event_btnPickedUpActionPerformed

    private void txtFailureReasonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFailureReasonActionPerformed
        reportFailure();
        refreshTable();    }//GEN-LAST:event_txtFailureReasonActionPerformed

    private void btnDeliveredActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeliveredActionPerformed
        PickupRequest pickup = selectedTrip();
        if (pickup == null) {
            return;
        }
        try {
            logistics.markDelivered(account, pickup);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot mark delivered", ex.getMessage());
        }
        refreshTable();
    }//GEN-LAST:event_btnDeliveredActionPerformed

    private void btnReportFailureActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportFailureActionPerformed
        reportFailure();
    }//GEN-LAST:event_btnReportFailureActionPerformed

    private void btnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProfileActionPerformed
        foodrescue.ui.donor.DonorProfileDialog.showDialog(this, account);
    }//GEN-LAST:event_btnManageProfileActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDelivered;
    private javax.swing.JButton btnManageProfile;
    private javax.swing.JButton btnPickedUp;
    private javax.swing.JButton btnReportFailure;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblTrips;
    private javax.swing.JTextField txtFailureReason;
    // End of variables declaration//GEN-END:variables

}
