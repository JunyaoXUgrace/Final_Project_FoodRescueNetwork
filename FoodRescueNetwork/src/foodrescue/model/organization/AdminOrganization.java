package foodrescue.model.organization;

import foodrescue.model.Enterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class AdminOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public AdminOrganization(Enterprise enterprise) {
        super(enterprise, "Admin", RoleType.ENTERPRISE_ADMIN);
    }
}
