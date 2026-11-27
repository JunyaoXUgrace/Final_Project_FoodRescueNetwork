package foodrescue.model.organization;

import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class FoodIntakeOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public FoodIntakeOrganization(FoodBankEnterprise enterprise) {
        super(enterprise, "Food Intake", RoleType.FOOD_BANK_COORDINATOR, RoleType.INVENTORY_STAFF);
    }
}
