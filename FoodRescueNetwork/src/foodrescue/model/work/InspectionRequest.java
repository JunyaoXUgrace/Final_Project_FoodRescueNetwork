package foodrescue.model.work;

import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.ModelValues;
import java.util.Objects;

/**
 * Primary owner: Sonal Gabburi (City Health).
 * Collaboration: Eda Imer supplies the donor profile referenced by the inspectors.
 */
public final class InspectionRequest extends WorkRequest {
    private static final long serialVersionUID = 1L;

    public enum Result {
        PASS, FAIL
    }

    private final DonorProfile donor;
    private Result result;
    private String notes;

    public InspectionRequest(String id, UserAccount sender, Organization receiver, DonorProfile donor) {
        super(id, RequestType.INSPECTION, sender, receiver);
        this.donor = Objects.requireNonNull(donor, "DonorProfile");
    }

    public DonorProfile getDonor() {
        return donor;
    }

    public Result getResult() {
        return result;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public String getSubjectId() {
        return donor.getId();
    }

    public void complete(Result result, String notes) {
        Objects.requireNonNull(result, "Inspection result");
        String inspectionNotes = ModelValues.text(notes, "Inspection notes");
        transition(RequestStatus.REQUESTED, RequestStatus.COMPLETED);
        this.result = result;
        this.notes = inspectionNotes;
    }

    @Override
    public String toString() {
        return getId();
    }
}
