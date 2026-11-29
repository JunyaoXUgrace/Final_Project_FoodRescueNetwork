package foodrescue.model.organization;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class DonorApprovalOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public DonorApprovalOrganization(CityHealthDepartmentEnterprise enterprise) {
        super(enterprise, "Donor Approval", RoleType.APPROVAL_OFFICER);
    }
}
