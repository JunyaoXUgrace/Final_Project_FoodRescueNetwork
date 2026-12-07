package foodrescue.model.work;

import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.ModelValues;
import java.util.Objects;

/**
 * Primary owner: Sonal Gabburi (City Health).
 * Collaboration: Eda Imer, Junyao Xu and Neelaveni Ambati rely on the source listing block.
 * TODO: Resolve alerts against the shared listing, accounting for other open alerts and expiry.
 */
public final class SafetyAlert extends WorkRequest {
    private static final long serialVersionUID = 1L;

    public enum Outcome {
        RELEASE, REJECT
    }

    private final FoodListing listing;
    private final String reason;
    private Outcome outcome;
    private String resolution;

    public SafetyAlert(String id, UserAccount sender, Organization receiver, FoodListing listing, String reason) {
        super(id, RequestType.SAFETY_ALERT, sender, receiver);
        this.listing = Objects.requireNonNull(listing, "FoodListing");
        this.reason = ModelValues.text(reason, "Alert reason");
    }

    public FoodListing getListing() {
        return listing;
    }

    public String getReason() {
        return reason;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    public String getResolution() {
        return resolution;
    }

    @Override
    public String getSubjectId() {
        return listing.getId();
    }

    public void resolve(Outcome outcome, String resolution) {
        Objects.requireNonNull(outcome, "Outcome");
        String resolutionNote = ModelValues.text(resolution, "Resolution");
        transition(RequestStatus.OPEN, RequestStatus.RESOLVED);
        this.outcome = outcome;
        this.resolution = resolutionNote;
    }

    @Override
    public String toString() {
        return getId();
    }
}
