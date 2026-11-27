package foodrescue.model.work;

/** Request states and their labels from the proposal's six handoffs. */
public enum RequestStatus {
    PENDING("Pending"), APPROVED("Approved"), REJECTED("Rejected"),
    CONFIRMED("Confirmed"), REQUESTED("Requested"), ASSIGNED("Assigned"),
    PICKED_UP("Picked Up"), DELIVERED("Delivered"), FAILED("Failed"),
    COMPLETED("Completed"), OPEN("Open"), RESOLVED("Resolved");

    private final String label;

    RequestStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
