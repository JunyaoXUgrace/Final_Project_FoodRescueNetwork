package foodrescue.ui.donor;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Eda Imer. Add this role’s feature panels here.
// Route new business actions through DonationService using the inherited system and account.
public final class DonorManagerWorkArea extends RoleWorkArea {
    public DonorManagerWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Submit a donor application to the City Health Department.",
                "Create, edit or withdraw unclaimed food listings.");
    }
}
