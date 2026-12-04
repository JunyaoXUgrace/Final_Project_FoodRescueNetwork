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
import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.RequestStatus;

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
        testNewApproval();
        testMultipleApprovalOffices();
    }
    // Verify successful approval submission using a fresh donor.
    private static void testNewApproval() {

        EcoSystem.DemoSetup demo = new EcoSystem.DemoSetup();
        EcoSystem system = demo.getSystem();

        Network network = system.createNetwork("Test Network");

        DonorProfile profile = new DonorProfile(
                system.nextId("DONOR"),
                "Test Bakery",
                "10 Test Street");

        FoodDonorEnterprise donor =
                new FoodDonorEnterprise(network, "Test Donor", profile);

        CityHealthDepartmentEnterprise health =
                new CityHealthDepartmentEnterprise(network, "Test Health");

        network.addEnterprise(donor);
        network.addEnterprise(health);

        Organization management = donor.getOrganizations().stream()
                .filter(org -> org.supports(RoleType.DONOR_MANAGER))
                .findFirst().orElseThrow();

        Organization approval = health.getOrganizations().stream()
                .filter(org -> org.supports(RoleType.APPROVAL_OFFICER))
                .findFirst().orElseThrow();

        UserAccount manager = demo.createAccount(
                "test.manager", "Test Manager",
                RoleType.DONOR_MANAGER, management);

        UserAccount officer = demo.createAccount(
                "test.officer", "Test Officer",
                RoleType.APPROVAL_OFFICER, approval);

        DonationService donations = new DonationService(system);

        DonorApprovalRequest request =
                donations.submitApprovalRequest(manager);

        // Verify the request status and both work queues.
        that(request.getStatus() == RequestStatus.PENDING,
                "New approval request is pending");

        that(manager.getWorkQueue().find(request.getId())
                .orElseThrow() == request,
                "Approval request appears in manager's queue");

        that(approval.getWorkQueue().getInboxFor(officer)
                .contains(request),
                "Approval request reaches the approval officer");

        rejects(() -> donations.submitApprovalRequest(manager),
                "Duplicate approval submission rejected");
    }
        // Verify duplicate approval prevention across multiple offices.
    private static void testMultipleApprovalOffices() {

        EcoSystem.DemoSetup demo = new EcoSystem.DemoSetup();
        EcoSystem system = demo.getSystem();

        Network network = system.createNetwork("Multi-Office Network");

        DonorProfile profile = new DonorProfile(
                system.nextId("DONOR"),
                "Test Bakery",
                "20 Test Street");

        FoodDonorEnterprise donor =
                new FoodDonorEnterprise(network, "Test Donor", profile);

        CityHealthDepartmentEnterprise healthOne =
                new CityHealthDepartmentEnterprise(network, "Health Office One");

        CityHealthDepartmentEnterprise healthTwo =
                new CityHealthDepartmentEnterprise(network, "Health Office Two");

        network.addEnterprise(donor);
        network.addEnterprise(healthOne);
        network.addEnterprise(healthTwo);

        Organization management = donor.getOrganizations().stream()
                .filter(org -> org.supports(RoleType.DONOR_MANAGER))
                .findFirst().orElseThrow();

        Organization approvalTwo = healthTwo.getOrganizations().stream()
                .filter(org -> org.supports(RoleType.APPROVAL_OFFICER))
                .findFirst().orElseThrow();

        UserAccount manager = demo.createAccount(
                "multi.manager", "Test Manager",
                RoleType.DONOR_MANAGER, management);

        // Create an existing pending application in the second office.
        DonorApprovalRequest existingRequest = new DonorApprovalRequest(
                system.nextId("REQ"),
                manager,
                approvalTwo,
                profile);

        new WorkRoutingService(system).submit(existingRequest);

        that(existingRequest.getStatus() == RequestStatus.PENDING,
                "Existing application is pending in second office");

        DonationService donations = new DonationService(system);

        // Reject duplicates even when the first office has no application.
        rejects(() -> donations.submitApprovalRequest(manager),
                "Duplicate application across approval offices rejected");
    }
    
}

