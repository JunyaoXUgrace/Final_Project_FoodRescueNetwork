package foodrescue.model.organization;

import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class DonorManagementOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public DonorManagementOrganization(FoodDonorEnterprise enterprise) {
        super(enterprise, "Donor Management", RoleType.DONOR_MANAGER);
    }
}
