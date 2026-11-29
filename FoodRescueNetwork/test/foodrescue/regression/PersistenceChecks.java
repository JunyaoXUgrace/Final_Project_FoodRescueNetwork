package foodrescue.regression;

import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EcoSystem;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Enterprise;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.SnapshotFieldOrganization;
import foodrescue.model.UserAccount;
import foodrescue.model.UserProfile;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.domain.WasteRecord;
import foodrescue.model.work.*;
import foodrescue.persistence.FileEcoSystemStore;
import foodrescue.service.AuthenticationService;
import foodrescue.service.FoodBankService;
import foodrescue.service.LogisticsService;
import foodrescue.service.WorkRoutingService;
import java.io.File;
import java.io.IOException;
import java.io.InvalidClassException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import static foodrescue.regression.Checks.*;

/** Shared Component — Ownership TBD. Exercise the canonical records supplied by all four branches. */
final class PersistenceChecks {
    private PersistenceChecks() {}

    static void run(EcoSystem system) throws IOException {
        Path directory = Files.createTempDirectory("foodrescue-roundtrip-");
        Path path = directory.resolve("ecosystem.dat");
        FileEcoSystemStore store = new FileEcoSystemStore(path);
        try {
            that(store.load().isEmpty(), "Missing file means first run");
            account(system, "driver").setProfile(new UserProfile("Casey Harbor", "casey@example.org", "617-555-0142"));
            // Usernames are saved as identifiers. Use a distinct credential to detect plaintext leakage.
            String testPassword = "SnapshotCredential!27";
            account(system, "prep.staff").changePassword(testPassword.toCharArray());
            addHandoffs(system);
            store.save(system);
            byte[] saved = Files.readAllBytes(path);
            String raw = new String(saved, StandardCharsets.ISO_8859_1);
            String asCharArray = new String(testPassword.getBytes(StandardCharsets.UTF_16BE), StandardCharsets.ISO_8859_1);
            that(!raw.contains(testPassword) && !raw.contains(asCharArray), "Snapshot contains no plaintext password");
            EcoSystem copy = store.load().orElseThrow();
            that(copy != system && copy.getNetworks().get(0).getEcoSystem() == copy, "Restored root and back-reference");
            that(copy.nextId("VERIFY").equals(system.nextId("VERIFY")), "Identifier sequence continues exactly");
            AuthenticationService auth = new AuthenticationService(copy);
            UserAccount prep = account(copy, "prep.staff");
            that(auth.authenticate(prep.getUsername(), testPassword.toCharArray()).orElseThrow() == prep
                    && auth.authenticate(prep.getUsername(), prep.getUsername().toCharArray()).isEmpty(),
                    "Saving and reloading preserves a changed password");
            checkRestored(copy);
            UserAccount driver = account(copy, "driver");
            driver.setActive(false);
            store.save(copy);
            that(!account(store.load().orElseThrow(), "driver").isActive(), "Second save replaces the previous state");
            checkCommonFieldTypes(store, path);
            byte[] previous = Files.readAllBytes(path);
            Enterprise donor = account(copy, "donor.manager").getEnterprise();
            donor.addOrganization(new TestOnlyOrganization(donor));
            try {
                store.save(copy);
                throw new AssertionError("A test-only model type must be rejected by the storage filter");
            } catch (InvalidClassException expected) {
                that(Arrays.equals(previous, Files.readAllBytes(path)), "Rejected save preserves the working snapshot");
            }
            Files.write(path, Arrays.copyOf(saved, saved.length / 2));
            try {
                store.load();
                throw new AssertionError("A truncated snapshot cannot be treated as first run");
            } catch (IOException expected) {
                that(Files.size(path) == saved.length / 2, "Load failure preserves the file for recovery");
            }
        } finally {
            Files.deleteIfExists(path);
            Files.deleteIfExists(directory);
        }
    }

    private static void checkCommonFieldTypes(FileEcoSystemStore store, Path path) throws IOException {
        EcoSystem fixture = store.load().orElseThrow();
        Enterprise donor = account(fixture, "donor.manager").getEnterprise();
        List<Object> examples = List.of(
                Integer.valueOf(42), Boolean.FALSE, new HashSet<>(List.of("Bakery", "Produce")),
                List.of(), List.of("one"), List.of("one", "two"), List.of("one", "two", "three"),
                LocalDate.of(2026, 11, 27));
        for (Object value : examples) donor.addOrganization(new SnapshotFieldOrganization(donor, value));
        store.save(fixture);

        Enterprise restored = account(store.load().orElseThrow(), "donor.manager").getEnterprise();
        List<Object> actual = restored.getOrganizations().stream()
                .filter(SnapshotFieldOrganization.class::isInstance)
                .map(SnapshotFieldOrganization.class::cast)
                .map(SnapshotFieldOrganization::getValue)
                .toList();
        that(actual.equals(examples), "Boxed values, HashSet, List.of for four sizes, and LocalDate survive save/load");

        byte[] good = Files.readAllBytes(path);
        donor.addOrganization(new SnapshotFieldOrganization(donor, new File("example.txt")));
        try {
            store.save(fixture);
            throw new AssertionError("A java.io.File model field must stay outside the allowlist");
        } catch (InvalidClassException expected) {
            that(Arrays.equals(good, Files.readAllBytes(path)), "Unsupported field preserves the last valid save");
        }
    }

    /** Models introduced outside the application model package require an explicit storage decision. */
    private static final class TestOnlyOrganization extends Organization {
        private static final long serialVersionUID = 1L;

        TestOnlyOrganization(Enterprise enterprise) {
            super(enterprise, "Unregistered model type", RoleType.DONOR_MANAGER);
        }
    }

    private static void addHandoffs(EcoSystem system) {
        UserAccount manager = account(system, "donor.manager");
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount dispatcher = account(system, "dispatcher");
        UserAccount inventory = account(system, "inventory.staff");
        UserAccount distribution = account(system, "distribution.staff");
        UserAccount inspector = account(system, "inspector");
        FoodDonorEnterprise owner = (FoodDonorEnterprise) manager.getEnterprise();
        owner.getDonorProfile().recordDecision(true);
        FoodListing listing = new FoodListing(system.nextId("LIST"), owner.getDonorProfile(),
                "Round-trip bread", "Bakery", new BigDecimal("12.50"), Instant.now().plusSeconds(86_400));
        owner.addListing(listing);
        WorkRoutingService routes = new WorkRoutingService(system);
        ClaimRequest claim = new ClaimRequest(system.nextId("REQ"), coordinator, manager.getOrganization(), listing);
        listing.markClaimed(claim);
        routes.submit(claim);
        listing.markReadyForPickup();
        PickupRequest pickup = new PickupRequest(system.nextId("REQ"), coordinator, dispatcher.getOrganization(), listing);
        routes.submit(pickup);
        VolunteerLogisticsEnterprise fleet = (VolunteerLogisticsEnterprise) dispatcher.getEnterprise();
        new LogisticsService(system).assignDriver(dispatcher, pickup, fleet.getDrivers().get(0));
        pickup.markPickedUp();
        pickup.markDelivered();
        FoodBankService stock = new FoodBankService(system);
        InventoryBatch batch = stock.confirmReceipt(inventory, pickup);
        DistributionRequest request = new DistributionRequest(system.nextId("REQ"), distribution,
                inventory.getOrganization(), batch, "Example program", new BigDecimal("2.25"));
        routes.submit(request);
        stock.reserve(inventory, request, "Available");
        ((FoodBankEnterprise) inventory.getEnterprise()).addWasteRecord(
                new WasteRecord(system.nextId("WASTE"), batch, new BigDecimal("0.25"), "Measured discard"));
        UserAccount compliance = account(system, "compliance.officer");
        routes.submit(new SafetyAlert(system.nextId("REQ"), inspector, compliance.getOrganization(), listing, "Review lot"));
        ((CityHealthDepartmentEnterprise) inspector.getEnterprise()).getSafetyPolicy().prohibit("Shellfish");
    }

    private static void checkRestored(EcoSystem copy) {
        AuthenticationService auth = new AuthenticationService(copy);
        UserAccount driver = account(copy, "driver");
        UserProfile profile = driver.getProfile();
        that("Casey Harbor".equals(profile.getName()) && "casey@example.org".equals(profile.getEmail())
                && profile.getPhone().replaceAll("[^0-9]", "").equals("6175550142"), "Driver contact profile persists");
        that(auth.authenticate("driver", "driver".toCharArray()).orElseThrow() == driver,
                "Restored verifier authenticates the canonical account");
        that(auth.authenticate("driver", "wrong value".toCharArray()).isEmpty(), "Wrong password stays invalid");
        EnumSet<RequestType> types = EnumSet.noneOf(RequestType.class);
        for (UserAccount sender : copy.getAccounts()) {
            for (WorkRequest request : sender.getWorkQueue().getRequests()) {
                if (request.getSender() != sender) continue; // A driver's queue also contains received assignments.
                that(request.getReceiverOrganization().getWorkQueue().find(request.getId()).orElseThrow() == request,
                        "Sender and receiver share " + request.getType());
                types.add(request.getType());
            }
        }
        that(types.containsAll(EnumSet.of(RequestType.DONOR_APPROVAL, RequestType.INSPECTION, RequestType.CLAIM,
                RequestType.PICKUP, RequestType.DISTRIBUTION, RequestType.SAFETY_ALERT)), "Six persisted request types");
        UserAccount distribution = account(copy, "distribution.staff");
        FoodDonorEnterprise owner = (FoodDonorEnterprise) account(copy, "donor.manager").getEnterprise();
        FoodListing listing = owner.getListings().get(0);
        FoodBankEnterprise bank = (FoodBankEnterprise) distribution.getEnterprise();
        InventoryBatch batch = bank.getInventoryBatches().get(0);
        PickupRequest pickup = batch.getSourcePickup();
        that(batch.getListing() == listing && pickup.getListing() == listing
                && listing.getDonor() == owner.getDonorProfile() && listing.getClaim().getFoodBank() == bank,
                "Directory, claim, pickup and inventory share their canonical objects");
        that(pickup.isReceiptConfirmed() && pickup.getAssignedDriver().getAccount() == driver
                && driver.getWorkQueue().getInboxFor(driver).contains(pickup), "Personal driver queue and receipt state");
        that(batch.getWasteRecord().getBatch() == batch && batch.getReservedLbs().compareTo(new BigDecimal("2.25")) == 0,
                "Measured discard and pending stock reservation retain their batch");
        CityHealthDepartmentEnterprise health = (CityHealthDepartmentEnterprise) account(copy, "inspector").getEnterprise();
        that(health.getSafetyPolicy().isProhibited("shellfish"), "Case-insensitive safety policy survives");
        DistributionRequest request = (DistributionRequest) distribution.getWorkQueue().getRequests().get(0);
        new FoodBankService(copy).deduct(distribution, request);
        that(batch.getAvailableLbs().compareTo(BigDecimal.TEN) == 0 && batch.getReservedLbs().signum() == 0,
                "Restored services operate on the same batch");
        FoodListing second = new FoodListing(copy.nextId("LIST"), owner.getDonorProfile(), "Second listing", "Bakery",
                BigDecimal.ONE, listing.getExpiresAt());
        owner.addListing(second);
        that(owner.getListings().contains(second), "RecordDirectory accepts new records after load");
    }
}
