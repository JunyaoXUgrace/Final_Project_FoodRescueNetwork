package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Junyao Xu. Add this role’s feature panels here.
// Route new business actions through FoodBankService using the inherited system and account.
public final class DistributionStaffWorkArea extends RoleWorkArea {
    public DistributionStaffWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Request a quantity of food for a named community program.",
                "Confirm the distribution of an approved request.");
    }
}
