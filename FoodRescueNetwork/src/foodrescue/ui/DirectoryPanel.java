package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.service.AdministrationService;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Read-only starting view for the two administrative work areas. */
final class DirectoryPanel extends JPanel {
    DirectoryPanel(EcoSystem system, UserAccount account) {
        super(new BorderLayout());
        DefaultTableModel rows = Theme.tableModel("Enterprise", "Organization", "Role", "Username");
        for (UserAccount member : new AdministrationService(system).visibleAccounts(account)) {
            Enterprise enterprise = member.getEnterprise();
            Organization organization = member.getOrganization();
            rows.addRow(new Object[]{
                    enterprise == null ? "Ecosystem" : enterprise.getName(),
                    organization == null ? "—" : organization.getName(),
                    member.getRole().getName(), member.getUsername()});
        }
        add(new JScrollPane(Theme.table(rows)), BorderLayout.CENTER);
    }
}
