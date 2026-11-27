package foodrescue.model.organization;

import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class DispatchOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public DispatchOrganization(VolunteerLogisticsEnterprise enterprise) {
        super(enterprise, "Dispatch", RoleType.DISPATCHER);
    }
}
