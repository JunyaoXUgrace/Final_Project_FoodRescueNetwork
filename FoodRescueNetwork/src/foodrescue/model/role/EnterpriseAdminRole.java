package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class EnterpriseAdminRole extends Role {
    private static final long serialVersionUID = 1L;

    public EnterpriseAdminRole() {
        super(RoleType.ENTERPRISE_ADMIN);
    }
}
