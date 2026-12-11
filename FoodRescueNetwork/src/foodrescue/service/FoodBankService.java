package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.ModelValues;
import foodrescue.model.domain.WasteRecord;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.WorkRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

// [Junyao Xu] Food Bank owns claims, receipt, distribution, and waste records.
// [Junyao Xu] Eda Imer supplies listings, Neelaveni Ambati tracks trips, and Sonal Gabburi manages safety policy.
public final class FoodBankService {
    private final EcoSystem system;
    private final SafetyService safety;
    private final WorkRoutingService routing;

    public FoodBankService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
        this.safety = new SafetyService(system);
        this.routing = new WorkRoutingService(system);
    }

    // [Junyao Xu] Recheck the current policy and expiration whenever the coordinator refreshes.
    public List<FoodListing> getAvailableListings(UserAccount coordinator) {
        synchronized (system) {
            Network network = bankFor(coordinator, RoleType.FOOD_BANK_COORDINATOR).getNetwork();
            Instant now = Instant.now();
            return donorsIn(network).stream()
                    .flatMap(donor -> donor.getListings().stream())
                    .filter(listing -> isClaimable(network, listing, now))
                    .toList();
        }
    }

    public List<FoodListing> getClaimedListings(UserAccount coordinator) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(coordinator, RoleType.FOOD_BANK_COORDINATOR);
            return donorsIn(bank.getNetwork()).stream()
                    .flatMap(donor -> donor.getListings().stream())
                    .filter(listing -> listing.getClaimingBank() == bank)
                    .toList();
        }
    }

    // [Junyao Xu] Claim the whole listing and send the confirmation to the donor that published it.
    public ClaimRequest claimListing(UserAccount coordinator, FoodListing listing) {
        synchronized (system) {
            Network network = bankFor(coordinator, RoleType.FOOD_BANK_COORDINATOR).getNetwork();
            if (listing == null || !isClaimable(network, listing, Instant.now())) {
                throw new IllegalStateException("Choose an available, safe listing from an approved donor.");
            }
            FoodDonorEnterprise donor = donorsIn(network).stream()
                    .filter(owner -> owner.getListings().contains(listing))
                    .findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown listing."));
            Organization recipient = donor.getOrganizations().stream()
                    .filter(org -> org.supports(RoleType.DONOR_MANAGER))
                    .findFirst().orElseThrow(() -> new IllegalStateException("The donor has no management office."));
            ClaimRequest claim = new ClaimRequest(system.nextId("REQ"), coordinator, recipient, listing);
            routing.submit(claim);
            listing.markClaimed(claim);
            return claim;
        }
    }

    public List<Organization> getDispatchOrganizations(UserAccount coordinator) {
        synchronized (system) {
            Network network = bankFor(coordinator, RoleType.FOOD_BANK_COORDINATOR).getNetwork();
            return network.getEnterprises().stream()
                    .filter(VolunteerLogisticsEnterprise.class::isInstance)
                    .flatMap(fleet -> fleet.getOrganizations().stream())
                    .filter(org -> org.supports(RoleType.DISPATCHER))
                    .toList();
        }
    }

    // [Junyao Xu] Dispatch can receive the request while food is being prepared.
    // [Junyao Xu] Logistics checks readiness before assignment. A failed trip stays in the history.
    public PickupRequest requestPickup(UserAccount coordinator, FoodListing listing, Organization dispatch) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(coordinator, RoleType.FOOD_BANK_COORDINATOR);
            if (listing == null || listing.getClaimingBank() != bank) {
                throw new IllegalArgumentException("Choose a listing claimed by this food bank.");
            }
            requireRouted(listing.getClaim());
            requireUsable(bank, listing);
            if (!getDispatchOrganizations(coordinator).contains(dispatch)) {
                throw new IllegalArgumentException("Choose a Dispatch organization in this network.");
            }
            boolean alreadyRequested = getPickupRequests(coordinator).stream()
                    .anyMatch(trip -> trip.getListing() == listing && trip.getStatus() != RequestStatus.FAILED);
            if (alreadyRequested) {
                throw new IllegalStateException("This listing already has an open or delivered pickup.");
            }
            PickupRequest pickup = new PickupRequest(system.nextId("REQ"), coordinator, dispatch, listing);
            routing.submit(pickup);
            return pickup;
        }
    }

    public List<PickupRequest> getPickupRequests(UserAccount actor) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(actor, RoleType.FOOD_BANK_COORDINATOR, RoleType.INVENTORY_STAFF);
            return sentByBank(bank, PickupRequest.class);
        }
    }

    public List<PickupRequest> getReceivablePickups(UserAccount inventory) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(inventory, RoleType.INVENTORY_STAFF);
            Instant now = Instant.now();
            return sentByBank(bank, PickupRequest.class).stream()
                    .filter(trip -> trip.getStatus() == RequestStatus.DELIVERED && !trip.isReceiptConfirmed())
                    .filter(trip -> safety.isUsable(bank.getNetwork(), trip.getListing(), now))
                    .toList();
        }
    }

    // [Junyao Xu] The bank registers the batch and confirms receipt together, once per listing.
    public InventoryBatch confirmReceipt(UserAccount inventory, PickupRequest pickup) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(inventory, RoleType.INVENTORY_STAFF);
            requireRouted(pickup);
            if (pickup.getFoodBank() != bank) {
                throw new IllegalArgumentException("This pickup belongs to a different food bank.");
            }
            requireUsable(bank, pickup.getListing());
            InventoryBatch batch = InventoryBatch.fromDelivery(system.nextId("BATCH"), pickup);
            bank.addInventoryBatch(batch);
            return batch;
        }
    }

    public List<InventoryBatch> getInventoryBatches(UserAccount actor) {
        synchronized (system) {
            return bankFor(actor, RoleType.INVENTORY_STAFF, RoleType.DISTRIBUTION_STAFF).getInventoryBatches();
        }
    }

    public List<InventoryBatch> getDistributableBatches(UserAccount distribution) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(distribution, RoleType.DISTRIBUTION_STAFF);
            Instant now = Instant.now();
            return bank.getInventoryBatches().stream()
                    .filter(batch -> batch.getAvailableLbs().signum() > 0)
                    .filter(batch -> safety.isUsable(bank.getNetwork(), batch.getListing(), now))
                    .toList();
        }
    }

    // [Junyao Xu] Send the program's request to the Food Intake office associated with this batch.
    public DistributionRequest requestDistribution(UserAccount distribution, InventoryBatch batch,
                                                   String programName, BigDecimal pounds) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(distribution, RoleType.DISTRIBUTION_STAFF);
            requireOwnedBatch(bank, batch);
            requireUsable(bank, batch.getListing());
            ModelValues.positiveLbs(pounds);

            // A short input like 1e-2147483647 can expand to billions of digits on screen.
            final int maxDigits = 1_000;
            if (Math.abs((long) pounds.scale()) > maxDigits || pounds.precision() > maxDigits) {
                throw new IllegalArgumentException("Enter pounds with fewer digits or a smaller exponent.");
            }
            if (pounds.compareTo(batch.getAvailableLbs()) > 0) {
                throw new IllegalArgumentException("The request exceeds the available pounds.");
            }
            Organization intake = batch.getSourcePickup().getSender().getOrganization();
            if (!bank.getOrganizations().contains(intake) || !intake.supports(RoleType.INVENTORY_STAFF)) {
                throw new IllegalStateException("The receiving Food Intake office is unavailable.");
            }

            // [Junyao Xu] The constructor links the request to the batch. Check both queues first.
            String id = system.nextId("REQ");
            if (distribution.getWorkQueue().find(id).isPresent() || intake.getWorkQueue().find(id).isPresent()) {
                throw new IllegalStateException("A work queue already contains request " + id + ".");
            }
            DistributionRequest request = new DistributionRequest(id, distribution, intake, batch, programName, pounds);
            routing.submit(request);
            return request;
        }
    }

    public List<DistributionRequest> getDistributionRequests(UserAccount actor) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(actor, RoleType.INVENTORY_STAFF, RoleType.DISTRIBUTION_STAFF);
            Organization office = actor.getOrganization();
            if (actor.getRole().getType() == RoleType.INVENTORY_STAFF) {
                return office.getWorkQueue().getInboxFor(actor).stream()
                        .filter(DistributionRequest.class::isInstance)
                        .map(DistributionRequest.class::cast)
                        .toList();
            }
            return sentByBank(bank, DistributionRequest.class).stream()
                    .filter(request -> request.getSender().getOrganization() == office)
                    .toList();
        }
    }

    public void reserve(UserAccount inventory, DistributionRequest request, String note) {
        synchronized (system) {
            FoodBankEnterprise bank = requireInventoryRecipient(inventory, request);
            requireUsable(bank, request.getBatch().getListing());
            request.decide(true, note);
        }
    }

    // [Junyao Xu] Staff can reject a pending request or release a reservation during a safety hold.
    public void release(UserAccount inventory, DistributionRequest request, String note) {
        synchronized (system) {
            requireInventoryRecipient(inventory, request);
            request.decide(false, note);
        }
    }

    public void deduct(UserAccount distribution, DistributionRequest request) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(distribution, RoleType.DISTRIBUTION_STAFF);
            requireRouted(request);
            if (request.getSender().getOrganization() != distribution.getOrganization()) {
                throw new IllegalArgumentException("This request belongs to another distribution organization.");
            }
            requireOwnedBatch(bank, request.getBatch());
            requireUsable(bank, request.getBatch().getListing());
            request.complete();
        }
    }

    // [Junyao Xu] Record the entire expired remainder once. Release approved reservations first.
    public WasteRecord recordWaste(UserAccount inventory, InventoryBatch batch, String reason) {
        synchronized (system) {
            FoodBankEnterprise bank = bankFor(inventory, RoleType.INVENTORY_STAFF);
            requireOwnedBatch(bank, batch);
            if (!batch.getListing().isExpiredAt(Instant.now())) {
                throw new IllegalStateException("Only expired inventory can be recorded as waste here.");
            }
            BigDecimal remaining = batch.getRemainingLbs();
            if (batch.getWasteRecord() != null || remaining.signum() <= 0) {
                throw new IllegalStateException("This batch has no remaining pounds to record as waste.");
            }
            if (batch.getReservedLbs().signum() > 0) {
                throw new IllegalStateException("Release the approved reservations for this batch first.");
            }
            WasteRecord record = new WasteRecord(system.nextId("WASTE"), batch, remaining, reason);
            bank.addWasteRecord(record);
            return record;
        }
    }

    public List<WasteRecord> getWasteRecords(UserAccount inventory) {
        synchronized (system) {
            return bankFor(inventory, RoleType.INVENTORY_STAFF).getWasteRecords();
        }
    }

    private List<FoodDonorEnterprise> donorsIn(Network network) {
        return network.getEnterprises().stream()
                .filter(FoodDonorEnterprise.class::isInstance)
                .map(FoodDonorEnterprise.class::cast)
                .toList();
    }

    private boolean isClaimable(Network network, FoodListing listing, Instant now) {
        return listing.getStatus() == FoodListing.Status.AVAILABLE
                && listing.getDonor().getApprovalStatus() == DonorProfile.ApprovalStatus.APPROVED
                && safety.isUsable(network, listing, now);
    }

    private <T extends WorkRequest> List<T> sentByBank(FoodBankEnterprise bank, Class<T> type) {
        return system.getAccounts().stream()
                .filter(sender -> sender.getEnterprise() == bank)
                .flatMap(sender -> sender.getWorkQueue().getRequests().stream()
                        .filter(request -> request.getSender() == sender))
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    private FoodBankEnterprise bankFor(UserAccount actor, RoleType... roles) {
        if (actor == null || !(actor.getEnterprise() instanceof FoodBankEnterprise bank)
                || !Arrays.asList(roles).contains(actor.getRole().getType())) {
            throw new IllegalArgumentException("This action requires an authorized Food Bank role.");
        }
        ServiceAccess.require(system, actor, actor.getRole().getType());
        return bank;
    }

    private FoodBankEnterprise requireInventoryRecipient(UserAccount inventory, DistributionRequest request) {
        FoodBankEnterprise bank = bankFor(inventory, RoleType.INVENTORY_STAFF);
        requireRouted(request);
        if (request.getReceiverOrganization() != inventory.getOrganization()) {
            throw new IllegalArgumentException("This request belongs to another Food Intake office.");
        }
        requireOwnedBatch(bank, request.getBatch());
        return bank;
    }

    private void requireOwnedBatch(FoodBankEnterprise bank, InventoryBatch batch) {
        if (batch == null || !bank.getInventoryBatches().contains(batch)) {
            throw new IllegalArgumentException("Choose a received inventory batch from this food bank.");
        }
    }

    private void requireRouted(WorkRequest request) {
        if (request == null || request.getSender().getWorkQueue().find(request.getId()).orElse(null) != request
                || request.getReceiverOrganization().getWorkQueue().find(request.getId()).orElse(null) != request) {
            throw new IllegalArgumentException("Route the original request before processing it.");
        }
    }

    private void requireUsable(FoodBankEnterprise bank, FoodListing listing) {
        if (!safety.isUsable(bank.getNetwork(), listing, Instant.now())) {
            throw new IllegalStateException("The source listing is unavailable under the current safety policy.");
        }
    }
}