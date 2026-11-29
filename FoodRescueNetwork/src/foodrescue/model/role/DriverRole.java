package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class DriverRole extends Role {
    private static final long serialVersionUID = 1L;

    public DriverRole() {
        super(RoleType.DRIVER);
    }
}
