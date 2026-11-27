package foodrescue.service;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.ModelValues;
import java.time.Instant;
import java.util.Objects;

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
}
