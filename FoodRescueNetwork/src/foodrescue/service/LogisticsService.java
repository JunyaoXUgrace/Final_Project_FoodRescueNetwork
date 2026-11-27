package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.DriverProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.WorkQueue;
import java.time.Instant;
import java.util.Objects;

/**
 * Primary Owner: Neelaveni Ambati (Volunteer Logistics).
 * Collaboration: Eda Imer supplies readiness, Junyao Xu owns claims and receipts,
 * and Sonal Gabburi supplies current safety policy.
 * TODO: Add the dispatcher and driver screens and driver-authorized trip updates on the Logistics branch.
 */
public final class LogisticsService {
    private final EcoSystem system;
    private final SafetyService safety;

    public LogisticsService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
        this.safety = new SafetyService(system);
    }

    /** Leaves the original Dispatch destination and Food Bank sender history intact. */
    public void assignDriver(UserAccount dispatcher, PickupRequest pickup, DriverProfile driver) {
        Objects.requireNonNull(pickup, "Pickup");
        Objects.requireNonNull(driver, "Driver");
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            UserAccount driverAccount = ServiceAccess.require(system, driver.getAccount(), RoleType.DRIVER);
            WorkQueue dispatch = dispatcher.getOrganization().getWorkQueue();
            if (pickup.getReceiverOrganization() != dispatcher.getOrganization()
                    || dispatch.find(pickup.getId()).orElse(null) != pickup
                    || pickup.getSender().getWorkQueue().find(pickup.getId()).orElse(null) != pickup) {
                throw new IllegalArgumentException("Choose the submitted pickup in this dispatcher's inbox.");
            }
            if (!(dispatcher.getEnterprise() instanceof VolunteerLogisticsEnterprise logistics)
                    || driverAccount.getEnterprise() != logistics || !logistics.getDrivers().contains(driver)) {
                throw new IllegalArgumentException("Choose a registered driver from this logistics enterprise.");
            }
            if (pickup.getAssignedDriver() == driver) return; // A retry also preserves completed trip history.
            if (pickup.getStatus() != RequestStatus.REQUESTED) {
                throw new IllegalStateException("Only a requested pickup can be assigned.");
            }

            FoodListing listing = pickup.getListing();
            if (listing.getStatus() != FoodListing.Status.READY_FOR_PICKUP
                    || listing.getClaimingBank() != pickup.getFoodBank()
                    || !safety.isUsable(logistics.getNetwork(), listing, Instant.now())) {
                throw new IllegalStateException("The claiming bank needs a ready, usable listing.");
            }
            if (!driver.isActive() || !driver.isAvailable() || hasActiveTrip(driverAccount)) {
                throw new IllegalStateException("The driver must be active, available and free of active trips.");
            }

            pickup.assignDriver(driver);
        }
    }

    private static boolean hasActiveTrip(UserAccount driver) {
        return driver.getWorkQueue().getInboxFor(driver).stream()
                .anyMatch(request -> request instanceof PickupRequest
                        && (request.getStatus() == RequestStatus.ASSIGNED
                            || request.getStatus() == RequestStatus.PICKED_UP));
    }

}
