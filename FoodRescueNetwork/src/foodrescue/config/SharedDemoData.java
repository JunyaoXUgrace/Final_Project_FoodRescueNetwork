/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package foodrescue.config;

import com.github.javafaker.Faker;
import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.UserProfile;
import foodrescue.model.domain.DriverProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.DistributionRequest;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.WorkRequest;
import foodrescue.service.AdministrationService;
import foodrescue.service.DonationService;
import foodrescue.service.FoodBankService;
import foodrescue.service.LogisticsService;
import foodrescue.service.SafetyService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 *
 * @author junyaoxu
 */


// NOTE:
// Add shared demo data for a new Food Rescue Network session.
// Java Faker generates fictional display names, organization name suffixes,
// donation weights in pounds, and community program names.
// Food names and categories are predefined to support controlled demo scenarios.
// Existing services are used to create valid records and maintain consistent
// relationships and statuses across enterprises.

public final class SharedDemoData {

    private final EcoSystem system = ConfigureSystem.create();
    private final Faker faker = new Faker(Locale.ENGLISH, new Random(5100));
    private final DonationService donations = new DonationService(system);
    private final FoodBankService bank = new FoodBankService(system);
    private final LogisticsService logistics = new LogisticsService(system);
    private final SafetyService safety = new SafetyService(system);
    private final UserAccount coordinator = account("bank.coordinator");
    private final UserAccount inventory = account("inventory.staff");
    private final UserAccount distribution = account("distribution.staff");
    private final UserAccount dispatcher = account("dispatcher");
    private final UserAccount driver = account("driver");
    private final Instant expiresAt = Instant.now().plus(7, ChronoUnit.DAYS);

    private SharedDemoData() {
    }

    public static EcoSystem create() {
        SharedDemoData demo = new SharedDemoData();
        demo.populate();
        return demo.system;
    }

    private void populate() {
        for (UserAccount user : system.getAccounts()) {
            user.setProfile(new UserProfile(faker.name().fullName(),
                    user.getUsername() + "@example.org", user.getProfile().getPhone()));
        }
        AdministrationService admin = new AdministrationService(system);
        for (UserAccount staff : List.of(inventory, distribution)) {
            var office = staff.getOrganization();
            admin.renameOrganization(account("bank.admin"), office,
                    office.getName() + " - " + faker.address().streetName());
        }

        UserAccount inspector = account("inspector");
        UserAccount officer = account("approval.officer");
        InspectionRequest inspection = inboxItem(inspector, InspectionRequest.class);
        DonorApprovalRequest application = inboxItem(officer, DonorApprovalRequest.class);
        safety.recordInspectionResult(inspector, inspection, InspectionRequest.Result.PASS,
                "Storage and handling checks passed.");
        safety.decideDonorApproval(officer, application, true, "Approved after inspection.");

        publish("Whole Wheat Bread", "Bakery");
        bank.claimListing(coordinator, publish("Apples", "Produce"));
        ready("Pita Bread", "Bakery");
        request("Brown Rice", "Grains");
        deliver("Rolled Oats", "Grains"); // Inventory Staff can confirm this receipt live.

        InventoryBatch lentils = bank.confirmReceipt(inventory, deliver("Dry Lentils", "Legumes"));
        requestPounds(lentils, 5);
        DistributionRequest approved = requestPounds(lentils, 4);
        bank.reserve(inventory, approved, "Set aside for pickup.");
        DistributionRequest completed = requestPounds(lentils, 3);
        bank.reserve(inventory, completed, "Program quantity approved.");
        bank.deduct(distribution, completed);

        InventoryBatch held = bank.confirmReceipt(inventory, deliver("Canned Beans", "Canned Goods"));
        DistributionRequest onHold = requestPounds(held, 2);
        bank.reserve(inventory, onHold, "Program quantity approved.");
        safety.issueSafetyAlert(inspector, held.getListing(), "Damaged cans reported after receipt.");
        safety.requestInspection(officer, application);

        PickupRequest failed = request("Cornmeal", "Grains");
        assign(failed);
        logistics.reportFailure(driver, failed, "The pickup entrance was closed.");

        publish("Carrots", "Produce");
        publish("Potatoes", "Produce");
        publish("Bananas", "Produce");
        publish("Oranges", "Produce");
        publish("Bread Rolls", "Bakery");
        publish("Black Beans", "Beans");

        bank.claimListing(coordinator, publish("Tomatoes", "Produce"));
        bank.claimListing(coordinator, publish("Bagels", "Bakery"));
        ready("Cabbage", "Produce");
        ready("Noodles", "Grains");

        request("White Rice", "Grains");
        request("Corn", "Produce");
        deliver("Pasta", "Grains");
        deliver("Onions", "Produce");

        InventoryBatch greenBeans = bank.confirmReceipt(inventory, deliver("Green Beans", "Produce"));
        InventoryBatch riceNoodles = bank.confirmReceipt(inventory, deliver("Rice Noodles", "Grains"));
        InventoryBatch cannedCorn = bank.confirmReceipt(inventory, deliver("Canned Corn", "Canned Goods"));
        requestPounds(greenBeans, 6);
        requestPounds(riceNoodles, 4);
        DistributionRequest cannedCornRequest = requestPounds(cannedCorn, 5);
        bank.reserve(inventory, cannedCornRequest, "Reserved for the community pantry.");
    }

    private UserAccount account(String username) {
        return system.findAccount(username).orElseThrow();
    }

    private static <T extends WorkRequest> T inboxItem(UserAccount actor, Class<T> type) {
        return actor.getOrganization().getWorkQueue().getInboxFor(actor).stream()
                .filter(type::isInstance).map(type::cast).findFirst().orElseThrow();
    }

    private FoodListing publish(String food, String category) {
        BigDecimal pounds = BigDecimal.valueOf(faker.number().numberBetween(20, 41));
        return donations.publishListing(account("donor.manager"), food, category, pounds, expiresAt);
    }

    private FoodListing ready(String food, String category) {
        FoodListing listing = publish(food, category);
        bank.claimListing(coordinator, listing);
        donations.markReadyForPickup(account("prep.staff"), listing);
        return listing;
    }

    private PickupRequest request(String food, String category) {
        return bank.requestPickup(coordinator, ready(food, category), dispatcher.getOrganization());
    }

    private void assign(PickupRequest pickup) {
        DriverProfile profile = logistics.getDrivers(dispatcher).stream()
                .filter(candidate -> candidate.getAccount() == driver).findFirst().orElseThrow();
        logistics.assignDriver(dispatcher, pickup, profile);
    }

    private PickupRequest deliver(String food, String category) {
        PickupRequest pickup = request(food, category);
        assign(pickup);
        logistics.markPickedUp(driver, pickup);
        logistics.markDelivered(driver, pickup);
        return pickup;
    }

    private DistributionRequest requestPounds(InventoryBatch batch, int pounds) {
        String program = faker.address().streetName() + " Community Pantry";
        return bank.requestDistribution(distribution, batch, program, BigDecimal.valueOf(pounds));
    }
}
