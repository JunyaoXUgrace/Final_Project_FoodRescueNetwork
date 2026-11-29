package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class DispatcherRole extends Role {
    private static final long serialVersionUID = 1L;

    public DispatcherRole() {
        super(RoleType.DISPATCHER);
    }
}
