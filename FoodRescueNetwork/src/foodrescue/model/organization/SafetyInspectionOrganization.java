package foodrescue.model.organization;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class SafetyInspectionOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public SafetyInspectionOrganization(CityHealthDepartmentEnterprise enterprise) {
        super(enterprise, "Safety & Inspection", RoleType.INSPECTOR, RoleType.COMPLIANCE_OFFICER);
    }
}
