package foodrescue.model.work;

import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.ModelValues;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Primary Owner: Junyao Xu, across Community Distribution and Food Intake.
 * Shared Dependency: one request reserves or consumes pounds from one received batch.
 * Development TODO: connect program entry and staff decisions in Food Bank panels.
 */
public final class DistributionRequest extends WorkRequest {
    private static final long serialVersionUID = 1L;

    private final InventoryBatch batch;
    private final String programName;
    private final BigDecimal quantityLbs;
    private String decisionNote;

    public DistributionRequest(String id, UserAccount sender, Organization receiver, InventoryBatch batch,
            String programName, BigDecimal quantityLbs) {
        super(id, RequestType.DISTRIBUTION, sender, receiver);
        this.batch = Objects.requireNonNull(batch, "Inventory batch");
        this.programName = ModelValues.text(programName, "Program name");
        this.quantityLbs = ModelValues.positiveLbs(quantityLbs);
        if (!(sender.getEnterprise() instanceof FoodBankEnterprise bank)
                || receiver.getEnterprise() != bank || !bank.getInventoryBatches().contains(batch)) {
            throw new IllegalArgumentException("Use staff and a received batch from the same food bank.");
        }
        batch.registerDistribution(this);
    }

    public InventoryBatch getBatch() { return batch; }
    public String getProgramName() { return programName; }
    public BigDecimal getQuantityLbs() { return quantityLbs; }
    public String getDecisionNote() { return decisionNote; }

    @Override
    public String getSubjectId() { return batch.getId(); }

    /** Approval reserves pounds. Rejecting an approved request releases that exact reservation. */
    public void decide(boolean approved, String note) {
        String decision = ModelValues.text(note, "Decision note");
        synchronized (batch) {
            RequestStatus current = getStatus();
            if (approved) {
                requireUsableStock();
                if (quantityLbs.compareTo(batch.getAvailableLbs()) > 0) {
                    throw new IllegalStateException("The request exceeds the available pounds.");
                }
                transition(RequestStatus.PENDING, RequestStatus.APPROVED);
            } else {
                if (current != RequestStatus.PENDING && current != RequestStatus.APPROVED) {
                    throw new IllegalStateException("Only pending or reserved requests can be rejected.");
                }
                transition(current, RequestStatus.REJECTED);
            }
            decisionNote = decision;
        }
    }

    /** The shared batch derives its remaining pounds from distinct completed requests. */
    public void complete() {
        synchronized (batch) {
            requireUsableStock();
            transition(RequestStatus.APPROVED, RequestStatus.COMPLETED);
        }
    }

    private void requireUsableStock() {
        if (batch.isBlocked() || batch.getListing().isExpiredAt(Instant.now())) {
            throw new IllegalStateException("The batch is blocked or expired.");
        }
    }
}
