package foodrescue.model;

import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.WasteRecord;
import foodrescue.model.organization.CommunityDistributionOrganization;
import foodrescue.model.organization.FoodIntakeOrganization;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Primary Owner: Junyao Xu. Collaboration: Neelaveni Ambati's Logistics team
 * records delivery. Food Bank confirms the same pickup to register stock.
 */
public final class FoodBankEnterprise extends Enterprise {
    private static final long serialVersionUID = 1L;

    private final RecordDirectory<InventoryBatch> batches = new RecordDirectory<>();

    public FoodBankEnterprise(Network network, String name) {
        super(network, name, EnterpriseType.FOOD_BANK);
        addOrganization(new FoodIntakeOrganization(this));
        addOrganization(new CommunityDistributionOrganization(this));
    }

    public synchronized List<InventoryBatch> getInventoryBatches() { return batches.all(); }
    public synchronized List<WasteRecord> getWasteRecords() {
        return batches.all().stream().map(InventoryBatch::getWasteRecord).filter(Objects::nonNull).toList();
    }

    /** FoodBankService checks the actor and live safety policy before registering the receipt. */
    public void addInventoryBatch(InventoryBatch batch) {
        Objects.requireNonNull(batch, "Inventory batch is required.");
        PickupRequest pickup = batch.getSourcePickup();
        if (pickup == null || pickup.getFoodBank() != this || batch.getListing().getClaimingBank() != this) {
            throw new IllegalArgumentException("Register the batch against this bank's claimed delivery.");
        }
        synchronized (pickup) {
            synchronized (this) {
                if (pickup.getStatus() != RequestStatus.DELIVERED || pickup.isReceiptConfirmed()) {
                    throw new IllegalStateException("Receipt requires a delivered, unreceived pickup.");
                }
                if (batch.isBlocked() || batch.getListing().isExpiredAt(Instant.now())) {
                    throw new IllegalStateException("The delivered listing is blocked or expired.");
                }
                String listingId = batch.getListing().getId();
                if (batches.all().stream().anyMatch(existing -> existing.getListing().getId().equals(listingId))) {
                    throw new IllegalArgumentException("This listing already has a receipt batch.");
                }
                batches.add(batch.getId(), batch);
                pickup.confirmReceipt();
            }
        }
    }

    public synchronized void addWasteRecord(WasteRecord record) {
        Objects.requireNonNull(record, "Waste record is required.");
        if (!getInventoryBatches().contains(record.getBatch())) {
            throw new IllegalArgumentException("Record waste against a batch at this food bank.");
        }
        if (getWasteRecords().stream().anyMatch(existing -> existing.getId().equals(record.getId()))) {
            throw new IllegalArgumentException("Duplicate waste record ID.");
        }
        record.getBatch().recordWaste(record);
    }
}
