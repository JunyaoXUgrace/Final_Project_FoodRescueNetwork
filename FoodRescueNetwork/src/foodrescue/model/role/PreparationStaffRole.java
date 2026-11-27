package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class PreparationStaffRole extends Role {
    private static final long serialVersionUID = 1L;

    public PreparationStaffRole() {
        super(RoleType.PREPARATION_STAFF);
    }
}
