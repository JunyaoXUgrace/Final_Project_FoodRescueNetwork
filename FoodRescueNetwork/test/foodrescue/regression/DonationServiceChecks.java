/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodrescue.regression;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.ClaimRequest;
import foodrescue.service.DonationService;
import foodrescue.service.WorkRoutingService;
import java.math.BigDecimal;
import java.time.Instant;
import static foodrescue.regression.Checks.*;

/** Tests donor publication, approval validation and pickup readiness. */
final class DonationServiceChecks {

    static void run(EcoSystem system) {

        UserAccount manager = account(system, "donor.manager");
        UserAccount staff = account(system, "prep.staff");
        UserAccount bank = account(system, "bank.coordinator");

        FoodDonorEnterprise donor =
                (FoodDonorEnterprise) manager.getEnterprise();

        DonationService donations = new DonationService(system);
        Instant expiry = Instant.now().plusSeconds(86400);

        // Unapproved donors cannot publish food.
        rejects(() -> donations.publishListing(manager, "Bread",
                "Bakery", BigDecimal.TEN, expiry),
                "Unapproved donor cannot publish");

        // The starter scenario already contains a pending application.
        rejects(() -> donations.submitApprovalRequest(manager),
                "Duplicate pending application");

        donor.getDonorProfile().recordDecision(true);

        rejects(() -> donations.submitApprovalRequest(manager),
                "Approved donor cannot reapply");

        // Validate listing inputs and permissions.
        rejects(() -> donations.publishListing(manager, "Bread",
                "Bakery", BigDecimal.ZERO, expiry),
                "Zero quantity rejected");

        rejects(() -> donations.publishListing(manager, "Bread",
                "Bakery", BigDecimal.TEN, Instant.EPOCH),
                "Expired listing rejected");

        rejects(() -> donations.publishListing(manager, " ",
                "Bakery", BigDecimal.TEN, expiry),
                "Blank food name rejected");

        rejects(() -> donations.publishListing(bank, "Bread",
                "Bakery", BigDecimal.TEN, expiry),
                "Unauthorized publication rejected");

        // Publish a valid donation.
        FoodListing listing = donations.publishListing(manager,
                "Bread", "Bakery", BigDecimal.TEN, expiry);

        that(donor.getListings().contains(listing)
                && listing.getStatus() == FoodListing.Status.AVAILABLE,
                "Approved donor successfully publishes food");

        rejects(() -> donations.markReadyForPickup(staff, listing),
                "Unclaimed listing cannot be marked ready");

        // Simulate a confirmed Food Bank claim.
        ClaimRequest claim = new ClaimRequest(system.nextId("REQ"),
                bank, manager.getOrganization(), listing);

        listing.markClaimed(claim);
        new WorkRoutingService(system).submit(claim);

        rejects(() -> donations.markReadyForPickup(manager, listing),
                "Only preparation staff can mark food ready");

        listing.setBlocked(true);

        rejects(() -> donations.markReadyForPickup(staff, listing),
                "Blocked food cannot be marked ready");

        listing.setBlocked(false);

        // Complete the preparation workflow.
        donations.markReadyForPickup(staff, listing);

        that(listing.getStatus() == FoodListing.Status.READY_FOR_PICKUP,
                "Claimed food is successfully marked ready");

        rejects(() -> donations.markReadyForPickup(staff, listing),
                "Repeated readiness update rejected");
    }
}
