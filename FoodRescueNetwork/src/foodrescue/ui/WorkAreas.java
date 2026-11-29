package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.ui.admin.EnterpriseAdminWorkAreaJPanel;
import foodrescue.ui.admin.SystemAdminWorkAreaJPanel;
import foodrescue.ui.bank.DistributionStaffWorkAreaJPanel;
import foodrescue.ui.bank.FoodBankCoordinatorWorkAreaJPanel;
import foodrescue.ui.bank.InventoryStaffWorkAreaJPanel;
import foodrescue.ui.donor.DonorManagerWorkAreaJPanel;
import foodrescue.ui.donor.PreparationStaffWorkAreaJPanel;
import foodrescue.ui.health.ApprovalOfficerWorkAreaJPanel;
import foodrescue.ui.health.ComplianceOfficerWorkAreaJPanel;
import foodrescue.ui.health.InspectorWorkAreaJPanel;
import foodrescue.ui.logistics.DispatcherWorkAreaJPanel;
import foodrescue.ui.logistics.DriverWorkAreaJPanel;
import javax.swing.JPanel;

/** Selects a dedicated role panel after authentication. */
public final class WorkAreas {
    private WorkAreas() {}

    public static JPanel create(EcoSystem system, UserAccount account) {
        return switch (account.getRole().getType()) {
            case SYSTEM_ADMIN -> new SystemAdminWorkAreaJPanel(system, account);
            case ENTERPRISE_ADMIN -> new EnterpriseAdminWorkAreaJPanel(system, account);
            case DONOR_MANAGER -> new DonorManagerWorkAreaJPanel(system, account);
            case PREPARATION_STAFF -> new PreparationStaffWorkAreaJPanel(system, account);
            case FOOD_BANK_COORDINATOR -> new FoodBankCoordinatorWorkAreaJPanel(system, account);
            case INVENTORY_STAFF -> new InventoryStaffWorkAreaJPanel(system, account);
            case DISTRIBUTION_STAFF -> new DistributionStaffWorkAreaJPanel(system, account);
            case DISPATCHER -> new DispatcherWorkAreaJPanel(system, account);
            case DRIVER -> new DriverWorkAreaJPanel(system, account);
            case APPROVAL_OFFICER -> new ApprovalOfficerWorkAreaJPanel(system, account);
            case INSPECTOR -> new InspectorWorkAreaJPanel(system, account);
            case COMPLIANCE_OFFICER -> new ComplianceOfficerWorkAreaJPanel(system, account);
        };
    }
}
