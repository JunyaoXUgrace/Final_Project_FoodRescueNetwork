package foodrescue.model.organization;

import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class FoodPreparationOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public FoodPreparationOrganization(FoodDonorEnterprise enterprise) {
        super(enterprise, "Food Preparation", RoleType.PREPARATION_STAFF);
    }
}
