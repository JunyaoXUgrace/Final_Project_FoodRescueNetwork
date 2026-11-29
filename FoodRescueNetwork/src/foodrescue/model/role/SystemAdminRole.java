package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class SystemAdminRole extends Role {
    private static final long serialVersionUID = 1L;

    public SystemAdminRole() {
        super(RoleType.SYSTEM_ADMIN);
    }
}
