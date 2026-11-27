package foodrescue.config;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.DriverProfile;
import java.util.Arrays;

/** Shared Component — Ownership TBD. Creates demo data for first launch and reproducible tests. */
public final class ConfigureSystem {
    private ConfigureSystem() { }

    public static EcoSystem create() {
        EcoSystem system = new EcoSystem();
        Network boston = system.createNetwork("Boston Network");
        DonorProfile donor = new DonorProfile(system.nextId("DONOR"), "Harbor Street Bakery",
                "18 Harbor Street, Boston, MA");
        FoodDonorEnterprise donors = new FoodDonorEnterprise(boston, "Food Donor Enterprise", donor);
        FoodBankEnterprise bank = new FoodBankEnterprise(boston, "Food Bank Enterprise");
        VolunteerLogisticsEnterprise logistics = new VolunteerLogisticsEnterprise(boston, "Volunteer Logistics Enterprise");
        CityHealthDepartmentEnterprise health = new CityHealthDepartmentEnterprise(boston, "City Health Department Enterprise");
        boston.addEnterprise(donors);
        boston.addEnterprise(bank);
        boston.addEnterprise(logistics);
        boston.addEnterprise(health);

        char[] demoPassword = "RescueDemo!26".toCharArray();
        try {
            system.createAccount("system.admin", demoPassword, "Boston System Admin", RoleType.SYSTEM_ADMIN, null);
            createAdmin(donors, "donor.admin", demoPassword);
            createAdmin(bank, "bank.admin", demoPassword);
            createAdmin(logistics, "logistics.admin", demoPassword);
            createAdmin(health, "health.admin", demoPassword);

            createStaff(donors, RoleType.DONOR_MANAGER, "donor.manager", "Sam Rivera", demoPassword);
            createStaff(donors, RoleType.PREPARATION_STAFF, "prep.staff", "Jo Lane", demoPassword);
            createStaff(bank, RoleType.FOOD_BANK_COORDINATOR, "bank.coordinator", "Morgan Reed", demoPassword);
            createStaff(bank, RoleType.INVENTORY_STAFF, "inventory.staff", "Taylor Moss", demoPassword);
            createStaff(bank, RoleType.DISTRIBUTION_STAFF, "distribution.staff", "Alex Finch", demoPassword);
            createStaff(logistics, RoleType.DISPATCHER, "dispatcher", "Blair Chen", demoPassword);
            UserAccount driver = createStaff(logistics, RoleType.DRIVER, "driver", "Robin Ellis", demoPassword);
            logistics.addDriver(new DriverProfile(system.nextId("DRIVER"), driver, "617-555-0146"));
            createStaff(health, RoleType.APPROVAL_OFFICER, "approval.officer", "Casey Brooks", demoPassword);
            createStaff(health, RoleType.INSPECTOR, "inspector", "Jordan Lee", demoPassword);
            createStaff(health, RoleType.COMPLIANCE_OFFICER, "compliance.officer", "Riley Ward", demoPassword);
        } finally {
            Arrays.fill(demoPassword, '\0');
        }

        StarterScenario.populate(system);
        return system;
    }

    private static void createAdmin(Enterprise enterprise, String username, char[] password) {
        enterprise.getNetwork().getEcoSystem().createAccount(username, password, enterprise.getName() + " Admin",
                RoleType.ENTERPRISE_ADMIN, enterprise.getAdminOrganization());
    }

    private static UserAccount createStaff(Enterprise enterprise, RoleType role, String username,
                                           String displayName, char[] password) {
        Organization organization = enterprise.getOrganizations().stream()
                .filter(org -> org.supports(role))
                .findFirst().orElseThrow();
        return enterprise.getNetwork().getEcoSystem().createAccount(username, password, displayName, role, organization);
    }
}
