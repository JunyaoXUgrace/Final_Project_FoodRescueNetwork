package foodrescue.model.domain;

import java.io.Serializable;

/**
 * Primary owner: Eda Imer (Food Donor). Sonal Gabburi records approval
 * decisions. Shared dependency: Neelaveni Ambati reads this address when
 * arranging pickup.
 */
public final class DonorProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum ApprovalStatus {
        PENDING, APPROVED, REJECTED
    }

    private final String id;
    private String name;
    private String address;
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;

    public DonorProfile(String id, String name, String address) {
        this.id = ModelValues.text(id, "Donor ID");
        this.name = ModelValues.text(name, "Donor name");
        this.address = ModelValues.text(address, "Pickup address");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }


    public void rename(String name) {
        this.name = ModelValues.text(name, "Donor name");
    }

    public String getAddress() {
        return address;
    }

    public void updateAddress(String address) {
        this.address = ModelValues.text(address, "Pickup address");
    }

    public ApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    /**
     * The safety service applies the decision after recording the approval
     * request.
     */
    public void recordDecision(boolean approved) {
        approvalStatus = approved ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED;
    }
}
