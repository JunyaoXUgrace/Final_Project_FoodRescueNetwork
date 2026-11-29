package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;

// Primary Owner: Neelaveni Ambati. Add this role’s feature panels here.
// Route new business actions through LogisticsService using the signed-in system and account.
public final class DispatcherWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    public DispatcherWorkAreaJPanel() {
        this(null, null);
    }

    public DispatcherWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }
    // </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

}
