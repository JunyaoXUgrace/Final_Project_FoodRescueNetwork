package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.RoleWorkArea;

// Primary Owner: Junyao Xu. Add this role’s feature panels here.
// Route new business actions through FoodBankService using the inherited system and account.
public final class InventoryStaffWorkArea extends RoleWorkArea {
    public InventoryStaffWorkArea(EcoSystem system, UserAccount account) {
        super(system, account,
                "Confirm delivery receipt and create the inventory batch.",
                "Decide distribution requests and record expired stock as waste.");
    }
}
