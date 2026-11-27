package foodrescue.ui.health;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Sonal Gabburi. Add this role’s feature panels here.
// Route new business actions through SafetyService using the inherited system and account.
public final class ApprovalOfficerWorkArea extends RoleWorkArea {
    public ApprovalOfficerWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Approve or reject donor applications and record a reason.",
                "Request an inspection of a donor.");
    }
}
