package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Junyao Xu. Add this role’s feature panels here.
// Route new business actions through FoodBankService using the inherited system and account.
public final class FoodBankCoordinatorWorkArea extends RoleWorkArea {
    public FoodBankCoordinatorWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Browse available food listings.",
                "Claim an entire listing for the food bank.");
    }
}
