package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Neelaveni Ambati.
// Development TODO: Add the CRUD screens for networks, enterprises and enterprise-admin accounts.
public final class SystemAdminWorkArea extends RoleWorkArea {
    public SystemAdminWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Manage networks and enterprises.",
                "Manage enterprise administrator accounts across the ecosystem.");
    }
}
