package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.service.AdministrationService;
import javax.swing.table.DefaultTableModel;

/** Read-only starting view for the two administrative work areas. */
public final class DirectoryJPanel extends javax.swing.JPanel {
    public DirectoryJPanel() {
        initComponents();
    }

    public DirectoryJPanel(EcoSystem system, UserAccount account) {
        this();
        DefaultTableModel rows = (DefaultTableModel) accountsTable.getModel();
        for (UserAccount member : new AdministrationService(system).visibleAccounts(account)) {
            Enterprise enterprise = member.getEnterprise();
            Organization organization = member.getOrganization();
            rows.addRow(new Object[]{
                    enterprise == null ? "Ecosystem" : enterprise.getName(),
                    organization == null ? "—" : organization.getName(),
                    member.getRole().getName(), member.getUsername()});
        }
        Theme.apply(this);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        scrollPane = new javax.swing.JScrollPane();
        accountsTable = new javax.swing.JTable();

        setLayout(new java.awt.BorderLayout());

        accountsTable.setAutoCreateRowSorter(true);
        accountsTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Enterprise", "Organization", "Role", "Username"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPane.setViewportView(accountsTable);

        add(scrollPane, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable accountsTable;
    private javax.swing.JScrollPane scrollPane;
    // End of variables declaration//GEN-END:variables
}
