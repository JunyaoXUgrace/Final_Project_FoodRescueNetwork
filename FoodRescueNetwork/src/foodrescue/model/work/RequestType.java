package foodrescue.model.work;

import foodrescue.model.RoleType;

// Collaboration: Eda Imer (Donor), Junyao Xu (Bank), Neelaveni Ambati (Logistics), Sonal Gabburi (Health).
// Shared dependency: These role pairs drive both routing validation and inbox visibility.
/** First handoff for each request. A pickup can later be assigned to a Driver. */
public enum RequestType {
    DONOR_APPROVAL("Donor Approval", RoleType.DONOR_MANAGER, RoleType.APPROVAL_OFFICER, RequestStatus.PENDING),
    CLAIM("Food Claim", RoleType.FOOD_BANK_COORDINATOR, RoleType.DONOR_MANAGER, RequestStatus.CONFIRMED),
    PICKUP("Pickup", RoleType.FOOD_BANK_COORDINATOR, RoleType.DISPATCHER, RequestStatus.REQUESTED),
    DISTRIBUTION("Distribution", RoleType.DISTRIBUTION_STAFF, RoleType.INVENTORY_STAFF, RequestStatus.PENDING),
    INSPECTION("Inspection", RoleType.APPROVAL_OFFICER, RoleType.INSPECTOR, RequestStatus.REQUESTED),
    SAFETY_ALERT("Safety Alert", RoleType.INSPECTOR, RoleType.COMPLIANCE_OFFICER, RequestStatus.OPEN);

    private final String label;
    private final RoleType senderRole;
    private final RoleType receiverRole;
    private final RequestStatus initialStatus;

    RequestType(String label, RoleType senderRole, RoleType receiverRole, RequestStatus initialStatus) {
        this.label = label;
        this.senderRole = senderRole;
        this.receiverRole = receiverRole;
        this.initialStatus = initialStatus;
    }

    public RoleType getSenderRole() {
        return senderRole;
    }

    public RoleType getReceiverRole() {
        return receiverRole;
    }

    /** Inventory decisions and City Health reviews stay inside the enterprise where they started. */
    boolean isInternalHandoff() {
        return switch (this) {
            case DISTRIBUTION, INSPECTION, SAFETY_ALERT -> true;
            case DONOR_APPROVAL, CLAIM, PICKUP -> false;
        };
    }

    public RequestStatus getInitialStatus() {
        return initialStatus;
    }

    @Override
    public String toString() {
        return label;
    }
}
