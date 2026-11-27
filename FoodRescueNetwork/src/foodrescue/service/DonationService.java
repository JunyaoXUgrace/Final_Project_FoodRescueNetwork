package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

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
