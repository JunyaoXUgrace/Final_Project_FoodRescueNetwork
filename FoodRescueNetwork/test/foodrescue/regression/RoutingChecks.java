package foodrescue.regression;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.DriverProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.WorkQueue;
import foodrescue.service.LogisticsService;
import foodrescue.service.WorkRoutingService;
import java.math.BigDecimal;
import java.time.Instant;
import static foodrescue.regression.Checks.*;
import foodrescue.model.domain.DonorProfile;

final class RoutingChecks {

    private final EcoSystem system;
    private final UserAccount bank;
    private final UserAccount manager;
    private final UserAccount dispatcher;
    private final DriverProfile driver;
    private final DriverProfile secondDriver;
    private final WorkRoutingService routes;
    private final LogisticsService logistics;

    private RoutingChecks(EcoSystem system) {
        this.system = system;
        bank = account(system, "bank.coordinator");
        manager = account(system, "donor.manager");
        dispatcher = account(system, "dispatcher");
        VolunteerLogisticsEnterprise fleet = (VolunteerLogisticsEnterprise) dispatcher.getEnterprise();
        driver = fleet.getDrivers().get(0);
        UserAccount secondAccount = system.createAccount("driver.two", "SecondDriver!27".toCharArray(),
                "Other Driver", RoleType.DRIVER, driver.getAccount().getOrganization());
        secondDriver = new DriverProfile(system.nextId("DRIVER"), secondAccount, "617-555-0147");
        fleet.addDriver(secondDriver);
        ((FoodDonorEnterprise) manager.getEnterprise()).getDonorProfile().recordDecision(true);
        routes = new WorkRoutingService(system);
        logistics = new LogisticsService(system);
    }

    static void run(EcoSystem system) {
        RoutingChecks checks = new RoutingChecks(system);
        checks.pickupAddressSnapshot();
        checks.assignmentAndVisibility();
        checks.collidingId();
    }

    private PickupRequest claimedPickup() {
        FoodDonorEnterprise donor = (FoodDonorEnterprise) manager.getEnterprise();
        FoodListing listing = new FoodListing(system.nextId("LIST"), donor.getDonorProfile(),
                "Bread", "Bakery", new BigDecimal("4.25"), Instant.now().plusSeconds(86400));
        donor.addListing(listing);
        ClaimRequest claim = new ClaimRequest(system.nextId("REQ"), bank, manager.getOrganization(), listing);
        listing.markClaimed(claim);
        routes.submit(claim);
        that(manager.getOrganization().getWorkQueue().getInboxFor(manager).contains(claim)
                && bank.getWorkQueue().find(claim.getId()).orElseThrow() == listing.getClaim(),
                "Food Bank and Donor Management reference the same confirmed claim");
        return new PickupRequest(system.nextId("REQ"), bank, dispatcher.getOrganization(), listing);
    }

    private void pickupAddressSnapshot() {
        FoodDonorEnterprise donor = (FoodDonorEnterprise) manager.getEnterprise();
        DonorProfile profile = donor.getDonorProfile();

        String originalAddress = profile.getAddress();
        PickupRequest pickup = claimedPickup();

        try {
            profile.updateAddress("Updated Test Address");

            that(pickup.getPickupAddress().equals(originalAddress),
                    "Existing pickup keeps its original donor address after profile update");

            PickupRequest newPickup = claimedPickup();

            that(newPickup.getPickupAddress().equals("Updated Test Address"),
                    "New pickup captures the donor's updated address");
        } finally {
            profile.updateAddress(originalAddress);
        }
    }

    private void assignmentAndVisibility() {
        PickupRequest pickup = claimedPickup();
        FoodListing listing = pickup.getListing();
        WorkQueue dispatch = dispatcher.getOrganization().getWorkQueue();
        WorkQueue delivery = driver.getAccount().getOrganization().getWorkQueue();
        WorkQueue personal = driver.getAccount().getWorkQueue();
        rejects(() -> logistics.assignDriver(dispatcher, pickup, driver), "Pickup must first be submitted");
        routes.submit(pickup);
        routes.submit(pickup);
        rejects(() -> logistics.assignDriver(dispatcher, pickup, driver), "Pickup must be ready");
        listing.markReadyForPickup();
        rejects(() -> logistics.assignDriver(bank, pickup, driver), "Only a dispatcher assigns drivers");
        DriverProfile copy = new DriverProfile(driver.getId(), driver.getAccount(), driver.getPhone());
        rejects(() -> logistics.assignDriver(dispatcher, pickup, copy), "Driver profile must be the registered object");
        driver.setAvailable(false);
        rejects(() -> logistics.assignDriver(dispatcher, pickup, driver), "Driver unavailable");
        driver.setAvailable(true);
        driver.getAccount().setActive(false);
        rejects(() -> logistics.assignDriver(dispatcher, pickup, driver), "Driver account disabled");
        driver.getAccount().setActive(true);
        listing.setBlocked(true);
        rejects(() -> logistics.assignDriver(dispatcher, pickup, driver), "Listing is blocked");
        listing.setBlocked(false);
        CityHealthDepartmentEnterprise health = (CityHealthDepartmentEnterprise) account(system, "inspector").getEnterprise();
        health.getSafetyPolicy().prohibit("Bakery");
        rejects(() -> logistics.assignDriver(dispatcher, pickup, driver), "Current network policy prohibits the category");
        health.getSafetyPolicy().allow("Bakery");
        that(pickup.getStatus() == RequestStatus.REQUESTED && personal.find(pickup.getId()).isEmpty(),
                "Rejected assignments leave the request open and driver queue empty");

        logistics.assignDriver(dispatcher, pickup, driver);
        logistics.assignDriver(dispatcher, pickup, driver);
        rejects(() -> logistics.assignDriver(dispatcher, pickup, secondDriver), "Cannot reassign an active pickup");
        that(pickup.getStatus() == RequestStatus.ASSIGNED && pickup.getAssignedDriver() == driver,
                "Assignment updates the canonical pickup");
        that(bank.getWorkQueue().find(pickup.getId()).orElseThrow() == pickup
                && dispatch.getInboxFor(dispatcher).contains(pickup)
                && delivery.getInboxFor(driver.getAccount()).contains(pickup)
                && personal.getInboxFor(driver.getAccount()).equals(java.util.List.of(pickup)),
                "Sender, dispatcher, Delivery and individual driver share one pickup");
        that(delivery.getInboxFor(secondDriver.getAccount()).isEmpty()
                && secondDriver.getAccount().getWorkQueue().find(pickup.getId()).isEmpty(),
                "Other drivers cannot see this pickup in either inbox");

        PickupRequest other = claimedPickup();
        other.getListing().markReadyForPickup();
        routes.submit(other);
        rejects(() -> logistics.assignDriver(dispatcher, other, driver), "Driver already has an active trip");
        listing.setBlocked(true);
        rejects(pickup::markPickedUp, "A new safety hold prevents pickup after dispatch");
        listing.setBlocked(false);
        pickup.markPickedUp();
        that(bank.getWorkQueue().find(pickup.getId()).orElseThrow().getStatus() == RequestStatus.PICKED_UP,
                "Food Bank sees the driver's update through the original reference");
        rejects(() -> logistics.assignDriver(dispatcher, other, driver), "Picked-up trip is still active");
        pickup.fail("Vehicle unavailable");
        that(pickup.getFailureReason().equals("Vehicle unavailable") && listing.getClaim() != null,
                "Failure preserves the trip and claim");
        logistics.assignDriver(dispatcher, other, driver);
        that(other.getStatus() == RequestStatus.ASSIGNED, "A completed or failed trip frees the schedule");
    }

    private void collidingId() {
        PickupRequest target = claimedPickup();
        target.getListing().markReadyForPickup();
        routes.submit(target);
        PickupRequest different = new PickupRequest(target.getId(), bank, dispatcher.getOrganization(), target.getListing());
        rejects(() -> routes.submit(different), "A different pickup cannot replace an existing request ID");
        WorkQueue personal = secondDriver.getAccount().getWorkQueue();
        WorkQueue delivery = secondDriver.getAccount().getOrganization().getWorkQueue();
        personal.add(different); // Simulate a conflicting row before trying the second-hop route.
        rejects(() -> logistics.assignDriver(dispatcher, target, secondDriver), "Destination ID conflict");
        that(target.getStatus() == RequestStatus.REQUESTED && target.getAssignedDriver() == null
                && delivery.find(target.getId()).isEmpty() && personal.find(target.getId()).orElseThrow() == different,
                "A collision changes neither pickup state nor the other destination queue");
    }
}
