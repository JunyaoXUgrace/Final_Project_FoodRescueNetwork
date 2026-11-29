package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.WorkRequest;
import java.time.Instant;
import java.util.Objects;

/**
 * Primary Owner: Junyao Xu. Collaboration: Eda Imer supplies the claimed listing,
 * Neelaveni Ambati the delivered pickup, and Sonal Gabburi the current safety policy.
 * Development TODO: add the Food Bank screens, claim coordination and waste workflow.
 */
public final class FoodBankService {
    private final EcoSystem system;
    private final SafetyService safety;

    public FoodBankService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
        this.safety = new SafetyService(system);
    }

    /** A driver delivery alone creates no stock. Only the receiving bank may confirm it. */
    public InventoryBatch confirmReceipt(UserAccount inventory, PickupRequest pickup) {
        synchronized (system) {
            ServiceAccess.require(system, inventory, RoleType.INVENTORY_STAFF);
            requireRouted(pickup);
            if (inventory.getEnterprise() != pickup.getFoodBank()) {
                throw new IllegalArgumentException("This pickup belongs to a different food bank.");
            }
            requireUsable(inventory, pickup.getListing());
            InventoryBatch batch = InventoryBatch.fromDelivery(system.nextId("BATCH"), pickup);
            ((FoodBankEnterprise) inventory.getEnterprise()).addInventoryBatch(batch);
            return batch;
        }
    }

    /** Approve a pending, routed request if its full quantity fits the available stock. */
    public void reserve(UserAccount inventory, DistributionRequest request, String note) {
        synchronized (system) {
            requireInventoryRecipient(inventory, request);
            requireUsable(inventory, request.getBatch().getListing());
            request.decide(true, note);
        }
    }

    /** Rejection remains possible after a safety hold so a reservation can be released. */
    public void release(UserAccount inventory, DistributionRequest request, String note) {
        synchronized (system) {
            requireInventoryRecipient(inventory, request);
            request.decide(false, note);
        }
    }

    /** Distribution staff confirm once, drawing only on their approved reservation. */
    public void deduct(UserAccount distribution, DistributionRequest request) {
        synchronized (system) {
            ServiceAccess.require(system, distribution, RoleType.DISTRIBUTION_STAFF);
            requireRouted(request);
            if (distribution.getOrganization() != request.getSender().getOrganization()) {
                throw new IllegalArgumentException("This request belongs to another distribution organization.");
            }
            requireUsable(distribution, request.getBatch().getListing());
            request.complete();
        }
    }

    private void requireInventoryRecipient(UserAccount actor, DistributionRequest request) {
        ServiceAccess.require(system, actor, RoleType.INVENTORY_STAFF);
        requireRouted(request);
        if (actor.getOrganization() != request.getReceiverOrganization()) {
            throw new IllegalArgumentException("This request belongs to another intake organization.");
        }
    }

    private void requireRouted(WorkRequest request) {
        Objects.requireNonNull(request, "Request");
        if (request.getSender().getWorkQueue().find(request.getId()).orElse(null) != request
                || request.getReceiverOrganization().getWorkQueue().find(request.getId()).orElse(null) != request) {
            throw new IllegalArgumentException("Route the original request before processing it.");
        }
    }

    private void requireUsable(UserAccount actor, FoodListing listing) {
        if (!safety.isUsable(actor.getEnterprise().getNetwork(), listing, Instant.now())) {
            throw new IllegalStateException("The source listing is unavailable under the current safety policy.");
        }
    }
}
