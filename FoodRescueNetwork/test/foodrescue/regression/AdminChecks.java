package foodrescue.regression;

import foodrescue.model.*;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.organization.FoodIntakeOrganization;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.service.AdministrationService;
import foodrescue.service.AuthenticationService;
import foodrescue.service.WorkRoutingService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static foodrescue.regression.Checks.*;

/**
 * Neelaveni Ambati and Eda Imer share these admin boundaries with all business
 * record owners.
 */
final class AdminChecks {

    private AdminChecks() {
    }

    static void run(EcoSystem system) {
        AdministrationService admin = new AdministrationService(system);
        UserAccount supervisor = account(system, "system.admin");
        UserAccount bankAdmin = account(system, "bank.admin");
        Network network = admin.createNetwork(supervisor, "Training");
        String networkId = network.getId();
        admin.renameNetwork(supervisor, network, "Boston West");
        that(network.getId().equals(networkId) && admin.visibleNetworks(supervisor).contains(network)
                && network.getName().equals("Boston West"), "Network update preserves identity");

        FoodBankEnterprise bank = admin.createEnterprise(supervisor, new FoodBankEnterprise(network, "Training bank"));
        String bankId = bank.getId();
        admin.renameEnterprise(supervisor, bank, "West Bank");
        that(bank.getId().equals(bankId) && bank.getName().equals("West Bank")
                && admin.visibleEnterprises(supervisor, network).equals(List.of(bank)), "Enterprise CRUD scope");
        rejects(() -> admin.deleteNetwork(supervisor, network), "A network cannot orphan a registered enterprise");

        char[] password = "LocalTraining!27".toCharArray();
        UserProfile profile = new UserProfile("Morgan Lane", "morgan@example.org", "617-555-0142");
        UserAccount westAdmin = admin.createAccount(supervisor, "west.admin", password, profile,
                RoleType.ENTERPRISE_ADMIN, bank.getAdminOrganization());
        rejects(() -> admin.deleteEnterprise(supervisor, bank), "An enterprise must retain its admin accounts");
        that(admin.visibleNetworks(westAdmin).equals(List.of(network)), "Enterprise Admin sees own network");
        rejects(() -> admin.visibleEnterprises(bankAdmin, network), "Foreign network access");
        rejects(() -> admin.createNetwork(westAdmin, "Forbidden"), "Enterprise Admin cannot create networks");
        rejects(() -> admin.renameEnterprise(westAdmin, bank, "Escalation"), "Cannot edit own enterprise record");

        FoodIntakeOrganization intake = admin.createOrganization(westAdmin, new FoodIntakeOrganization(bank), "West Intake");
        admin.renameOrganization(westAdmin, intake, "Intake B");
        that(admin.visibleOrganizations(westAdmin, bank).contains(intake) && intake.getName().equals("Intake B"),
                "Organization is renamed in its enterprise");
        rejects(() -> admin.renameOrganization(bankAdmin, intake, "Foreign"), "Foreign operational organization");
        rejects(() -> admin.deleteOrganization(westAdmin, bank.getAdminOrganization()), "Dedicated admin office");
        rejects(() -> admin.createOrganization(westAdmin, intake, "Side effect"), "Already registered organization");
        that(intake.getName().equals("Intake B"), "Rejected creation did not rename an existing organization");
        rejects(() -> admin.createAccount(westAdmin, "new.admin", password, profile, RoleType.ENTERPRISE_ADMIN,
                bank.getAdminOrganization()), "Enterprise Admin cannot mint an administrator");
        rejects(() -> admin.createAccount(supervisor, "root.two", password, profile, RoleType.SYSTEM_ADMIN, null),
                "Admin workflow never creates another System Admin");
        rejects(() -> admin.createAccount(supervisor, "new.staff", password, profile, RoleType.INVENTORY_STAFF, intake),
                "System Admin manages enterprise-admin accounts");
        rejects(() -> admin.createAccount(westAdmin, "west.driver", password, profile, RoleType.DRIVER, intake),
                "Role is incompatible with organization");

        UserAccount staff = admin.createAccount(westAdmin, "west.inventory", password, profile, RoleType.INVENTORY_STAFF, intake);
        String staffId = staff.getId();
        UserProfile revised = new UserProfile("Morgan Reed", "reed@example.org", "617-555-0129");
        admin.updateAccount(westAdmin, staff, revised, false);
        AuthenticationService auth = new AuthenticationService(system);
        that(staff.getId().equals(staffId) && staff.getProfile() == revised && !staff.isActive()
                && auth.authenticate(staff.getUsername(), password).isEmpty(), "Deactivate preserves profile and identity");
        rejects(() -> admin.updateAccount(bankAdmin, staff, profile, true), "Other enterprise cannot reactivate");
        rejects(() -> admin.updateAccount(westAdmin, westAdmin, revised, false), "No self admin updates");
        rejects(() -> admin.deleteOrganization(westAdmin, intake), "Inactive member still belongs to its organization");
        rejects(() -> admin.resetPassword(westAdmin, staff, "weak".toCharArray()), "Weak reset rejected");
        that(staff.verifiesPassword(password), "Invalid reset leaves original credential intact");
        admin.updateAccount(westAdmin, staff, revised, true);
        char[] replacement = "FreshCredential!27".toCharArray();
        admin.resetPassword(westAdmin, staff, replacement);
        that(auth.authenticate(staff.getUsername(), password).isEmpty()
                && auth.authenticate(staff.getUsername(), replacement).orElseThrow() == staff, "Reset changes credential");
        rejects(() -> admin.visibleAccounts(staff), "Operational user cannot view the admin directory");
        rejects(() -> admin.deleteAccount(westAdmin, account(system, "inventory.staff")), "Foreign account");
        admin.deleteAccount(westAdmin, staff);
        that(system.findAccount("west.inventory").isEmpty() && intake.getAccounts().isEmpty(), "Unreferenced staff removed");
        admin.deleteOrganization(westAdmin, intake);
        rejects(() -> admin.createAccount(westAdmin, "new.staff", password, profile, RoleType.INVENTORY_STAFF, intake),
                "Detached organization cannot receive accounts");

        admin.updateAccount(supervisor, westAdmin, revised, false);
        rejects(() -> admin.visibleAccounts(westAdmin), "Deactivated admin no longer has permissions");
        admin.deleteAccount(supervisor, westAdmin);
        admin.deleteEnterprise(supervisor, bank);
        that(network.getEnterprises().isEmpty(), "Pristine enterprise and its empty offices can be removed");
        rejects(() -> admin.renameEnterprise(supervisor, bank, "Detached"), "Detached enterprise");
        admin.deleteNetwork(supervisor, network);
        that(!system.getNetworks().contains(network), "Empty network removed");
        rejects(() -> admin.createEnterprise(supervisor, new FoodBankEnterprise(network, "Detached")),
                "Cannot create under a deleted network");
        Network foreign = new EcoSystem().createNetwork("Different ecosystem");
        rejects(() -> admin.renameNetwork(supervisor, foreign, "Boston"), "Cannot update a foreign network");
        historyGuards(system, admin, supervisor);
    }

    private static void historyGuards(EcoSystem system, AdministrationService admin, UserAccount supervisor) {
        UserAccount driver = account(system, "driver");
        rejects(() -> admin.deleteAccount(account(system, "logistics.admin"), driver), "Existing DriverProfile");
        UserAccount manager = account(system, "donor.manager");
        Enterprise donorEnterprise = manager.getEnterprise();
        String originalName = donorEnterprise.getName();
        String originalAddress = ((FoodDonorEnterprise) donorEnterprise)
                .getDonorProfile().getAddress();

        rejects(() -> admin.updateEnterpriseDetails(
                supervisor, donorEnterprise, "Changed Donor Name", "   "),
                "Invalid donor address rejects the entire enterprise update");

        that(donorEnterprise.getName().equals(originalName)
                && ((FoodDonorEnterprise) donorEnterprise).getDonorProfile()
                        .getAddress().equals(originalAddress),
                "Invalid donor address leaves both enterprise details unchanged");
        rejects(() -> admin.deleteAccount(account(system, "donor.admin"), manager), "Existing sent requests");

        // A pending inspection holds a donor reference even when the inspected enterprise has no local activity.
        Network boston = manager.getEnterprise().getNetwork();
        DonorProfile donor = new DonorProfile(system.nextId("DONOR"), "Second Bakery", "22 Oak St");
        FoodDonorEnterprise second = admin.createEnterprise(supervisor, new FoodDonorEnterprise(boston, "Second Donor", donor));
        UserAccount officer = account(system, "approval.officer");
        InspectionRequest external = new InspectionRequest(system.nextId("REQ"), officer,
                account(system, "inspector").getOrganization(), donor);
        new WorkRoutingService(system).submit(external);
        rejects(() -> admin.deleteEnterprise(supervisor, second), "City Health inspection references donor profile");

        // A published listing can retain its claim before the sender/receiver queues have been populated.
        UserAccount bankAdmin = account(system, "bank.admin");
        UserAccount coordinator = admin.createAccount(bankAdmin, "other.coordinator", "FreshCredential!27".toCharArray(),
                UserProfile.named("Loan Coordinator"), RoleType.FOOD_BANK_COORDINATOR,
                account(system, "bank.coordinator").getOrganization());
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        FoodListing listing = new FoodListing(system.nextId("LIST"), owner.getDonorProfile(), "Bread", "Bakery",
                BigDecimal.ONE, Instant.now().plusSeconds(3600));
        owner.addListing(listing);
        ClaimRequest claim = new ClaimRequest(system.nextId("REQ"), coordinator, manager.getOrganization(), listing);
        listing.markClaimed(claim);
        rejects(() -> admin.deleteAccount(bankAdmin, coordinator), "Unqueued but retained listing claim");
        that(listing.getClaim().getSender() == system.findAccount("other.coordinator").orElseThrow(), "Claim sender preserved");
    }
}
