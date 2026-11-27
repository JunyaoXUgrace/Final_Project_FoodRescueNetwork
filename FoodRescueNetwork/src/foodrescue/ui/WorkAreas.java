package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.admin.EnterpriseAdminWorkArea;
import foodrescue.ui.admin.SystemAdminWorkArea;
import foodrescue.ui.bank.DistributionStaffWorkArea;
import foodrescue.ui.bank.FoodBankCoordinatorWorkArea;
import foodrescue.ui.bank.InventoryStaffWorkArea;
import foodrescue.ui.donor.DonorManagerWorkArea;
import foodrescue.ui.donor.PreparationStaffWorkArea;
import foodrescue.ui.health.ApprovalOfficerWorkArea;
import foodrescue.ui.health.ComplianceOfficerWorkArea;
import foodrescue.ui.health.InspectorWorkArea;
import foodrescue.ui.logistics.DispatcherWorkArea;
import foodrescue.ui.logistics.DriverWorkArea;
import javax.swing.JPanel;

/** Selects a dedicated role panel after authentication. */
public final class WorkAreas {
    private WorkAreas() {}

    public static JPanel create(EcoSystem system, UserAccount account) {
        return switch (account.getRole().getType()) {
            case SYSTEM_ADMIN -> new SystemAdminWorkArea(system, account);
            case ENTERPRISE_ADMIN -> new EnterpriseAdminWorkArea(system, account);
            case DONOR_MANAGER -> new DonorManagerWorkArea(system, account);
            case PREPARATION_STAFF -> new PreparationStaffWorkArea(system, account);
            case FOOD_BANK_COORDINATOR -> new FoodBankCoordinatorWorkArea(system, account);
            case INVENTORY_STAFF -> new InventoryStaffWorkArea(system, account);
            case DISTRIBUTION_STAFF -> new DistributionStaffWorkArea(system, account);
            case DISPATCHER -> new DispatcherWorkArea(system, account);
            case DRIVER -> new DriverWorkArea(system, account);
            case APPROVAL_OFFICER -> new ApprovalOfficerWorkArea(system, account);
            case INSPECTOR -> new InspectorWorkArea(system, account);
            case COMPLIANCE_OFFICER -> new ComplianceOfficerWorkArea(system, account);
        };
    }
}
