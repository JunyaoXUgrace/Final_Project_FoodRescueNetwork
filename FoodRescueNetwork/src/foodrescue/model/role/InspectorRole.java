package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class InspectorRole extends Role {
    private static final long serialVersionUID = 1L;

    public InspectorRole() {
        super(RoleType.INSPECTOR);
    }
}
