package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class InventoryStaffRole extends Role {
    private static final long serialVersionUID = 1L;

    public InventoryStaffRole() {
        super(RoleType.INVENTORY_STAFF);
    }
}
