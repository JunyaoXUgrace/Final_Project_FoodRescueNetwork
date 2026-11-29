package foodrescue.model.organization;

import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class CommunityDistributionOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public CommunityDistributionOrganization(FoodBankEnterprise enterprise) {
        super(enterprise, "Community Distribution", RoleType.DISTRIBUTION_STAFF);
    }
}
