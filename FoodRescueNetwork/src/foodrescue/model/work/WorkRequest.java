package foodrescue.model.work;

import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.ModelValues;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

// Shared dependency: Sender history, organization inboxes and assigned drivers reference the same instance.
// Collaboration: A status or identity change affects the sending and receiving teams listed in RequestType.
/** A single request object is referenced by each queue involved in a handoff. */
public abstract class WorkRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final RequestType type;
    private final UserAccount sender;
    private final Organization receiverOrganization;
    private final Instant createdAt;
    private Instant updatedAt;
    private RequestStatus status;

    protected WorkRequest(String id, RequestType type, UserAccount sender, Organization receiverOrganization) {
        this.id = ModelValues.text(id, "Request ID");
        this.type = Objects.requireNonNull(type, "Request type");
        this.sender = Objects.requireNonNull(sender, "Sender");
        this.receiverOrganization = Objects.requireNonNull(receiverOrganization, "Receiving organization");
        if (sender.getRole().getType() != type.getSenderRole()) {
            throw new IllegalArgumentException("Sender must be a " + type.getSenderRole());
        }
        if (!receiverOrganization.supports(type.getReceiverRole())) {
            throw new IllegalArgumentException("Receiving organization must support " + type.getReceiverRole());
        }
        if (sender.getEnterprise().getNetwork() != receiverOrganization.getEnterprise().getNetwork()) {
            throw new IllegalArgumentException("Request must stay in the sender's network");
        }
        if (type.isInternalHandoff() && sender.getEnterprise() != receiverOrganization.getEnterprise()) {
            throw new IllegalArgumentException("Choose the receiving role in the sender's enterprise.");
        }
        this.status = type.getInitialStatus();
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public RequestType getType() {
        return type;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public UserAccount getSender() {
        return sender;
    }

    public String getSenderUsername() {
        return sender.getUsername();
    }

    public Organization getReceiverOrganization() {
        return receiverOrganization;
    }

    public String getReceiverOrganizationId() {
        return receiverOrganization.getId();
    }

    /** Returns null when work is addressed only to a role in the receiving organization. */
    public UserAccount getAssignedTo() {
        return null;
    }

    public abstract String getSubjectId();

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    protected final void transition(RequestStatus expected, RequestStatus next) {
        if (status != expected) {
            throw new IllegalStateException("Cannot move " + type + " from " + status + " to " + next);
        }
        status = next;
        recordUpdate();
    }

    protected final void recordUpdate() {
        updatedAt = Instant.now();
    }
}
