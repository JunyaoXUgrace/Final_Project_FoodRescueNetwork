package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.WasteRecord;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.WorkRequest;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Primary Owner: Neelaveni Ambati (System Admin report).
 * Builds the system report from the live records so one transaction is never counted twice:
 * donated pounds count at confirmed receipt, delivered pounds and completed pickups count
 * each delivered trip once, distributed pounds count completed distributions, and waste
 * counts recorded discards.
 */
public final class NetworkReportingService implements ReportingService {

    /** One row of the food bank breakdown. */
    public record BankRow(String foodBank, BigDecimal receivedLbs, BigDecimal distributedLbs,
                          BigDecimal wasteLbs, BigDecimal remainingLbs) {}

    @Override
    public Summary summarize(EcoSystem system) {
        Objects.requireNonNull(system, "EcoSystem");
        synchronized (system) {
            BigDecimal donated = BigDecimal.ZERO;
            BigDecimal distributed = BigDecimal.ZERO;
            BigDecimal waste = BigDecimal.ZERO;
            for (FoodBankEnterprise bank : foodBanks(system)) {
                BankRow row = bankRow(bank);
                donated = donated.add(row.receivedLbs());
                distributed = distributed.add(row.distributedLbs());
                waste = waste.add(row.wasteLbs());
            }
            BigDecimal delivered = BigDecimal.ZERO;
            long completed = 0;
            for (PickupRequest pickup : pickups(system)) {
                if (pickup.getStatus() == RequestStatus.DELIVERED) {
                    delivered = delivered.add(pickup.getListing().getQuantityLbs());
                    completed++;
                }
            }
            return new Summary(donated, delivered, distributed, waste, completed);
        }
    }

    /** Pickup counts per status, in the order of the trip, for the report table. */
    public Map<RequestStatus, Long> pickupsByStatus(EcoSystem system) {
        Objects.requireNonNull(system, "EcoSystem");
        synchronized (system) {
            Map<RequestStatus, Long> counts = new EnumMap<>(RequestStatus.class);
            for (RequestStatus status : List.of(RequestStatus.REQUESTED, RequestStatus.ASSIGNED,
                    RequestStatus.PICKED_UP, RequestStatus.DELIVERED, RequestStatus.FAILED)) {
                counts.put(status, 0L);
            }
            for (PickupRequest pickup : pickups(system)) counts.merge(pickup.getStatus(), 1L, Long::sum);
            return counts;
        }
    }

    /** Received, distributed, discarded and remaining pounds for each food bank. */
    public List<BankRow> foodBankRows(EcoSystem system) {
        Objects.requireNonNull(system, "EcoSystem");
        synchronized (system) {
            List<BankRow> rows = new ArrayList<>();
            for (FoodBankEnterprise bank : foodBanks(system)) rows.add(bankRow(bank));
            return rows;
        }
    }

    private static BankRow bankRow(FoodBankEnterprise bank) {
        BigDecimal received = BigDecimal.ZERO;
        BigDecimal distributed = BigDecimal.ZERO;
        BigDecimal remaining = BigDecimal.ZERO;
        for (InventoryBatch batch : bank.getInventoryBatches()) {
            received = received.add(batch.getReceivedLbs());
            remaining = remaining.add(batch.getRemainingLbs());
            for (DistributionRequest request : batch.getDistributionRequests()) {
                if (request.getStatus() == RequestStatus.COMPLETED) {
                    distributed = distributed.add(request.getQuantityLbs());
                }
            }
        }
        BigDecimal waste = BigDecimal.ZERO;
        for (WasteRecord record : bank.getWasteRecords()) waste = waste.add(record.getQuantityLbs());
        return new BankRow(bank.getName(), received, distributed, waste, remaining);
    }

    private static List<FoodBankEnterprise> foodBanks(EcoSystem system) {
        List<FoodBankEnterprise> banks = new ArrayList<>();
        for (Network network : system.getNetworks()) {
            for (Enterprise enterprise : network.getEnterprises()) {
                if (enterprise instanceof FoodBankEnterprise bank) banks.add(bank);
            }
        }
        return banks;
    }

    /** Every pickup once. A pickup sits in several queues, so records are keyed by their ID. */
    private static List<PickupRequest> pickups(EcoSystem system) {
        Map<String, PickupRequest> unique = new LinkedHashMap<>();
        for (Network network : system.getNetworks()) {
            for (Enterprise enterprise : network.getEnterprises()) {
                for (Organization organization : enterprise.getOrganizations()) {
                    for (WorkRequest request : organization.getWorkQueue().getRequests()) {
                        if (request instanceof PickupRequest pickup) unique.putIfAbsent(pickup.getId(), pickup);
                    }
                }
            }
        }
        return new ArrayList<>(unique.values());
    }
}