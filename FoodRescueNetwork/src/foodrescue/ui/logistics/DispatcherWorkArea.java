package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Neelaveni Ambati. Add this role’s feature panels here.
// Route new business actions through LogisticsService using the inherited system and account.
public final class DispatcherWorkArea extends RoleWorkArea {
    public DispatcherWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Create and update driver records.",
                "Assign available drivers to ready pickups.");
    }
}
