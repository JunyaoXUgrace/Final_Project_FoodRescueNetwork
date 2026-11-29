package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class FoodBankCoordinatorRole extends Role {
    private static final long serialVersionUID = 1L;

    public FoodBankCoordinatorRole() {
        super(RoleType.FOOD_BANK_COORDINATOR);
    }
}
