package foodrescue.ui.health;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Sonal Gabburi. Add this role’s feature panels here.
// Route new business actions through SafetyService using the inherited system and account.
public final class ComplianceOfficerWorkArea extends RoleWorkArea {
    public ComplianceOfficerWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Maintain prohibited food categories.",
                "Resolve safety alerts by releasing eligible food or rejecting it.");
    }
}
