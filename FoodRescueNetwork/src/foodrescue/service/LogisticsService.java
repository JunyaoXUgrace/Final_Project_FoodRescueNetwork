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
import java.util.List;
import java.util.Objects;

/**
 * Primary Owner: Neelaveni Ambati (Volunteer Logistics). Collaboration: Eda
 * Imer supplies readiness, Junyao Xu owns claims and receipts, and Sonal
 * Gabburi supplies current safety policy. Dispatcher use cases: register/update
 * drivers, assign drivers. Driver use cases: view assigned trips, record picked
 * up / delivered, report a failure.
 */
public final class LogisticsService {

    private final EcoSystem system;
    private final SafetyService safety;

    public LogisticsService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
        this.safety = new SafetyService(system);
    }

    /**
     * Leaves the original Dispatch destination and Food Bank sender history
     * intact.
     */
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
            if (pickup.getAssignedDriver() == driver) {
                return; // A retry also preserves completed trip history.
            }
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

    // ---------- Dispatcher use case 1: create / update driver records ----------
    /**
     * Driver accounts in the dispatcher's enterprise that do not have a profile
     * yet.
     */
    public List<UserAccount> getUnregisteredDriverAccounts(UserAccount dispatcher) {
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            VolunteerLogisticsEnterprise logistics = logisticsOf(dispatcher);
            return logistics.getOrganizations().stream()
                    .flatMap(organization -> organization.getAccounts().stream())
                    .filter(account -> account.getRole().getType() == RoleType.DRIVER)
                    .filter(account -> logistics.getDrivers().stream()
                    .noneMatch(profile -> profile.getAccount() == account))
                    .toList();
        }
    }

    /**
     * All driver profiles of the dispatcher's enterprise.
     */
    public List<DriverProfile> getDrivers(UserAccount dispatcher) {
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            return logisticsOf(dispatcher).getDrivers();
        }
    }

    /**
     * Creates the driver record for an existing Driver login. New drivers start
     * available and active.
     */
    public DriverProfile createDriver(UserAccount dispatcher, UserAccount driverAccount, String phone) {
        return createDriver(dispatcher, driverAccount, phone, true, true);
    }

    /**
     * Creates the driver record with the chosen status. The profile is only
     * added once it is fully valid.
     */
    public DriverProfile createDriver(UserAccount dispatcher, UserAccount driverAccount, String phone,
            boolean available, boolean active) {
        Objects.requireNonNull(driverAccount, "Driver account");
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            VolunteerLogisticsEnterprise logistics = logisticsOf(dispatcher);
            ServiceAccess.require(system, driverAccount, RoleType.DRIVER);
            DriverProfile profile = new DriverProfile(system.nextId("DRIVER"), driverAccount, phone);
            profile.setAvailable(available);
            profile.setActive(active);
            logistics.addDriver(profile); // rejects other enterprises and duplicate profiles
            return profile;
        }
    }

    /**
     * Updates phone and status. A driver on an active trip cannot be made
     * unavailable or inactive.
     */
    public void updateDriver(UserAccount dispatcher, DriverProfile driver, String phone,
            boolean available, boolean active) {
        Objects.requireNonNull(driver, "Driver");
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            if (!logisticsOf(dispatcher).getDrivers().contains(driver)) {
                throw new IllegalArgumentException("Choose a driver from this logistics enterprise.");
            }
            if ((!available || !active) && hasActiveTrip(driver.getAccount())) {
                throw new IllegalStateException("This driver has an active trip. Finish or fail it first.");
            }
            driver.setPhone(phone); // validates the phone format before anything else changes
            driver.setAvailable(available);
            driver.setActive(active);
        }
    }

    /**
     * Drivers who can take a new trip right now: active, available and without
     * an active trip.
     */
    public List<DriverProfile> getAssignableDrivers(UserAccount dispatcher) {
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            return logisticsOf(dispatcher).getDrivers().stream()
                    .filter(driver -> driver.isActive() && driver.isAvailable() && !hasActiveTrip(driver))
                    .toList();
        }
    }

    /**
     * Pickups waiting in the dispatcher's organization queue that still need a
     * driver.
     */
    public List<PickupRequest> getRequestedPickups(UserAccount dispatcher) {
        synchronized (system) {
            ServiceAccess.require(system, dispatcher, RoleType.DISPATCHER);
            return dispatcher.getOrganization().getWorkQueue().getRequests().stream()
                    .filter(request -> request instanceof PickupRequest)
                    .map(request -> (PickupRequest) request)
                    .filter(request -> request.getStatus() == RequestStatus.REQUESTED)
                    .toList();
        }
    }

    // ---------- Driver use cases: view trips, record updates ----------
    /**
     * Every pickup assigned to this driver, including finished and failed trips
     * (history is kept).
     */
    public List<PickupRequest> getMyTrips(UserAccount driver) {
        synchronized (system) {
            ServiceAccess.require(system, driver, RoleType.DRIVER);
            return driver.getWorkQueue().getInboxFor(driver).stream()
                    .filter(request -> request instanceof PickupRequest)
                    .map(request -> (PickupRequest) request)
                    .toList();
        }
    }

    /**
     * Driver records that the food was collected.
     */
    public void markPickedUp(UserAccount driver, PickupRequest pickup) {
        Objects.requireNonNull(pickup, "Pickup");
        synchronized (system) {
            ServiceAccess.require(system, driver, RoleType.DRIVER);
            requireAssignedTo(driver, pickup);
            if (!safety.isUsable(driver.getEnterprise().getNetwork(), pickup.getListing(), Instant.now())) {
                throw new IllegalStateException("Expired or blocked food cannot be picked up.");
            }
            pickup.markPickedUp();
        }
    }

    /**
     * Driver records delivery. This does NOT add inventory; the Food Bank
     * receipt does.
     */
    public void markDelivered(UserAccount driver, PickupRequest pickup) {
        Objects.requireNonNull(pickup, "Pickup");
        synchronized (system) {
            ServiceAccess.require(system, driver, RoleType.DRIVER);
            requireAssignedTo(driver, pickup);
            pickup.markDelivered();
        }
    }

    /**
     * Driver reports a failed trip. History is kept and the listing is not
     * relisted.
     */
    public void reportFailure(UserAccount driver, PickupRequest pickup, String reason) {
        Objects.requireNonNull(pickup, "Pickup");
        synchronized (system) {
            ServiceAccess.require(system, driver, RoleType.DRIVER);
            requireAssignedTo(driver, pickup);
            pickup.fail(reason);
        }
    }

    private static void requireAssignedTo(UserAccount driver, PickupRequest pickup) {
        if (pickup.getAssignedTo() != driver) {
            throw new IllegalArgumentException("This pickup is not assigned to you.");
        }
    }

    private static VolunteerLogisticsEnterprise logisticsOf(UserAccount dispatcher) {
        if (!(dispatcher.getEnterprise() instanceof VolunteerLogisticsEnterprise logistics)) {
            throw new IllegalArgumentException("Dispatcher must belong to a logistics enterprise.");
        }
        return logistics;
    }

    private static boolean hasActiveTrip(DriverProfile profile) {
        return hasActiveTrip(profile.getAccount());
    }

    private static boolean hasActiveTrip(UserAccount driver) {
        return driver.getWorkQueue().getInboxFor(driver).stream()
                .anyMatch(request -> request instanceof PickupRequest
                && (request.getStatus() == RequestStatus.ASSIGNED
                || request.getStatus() == RequestStatus.PICKED_UP));
    }

}
