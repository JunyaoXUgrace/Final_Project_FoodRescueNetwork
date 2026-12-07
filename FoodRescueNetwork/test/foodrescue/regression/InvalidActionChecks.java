package foodrescue.regression;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.EnterpriseType;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.AdministrationService;
import foodrescue.service.DonationService;
import foodrescue.service.FoodBankService;
import foodrescue.service.LogisticsService;
import java.math.BigDecimal;
import java.time.Instant;
import static foodrescue.regression.Checks.*;

/**
 * Invalid-action scenarios from the proposal that go through the services:
 * duplicate, blocked and expired claims, distribution requests above the
 * available pounds, and the donor name staying in step with its enterprise.
 */
final class InvalidActionChecks {

    private InvalidActionChecks() {
    }

    static void run(EcoSystem system) {
        claims(system);
        distributionLimits(system);
        donorNames(system);
    }

    private static void claims(EcoSystem system) {
        UserAccount manager = account(system, "donor.manager");
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount inventory = account(system, "inventory.staff");
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        DonationService donations = new DonationService(system);
        FoodBankService bank = new FoodBankService(system);
        Instant tomorrow = Instant.now().plusSeconds(86_400);
        owner.getDonorProfile().recordDecision(true);

        FoodListing bread = donations.publishListing(manager, "Bread", "Bakery", BigDecimal.TEN, tomorrow);
        rejects(() -> bank.claimListing(manager, bread), "A Donor Manager cannot claim food");
        rejects(() -> bank.claimListing(inventory, bread), "Only the Food Bank Coordinator can claim");
        that(bread.getStatus() == FoodListing.Status.AVAILABLE && bread.getClaim() == null,
                "Rejected claims leave the listing available");
        ClaimRequest claim = bank.claimListing(coordinator, bread);
        that(bread.getClaim() == claim && bread.getStatus() == FoodListing.Status.CLAIMED,
                "The first claim is recorded");
        rejects(() -> bank.claimListing(coordinator, bread), "A duplicate claim is rejected");
        that(bread.getClaim() == claim, "A duplicate claim keeps the original claim");
        rejects(() -> bank.claimListing(coordinator, null), "A missing listing cannot be claimed");

        FoodListing soup = donations.publishListing(manager, "Soup", "Canned Goods", BigDecimal.ONE, tomorrow);
        soup.setBlocked(true);
        rejects(() -> bank.claimListing(coordinator, soup), "Blocked food cannot be claimed");
        that(soup.getClaim() == null && soup.getStatus() == FoodListing.Status.AVAILABLE,
                "A blocked listing stays unclaimed");

        FoodListing milk = donations.publishListing(manager, "Milk", "Dairy", BigDecimal.ONE,
                Instant.now().plusMillis(300));
        pause(600);
        rejects(() -> bank.claimListing(coordinator, milk), "Expired food cannot be claimed");
        that(milk.getClaim() == null, "An expired listing stays unclaimed");

        FoodListing rolls = donations.publishListing(manager, "Rolls", "Bakery", BigDecimal.ONE, tomorrow);
        owner.getDonorProfile().recordDecision(false);
        rejects(() -> bank.claimListing(coordinator, rolls), "A donor that is no longer approved cannot be claimed");
        owner.getDonorProfile().recordDecision(true);
        that(rolls.getClaim() == null, "The listing of an unapproved donor stays unclaimed");
    }

    private static void distributionLimits(EcoSystem system) {
        UserAccount manager = account(system, "donor.manager");
        UserAccount prep = account(system, "prep.staff");
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount inventory = account(system, "inventory.staff");
        UserAccount distribution = account(system, "distribution.staff");
        UserAccount dispatcher = account(system, "dispatcher");
        UserAccount driver = account(system, "driver");
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        DonationService donations = new DonationService(system);
        FoodBankService bank = new FoodBankService(system);
        LogisticsService logistics = new LogisticsService(system);
        owner.getDonorProfile().recordDecision(true);

        FoodListing rice = donations.publishListing(manager, "Rice", "Grains", new BigDecimal("12.50"),
                Instant.now().plusSeconds(86_400));
        bank.claimListing(coordinator, rice);
        donations.markReadyForPickup(prep, rice);
        PickupRequest pickup = bank.requestPickup(coordinator, rice, dispatcher.getOrganization());
        logistics.assignDriver(dispatcher, pickup, logistics.getDrivers(dispatcher).get(0));
        logistics.markPickedUp(driver, pickup);
        logistics.markDelivered(driver, pickup);
        InventoryBatch batch = bank.confirmReceipt(inventory, pickup);

        rejects(() -> bank.requestDistribution(distribution, batch, "Pantry", new BigDecimal("12.51")),
                "A request above the received pounds is rejected");
        rejects(() -> bank.requestDistribution(distribution, batch, "Pantry", BigDecimal.ZERO),
                "A zero quantity is rejected");
        rejects(() -> bank.requestDistribution(distribution, batch, "Pantry", new BigDecimal("-1")),
                "A negative quantity is rejected");
        rejects(() -> bank.requestDistribution(distribution, batch, " ", BigDecimal.ONE),
                "A blank program name is rejected");
        rejects(() -> bank.requestDistribution(inventory, batch, "Pantry", BigDecimal.ONE),
                "Only Distribution Staff request quantities");
        that(batch.getDistributionRequests().isEmpty(), "Rejected requests leave no records behind");

        DistributionRequest all = bank.requestDistribution(distribution, batch, "Pantry", new BigDecimal("12.50"));
        that(all.getStatus() == RequestStatus.PENDING, "A request for exactly the available pounds is accepted");
        bank.reserve(inventory, all, "Approved");
        rejects(() -> bank.requestDistribution(distribution, batch, "Another Pantry", new BigDecimal("0.01")),
                "Nothing is left to request once everything is reserved");
        that(batch.getAvailableLbs().signum() == 0 && batch.getDistributionRequests().size() == 1,
                "A full reservation leaves no available pounds and one request");
    }

    private static void donorNames(EcoSystem system) {
        UserAccount supervisor = account(system, "system.admin");
        AdministrationService admin = new AdministrationService(system);
        Network boston = system.getNetworks().get(0);

        // A donor created through System Admin shares its enterprise's name and keeps following it.
        Enterprise created = admin.createEnterprise(supervisor, boston, EnterpriseType.FOOD_DONOR,
                "Sync Bakery", "9 Elm Street");
        FoodDonorEnterprise synced = (FoodDonorEnterprise) created;
        that(synced.getDonorProfile().getName().equals("Sync Bakery"), "A new donor starts with its enterprise name");
        admin.renameEnterprise(supervisor, synced, "Sync Bakery Two");
        that(synced.getName().equals("Sync Bakery Two")
                && synced.getDonorProfile().getName().equals("Sync Bakery Two"),
                "Renaming the enterprise renames the donor too");
        admin.updateEnterpriseDetails(supervisor, synced, "Sync Bakery Three", "10 Elm Street");
        that(synced.getDonorProfile().getName().equals("Sync Bakery Three")
                && synced.getDonorProfile().getAddress().equals("10 Elm Street"),
                "Updating the details renames the donor and changes its address");
        rejects(() -> admin.updateEnterpriseDetails(supervisor, synced, "Sync Bakery Four", "  "),
                "A blank address rejects the whole update");
        that(synced.getName().equals("Sync Bakery Three")
                && synced.getDonorProfile().getName().equals("Sync Bakery Three"),
                "A rejected update changes neither name");

        // A donor with its own business name keeps it when the enterprise is renamed.
        FoodDonorEnterprise demo = (FoodDonorEnterprise) account(system, "donor.manager").getEnterprise();
        String business = demo.getDonorProfile().getName();
        that(!business.equals(demo.getName()), "The demo donor has its own business name");
        admin.renameEnterprise(supervisor, demo, "Renamed Donor Enterprise");
        that(demo.getName().equals("Renamed Donor Enterprise") && demo.getDonorProfile().getName().equals(business),
                "An independently named donor keeps its business name");
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Interrupted while waiting for a listing to expire");
        }
    }
}
