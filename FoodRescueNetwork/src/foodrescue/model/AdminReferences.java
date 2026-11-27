package foodrescue.model;

import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.*;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Primary owners: Neelaveni Ambati for enterprise removal and Eda Imer for staff and organization removal.
 * Collaboration: All four branches retain the original participants in requests, including completed work.
 * Use the current object graph so a second index cannot drift from the business records.
 */
final class AdminReferences {
    private AdminReferences() {}

    static void requireUnusedAccount(EcoSystem system, UserAccount user) {
        boolean driverProfile = user.getEnterprise() instanceof VolunteerLogisticsEnterprise logistics
                && logistics.getDrivers().stream().anyMatch(profile -> profile.getAccount() == user);
        if (driverProfile || !user.getWorkQueue().getRequests().isEmpty()
                || retainedRequests(system).stream().anyMatch(r -> r.getSender() == user || r.getAssignedTo() == user)) {
            throw new IllegalStateException("The account has business history or a driver profile. Deactivate it to retain its links.");
        }
    }

    static void requireUnusedOrganization(EcoSystem system, Organization org) {
        if (!org.getAccounts().isEmpty() || !org.getWorkQueue().getRequests().isEmpty()
                || retainedRequests(system).stream().anyMatch(r -> r.getReceiverOrganization() == org)) {
            throw new IllegalStateException("The organization still has accounts or work requests.");
        }
    }

    static void requireUnusedEnterprise(EcoSystem system, Enterprise enterprise) {
        requireUnusedOrganization(system, enterprise.getAdminOrganization());
        for (Organization org : enterprise.getOrganizations()) requireUnusedOrganization(system, org);
        boolean hasData = switch (enterprise.getType()) {
            case FOOD_BANK -> !((FoodBankEnterprise) enterprise).getInventoryBatches().isEmpty();
            case VOLUNTEER_LOGISTICS -> !((VolunteerLogisticsEnterprise) enterprise).getDrivers().isEmpty();
            case CITY_HEALTH_DEPARTMENT -> !((CityHealthDepartmentEnterprise) enterprise)
                    .getSafetyPolicy().getProhibitedCategories().isEmpty();
            case FOOD_DONOR -> donorHasHistory(system, (FoodDonorEnterprise) enterprise);
        };
        if (hasData) throw new IllegalStateException("The enterprise has business records or a policy in use.");
    }

    private static boolean donorHasHistory(EcoSystem system, FoodDonorEnterprise donor) {
        DonorProfile profile = donor.getDonorProfile();
        return !donor.getListings().isEmpty() || profile.getApprovalStatus() != DonorProfile.ApprovalStatus.PENDING
                || retainedRequests(system).stream().anyMatch(request -> referencesDonor(request, profile));
    }

    private static boolean referencesDonor(WorkRequest request, DonorProfile donor) {
        return switch (request.getType()) {
            case DONOR_APPROVAL -> ((DonorApprovalRequest) request).getDonor() == donor;
            case INSPECTION -> ((InspectionRequest) request).getDonor() == donor;
            case CLAIM -> ((ClaimRequest) request).getListing().getDonor() == donor;
            case PICKUP -> ((PickupRequest) request).getListing().getDonor() == donor;
            case SAFETY_ALERT -> ((SafetyAlert) request).getListing().getDonor() == donor;
            case DISTRIBUTION -> ((DistributionRequest) request).getBatch().getListing().getDonor() == donor;
        };
    }

    private static Set<WorkRequest> retainedRequests(EcoSystem system) {
        Set<WorkRequest> result = new LinkedHashSet<>();
        for (UserAccount user : system.getAccounts()) result.addAll(user.getWorkQueue().getRequests());
        for (Network network : system.getNetworks()) {
            for (Enterprise enterprise : network.getEnterprises()) {
                result.addAll(enterprise.getAdminOrganization().getWorkQueue().getRequests());
                for (Organization org : enterprise.getOrganizations()) result.addAll(org.getWorkQueue().getRequests());
                if (enterprise instanceof FoodDonorEnterprise donor) {
                    for (FoodListing listing : donor.getListings()) {
                        if (listing.getClaim() != null) result.add(listing.getClaim());
                    }
                }
                if (enterprise instanceof FoodBankEnterprise bank) {
                    for (InventoryBatch batch : bank.getInventoryBatches()) {
                        result.add(batch.getSourcePickup());
                        result.addAll(batch.getDistributionRequests());
                    }
                }
            }
        }
        return result;
    }
}
