package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class DistributionStaffRole extends Role {
    private static final long serialVersionUID = 1L;

    public DistributionStaffRole() {
        super(RoleType.DISTRIBUTION_STAFF);
    }
}
