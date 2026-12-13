package foodrescue.service;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.ModelValues;
import foodrescue.model.domain.SafetyPolicy;
import java.time.Instant;
import java.util.Objects;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.Organization;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.SafetyAlert;
import foodrescue.model.work.WorkRequest;
import foodrescue.model.domain.DonorProfile;

/**
 * Primary owner: Sonal Gabburi (City Health).
 * Collaboration: Eda Imer, Junyao Xu and Neelaveni Ambati use this check before handoffs.
 * TODO: Connect inspector alerts and compliance decisions to the source listing's blocked flag.
 */
public final class SafetyService {
    private final EcoSystem system;

    public SafetyService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
    }

    /** Tests live safety for a published record. The caller also checks role and workflow state. */
    public boolean isUsable(Network network, FoodListing listing, Instant at) {
        Objects.requireNonNull(at, "Time is required.");
        synchronized (system) {
            if (network == null || network.getEcoSystem() != system || listing == null
                    || listing.isBlocked() || listing.isExpiredAt(at)) {
                return false;
            }
            for (Enterprise enterprise : network.getEnterprises()) {
                if (enterprise instanceof FoodDonorEnterprise donor && donor.getListings().contains(listing)) {
                    return !isCategoryProhibited(network, listing.getCategory());
                }
            }
            return false;
        }
    }

    /** Consult the current City Health policies for the proposed category, including during edits. */
    public boolean isCategoryProhibited(Network network, String category) {
        if (network == null || network.getEcoSystem() != system) {
            throw new IllegalArgumentException("Choose a network in this ecosystem.");
        }
        String normalized = ModelValues.text(category, "Food category");
        synchronized (system) {
            for (Enterprise enterprise : network.getEnterprises()) {
                if (enterprise instanceof CityHealthDepartmentEnterprise health
                        && health.getSafetyPolicy().isProhibited(normalized)) {
                    return true;
                }
            }
            return false;
        }
    }
    public void decideDonorApproval(UserAccount officer, DonorApprovalRequest request, boolean approved, String reason) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.APPROVAL_OFFICER);
            if (request == null || !officer.getOrganization().getWorkQueue().getInboxFor(officer).contains(request)) {
                throw new IllegalArgumentException("Choose a donor application from your inbox.");
            }
            if (!approved && request.getStatus() == RequestStatus.APPROVED) {
                if (hasPendingInspection(officer, request.getDonor())
                        || !latestInspectionFailed(officer, request.getDonor())) {
                    throw new IllegalStateException("This donor is approved. "
                            + "Approval can only be revoked after a failed inspection.");
                }
                request.revoke(reason);
                request.getDonor().recordDecision(false);
                return;
            }
            if (request.getStatus() != RequestStatus.PENDING) {
                throw new IllegalStateException("This application has already been "
                        + request.getStatus().toString().toLowerCase() + ".");
            }
            if (approved && hasPendingInspection(officer, request.getDonor())) {
                throw new IllegalStateException("An inspection for this donor is still waiting for the Inspector. "
                        + "Approve after the inspection is completed.");
            }
            if (approved && latestInspectionFailed(officer, request.getDonor())) {
                throw new IllegalStateException("This donor's most recent inspection failed. "
                        + "Request a follow-up inspection and approve after it passes.");
            }
            request.decide(approved, reason);
            request.getDonor().recordDecision(approved);
        }
    }
    public InspectionRequest requestInspection(UserAccount officer, DonorApprovalRequest application) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.APPROVAL_OFFICER);
            if (application == null || !officer.getOrganization().getWorkQueue().getInboxFor(officer).contains(application)) {
                throw new IllegalArgumentException("Choose a donor application from your inbox.");
            }
            if (hasPendingInspection(officer, application.getDonor())) {
                throw new IllegalStateException("An inspection for this donor is already waiting for the Inspector.");
            }
            if (application.getStatus() == RequestStatus.REJECTED) {
                throw new IllegalStateException("This application was rejected. The donor must submit a new application.");
            }
            Organization inspectors = null;
            for (Organization organization : officer.getEnterprise().getOrganizations()) {
                if (organization.supports(RoleType.INSPECTOR)) {
                    inspectors = organization;
                }
            }
            if (inspectors == null) {
                throw new IllegalStateException("This department has no Safety & Inspection organization.");
            }
            InspectionRequest inspection = new InspectionRequest(system.nextId("REQ"), officer,
                    inspectors, application.getDonor());
            new WorkRoutingService(system).submit(inspection);
            return inspection;
        }
    }
    public void recordInspectionResult(UserAccount inspector, InspectionRequest inspection,
            InspectionRequest.Result result, String notes) {
        synchronized (system) {
            ServiceAccess.require(system, inspector, RoleType.INSPECTOR);
            if (inspection == null || !inspector.getOrganization().getWorkQueue().getInboxFor(inspector).contains(inspection)) {
                throw new IllegalArgumentException("Choose an inspection from your inbox.");
            }
            if (inspection.getStatus() != RequestStatus.REQUESTED) {
                throw new IllegalStateException("This inspection has already been completed.");
            }
            if (result == null) {
                throw new IllegalArgumentException("Choose Pass or Fail.");
            }
            inspection.complete(result, notes);
        }
    }

    public SafetyAlert issueSafetyAlert(UserAccount inspector, FoodListing listing, String reason) {
        synchronized (system) {
            ServiceAccess.require(system, inspector, RoleType.INSPECTOR);
            if (listing == null || !isListedInNetwork(inspector.getEnterprise().getNetwork(), listing)) {
                throw new IllegalArgumentException("Choose a food listing from this network.");
            }
            if (listing.isExpiredAt(Instant.now())) {
                throw new IllegalStateException("This listing has already expired, so it can no longer be used.");
            }
            if (listing.getStatus() == FoodListing.Status.WITHDRAWN) {
                throw new IllegalStateException("This listing has been withdrawn by the donor.");
            }
            if (hasOpenAlert(inspector, listing)) {
                throw new IllegalStateException("This listing already has an open safety alert.");
            }
            if (listing.isBlocked()) {
                throw new IllegalStateException("This listing was rejected by Compliance and stays blocked.");
            }
            Organization compliance = null;
            for (Organization organization : inspector.getEnterprise().getOrganizations()) {
                if (organization.supports(RoleType.COMPLIANCE_OFFICER)) {
                    compliance = organization;
                }
            }
            if (compliance == null) {
                throw new IllegalStateException("This department has no Compliance organization.");
            }
            SafetyAlert alert = new SafetyAlert(system.nextId("REQ"), inspector, compliance, listing, reason);
            new WorkRoutingService(system).submit(alert);
            listing.setBlocked(true);
            return alert;
        }
    }

    public void addProhibitedCategory(UserAccount officer, String category) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.COMPLIANCE_OFFICER);
            String name = ModelValues.text(category, "Category");
            SafetyPolicy policy = policyFor(officer);
            if (policy.isProhibited(name)) {
                throw new IllegalStateException("This category is already on the prohibited list.");
            }
            policy.prohibit(name);
        }
    }

    public void updateProhibitedCategory(UserAccount officer, String oldCategory, String newCategory) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.COMPLIANCE_OFFICER);
            SafetyPolicy policy = policyFor(officer);
            if (oldCategory == null || !policy.isProhibited(oldCategory)) {
                throw new IllegalArgumentException("Choose a category from the prohibited list.");
            }
            String name = ModelValues.text(newCategory, "Category");
            if (!name.equalsIgnoreCase(oldCategory.trim()) && policy.isProhibited(name)) {
                throw new IllegalStateException("This category is already on the prohibited list.");
            }
            policy.allow(oldCategory);
            policy.prohibit(name);
        }
    }

    public void removeProhibitedCategory(UserAccount officer, String category) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.COMPLIANCE_OFFICER);
            SafetyPolicy policy = policyFor(officer);
            if (category == null || !policy.isProhibited(category)) {
                throw new IllegalArgumentException("Choose a category from the prohibited list.");
            }
            policy.allow(category);
        }
    }

    public void resolveSafetyAlert(UserAccount officer, SafetyAlert alert, SafetyAlert.Outcome outcome, String resolution) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.COMPLIANCE_OFFICER);
            if (alert == null || !officer.getOrganization().getWorkQueue().getInboxFor(officer).contains(alert)) {
                throw new IllegalArgumentException("Choose a safety alert from your inbox.");
            }
            if (alert.getStatus() != RequestStatus.OPEN) {
                throw new IllegalStateException("This alert has already been resolved.");
            }
            if (outcome == null) {
                throw new IllegalArgumentException("Choose Release or Reject.");
            }
            FoodListing listing = alert.getListing();
            if (outcome == SafetyAlert.Outcome.RELEASE && listing.isExpiredAt(Instant.now())) {
                throw new IllegalStateException("This food has expired, so it can't be released. Reject the alert instead.");
            }
            alert.resolve(outcome, resolution);
            if (outcome == SafetyAlert.Outcome.RELEASE) {
                if (!hasOpenAlert(officer, listing)) {
                    listing.setBlocked(false);
                }
            } else {
                listing.setBlocked(true);
            }
        }
    }

    public InspectionRequest findLatestInspection(UserAccount officer, DonorProfile donor) {
        synchronized (system) {
            ServiceAccess.require(system, officer, RoleType.APPROVAL_OFFICER);
            InspectionRequest latest = null;
            for (Organization organization : officer.getEnterprise().getOrganizations()) {
                for (WorkRequest request : organization.getWorkQueue().getRequests()) {
                    if (request instanceof InspectionRequest inspection
                            && inspection.getDonor() == donor
                            && (latest == null || inspection.getCreatedAt().isAfter(latest.getCreatedAt()))) {
                        latest = inspection;
                    }
                }
            }
            return latest;
        }
    }
    private boolean latestInspectionFailed(UserAccount officer, DonorProfile donor) {
        InspectionRequest latest = null;
        for (Organization organization : officer.getEnterprise().getOrganizations()) {
            for (WorkRequest request : organization.getWorkQueue().getRequests()) {
                if (request instanceof InspectionRequest inspection
                        && inspection.getDonor() == donor
                        && inspection.getStatus() == RequestStatus.COMPLETED
                        && (latest == null || inspection.getUpdatedAt().isAfter(latest.getUpdatedAt()))) {
                    latest = inspection;
                }
            }
        }
        return latest != null && latest.getResult() == InspectionRequest.Result.FAIL;
    }
    private boolean hasPendingInspection(UserAccount officer, DonorProfile donor) {
        for (Organization organization : officer.getEnterprise().getOrganizations()) {
            for (WorkRequest request : organization.getWorkQueue().getRequests()) {
                if (request instanceof InspectionRequest inspection
                        && inspection.getDonor() == donor
                        && inspection.getStatus() == RequestStatus.REQUESTED) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isListedInNetwork(Network network, FoodListing listing) {
        for (Enterprise enterprise : network.getEnterprises()) {
            if (enterprise instanceof FoodDonorEnterprise donor && donor.getListings().contains(listing)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasOpenAlert(UserAccount inspector, FoodListing listing) {
        for (Organization organization : inspector.getEnterprise().getOrganizations()) {
            for (WorkRequest request : organization.getWorkQueue().getRequests()) {
                if (request instanceof SafetyAlert alert
                        && alert.getListing() == listing
                        && alert.getStatus() == RequestStatus.OPEN) {
                    return true;
                }
            }
        }
        return false;
    }

    private SafetyPolicy policyFor(UserAccount officer) {
        if (!(officer.getEnterprise() instanceof CityHealthDepartmentEnterprise health)) {
            throw new IllegalStateException("Only the City Health Department keeps a prohibited-food list.");
        }
        return health.getSafetyPolicy();
    }
}
