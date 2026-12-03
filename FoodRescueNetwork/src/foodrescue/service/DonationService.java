package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import foodrescue.model.domain.DonorProfile;

/**
 * Primary owner: Eda Imer (Food Donor).
 * Collaboration: Junyao Xu claims these listings and Neelaveni Ambati uses their pickup details.
 * TODO: Add approved-donor publication and preparation actions when building the donor screens.
 */
public final class DonationService {
    private final EcoSystem system;
    private final SafetyService safety;

    public DonationService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
        this.safety = new SafetyService(system);
    }

    public FoodListing publishListing(UserAccount manager, String name, String category, BigDecimal quantityLbs, Instant expiresAt) {

    synchronized (system) {

        // Validate the manager's role and enterprise.
        ServiceAccess.require(system, manager, RoleType.DONOR_MANAGER);

        if (!(manager.getEnterprise() instanceof FoodDonorEnterprise donor)) {
            throw new IllegalArgumentException("A Food Donor Enterprise is required.");
        }

        // Only approved donors can publish listings.
        if (donor.getDonorProfile().getApprovalStatus()
                != DonorProfile.ApprovalStatus.APPROVED) {
            throw new IllegalStateException("Your donor application must be approved first.");
        }

        // Validate expiration and food safety.
        if (expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Choose a future expiration time.");
        }

        if (safety.isCategoryProhibited(donor.getNetwork(), category)) {
            throw new IllegalArgumentException("The selected category is prohibited in this network.");
        }

        // Create and register the listing with a unique ID.
        FoodListing listing = new FoodListing(
                system.nextId("LISTING"),
                donor.getDonorProfile(),
                name,
                category,
                quantityLbs,
                expiresAt
        );

        donor.addListing(listing);

        return listing;
    }
}
    public void editListing(UserAccount manager, FoodListing listing, String name, String category,
                            BigDecimal quantityLbs, Instant expiresAt) {
        synchronized (system) {
            FoodDonorEnterprise donor = requireOwnedListing(manager, listing);
            if (safety.isCategoryProhibited(donor.getNetwork(), category)) {
                throw new IllegalArgumentException("The selected category is prohibited in this network.");
            }
            listing.editDetails(name, category, quantityLbs, expiresAt);
        }
    }

    public void withdrawListing(UserAccount manager, FoodListing listing) {
        synchronized (system) {
            requireOwnedListing(manager, listing);
            listing.withdraw();
        }
    }

    private FoodDonorEnterprise requireOwnedListing(UserAccount manager, FoodListing listing) {
        ServiceAccess.require(system, manager, RoleType.DONOR_MANAGER);
        if (!(manager.getEnterprise() instanceof FoodDonorEnterprise donor)
                || listing == null || !donor.getListings().contains(listing)) {
            throw new IllegalArgumentException("Choose a published listing from your own enterprise.");
        }
        return donor;
    }
}
