package foodrescue.regression;

import foodrescue.config.ConfigureSystem;
import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.EnterpriseType;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.RequestType;
import foodrescue.service.AdministrationService;
import foodrescue.service.AuthenticationService;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static foodrescue.regression.Checks.*;

/**
 * Offline PR checks. Each group starts with its own Boston fixture.
 */
public final class SharedBaseRegression {

    private static final Map<String, RoleType> DEMO_ROLES = Map.ofEntries(
            Map.entry("system.admin", RoleType.SYSTEM_ADMIN),
            Map.entry("donor.admin", RoleType.ENTERPRISE_ADMIN),
            Map.entry("bank.admin", RoleType.ENTERPRISE_ADMIN),
            Map.entry("logistics.admin", RoleType.ENTERPRISE_ADMIN),
            Map.entry("health.admin", RoleType.ENTERPRISE_ADMIN),
            Map.entry("donor.manager", RoleType.DONOR_MANAGER),
            Map.entry("prep.staff", RoleType.PREPARATION_STAFF),
            Map.entry("bank.coordinator", RoleType.FOOD_BANK_COORDINATOR),
            Map.entry("inventory.staff", RoleType.INVENTORY_STAFF),
            Map.entry("distribution.staff", RoleType.DISTRIBUTION_STAFF),
            Map.entry("dispatcher", RoleType.DISPATCHER),
            Map.entry("driver", RoleType.DRIVER),
            Map.entry("approval.officer", RoleType.APPROVAL_OFFICER),
            Map.entry("inspector", RoleType.INSPECTOR),
            Map.entry("compliance.officer", RoleType.COMPLIANCE_OFFICER));

    private SharedBaseRegression() {
    }

    public static void main(String[] args) throws java.io.IOException {
        EcoSystem starter = ConfigureSystem.create();
        hierarchy(starter);
        System.out.println("PASS  Boston hierarchy and account membership");
        authentication(starter);
        System.out.println("PASS  Login, disabled accounts and admin permissions");
        seededHandoffs(starter);
        System.out.println("PASS  Seeded donor approval and inspection share the same applicant");
        ListingChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Donor editing and food safety");
        DonationServiceChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Donor publication, approval validation and pickup readiness");
        RoutingChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Dispatch, personal driver inbox and request identity");
        StockChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Receipt, reservations, release and one-time deduction");
        ReportingChecks.run(ConfigureSystem.create());
        System.out.println("PASS  System report counts each transaction once");
        InvalidActionChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Duplicate, blocked and expired claims, distribution limits and donor name sync");
        FakerChecks.run();
        System.out.println("PASS  Bundled Java Faker and regex generation");
        AdminChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Admin CRUD, permissions and protected record history");
        FoundationChecks.run();
        System.out.println("PASS  Profiles, password policy and Boston daylight-saving transitions");
        PersistenceChecks.run(ConfigureSystem.create());
        System.out.println("PASS  Local save/load, account credentials, identity and next ID");
    }

    private static void hierarchy(EcoSystem system) {
        that(system.getNetworks().size() == 1, "One seeded network");
        Network boston = system.getNetworks().get(0);
        that(boston.getEcoSystem() == system && boston.getName().equals("Boston Network"), "Shared Boston root");
        that(boston.getEnterprises().size() == 4, "Four Boston enterprises");
        Set<EnterpriseType> types = EnumSet.noneOf(EnterpriseType.class);
        Set<RoleType> roles = EnumSet.noneOf(RoleType.class);
        Set<String> ids = new HashSet<>();
        ids.add(boston.getId());
        for (Enterprise enterprise : boston.getEnterprises()) {
            that(enterprise.getNetwork() == boston && types.add(enterprise.getType()), "Distinct enterprise in Boston");
            that(ids.add(enterprise.getId()), "Unique enterprise ID");
            that(enterprise.getOrganizations().size() == 2, "Two operational organizations per enterprise");
            Organization admin = enterprise.getAdminOrganization();
            that(admin.getEnterprise() == enterprise && admin.supports(RoleType.ENTERPRISE_ADMIN)
                    && !enterprise.getOrganizations().contains(admin), "Separate admin office");
            that(ids.add(admin.getId()), "Unique admin office ID");
            for (Organization org : enterprise.getOrganizations()) {
                that(org.getEnterprise() == enterprise && ids.add(org.getId()), "Organization parent and identity");
                for (UserAccount user : org.getAccounts()) {
                    that(user.getOrganization() == org && org.supports(user.getRole().getType()), "Account membership");
                    roles.add(user.getRole().getType());
                }
            }
        }
        Set<RoleType> expected = EnumSet.allOf(RoleType.class);
        expected.remove(RoleType.SYSTEM_ADMIN);
        expected.remove(RoleType.ENTERPRISE_ADMIN);
        that(roles.size() == 10 && roles.equals(expected), "Ten distinct operational roles");
        that(RequestType.values().length >= 6, "At least six work-request types");
        for (UserAccount user : system.getAccounts()) {
            that(ids.add(user.getId()), "Unique account ID");
        }
    }

    private static void authentication(EcoSystem system) {
        AuthenticationService auth = new AuthenticationService(system);
        UserAccount staff = account(system, "inventory.staff");
        char[] password = staff.getUsername().toCharArray();
        try {
            for (var entry : DEMO_ROLES.entrySet()) {
                UserAccount user = account(system, entry.getKey());
                that(user.getRole().getType() == entry.getValue(), "Registered demo role for " + entry.getKey());
                String name = user.getUsername().toUpperCase(Locale.ROOT);
                that(auth.authenticate(name, user.getUsername().toCharArray()).orElseThrow() == user,
                        "Login opens the registered demo account " + name);
            }
            that(auth.authenticate(staff.getUsername(), "incorrect".toCharArray()).isEmpty(), "Invalid password");
            that(auth.authenticate(staff.getUsername(), "dispatcher".toCharArray()).isEmpty(),
                    "A different demo account's password is rejected");
            that(auth.authenticate("unknown.user", password).isEmpty(), "Unknown user");
            staff.setActive(false);
            that(auth.authenticate(staff.getUsername(), password).isEmpty(), "Disabled user");
            staff.setActive(true);
            rejects(() -> system.createAccount(" Inventory.Staff ", password, "Duplicate", RoleType.INVENTORY_STAFF,
                    staff.getOrganization()), "Case-insensitive username collision");
            rejects(() -> system.createAccount("new.driver", password, "Driver", RoleType.DRIVER,
                    staff.getOrganization()), "Driver cannot belong to Food Intake");
            AdministrationService admins = new AdministrationService(system);
            UserAccount driver = account(system, "driver");
            rejects(() -> system.createAccount("driver.two", "driver.two".toCharArray(), "Test Driver", RoleType.DRIVER,
                    driver.getOrganization()), "Regular account creation enforces the minimum password length");
            rejects(() -> admins.resetPassword(account(system, "logistics.admin"), driver, "driver".toCharArray()),
                    "A short seed password is not valid for a password reset");
            that(admins.visibleAccounts(account(system, "system.admin")).equals(system.getAccounts()), "System Admin scope");
            for (Enterprise enterprise : system.getNetworks().get(0).getEnterprises()) {
                UserAccount admin = enterprise.getAdminOrganization().getAccounts().get(0);
                Set<UserAccount> expected = new HashSet<>();
                for (UserAccount member : system.getAccounts()) {
                    if (member.getEnterprise() == enterprise) {
                        expected.add(member);
                    }
                }
                that(Set.copyOf(admins.visibleAccounts(admin)).equals(expected), "Enterprise Admin directory scope");
            }
            rejects(() -> admins.visibleAccounts(staff), "Operational role lacks admin rights");
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static void seededHandoffs(EcoSystem system) {
        UserAccount donor = account(system, "donor.manager");
        UserAccount officer = account(system, "approval.officer");
        UserAccount inspector = account(system, "inspector");
        UserAccount compliance = account(system, "compliance.officer");
        DonorApprovalRequest approval = (DonorApprovalRequest) officer.getOrganization()
                .getWorkQueue().getInboxFor(officer).get(0);
        InspectionRequest inspection = (InspectionRequest) inspector.getOrganization()
                .getWorkQueue().getInboxFor(inspector).get(0);
        that(donor.getEnterprise() != officer.getEnterprise() && officer.getEnterprise() == inspector.getEnterprise()
                && officer.getOrganization() != inspector.getOrganization(), "Two different handoffs");
        that(donor.getWorkQueue().find(approval.getId()).orElseThrow() == approval, "Same approval on both sides");
        that(officer.getWorkQueue().find(inspection.getId()).orElseThrow() == inspection, "Same inspection on both sides");
        that(approval.getDonor() == inspection.getDonor(), "Both requests link the same applicant");
        that(approval.getStatus() == RequestStatus.PENDING && inspection.getStatus() == RequestStatus.REQUESTED,
                "Initial request statuses");
        that(compliance.getOrganization().getWorkQueue().getInboxFor(compliance).isEmpty(), "Inspector-only request");
        inspection.complete(InspectionRequest.Result.PASS, "Fixture inspection completed");
        that(officer.getWorkQueue().find(inspection.getId()).orElseThrow().getStatus() == RequestStatus.COMPLETED,
                "Sender sees the receiver's update");
        rejects(() -> inspection.complete(InspectionRequest.Result.FAIL, "Duplicate"), "Second inspection decision");
    }
}
