package foodrescue.model.work;

import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.ModelValues;
import java.util.Objects;

/**
 * Shared contract: Eda Imer submits the donor profile and Sonal Gabburi records the decision.
 * TODO: Apply the recorded decision to this same profile in the approval use case.
 */
public final class DonorApprovalRequest extends WorkRequest {
    private static final long serialVersionUID = 1L;

    private final DonorProfile donor;
    private String decisionReason;

    public DonorApprovalRequest(String id, UserAccount sender, Organization receiver, DonorProfile donor) {
        super(id, RequestType.DONOR_APPROVAL, sender, receiver);
        this.donor = Objects.requireNonNull(donor, "DonorProfile");
    }

    public DonorProfile getDonor() {
        return donor;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    @Override
    public String getSubjectId() {
        return donor.getId();
    }

    public void decide(boolean approved, String reason) {
        String decision = ModelValues.text(reason, "Decision reason");
        transition(RequestStatus.PENDING, approved ? RequestStatus.APPROVED : RequestStatus.REJECTED);
        decisionReason = decision;
    }
    public void revoke(String reason) {
        String decision = ModelValues.text(reason, "Decision reason");
        transition(RequestStatus.APPROVED, RequestStatus.REJECTED);
        decisionReason = decision;
    }
    @Override
    public String toString() {
        return getId();
    }
}
