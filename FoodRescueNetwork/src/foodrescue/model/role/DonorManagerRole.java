package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class DonorManagerRole extends Role {
    private static final long serialVersionUID = 1L;

    public DonorManagerRole() {
        super(RoleType.DONOR_MANAGER);
    }
}
