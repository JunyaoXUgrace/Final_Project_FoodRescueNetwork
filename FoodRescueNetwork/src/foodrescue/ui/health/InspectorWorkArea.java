package foodrescue.ui.health;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Sonal Gabburi. Add this role’s feature panels here.
// Route new business actions through SafetyService using the inherited system and account.
public final class InspectorWorkArea extends RoleWorkArea {
    public InspectorWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Record inspection results and notes.",
                "Issue a safety alert for a specific listing.");
    }
}
