package foodrescue.service;

import foodrescue.model.EcoSystem;
import java.math.BigDecimal;

// Shared dependency: Reports reconcile delivered pickups, confirmed food-bank receipts, distributions and waste.
// Development TODO: Use the receiving transaction and stable IDs to avoid double-counting queue references.
/** Contract for the system report on page 11 of the proposal. */
public interface ReportingService {
    Summary summarize(EcoSystem system);

    /** Count donated pounds at confirmed receipt; count a completed pickup once. */
    record Summary(BigDecimal donatedLbs, BigDecimal deliveredLbs, BigDecimal distributedLbs,
                   BigDecimal wasteLbs, long completedPickups) {}
}
