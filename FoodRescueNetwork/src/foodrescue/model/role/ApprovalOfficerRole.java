package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class ApprovalOfficerRole extends Role {
    private static final long serialVersionUID = 1L;

    public ApprovalOfficerRole() {
        super(RoleType.APPROVAL_OFFICER);
    }
}
