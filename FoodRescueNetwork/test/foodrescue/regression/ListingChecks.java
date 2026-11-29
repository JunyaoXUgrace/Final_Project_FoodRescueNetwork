package foodrescue.regression;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.SafetyPolicy;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.SafetyAlert;
import foodrescue.service.DonationService;
import foodrescue.service.SafetyService;
import foodrescue.service.WorkRoutingService;
import java.math.BigDecimal;
import java.time.Instant;
import static foodrescue.regression.Checks.*;

/** Donor-edit ownership, all-or-nothing field validation, and live safety decisions. */
final class ListingChecks {
    static void run(EcoSystem system) {
        UserAccount manager = account(system, "donor.manager");
        UserAccount coordinator = account(system, "bank.coordinator");
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        Network network = owner.getNetwork();
        DonorProfile donor = owner.getDonorProfile();
        donor.recordDecision(true);
        DonationService donations = new DonationService(system);
        SafetyService safety = new SafetyService(system);

        Instant expiry = Instant.now().plusSeconds(86_400);
        FoodListing listing = new FoodListing(system.nextId("LIST"), donor, "Loaves",
                "Bakery", new BigDecimal("9.25"), expiry);
        owner.addListing(listing);
        String originalId = listing.getId();
        BigDecimal revisedLbs = new BigDecimal("7.50");
        Instant revisedExpiry = expiry.plusSeconds(90);
        donations.editListing(manager, listing, "Bread rolls", "Bread", revisedLbs, revisedExpiry);
        that(listing.getId().equals(originalId) && listing.getDonor() == donor,
                "Editing preserves listing identity and donor");
        that(owner.getListings().stream().anyMatch(record -> record == listing), "Editing preserves the published object");
        that(matchesRevision(listing, revisedLbs, revisedExpiry), "All four editable values are updated");

        rejects(() -> donations.editListing(manager, listing, "Changed", "New", BigDecimal.ZERO, expiry),
                "Zero-pound edit");
        rejects(() -> donations.editListing(manager, listing, "Changed", "New", BigDecimal.ONE, Instant.EPOCH),
                "Past-expiry edit");
        rejects(() -> donations.editListing(manager, listing, " ", "New", BigDecimal.ONE, expiry), "Blank name");
        rejects(() -> donations.editListing(manager, listing, "Changed", " ", BigDecimal.ONE, expiry),
                "Blank category");
        rejects(() -> donations.editListing(coordinator, listing, "Changed", "New", BigDecimal.ONE, expiry),
                "Only a donor manager may edit");
        FoodListing unregistered = new FoodListing(originalId, donor, "Detached", "Bread", BigDecimal.ONE, expiry);
        rejects(() -> donations.withdrawListing(manager, unregistered), "Same ID does not grant ownership");

        FoodDonorEnterprise other = new FoodDonorEnterprise(network, "Other donor",
                new DonorProfile(system.nextId("DONOR"), "Other bakery", "2 Oak Street"));
        network.addEnterprise(other);
        FoodListing foreign = new FoodListing(system.nextId("LIST"), other.getDonorProfile(),
                "Other bread", "Bakery", BigDecimal.TEN, expiry);
        other.addListing(foreign);
        rejects(() -> donations.editListing(manager, foreign, "Changed", "New", BigDecimal.ONE, expiry),
                "Manager may not edit another donor's published record");
        that(matchesRevision(listing, revisedLbs, revisedExpiry), "Rejected edits preserve every field");

        CityHealthDepartmentEnterprise health = (CityHealthDepartmentEnterprise) account(system, "inspector")
                .getEnterprise();
        SafetyPolicy policy = health.getSafetyPolicy();
        that(safety.isUsable(network, listing, revisedExpiry.minusNanos(1)), "Safe immediately before expiry");
        that(!safety.isUsable(network, listing, revisedExpiry), "Exact expiry prevents handoff");
        that(!safety.isUsable(network, unregistered, Instant.now()), "Detached record fails safety check");
        that(!safety.isUsable(new EcoSystem().createNetwork("Other"), listing, Instant.now()),
                "Safety checks stay inside the supplied ecosystem");
        listing.setBlocked(true);
        that(!safety.isUsable(network, listing, Instant.now()), "Alert block takes effect immediately");
        listing.setBlocked(false);
        policy.prohibit("bReAd");
        that(!safety.isUsable(network, listing, Instant.now()), "Current category policy affects existing listings");
        rejects(() -> donations.editListing(manager, listing, "Changed", "Bread", BigDecimal.ONE, expiry),
                "A prohibited new category is rejected");
        that(matchesRevision(listing, revisedLbs, revisedExpiry), "Policy rejection preserves current details");
        donations.editListing(manager, listing, "Rolls", "Bakery", revisedLbs, revisedExpiry);
        that(safety.isUsable(network, listing, Instant.now()), "Manager can correct a prohibited category");

        ClaimRequest claim = new ClaimRequest(system.nextId("REQ"), coordinator, manager.getOrganization(), listing);
        listing.markClaimed(claim);
        WorkRoutingService routing = new WorkRoutingService(system);
        routing.submit(claim);
        that(claim.getStatus() == RequestStatus.CONFIRMED && claim.getListing() == listing
                && coordinator.getWorkQueue().find(claim.getId()).orElseThrow() == claim
                && manager.getOrganization().getWorkQueue().getInboxFor(manager).contains(claim),
                "Confirmed whole-listing claim is shared by Food Bank and Donor Management");
        rejects(() -> donations.editListing(manager, listing, "Change", "Bakery", BigDecimal.ONE, expiry),
                "Claimed listing cannot be edited");
        rejects(() -> donations.withdrawListing(manager, listing), "Claimed listing cannot be withdrawn");
        that(listing.getClaim() == claim && listing.getStatus() == FoodListing.Status.CLAIMED,
                "Claim and state survive rejected changes");

        UserAccount inspector = account(system, "inspector");
        UserAccount compliance = account(system, "compliance.officer");
        CityHealthDepartmentEnterprise otherHealth = new CityHealthDepartmentEnterprise(network, "Other city health");
        network.addEnterprise(otherHealth);
        Organization foreignOffice = otherHealth.getOrganizations().stream()
                .filter(org -> org.supports(RoleType.COMPLIANCE_OFFICER)).findFirst().orElseThrow();
        rejects(() -> new SafetyAlert(system.nextId("REQ"), inspector, foreignOffice, listing, "Misrouted alert"),
                "Internal safety alert cannot be sent to another health enterprise");
        SafetyAlert alert = new SafetyAlert(system.nextId("REQ"), inspector, compliance.getOrganization(),
                listing, "Packaging damage");
        routing.submit(alert);
        that(alert.getStatus() == RequestStatus.OPEN && alert.getListing() == listing
                && compliance.getOrganization().getWorkQueue().getInboxFor(compliance).contains(alert)
                && !inspector.getOrganization().getWorkQueue().getInboxFor(inspector).contains(alert),
                "A new listing alert reaches Compliance, even though its author shares the organization");
        alert.resolve(SafetyAlert.Outcome.RELEASE, "Packaging inspected");
        that(inspector.getWorkQueue().find(alert.getId()).orElseThrow() == alert
                && alert.getStatus() == RequestStatus.RESOLVED, "Alert resolution is visible to its author");
        rejects(() -> alert.resolve(SafetyAlert.Outcome.REJECT, "Second decision"), "Repeat safety resolution");

        FoodListing withdrawn = new FoodListing(system.nextId("LIST"), donor, "Muffins", "Bakery", BigDecimal.TEN, expiry);
        owner.addListing(withdrawn);
        donations.withdrawListing(manager, withdrawn);
        rejects(() -> donations.editListing(manager, withdrawn, "Change", "Bakery", BigDecimal.ONE, expiry),
                "Withdrawn listing cannot be edited");
        that(withdrawn.getStatus() == FoodListing.Status.WITHDRAWN, "Withdrawal is retained");
    }

    private static boolean matchesRevision(FoodListing listing, BigDecimal pounds, Instant expiry) {
        return listing.getName().equals("Bread rolls") && listing.getCategory().equals("Bread")
                && listing.getQuantityLbs().compareTo(pounds) == 0 && listing.getExpiresAt().equals(expiry);
    }
}
