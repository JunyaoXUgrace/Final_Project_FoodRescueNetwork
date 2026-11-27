package foodrescue.model.role;

import foodrescue.model.Role;
import foodrescue.model.RoleType;

public final class ComplianceOfficerRole extends Role {
    private static final long serialVersionUID = 1L;

    public ComplianceOfficerRole() {
        super(RoleType.COMPLIANCE_OFFICER);
    }
}
