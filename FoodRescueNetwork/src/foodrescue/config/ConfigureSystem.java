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

/** Shared Component — Ownership TBD. Creates demo data for first launch and reproducible tests. */
public final class ConfigureSystem {
    private ConfigureSystem() { }

    public static EcoSystem create() {
        EcoSystem.DemoSetup demo = new EcoSystem.DemoSetup();
        EcoSystem system = demo.getSystem();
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

        demo.createAccount("system.admin", "Boston System Admin", RoleType.SYSTEM_ADMIN, null);
        createAdmin(demo, donors, "donor.admin");
        createAdmin(demo, bank, "bank.admin");
        createAdmin(demo, logistics, "logistics.admin");
        createAdmin(demo, health, "health.admin");

        createStaff(demo, donors, RoleType.DONOR_MANAGER, "donor.manager", "Sam Rivera");
        createStaff(demo, donors, RoleType.PREPARATION_STAFF, "prep.staff", "Jo Lane");
        createStaff(demo, bank, RoleType.FOOD_BANK_COORDINATOR, "bank.coordinator", "Morgan Reed");
        createStaff(demo, bank, RoleType.INVENTORY_STAFF, "inventory.staff", "Taylor Moss");
        createStaff(demo, bank, RoleType.DISTRIBUTION_STAFF, "distribution.staff", "Alex Finch");
        createStaff(demo, logistics, RoleType.DISPATCHER, "dispatcher", "Blair Chen");
        UserAccount driver = createStaff(demo, logistics, RoleType.DRIVER, "driver", "Robin Ellis");
        logistics.addDriver(new DriverProfile(system.nextId("DRIVER"), driver, "617-555-0146"));
        createStaff(demo, health, RoleType.APPROVAL_OFFICER, "approval.officer", "Casey Brooks");
        createStaff(demo, health, RoleType.INSPECTOR, "inspector", "Jordan Lee");
        createStaff(demo, health, RoleType.COMPLIANCE_OFFICER, "compliance.officer", "Riley Ward");

        StarterScenario.populate(system);
        return system;
    }

    private static void createAdmin(EcoSystem.DemoSetup demo, Enterprise enterprise, String username) {
        demo.createAccount(username, enterprise.getName() + " Admin",
                RoleType.ENTERPRISE_ADMIN, enterprise.getAdminOrganization());
    }

    private static UserAccount createStaff(EcoSystem.DemoSetup demo, Enterprise enterprise, RoleType role,
                                           String username, String displayName) {
        Organization organization = enterprise.getOrganizations().stream()
                .filter(org -> org.supports(role))
                .findFirst().orElseThrow();
        return demo.createAccount(username, displayName, role, organization);
    }
}
