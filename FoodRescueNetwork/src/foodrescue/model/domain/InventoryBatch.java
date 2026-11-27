package foodrescue.model.domain;

import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Objects;

/**
 * Primary Owner: Junyao Xu (Food Bank).
 * Collaboration: Neelaveni Ambati supplies the delivered pickup. Sonal Gabburi's
 * safety decisions affect the source listing and this batch through the same reference.
 * Shared Dependency: reports count received pounds once at receipt.
 */
public final class InventoryBatch implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final FoodListing listing;
    private final PickupRequest sourcePickup;
    private final BigDecimal receivedLbs;
    private final Map<String, DistributionRequest> distributions = new LinkedHashMap<>();
    private WasteRecord wasteRecord;

    /** A standalone model snapshot. Register received inventory through FoodBankService. */
    public InventoryBatch(String id, FoodListing listing) {
        this(id, listing, null);
    }

    /** Captures the exact trip and the whole listing at receipt. */
    public static InventoryBatch fromDelivery(String id, PickupRequest pickup) {
        Objects.requireNonNull(pickup, "Source pickup");
        return new InventoryBatch(id, pickup.getListing(), pickup);
    }

    private InventoryBatch(String id, FoodListing listing, PickupRequest sourcePickup) {
        this.id = ModelValues.text(id, "Batch ID");
        this.listing = Objects.requireNonNull(listing, "Source listing");
        this.sourcePickup = sourcePickup;
        this.receivedLbs = listing.getQuantityLbs();
    }

    public String getId() { return id; }
    public FoodListing getListing() { return listing; }
    public PickupRequest getSourcePickup() { return sourcePickup; }
    public BigDecimal getReceivedLbs() { return receivedLbs; }
    public Instant getExpiresAt() { return listing.getExpiresAt(); }
    public boolean isBlocked() { return listing.isBlocked(); }

    public synchronized BigDecimal getReservedLbs() {
        return poundsIn(RequestStatus.APPROVED);
    }

    public synchronized BigDecimal getRemainingLbs() {
        BigDecimal discarded = wasteRecord == null ? BigDecimal.ZERO : wasteRecord.getQuantityLbs();
        return receivedLbs.subtract(poundsIn(RequestStatus.COMPLETED)).subtract(discarded);
    }

    public synchronized BigDecimal getAvailableLbs() {
        return getRemainingLbs().subtract(getReservedLbs());
    }

    /** Shared dependency: admin deletion checks include requests attached before queue submission. */
    public synchronized List<DistributionRequest> getDistributionRequests() {
        return List.copyOf(distributions.values());
    }

    public synchronized WasteRecord getWasteRecord() { return wasteRecord; }

    /** A measured discard reduces physical stock once. A block or expiry alone discards nothing. */
    public synchronized void recordWaste(WasteRecord record) {
        if (record.getBatch() != this || wasteRecord != null) {
            throw new IllegalArgumentException("This batch accepts one of its own waste records.");
        }
        if (record.getQuantityLbs().compareTo(getAvailableLbs()) > 0) {
            throw new IllegalStateException("Release the affected reservations before recording this discard.");
        }
        wasteRecord = record;
    }

    private BigDecimal poundsIn(RequestStatus status) {
        return distributions.values().stream()
                .filter(request -> request.getStatus() == status)
                .map(DistributionRequest::getQuantityLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** The request constructor links its canonical instance once. Pending requests hold zero stock. */
    public synchronized void registerDistribution(DistributionRequest request) {
        Objects.requireNonNull(request, "Distribution request");
        if (request.getBatch() != this) {
            throw new IllegalArgumentException("The request belongs to another batch.");
        }
        DistributionRequest existing = distributions.putIfAbsent(request.getId(), request);
        if (existing != null && existing != request) {
            throw new IllegalArgumentException("A different distribution already uses this request ID.");
        }
    }
}
