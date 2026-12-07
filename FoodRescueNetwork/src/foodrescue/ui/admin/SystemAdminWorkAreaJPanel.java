package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.Network;
import foodrescue.service.AdministrationService;
import foodrescue.ui.Dialogs;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import foodrescue.model.Enterprise;
import foodrescue.model.EnterpriseType;

// Primary Owner: Neelaveni Ambati.
public final class SystemAdminWorkAreaJPanel extends javax.swing.JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final AdministrationService admin;
    private List<Network> networks = List.of();
    private List<Enterprise> enterprises = List.of();

    public SystemAdminWorkAreaJPanel() {
        this(null, null);
    }

    public SystemAdminWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        this.admin = system == null ? null : new AdministrationService(system);
        initComponents();
        tblNetworks.setModel(new DefaultTableModel(
                new Object[]{"Network ID", "Name", "Enterprises"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblNetworks.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillNetworkForm();
                refreshEnterprises();
            }
        });
        tblEnterprises.setModel(new DefaultTableModel(
                new Object[]{"Enterprise ID", "Name", "Type", "Organizations", "Pickup address"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        tblEnterprises.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillEnterpriseForm();
            }
        });
        String[] typeNames = java.util.Arrays.stream(EnterpriseType.values())
                .map(type -> type.name().replace('_', ' '))
                .toArray(String[]::new);
        cmbEnterpriseType.setModel(new javax.swing.DefaultComboBoxModel<>(typeNames));
        cmbEnterpriseType.addActionListener(e -> updateAddressField());
        updateAddressField();
        refreshNetworks();
        refreshEnterprises();
    }

    private void refreshNetworks() {
        Network previous = selectedNetworkQuiet();
        DefaultTableModel model = (DefaultTableModel) tblNetworks.getModel();
        model.setRowCount(0);
        networks = List.of();
        if (admin == null) {
            return;
        }
        try {
            networks = admin.visibleNetworks(account);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load networks", ex.getMessage());
            return;
        }
        for (Network network : networks) {
            model.addRow(new Object[]{network.getId(), network.getName(), network.getEnterprises().size()});
        }
        int keep = previous == null ? -1 : networks.indexOf(previous);
        if (keep >= 0) {
            tblNetworks.setRowSelectionInterval(keep, keep);
        }
    }

    private void fillNetworkForm() {
        int row = tblNetworks.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtNetworkName.setText(networks.get(tblNetworks.convertRowIndexToModel(row)).getName());
    }

    private Network selectedNetwork() {
        int row = tblNetworks.getSelectedRow();
        if (row < 0) {
            Dialogs.warning(this, "Select a network", "Select a network in the table first.");
            return null;
        }
        return networks.get(tblNetworks.convertRowIndexToModel(row));
    }

    private Network selectedNetworkQuiet() {
        int row = tblNetworks.getSelectedRow();
        return row < 0 ? null : networks.get(tblNetworks.convertRowIndexToModel(row));
    }

    private void refreshEnterprises() {
        DefaultTableModel model = (DefaultTableModel) tblEnterprises.getModel();
        model.setRowCount(0);
        enterprises = List.of();
        Network network = selectedNetworkQuiet();
        if (admin == null || network == null) {
            return;
        }
        try {
            enterprises = admin.visibleEnterprises(account, network);
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load enterprises", ex.getMessage());
            return;
        }
        for (Enterprise enterprise : enterprises) {
            model.addRow(new Object[]{enterprise.getId(), enterprise.getName(),
                enterprise.getType().name().replace('_', ' '), enterprise.getOrganizations().size(),
                enterprise instanceof foodrescue.model.FoodDonorEnterprise donor
                ? donor.getDonorProfile().getAddress() : ""});
        }

    }

    private void fillEnterpriseForm() {
        int row = tblEnterprises.getSelectedRow();
        if (row < 0) {
            return;
        }
        txtEnterpriseName.setText(enterprises.get(tblEnterprises.convertRowIndexToModel(row)).getName());
    }

    private Enterprise selectedEnterprise() {
        int row = tblEnterprises.getSelectedRow();
        if (row < 0) {
            Dialogs.warning(this, "Select an enterprise", "Select an enterprise in the table first.");
            return null;
        }
        return enterprises.get(tblEnterprises.convertRowIndexToModel(row));
    }

    private void updateAddressField() {
        int index = cmbEnterpriseType.getSelectedIndex();
        boolean donor = index >= 0 && EnterpriseType.values()[index] == EnterpriseType.FOOD_DONOR;
        txtDonorAddress.setEnabled(donor);
        if (!donor) {
            txtDonorAddress.setText("");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblNetworks = new javax.swing.JTable();
        txtNetworkName = new javax.swing.JTextField();
        btnAddNetwork = new javax.swing.JButton();
        btnRenameNetwork = new javax.swing.JButton();
        btnDeleteNetwork = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblEnterprises = new javax.swing.JTable();
        cmbEnterpriseType = new javax.swing.JComboBox<>();
        txtEnterpriseName = new javax.swing.JTextField();
        txtDonorAddress = new javax.swing.JTextField();
        btnAddEnterprise = new javax.swing.JButton();
        btnRenameEnterprise = new javax.swing.JButton();
        btnDeleteEnterprise = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        btnManageProfile = new javax.swing.JButton();

        jButton1.setText("jButton1");

        tblNetworks.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblNetworks);

        btnAddNetwork.setText("Add Network");
        btnAddNetwork.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddNetworkActionPerformed(evt);
            }
        });

        btnRenameNetwork.setText("Rename Network");
        btnRenameNetwork.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRenameNetworkActionPerformed(evt);
            }
        });

        btnDeleteNetwork.setText("Delete Network");
        btnDeleteNetwork.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteNetworkActionPerformed(evt);
            }
        });

        jLabel1.setText("Network Name:");

        tblEnterprises.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane2.setViewportView(tblEnterprises);

        cmbEnterpriseType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnAddEnterprise.setText("Add Enterprise");
        btnAddEnterprise.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddEnterpriseActionPerformed(evt);
            }
        });

        btnRenameEnterprise.setText("Rename Enterprise");
        btnRenameEnterprise.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRenameEnterpriseActionPerformed(evt);
            }
        });

        btnDeleteEnterprise.setText("Delete Enterprise");
        btnDeleteEnterprise.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteEnterpriseActionPerformed(evt);
            }
        });

        jLabel2.setText("ENTERPRISES");

        jLabel3.setText("Name:");

        jLabel4.setText(" Donor address (Food Donor only):");

        jLabel5.setText("Type:");

        btnManageProfile.setText("Manage profile");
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 664, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 670, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbEnterpriseType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtEnterpriseName, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel3))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtDonorAddress, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel4)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnAddEnterprise)
                                .addGap(18, 18, 18)
                                .addComponent(btnRenameEnterprise)
                                .addGap(18, 18, 18)
                                .addComponent(btnDeleteEnterprise))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(18, 18, 18)
                                .addComponent(txtNetworkName, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnAddNetwork)
                                .addGap(36, 36, 36)
                                .addComponent(btnRenameNetwork)
                                .addGap(32, 32, 32)
                                .addComponent(btnDeleteNetwork)))))
                .addContainerGap(75, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnManageProfile)
                .addGap(143, 143, 143))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btnManageProfile)
                .addGap(5, 5, 5)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(txtNetworkName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddNetwork)
                    .addComponent(btnRenameNetwork)
                    .addComponent(btnDeleteNetwork))
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addGap(13, 13, 13)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(3, 3, 3)
                        .addComponent(txtDonorAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cmbEnterpriseType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtEnterpriseName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddEnterprise)
                    .addComponent(btnRenameEnterprise)
                    .addComponent(btnDeleteEnterprise))
                .addContainerGap(166, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddNetworkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddNetworkActionPerformed
        try {
            admin.createNetwork(account, txtNetworkName.getText());
            txtNetworkName.setText("");
            tblNetworks.clearSelection();
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot add network", ex.getMessage());
        }
        refreshNetworks();
    }//GEN-LAST:event_btnAddNetworkActionPerformed

    private void btnRenameNetworkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenameNetworkActionPerformed
        Network network = selectedNetwork();
        if (network == null) {
            return;
        }
        try {
            admin.renameNetwork(account, network, txtNetworkName.getText());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot rename network", ex.getMessage());
        }
        refreshNetworks();
    }//GEN-LAST:event_btnRenameNetworkActionPerformed

    private void btnDeleteNetworkActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteNetworkActionPerformed
        Network network = selectedNetwork();
        if (network == null) {
            return;
        }
        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "Delete network " + network.getName() + "?", "Confirm delete",
                javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            admin.deleteNetwork(account, network);
            txtNetworkName.setText("");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot delete network", ex.getMessage());
        }
        refreshNetworks();
    }//GEN-LAST:event_btnDeleteNetworkActionPerformed

    private void btnAddEnterpriseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddEnterpriseActionPerformed
        Network network = selectedNetwork();
        if (network == null) {
            return;
        }
        try {
            admin.createEnterprise(account, network, EnterpriseType.values()[cmbEnterpriseType.getSelectedIndex()],
                    txtEnterpriseName.getText(), txtDonorAddress.getText());
            txtEnterpriseName.setText("");
            txtDonorAddress.setText("");
            tblEnterprises.clearSelection();
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot add enterprise", ex.getMessage());
        }
        refreshNetworks();
        refreshEnterprises();
    }//GEN-LAST:event_btnAddEnterpriseActionPerformed

    private void btnRenameEnterpriseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenameEnterpriseActionPerformed
        Enterprise enterprise = selectedEnterprise();
        if (enterprise == null) {
            return;
        }
        try {
            admin.renameEnterprise(account, enterprise, txtEnterpriseName.getText());
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot rename enterprise", ex.getMessage());
        }
        refreshEnterprises();
    }//GEN-LAST:event_btnRenameEnterpriseActionPerformed

    private void btnDeleteEnterpriseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteEnterpriseActionPerformed
        Enterprise enterprise = selectedEnterprise();
        if (enterprise == null) {
            return;
        }
        int answer = javax.swing.JOptionPane.showConfirmDialog(this,
                "Delete enterprise " + enterprise.getName() + "?", "Confirm delete",
                javax.swing.JOptionPane.YES_NO_OPTION);
        if (answer != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }
        try {
            admin.deleteEnterprise(account, enterprise);
            txtEnterpriseName.setText("");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot delete enterprise", ex.getMessage());
        }
        refreshNetworks();
        refreshEnterprises();
    }//GEN-LAST:event_btnDeleteEnterpriseActionPerformed

    private void btnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProfileActionPerformed
        foodrescue.ui.donor.DonorProfileDialog.showDialog(this, account);

    }//GEN-LAST:event_btnManageProfileActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddEnterprise;
    private javax.swing.JButton btnAddNetwork;
    private javax.swing.JButton btnDeleteEnterprise;
    private javax.swing.JButton btnDeleteNetwork;
    private javax.swing.JButton btnManageProfile;
    private javax.swing.JButton btnRenameEnterprise;
    private javax.swing.JButton btnRenameNetwork;
    private javax.swing.JComboBox<String> cmbEnterpriseType;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblEnterprises;
    private javax.swing.JTable tblNetworks;
    private javax.swing.JTextField txtDonorAddress;
    private javax.swing.JTextField txtEnterpriseName;
    private javax.swing.JTextField txtNetworkName;
    // End of variables declaration//GEN-END:variables

}
