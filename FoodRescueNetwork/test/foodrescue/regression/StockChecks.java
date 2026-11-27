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
import foodrescue.service.WorkRoutingService;
import java.math.BigDecimal;
import java.time.Instant;
import static foodrescue.regression.Checks.*;

final class StockChecks {
    static void run(EcoSystem system) {
        UserAccount inventory = account(system, "inventory.staff");
        UserAccount distribution = account(system, "distribution.staff");
        UserAccount manager = account(system, "donor.manager");
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount dispatcher = account(system, "dispatcher");
        FoodBankEnterprise bank = (FoodBankEnterprise) inventory.getEnterprise();
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        VolunteerLogisticsEnterprise logistics = (VolunteerLogisticsEnterprise) dispatcher.getEnterprise();
        WorkRoutingService routing = new WorkRoutingService(system);
        FoodBankService service = new FoodBankService(system);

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
        rejects(() -> service.confirmReceipt(inventory, pickup), "Cannot receive a requested pickup");
        new LogisticsService(system).assignDriver(dispatcher, pickup, logistics.getDrivers().get(0));
        pickup.markPickedUp();
        pickup.markDelivered();
        that(bank.getInventoryBatches().isEmpty(), "Driver delivery creates no batch");
        rejects(pickup::confirmReceipt, "Receipt flag cannot be set before inventory is registered");
        rejects(() -> service.confirmReceipt(coordinator, pickup), "Only Inventory Staff can receive");
        listing.setBlocked(true);
        rejects(() -> service.confirmReceipt(inventory, pickup), "Blocked food cannot be received");
        that(bank.getInventoryBatches().isEmpty() && !pickup.isReceiptConfirmed(), "Failed receipt is atomic");
        listing.setBlocked(false);
        InventoryBatch batch = service.confirmReceipt(inventory, pickup);
        rejects(() -> service.confirmReceipt(inventory, pickup), "Receipt retry creates no second batch");
        that(bank.getInventoryBatches().equals(java.util.List.of(batch)) && pickup.isReceiptConfirmed()
                && batch.getListing() == listing && batch.getSourcePickup() == pickup, "Unique canonical receipt");
        balance(batch, "10.50", "0", "10.50");

        DistributionRequest first = request(system, distribution, inventory, batch, "5.25");
        DistributionRequest second = request(system, distribution, inventory, batch, "3.75");
        rejects(() -> service.reserve(inventory, first, "Too early"), "Unrouted stock request");
        routing.submit(first);
        routing.submit(second);
        rejects(() -> new DistributionRequest(first.getId(), distribution, inventory.getOrganization(), batch,
                "Copied request", BigDecimal.ONE), "An ID cannot stand for two stock requests");
        rejects(() -> service.deduct(distribution, first), "Cannot complete a pending request");
        rejects(() -> service.reserve(distribution, first, "Wrong role"), "Inventory role required for approval");
        service.reserve(inventory, first, "Approved");
        rejects(() -> service.reserve(inventory, first, "Repeat"), "Cannot reserve a request twice");
        service.reserve(inventory, second, "Approved");
        balance(batch, "10.50", "9.00", "1.50");

        DistributionRequest oversized = request(system, distribution, inventory, batch, "2");
        routing.submit(oversized);
        rejects(() -> service.reserve(inventory, oversized, "Approve"), "Over-reservation");
        that(oversized.getStatus() == RequestStatus.PENDING && oversized.getDecisionNote() == null,
                "Insufficient stock leaves the request pending");
        service.release(inventory, oversized, "Insufficient stock");
        balance(batch, "10.50", "9.00", "1.50");

        listing.setBlocked(true);
        rejects(() -> service.deduct(distribution, first), "Safety hold prevents completion");
        service.release(inventory, second, "Food on hold");
        rejects(() -> service.release(inventory, second, "Repeat"), "Cannot release a reservation twice");
        that(first.getStatus() == RequestStatus.APPROVED && second.getStatus() == RequestStatus.REJECTED,
                "A rejected reservation leaves the other request intact");
        balance(batch, "10.50", "5.25", "5.25");
        listing.setBlocked(false);
        rejects(() -> service.deduct(inventory, first), "Distribution role required for confirmation");
        service.deduct(distribution, first);
        rejects(() -> service.deduct(distribution, first), "Completion cannot deduct a second time");
        rejects(() -> service.release(inventory, first, "Repeat"), "Completed stock cannot be released");
        that(first.getStatus() == RequestStatus.COMPLETED
                && distribution.getWorkQueue().find(first.getId()).orElseThrow() == first
                && inventory.getOrganization().getWorkQueue().find(first.getId()).orElseThrow() == first,
                "Sender and receiver see the same completed request");
        balance(batch, "5.25", "0", "5.25");

        DistributionRequest held = request(system, distribution, inventory, batch, "2.00");
        routing.submit(held);
        service.reserve(inventory, held, "Approved");
        WasteRecord discard = new WasteRecord(system.nextId("WASTE"), batch, new BigDecimal("5.25"), "Discard measured");
        rejects(() -> bank.addWasteRecord(discard), "Discard cannot silently consume another request's reservation");
        balance(batch, "5.25", "2.00", "3.25");
        service.release(inventory, held, "Release before discard");
        bank.addWasteRecord(discard);
        rejects(() -> bank.addWasteRecord(discard), "Measured discard counted once");
        balance(batch, "0", "0", "0");
    }

    private static DistributionRequest request(EcoSystem system, UserAccount sender, UserAccount inventory,
            InventoryBatch batch, String pounds) {
        return new DistributionRequest(system.nextId("REQ"), sender, inventory.getOrganization(), batch,
                "Community supper", new BigDecimal(pounds));
    }

    private static void balance(InventoryBatch batch, String remaining, String reserved, String available) {
        that(batch.getReceivedLbs().compareTo(new BigDecimal("10.50")) == 0, "Received pounds remain fixed");
        that(batch.getRemainingLbs().compareTo(new BigDecimal(remaining)) == 0, "Remaining pounds " + remaining);
        that(batch.getReservedLbs().compareTo(new BigDecimal(reserved)) == 0, "Reserved pounds " + reserved);
        that(batch.getAvailableLbs().compareTo(new BigDecimal(available)) == 0, "Available pounds " + available);
    }
}
