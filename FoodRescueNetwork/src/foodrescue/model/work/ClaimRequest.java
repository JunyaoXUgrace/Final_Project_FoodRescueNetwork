package foodrescue.model.work;

import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import java.util.Objects;

/**
 * Shared contract: Junyao Xu initiates a whole-listing claim and Eda Imer receives it.
 * Shared dependency: this confirmation and subsequent preparation use the same FoodListing.
 */
public final class ClaimRequest extends WorkRequest {
    private static final long serialVersionUID = 1L;

    private final FoodListing listing;

    public ClaimRequest(String id, UserAccount sender, Organization receiver, FoodListing listing) {
        super(id, RequestType.CLAIM, sender, receiver);
        this.listing = Objects.requireNonNull(listing, "Listing");
        if (!(receiver.getEnterprise() instanceof FoodDonorEnterprise donor)
                || !donor.getListings().contains(listing)) {
            throw new IllegalArgumentException("Send the claim to the donor that published this listing");
        }
    }

    public FoodListing getListing() {
        return listing;
    }

    @Override
    public String getSubjectId() {
        return listing.getId();
    }

    public Enterprise getFoodBank() {
        return getSender().getEnterprise();
    }
}
