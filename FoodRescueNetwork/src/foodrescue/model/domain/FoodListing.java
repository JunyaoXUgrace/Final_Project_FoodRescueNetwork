package foodrescue.model.domain;

import foodrescue.model.Enterprise;
import foodrescue.model.work.ClaimRequest;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Primary owner: Eda Imer (Food Donor).
 * Collaboration: Junyao Xu claims the whole listing, Neelaveni Ambati uses readiness
 * and the donor address, and Sonal Gabburi blocks the listing for safety.
 * Shared dependency: claims, trips and inventory all retain this exact listing.
 */
public final class FoodListing implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        AVAILABLE, CLAIMED, READY_FOR_PICKUP, WITHDRAWN
    }

    private final String id;
    private final DonorProfile donor;
    private String name;
    private String category;
    private BigDecimal quantityLbs;
    private Instant expiresAt;
    private final Instant createdAt;
    private Status status = Status.AVAILABLE;
    private ClaimRequest claim;
    private boolean blocked;

    public FoodListing(String id, DonorProfile donor, String name, String category,
            BigDecimal quantityLbs, Instant expiresAt) {
        this.id = ModelValues.text(id, "Listing ID");
        this.donor = Objects.requireNonNull(donor, "Donor");
        this.createdAt = Instant.now();
        replaceDetails(name, category, quantityLbs, expiresAt);
    }

    /** DonationService verifies the signed-in manager and enterprise before an edit. */
    public void editDetails(String name, String category, BigDecimal quantityLbs, Instant expiresAt) {
        if (status != Status.AVAILABLE) {
            throw new IllegalStateException("Only an available, unclaimed listing can be edited.");
        }
        if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Choose a future expiration time.");
        }
        replaceDetails(name, category, quantityLbs, expiresAt);
    }

    private void replaceDetails(String name, String category, BigDecimal quantityLbs, Instant expiresAt) {
        String validName = ModelValues.text(name, "Food name");
        String validCategory = ModelValues.text(category, "Food category");
        BigDecimal validQuantity = ModelValues.positiveLbs(quantityLbs);
        Objects.requireNonNull(expiresAt, "Expiration");
        this.name = validName;
        this.category = validCategory;
        this.quantityLbs = validQuantity;
        this.expiresAt = expiresAt;
    }

    public String getId() {
        return id;
    }

    public DonorProfile getDonor() {
        return donor;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getQuantityLbs() {
        return quantityLbs;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
    
    // Returns the original creation time for monthly reporting.
    public Instant getCreatedAt() {
        return createdAt;
    }

    public Status getStatus() {
        return status;
    }

    /** Returns null until a food bank claims this listing. */
    public ClaimRequest getClaim() {
        return claim;
    }

    public Enterprise getClaimingBank() {
        return claim == null ? null : claim.getFoodBank();
    }

    public boolean isBlocked() {
        return blocked;
    }

    public boolean isExpiredAt(Instant time) {
        return !expiresAt.isAfter(Objects.requireNonNull(time, "Time"));
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    /** The future Food Bank claim action checks safety and routes this confirmation. */
    public void markClaimed(ClaimRequest claim) {
        Objects.requireNonNull(claim, "Claim request");
        if (claim.getListing() != this) {
            throw new IllegalArgumentException("The claim must reference this listing");
        }
        changeStatus(Status.AVAILABLE, Status.CLAIMED);
        this.claim = claim;
    }

    public void markReadyForPickup() {
        changeStatus(Status.CLAIMED, Status.READY_FOR_PICKUP);
    }

    public void withdraw() {
        changeStatus(Status.AVAILABLE, Status.WITHDRAWN);
    }

    private void changeStatus(Status expected, Status next) {
        if (status != expected) {
            throw new IllegalStateException("Cannot move listing from " + status + " to " + next);
        }
        status = next;
    }

    @Override
    public String toString() {
        return id;
    }
}
