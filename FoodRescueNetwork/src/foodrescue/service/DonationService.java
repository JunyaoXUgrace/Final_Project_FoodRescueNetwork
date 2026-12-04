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
import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.Enterprise;
import foodrescue.model.Organization;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.WorkRequest;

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
    // Submit a donor application to the City Health Department.
    public DonorApprovalRequest submitApprovalRequest(UserAccount manager) {

        synchronized (system) {

            ServiceAccess.require(system, manager, RoleType.DONOR_MANAGER);

            if (!(manager.getEnterprise() instanceof FoodDonorEnterprise donor)) {
                throw new IllegalArgumentException("A Food Donor Enterprise is required.");
            }

            DonorProfile profile = donor.getDonorProfile();

            // Prevent applications from already approved donors.
            if (profile.getApprovalStatus()
                    == DonorProfile.ApprovalStatus.APPROVED) {
                throw new IllegalStateException("This donor is already approved.");
            }

            Organization approvalOrganization = null;

            // Check every approval organization in the donor's network.
            for (Enterprise enterprise : donor.getNetwork().getEnterprises()) {

                if (enterprise instanceof CityHealthDepartmentEnterprise) {

                    for (Organization organization : enterprise.getOrganizations()) {

                        if (organization.supports(RoleType.APPROVAL_OFFICER)) {

                            // Remember the first eligible approval organization.
                            if (approvalOrganization == null) {
                                approvalOrganization = organization;
                            }

                            // Prevent duplicate pending applications across all offices.
                            for (WorkRequest request : organization.getWorkQueue().getRequests()) {

                                if (request instanceof DonorApprovalRequest approval
                                        && approval.getDonor() == profile
                                        && approval.getStatus() == RequestStatus.PENDING) {

                                    throw new IllegalStateException(
                                            "A donor approval request is already pending.");
                                }
                            }
                        }
                    }
                }
            }

            // Ensure an approval organization exists before creating the request.
            if (approvalOrganization == null) {
                throw new IllegalStateException(
                        "No donor approval organization was found in this network.");
            }

            DonorApprovalRequest request = new DonorApprovalRequest(
                    system.nextId("REQ"),
                    manager,
                    approvalOrganization,
                    profile
            );

            // Route the request only after all approval offices have been checked.
            new WorkRoutingService(system).submit(request);

            return request;
        }
    }
    // Mark a claimed donation as ready for collection.
    public void markReadyForPickup(UserAccount staff, FoodListing listing) {

        synchronized (system) {

            ServiceAccess.require(system, staff, RoleType.PREPARATION_STAFF);

            // Verify that the listing belongs to the staff's enterprise.
            if (!(staff.getEnterprise() instanceof FoodDonorEnterprise donor)
                    || listing == null
                    || !donor.getListings().contains(listing)) {

                throw new IllegalArgumentException("Choose a listing from your own enterprise.");
            }

            // Only claimed donations can be prepared for pickup.
            if (listing.getStatus() != FoodListing.Status.CLAIMED) {
                throw new IllegalStateException("Only claimed donations can be marked ready for pickup.");
            }

            // Prevent expired or unsafe food from being prepared.
            if (!safety.isUsable(donor.getNetwork(), listing, Instant.now())) {
                throw new IllegalStateException( "This donation is expired, blocked, or prohibited.");
            }

            listing.markReadyForPickup();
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
