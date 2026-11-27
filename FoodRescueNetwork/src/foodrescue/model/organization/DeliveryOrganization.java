package foodrescue.model.organization;

import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;

public final class DeliveryOrganization extends Organization {
    private static final long serialVersionUID = 1L;

    public DeliveryOrganization(VolunteerLogisticsEnterprise enterprise) {
        super(enterprise, "Delivery", RoleType.DRIVER);
    }
}
