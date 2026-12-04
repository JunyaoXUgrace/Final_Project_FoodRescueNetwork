package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.Network;
import foodrescue.service.AdministrationService;
import foodrescue.ui.Dialogs;
import java.util.List;
import javax.swing.table.DefaultTableModel;
// Primary Owner: Neelaveni Ambati.
// Development TODO: Add the CRUD screens for networks, enterprises and enterprise-admin accounts.

public final class SystemAdminWorkAreaJPanel extends javax.swing.JPanel {

    private final EcoSystem system;
    private final UserAccount account;
    private final AdministrationService admin;
    private List<Network> networks = List.of();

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
            }
        });
        refreshNetworks();
    }

    private void refreshNetworks() {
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

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 670, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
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
                        .addComponent(btnDeleteNetwork)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(txtNetworkName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddNetwork)
                    .addComponent(btnRenameNetwork)
                    .addComponent(btnDeleteNetwork))
                .addGap(0, 87, Short.MAX_VALUE))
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddNetwork;
    private javax.swing.JButton btnDeleteNetwork;
    private javax.swing.JButton btnRenameNetwork;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblNetworks;
    private javax.swing.JTextField txtNetworkName;
    // End of variables declaration//GEN-END:variables

}
