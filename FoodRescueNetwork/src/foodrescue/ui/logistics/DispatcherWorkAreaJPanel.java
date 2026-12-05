package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DriverProfile;
import foodrescue.service.LogisticsService;
import foodrescue.ui.Dialogs;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.PickupRequest;

// Primary Owner: Neelaveni Ambati. Add this role’s feature panels here.
// Route new business actions through LogisticsService using the signed-in system and account.
public final class DispatcherWorkAreaJPanel extends javax.swing.JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final LogisticsService logistics;
    private List<DriverProfile> drivers = List.of();
    private List<UserAccount> unregistered = List.of();
    private List<PickupRequest> pickups = List.of();
    private List<DriverProfile> assignable = List.of();

    public DispatcherWorkAreaJPanel() {
        this(null, null);
    }

    public DispatcherWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        this.logistics = system == null ? null : new LogisticsService(system);
        initComponents();
        tblDrivers.setModel(new DefaultTableModel(
                new Object[]{"Driver ID", "Name", "Username", "Phone", "Available", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblDrivers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });
        tblPickups.setModel(new DefaultTableModel(
                new Object[]{"Pickup ID", "Food", "Lbs", "Pickup address", "Food bank", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });

        refreshDrivers();
        refreshPickups();
        PhoneFieldSupport.install(txtPhone, lblPhoneError, this::updateButtons);
        updateButtons();
    }

    private void refreshDrivers() {
        DefaultTableModel model = (DefaultTableModel) tblDrivers.getModel();
        model.setRowCount(0);
        drivers = List.of();
        unregistered = List.of();
        if (logistics == null) {
            return;
        }
        try {
            drivers = logistics.getDrivers(account);
            unregistered = logistics.getUnregisteredDriverAccounts(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load drivers", ex.getMessage());
            return;
        }
        for (DriverProfile driver : drivers) {
            UserAccount login = driver.getAccount();
            model.addRow(new Object[]{driver.getId(), login.getDisplayName(), login.getUsername(),
                driver.getPhone(), driver.isAvailable(), driver.isActive()});
        }
        String[] names = unregistered.stream()
                .map(login -> login.getDisplayName() + " (" + login.getUsername() + ")")
                .toArray(String[]::new);
        cmbDriverAccount.setModel(new DefaultComboBoxModel<>(names));
    }

    private void fillFormFromSelection() {
        int row = tblDrivers.getSelectedRow();
        if (row < 0) {
            return;
        }
        DriverProfile driver = drivers.get(tblDrivers.convertRowIndexToModel(row));
        txtPhone.setText(driver.getPhone());
        chkAvailable.setSelected(driver.isAvailable());
        chkActive.setSelected(driver.isActive());
    }

    private void updateButtons() {
        boolean valid = PhoneFieldSupport.isValid(txtPhone.getText());
        btnCreateDriver.setEnabled(valid);
        btnUpdateDriver.setEnabled(valid);
    }

    private void refreshPickups() {
        DefaultTableModel model = (DefaultTableModel) tblPickups.getModel();
        model.setRowCount(0);
        pickups = List.of();
        assignable = List.of();
        if (logistics == null) {
            return;
        }
        try {
            pickups = logistics.getRequestedPickups(account);
            assignable = logistics.getDrivers(account).stream()
                    .filter(driver -> driver.isActive() && driver.isAvailable())
                    .toList();
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load pickups", ex.getMessage());
            return;
        }
        for (PickupRequest pickup : pickups) {
            FoodListing listing = pickup.getListing();
            model.addRow(new Object[]{pickup.getId(), listing.getName(), listing.getQuantityLbs(),
                listing.getDonor().getAddress(), pickup.getFoodBank().getName(), pickup.getStatus()});
        }
        String[] names = assignable.stream()
                .map(driver -> driver.getAccount().getDisplayName() + " (" + driver.getPhone() + ")")
                .toArray(String[]::new);
        cmbAssignDriver.setModel(new DefaultComboBoxModel<>(names));

    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jComboBox1 = new javax.swing.JComboBox<>();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDrivers = new javax.swing.JTable();
        cmbDriverAccount = new javax.swing.JComboBox<>();
        txtPhone = new javax.swing.JTextField();
        chkAvailable = new javax.swing.JCheckBox();
        chkActive = new javax.swing.JCheckBox();
        btnCreateDriver = new javax.swing.JButton();
        btnUpdateDriver = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lblPhoneError = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPickups = new javax.swing.JTable();
        cmbAssignDriver = new javax.swing.JComboBox<>();
        btnAssign = new javax.swing.JButton();
        btnManageProfile = new javax.swing.JButton();

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel1.setText("jLabel1");

        tblDrivers.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblDrivers);

        cmbDriverAccount.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbDriverAccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDriverAccountActionPerformed(evt);
            }
        });

        txtPhone.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPhoneActionPerformed(evt);
            }
        });

        chkAvailable.setSelected(true);
        chkAvailable.setText("Available");
        chkAvailable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkAvailableActionPerformed(evt);
            }
        });

        chkActive.setSelected(true);
        chkActive.setText("Active");
        chkActive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkActiveActionPerformed(evt);
            }
        });

        btnCreateDriver.setText("Create Driver");
        btnCreateDriver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateDriverActionPerformed(evt);
            }
        });

        btnUpdateDriver.setText("Update Driver");
        btnUpdateDriver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUpdateDriverActionPerformed(evt);
            }
        });

        jLabel2.setText("Driver Login: ");

        jLabel3.setText("Phone:");

        tblPickups.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblPickups);

        cmbAssignDriver.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbAssignDriver.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbAssignDriverActionPerformed(evt);
            }
        });

        btnAssign.setText("Assign Driver");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });

        btnManageProfile.setText("Manage Profile");
        btnManageProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageProfileActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(cmbAssignDriver, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnAssign)
                        .addGap(231, 231, 231)
                        .addComponent(lblPhoneError)
                        .addGap(862, 862, 862)
                        .addComponent(txtPhone)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 468, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(chkAvailable)
                                        .addGap(18, 18, 18)
                                        .addComponent(chkActive)
                                        .addGap(26, 26, 26)
                                        .addComponent(btnCreateDriver)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnUpdateDriver))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel2)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbDriverAccount, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(30, 30, 30)
                                        .addComponent(jLabel3)
                                        .addGap(6, 6, 6)))
                                .addGap(64, 64, 64)))
                        .addGap(44, 44, 44)
                        .addComponent(btnManageProfile)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(275, Short.MAX_VALUE)
                .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addComponent(lblPhoneError)
                .addGap(361, 361, 361))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 263, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnManageProfile)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbDriverAccount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkAvailable)
                    .addComponent(chkActive)
                    .addComponent(btnCreateDriver)
                    .addComponent(btnUpdateDriver))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbAssignDriver, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAssign))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtPhoneActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPhoneActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPhoneActionPerformed

    private void chkAvailableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkAvailableActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkAvailableActionPerformed

    private void btnUpdateDriverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateDriverActionPerformed
        int row = tblDrivers.getSelectedRow();
        if (row < 0) {
            Dialogs.warning(this, "Select a driver", "Select a driver in the table first.");
            return;
        }
        DriverProfile driver = drivers.get(tblDrivers.convertRowIndexToModel(row));
        try {
            logistics.updateDriver(account, driver, txtPhone.getText(),
                    chkAvailable.isSelected(), chkActive.isSelected());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot update driver", ex.getMessage());
        }
        refreshDrivers();
    }//GEN-LAST:event_btnUpdateDriverActionPerformed

    private void btnCreateDriverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateDriverActionPerformed
        int index = cmbDriverAccount.getSelectedIndex();
        if (index < 0) {
            Dialogs.warning(this, "No driver login", "There is no driver login left to register.");
            return;
        }
        try {
            logistics.createDriver(account, unregistered.get(index), txtPhone.getText(),
                    chkAvailable.isSelected(), chkActive.isSelected());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot create driver", ex.getMessage());
        }
        refreshDrivers();

    }//GEN-LAST:event_btnCreateDriverActionPerformed

    private void chkActiveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkActiveActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkActiveActionPerformed

    private void cmbDriverAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDriverAccountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbDriverAccountActionPerformed

    private void cmbAssignDriverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbAssignDriverActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbAssignDriverActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
        int row = tblPickups.getSelectedRow();
        int index = cmbAssignDriver.getSelectedIndex();
        if (row < 0) {
            Dialogs.warning(this, "Select a pickup", "Select a pickup in the table first.");
            return;
        }
        if (index < 0) {
            Dialogs.warning(this, "No driver available", "No active, available driver to assign.");
            return;
        }
        try {
            logistics.assignDriver(account, pickups.get(tblPickups.convertRowIndexToModel(row)),
                    assignable.get(index));
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot assign driver", ex.getMessage());
        }
        refreshPickups();
        refreshDrivers();    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProfileActionPerformed
        foodrescue.ui.donor.DonorProfileDialog.showDialog(this, account);
    }//GEN-LAST:event_btnManageProfileActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnCreateDriver;
    private javax.swing.JButton btnManageProfile;
    private javax.swing.JButton btnUpdateDriver;
    private javax.swing.JCheckBox chkActive;
    private javax.swing.JCheckBox chkAvailable;
    private javax.swing.JComboBox<String> cmbAssignDriver;
    private javax.swing.JComboBox<String> cmbDriverAccount;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblPhoneError;
    private javax.swing.JTable tblDrivers;
    private javax.swing.JTable tblPickups;
    private javax.swing.JTextField txtPhone;
    // End of variables declaration//GEN-END:variables

}
