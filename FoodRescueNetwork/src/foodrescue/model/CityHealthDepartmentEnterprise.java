package foodrescue.model;

import foodrescue.model.domain.SafetyPolicy;
import foodrescue.model.organization.DonorApprovalOrganization;
import foodrescue.model.organization.SafetyInspectionOrganization;

/** Primary owner: Sonal Gabburi. The network safety check reads this enterprise's policy. */
public final class CityHealthDepartmentEnterprise extends Enterprise {
    private static final long serialVersionUID = 1L;

    private final SafetyPolicy safetyPolicy = new SafetyPolicy();

    public CityHealthDepartmentEnterprise(Network network, String name) {
        super(network, name, EnterpriseType.CITY_HEALTH_DEPARTMENT);
        addOrganization(new DonorApprovalOrganization(this));
        addOrganization(new SafetyInspectionOrganization(this));
    }

    public SafetyPolicy getSafetyPolicy() { return safetyPolicy; }
}
