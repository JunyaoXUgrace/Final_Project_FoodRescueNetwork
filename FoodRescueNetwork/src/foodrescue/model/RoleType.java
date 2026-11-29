package foodrescue.model;

import foodrescue.model.role.SystemAdminRole;
import foodrescue.model.role.EnterpriseAdminRole;
import foodrescue.model.role.DonorManagerRole;
import foodrescue.model.role.PreparationStaffRole;
import foodrescue.model.role.FoodBankCoordinatorRole;
import foodrescue.model.role.InventoryStaffRole;
import foodrescue.model.role.DistributionStaffRole;
import foodrescue.model.role.DispatcherRole;
import foodrescue.model.role.DriverRole;
import foodrescue.model.role.ApprovalOfficerRole;
import foodrescue.model.role.InspectorRole;
import foodrescue.model.role.ComplianceOfficerRole;
import java.util.function.Supplier;

public enum RoleType {
    SYSTEM_ADMIN("System Admin", SystemAdminRole::new),
    ENTERPRISE_ADMIN("Enterprise Admin", EnterpriseAdminRole::new),
    DONOR_MANAGER("Donor Manager", DonorManagerRole::new),
    PREPARATION_STAFF("Preparation Staff", PreparationStaffRole::new),
    FOOD_BANK_COORDINATOR("Food Bank Coordinator", FoodBankCoordinatorRole::new),
    INVENTORY_STAFF("Inventory Staff", InventoryStaffRole::new),
    DISTRIBUTION_STAFF("Distribution Staff", DistributionStaffRole::new),
    DISPATCHER("Dispatcher", DispatcherRole::new),
    DRIVER("Driver", DriverRole::new),
    APPROVAL_OFFICER("Approval Officer", ApprovalOfficerRole::new),
    INSPECTOR("Inspector", InspectorRole::new),
    COMPLIANCE_OFFICER("Compliance Officer", ComplianceOfficerRole::new);

    private final String label;
    private final Supplier<Role> factory;

    RoleType(String label, Supplier<Role> factory) {
        this.label = label;
        this.factory = factory;
    }

    public String getName() {
        return label;
    }

    public Role createRole() {
        return factory.get();
    }
}
