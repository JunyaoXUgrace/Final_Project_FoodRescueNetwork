package foodrescue.ui.donor;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Eda Imer. Add this role’s feature panels here.
// Route new business actions through DonationService using the inherited system and account.
public final class PreparationStaffWorkArea extends RoleWorkArea {
    public PreparationStaffWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Review claimed donations and pickup details.",
                "Mark a claimed donation ready for pickup.");
    }
}
