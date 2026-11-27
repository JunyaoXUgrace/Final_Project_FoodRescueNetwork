package foodrescue.ui.logistics;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Neelaveni Ambati. Add this role’s feature panels here.
// Route new business actions through LogisticsService using the inherited system and account.
public final class DriverWorkArea extends RoleWorkArea {
    public DriverWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Review pickup requests assigned to your account.",
                "Record pickup and delivery, or report a failure reason.");
    }
}
