package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Eda Imer.
// Development TODO: Add the CRUD screens for organizations and user accounts within the signed-in enterprise.
public final class EnterpriseAdminWorkArea extends RoleWorkArea {
    public EnterpriseAdminWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Manage the organizations in this enterprise.",
                "Manage accounts and role assignments within this enterprise.");
    }
}
