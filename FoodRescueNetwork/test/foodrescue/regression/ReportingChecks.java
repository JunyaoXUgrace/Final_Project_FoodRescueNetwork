package foodrescue.regression;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.UserAccount;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.WasteRecord;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.service.LogisticsService;
import foodrescue.service.NetworkReportingService;
import foodrescue.service.ReportingService.Summary;
import foodrescue.service.WorkRoutingService;
import java.math.BigDecimal;
import java.time.Instant;
import static foodrescue.regression.Checks.*;

/** The system report counts each donation, trip, distribution and discard exactly once. */
final class ReportingChecks {
    static void run(EcoSystem system) {
        NetworkReportingService reports = new NetworkReportingService();
        UserAccount inventory = account(system, "inventory.staff");
        UserAccount distribution = account(system, "distribution.staff");
        UserAccount manager = account(system, "donor.manager");
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount dispatcher = account(system, "dispatcher");
        FoodBankEnterprise bank = (FoodBankEnterprise) inventory.getEnterprise();
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        VolunteerLogisticsEnterprise logistics = (VolunteerLogisticsEnterprise) dispatcher.getEnterprise();
        WorkRoutingService routing = new WorkRoutingService(system);
        FoodBankService bankService = new FoodBankService(system);

        totals(reports.summarize(system), "0", "0", "0", "0", 0, "A new system reports no activity");

        owner.getDonorProfile().recordDecision(true);
        FoodListing listing = new FoodListing(system.nextId("LIST"), owner.getDonorProfile(), "Bread",
                "Bakery", new BigDecimal("10.50"), Instant.now().plusSeconds(86_400));
        owner.addListing(listing);
        ClaimRequest claim = new ClaimRequest(system.nextId("REQ"), coordinator, manager.getOrganization(), listing);
        listing.markClaimed(claim);
        routing.submit(claim);
        listing.markReadyForPickup();
        PickupRequest pickup = new PickupRequest(system.nextId("REQ"), coordinator, dispatcher.getOrganization(), listing);
        routing.submit(pickup);
        totals(reports.summarize(system), "0", "0", "0", "0", 0, "A requested pickup is not yet completed");
        that(reports.pickupsByStatus(system).get(RequestStatus.REQUESTED) == 1L, "Requested pickup is counted once");

        new LogisticsService(system).assignDriver(dispatcher, pickup, logistics.getDrivers().get(0));
        pickup.markPickedUp();
        totals(reports.summarize(system), "0", "0", "0", "0", 0, "A trip in progress is not delivered");
        pickup.markDelivered();
        totals(reports.summarize(system), "0", "10.50", "0", "0", 1,
                "Delivery counts once, but donated waits for the food bank's receipt");

        InventoryBatch batch = bankService.confirmReceipt(inventory, pickup);
        totals(reports.summarize(system), "10.50", "10.50", "0", "0", 1,
                "Receipt counts as donated and does not count the delivery twice");
        that(reports.pickupsByStatus(system).get(RequestStatus.DELIVERED) == 1L, "Delivered pickup is counted once");

        DistributionRequest request = new DistributionRequest(system.nextId("REQ"), distribution,
                inventory.getOrganization(), batch, "Community supper", new BigDecimal("4.00"));
        routing.submit(request);
        bankService.reserve(inventory, request, "Approved");
        totals(reports.summarize(system), "10.50", "10.50", "0", "0", 1, "A reservation is not a distribution");
        bankService.deduct(distribution, request);
        totals(reports.summarize(system), "10.50", "10.50", "4.00", "0", 1, "Completed distribution counts once");

        bank.addWasteRecord(new WasteRecord(system.nextId("WASTE"), batch, new BigDecimal("6.50"), "Spoiled"));
        Summary finalSummary = reports.summarize(system);
        totals(finalSummary, "10.50", "10.50", "4.00", "6.50", 1, "Recorded waste counts once");
        that(reports.summarize(system).equals(finalSummary), "Running the report twice changes nothing");

        var rows = reports.foodBankRows(system);
        that(rows.size() == 1 && rows.get(0).receivedLbs().compareTo(new BigDecimal("10.50")) == 0
                && rows.get(0).remainingLbs().compareTo(BigDecimal.ZERO) == 0, "Food bank row balances to zero remaining");

        PickupRequest failed = new PickupRequest(system.nextId("REQ"), coordinator, dispatcher.getOrganization(), listing);
        routing.submit(failed);
        new LogisticsService(system).assignDriver(dispatcher, failed, logistics.getDrivers().get(0));
        failed.fail("Wrong address");
        totals(reports.summarize(system), "10.50", "10.50", "4.00", "6.50", 1, "A failed trip is not completed");
        that(reports.pickupsByStatus(system).get(RequestStatus.FAILED) == 1L, "Failed pickup is counted once");
    }

    private static void totals(Summary summary, String donated, String delivered, String distributed,
                               String waste, long completed, String expectation) {
        that(summary.donatedLbs().compareTo(new BigDecimal(donated)) == 0
                && summary.deliveredLbs().compareTo(new BigDecimal(delivered)) == 0
                && summary.distributedLbs().compareTo(new BigDecimal(distributed)) == 0
                && summary.wasteLbs().compareTo(new BigDecimal(waste)) == 0
                && summary.completedPickups() == completed, expectation + " (got " + summary + ")");
    }
}