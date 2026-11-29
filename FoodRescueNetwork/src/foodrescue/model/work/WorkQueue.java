package foodrescue.model.work;

import foodrescue.model.UserAccount;
import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Each organization and account owns a queue. Multiple queues may reference the same request. */
public final class WorkQueue implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, WorkRequest> requests = new LinkedHashMap<>();

    /** Low-level registration for one queue. Enterprise actions normally use their service. */
    public void add(WorkRequest request) {
        share(request, this);
    }

    /**
     * Shared Dependency: Eda, Junyao, Neelaveni and Sonal all exchange the same request references.
     * Validate every destination before writing to any queue. Submitting the same instance is idempotent.
     */
    public static void share(WorkRequest request, WorkQueue... destinations) {
        Objects.requireNonNull(request, "Request");
        synchronized (request.getSender().getEnterprise().getNetwork().getEcoSystem()) {
            for (WorkQueue queue : destinations) {
                Objects.requireNonNull(queue, "Queue destination");
                WorkRequest existing = queue.requests.get(request.getId());
                if (existing != null && existing != request) {
                    throw new IllegalArgumentException("A different request already uses " + request.getId());
                }
            }
            for (WorkQueue queue : destinations) {
                queue.requests.put(request.getId(), request);
            }
        }
    }

    public Optional<WorkRequest> find(String id) {
        return Optional.ofNullable(requests.get(id));
    }

    public List<WorkRequest> getRequests() {
        return List.copyOf(requests.values());
    }

    /** Filter an organization's inbox, including the second handoff from Dispatch to a driver. */
    public List<WorkRequest> getInboxFor(UserAccount account) {
        Objects.requireNonNull(account, "Account");
        return requests.values().stream()
                .filter(request -> request.getAssignedTo() == account
                        || (request.getReceiverOrganization() == account.getOrganization()
                        && request.getType().getReceiverRole() == account.getRole().getType()))
                .toList();
    }
}
