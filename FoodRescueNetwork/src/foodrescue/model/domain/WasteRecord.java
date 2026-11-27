package foodrescue.model.domain;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

// Primary Owner: Junyao Xu (Food Bank).
// Collaboration: Coordinate with Sonal Gabburi on blocked stock. A safety hold alone creates no waste.
// Development TODO: Record actual discarded pounds from the inventory screen for the system report.
/** A measured discard against one inventory batch. */
public final class WasteRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final InventoryBatch batch;
    private final BigDecimal quantityLbs;
    private final String reason;
    private final Instant recordedAt = Instant.now();

    public WasteRecord(String id, InventoryBatch batch, BigDecimal quantityLbs, String reason) {
        this.id = ModelValues.text(id, "Waste ID");
        this.batch = Objects.requireNonNull(batch, "Inventory batch");
        this.quantityLbs = ModelValues.positiveLbs(quantityLbs);
        if (quantityLbs.compareTo(batch.getRemainingLbs()) > 0) {
            throw new IllegalArgumentException("Waste exceeds remaining inventory");
        }
        this.reason = ModelValues.text(reason, "Waste reason");
    }

    public String getId() {
        return id;
    }

    public InventoryBatch getBatch() {
        return batch;
    }

    public BigDecimal getQuantityLbs() {
        return quantityLbs;
    }

    public String getReason() {
        return reason;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }
}
