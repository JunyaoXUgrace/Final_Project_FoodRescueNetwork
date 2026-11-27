package foodrescue.model;

import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.organization.DonorManagementOrganization;
import foodrescue.model.organization.FoodPreparationOrganization;
import java.util.List;
import java.util.Objects;

/** Primary owner: Eda Imer. All branches use the published listing objects in this directory. */
public final class FoodDonorEnterprise extends Enterprise {
    private static final long serialVersionUID = 1L;

    private final DonorProfile donorProfile;
    private final RecordDirectory<FoodListing> listings = new RecordDirectory<>();

    public FoodDonorEnterprise(Network network, String name, DonorProfile donorProfile) {
        super(network, name, EnterpriseType.FOOD_DONOR);
        this.donorProfile = Objects.requireNonNull(donorProfile);
        addOrganization(new DonorManagementOrganization(this));
        addOrganization(new FoodPreparationOrganization(this));
    }

    public DonorProfile getDonorProfile() { return donorProfile; }
    public List<FoodListing> getListings() { return listings.all(); }

    public void addListing(FoodListing listing) {
        Objects.requireNonNull(listing, "Listing is required.");
        if (listing.getDonor() != donorProfile) {
            throw new IllegalArgumentException("The listing must belong to this donor.");
        }
        listings.add(listing.getId(), listing);
    }
}
