package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.work.WorkQueue;
import foodrescue.model.work.WorkRequest;
import java.util.Objects;

/**
 * Shared Dependency: all four enterprise services use this first handoff.
 * Collaboration: coordinate changes to RequestType, role inboxes and sender history across the team.
 * LogisticsService handles the later handoff from Dispatch to the individual driver.
 */
public final class WorkRoutingService {
    private final EcoSystem system;

    public WorkRoutingService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
    }

    public void submit(WorkRequest request) {
        Objects.requireNonNull(request, "Request is required");
        synchronized (system) {
            UserAccount sender = request.getSender();
            Organization receiver = request.getReceiverOrganization();
            if (system.findAccount(sender.getUsername()).orElse(null) != sender
                    || !sender.isActive() || sender.getEnterprise() == null) {
                throw new IllegalArgumentException("The sender must be active in this ecosystem.");
            }
            if (receiver.getEnterprise().getNetwork() != sender.getEnterprise().getNetwork()
                    || !receiver.getEnterprise().getNetwork().getEnterprises().contains(receiver.getEnterprise())
                    || !receiver.getEnterprise().getOrganizations().contains(receiver)) {
                throw new IllegalArgumentException("Choose a receiving organization in the sender's network.");
            }
            WorkQueue.share(request, receiver.getWorkQueue(), sender.getWorkQueue());
        }
    }
}
