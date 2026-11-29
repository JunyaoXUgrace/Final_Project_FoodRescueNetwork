package foodrescue.config;

import foodrescue.model.EcoSystem;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.service.WorkRoutingService;

// Shared dependency: Eda’s donor application and Sonal’s inspection use the same applicant.
// Development TODO: Extend these fixtures with Java Faker and the proposal’s invalid-action scenarios.
/** One applicant, two handoffs. The four enterprise teams can build on this fixture. */
final class StarterScenario {
    private StarterScenario() {}

    static void populate(EcoSystem system) {
        UserAccount manager = system.findAccount("donor.manager").orElseThrow();
        UserAccount officer = system.findAccount("approval.officer").orElseThrow();
        UserAccount inspector = system.findAccount("inspector").orElseThrow();
        DonorProfile donor = ((FoodDonorEnterprise) manager.getEnterprise()).getDonorProfile();
        WorkRoutingService routing = new WorkRoutingService(system);
        routing.submit(new DonorApprovalRequest(system.nextId("REQ"), manager,
                officer.getOrganization(), donor));
        routing.submit(new InspectionRequest(system.nextId("REQ"), officer,
                inspector.getOrganization(), donor));
    }
}
