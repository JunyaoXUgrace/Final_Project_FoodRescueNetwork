package foodrescue.model.work;

import foodrescue.model.Enterprise;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DriverProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.ModelValues;
import java.time.Instant;
import java.util.Objects;

/**
 * Primary Owner: Neelaveni Ambati for dispatch and trip state. Collaboration:
 * Eda Imer supplies the ready listing, Junyao Xu requests pickup and confirms
 * receipt, and Sonal Gabburi supplies safety holds. All queues track this one
 * instance. TODO: Connect authorized driver updates and Food Bank receipt
 * screens to their services.
 */
public final class PickupRequest extends WorkRequest {

    private static final long serialVersionUID = 1L;

    private final FoodListing listing;
    private final String pickupAddress;
    private DriverProfile assignedDriver;
    private Instant deliveredAt;
    private String failureReason;
    private volatile boolean receiptConfirmed;

    public PickupRequest(String id, UserAccount sender, Organization receiver, FoodListing listing) {
        super(id, RequestType.PICKUP, sender, receiver);
        this.listing = Objects.requireNonNull(listing, "FoodListing");
        this.pickupAddress = listing.getDonor().getAddress();
    }

    public FoodListing getListing() {
        return listing;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public DriverProfile getAssignedDriver() {
        return assignedDriver;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public boolean isReceiptConfirmed() {
        return receiptConfirmed;
    }

    @Override
    public String getSubjectId() {
        return listing.getId();
    }

    public Enterprise getFoodBank() {
        return getSender().getEnterprise();
    }

    @Override
    public UserAccount getAssignedTo() {
        return assignedDriver == null ? null : assignedDriver.getAccount();
    }

    /**
     * Model primitive used by LogisticsService after it validates the
     * dispatcher, availability and food. A successful assignment always links
     * this instance to both Delivery and the driver's own queue.
     */
    public void assignDriver(DriverProfile driver) {
        Objects.requireNonNull(driver, "Driver");
        UserAccount account = driver.getAccount();
        synchronized (getFoodBank().getNetwork().getEcoSystem()) {
            if (account.getEnterprise() != getReceiverOrganization().getEnterprise()) {
                throw new IllegalArgumentException("Driver belongs to another logistics enterprise.");
            }
            if (assignedDriver == driver) {
                return;
            }
            if (getStatus() != RequestStatus.REQUESTED) {
                throw new IllegalStateException("Only a requested pickup can be assigned.");
            }
            WorkQueue.share(this, account.getOrganization().getWorkQueue(), account.getWorkQueue());
            transition(RequestStatus.REQUESTED, RequestStatus.ASSIGNED);
            assignedDriver = driver;
        }
    }

    public void markPickedUp() {
        if (listing.isBlocked() || listing.isExpiredAt(Instant.now())) {
            throw new IllegalStateException("Expired or blocked food cannot be picked up.");
        }
        transition(RequestStatus.ASSIGNED, RequestStatus.PICKED_UP);
    }

    public void markDelivered() {
        transition(RequestStatus.PICKED_UP, RequestStatus.DELIVERED);
        deliveredAt = getUpdatedAt();
    }

    public void fail(String reason) {
        String failure = ModelValues.text(reason, "Failure reason");
        RequestStatus current = getStatus();
        if (current != RequestStatus.ASSIGNED && current != RequestStatus.PICKED_UP) {
            throw new IllegalStateException("Only an active trip can fail");
        }
        transition(current, RequestStatus.FAILED);
        failureReason = failure;
    }

    /**
     * The food bank service creates the batch and records receipt as a single
     * operation.
     */
    public synchronized void confirmReceipt() {
        if (getStatus() != RequestStatus.DELIVERED || receiptConfirmed) {
            throw new IllegalStateException("Receipt requires a delivered, unreceived pickup");
        }
        FoodBankEnterprise bank = (FoodBankEnterprise) getFoodBank();
        if (bank.getInventoryBatches().stream().noneMatch(batch -> batch.getSourcePickup() == this)) {
            throw new IllegalStateException("Register the receipt batch for this pickup first.");
        }
        receiptConfirmed = true;
        recordUpdate();
    }
}
