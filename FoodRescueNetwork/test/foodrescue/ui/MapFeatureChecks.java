package foodrescue.ui;

import foodrescue.config.SharedDemoData;
import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.Network;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.DriverProfile;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.DonorApprovalRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.SafetyAlert;
import foodrescue.service.DonationService;
import foodrescue.service.FoodBankService;
import foodrescue.service.LogisticsService;
import foodrescue.service.SafetyService;
import foodrescue.ui.bank.FoodListingDetailsJPanel;
import foodrescue.ui.bank.PickupRequestDetailsJPanel;
import foodrescue.ui.donor.DonorManagerWorkAreaJPanel;
import foodrescue.ui.health.ApprovalOfficerWorkAreaJPanel;
import foodrescue.ui.health.ComplianceOfficerWorkAreaJPanel;
import foodrescue.ui.health.InspectorWorkAreaJPanel;
import foodrescue.ui.logistics.DispatcherWorkAreaJPanel;
import foodrescue.ui.logistics.DriverWorkAreaJPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Checks the advanced feature: every "View on map" and "Track item" button in every
 * workstream, for every row it can open, plus every state the item tracker can show.
 * Maps run offline here (stand-in tiles and addresses), so no internet is needed.
 * Run with: right-click this file in NetBeans and choose Run File.
 */
public final class MapFeatureChecks {

    private static final List<String> failures = new ArrayList<>();
    private static int clicks;

    private MapFeatureChecks() {
    }

    public static void main(String[] args) {
        try {
            installOfflineMaps();
            trackerStates();
            System.out.println("PASS  Item tracker: every item state, headline, step and history order");
            demoHistoriesInOrder();
            System.out.println("PASS  Item tracker: history order for every demo listing");
            mapBehaviour();
            System.out.println("PASS  Map zoom on trackpads, Reset view and tile retry delay");
            buttonsFitOnScreen();
            System.out.println("PASS  Map and Track item buttons fit at the app's smallest window size");
            screenButtons();
            System.out.println("PASS  View on map and Track item open the right record on every screen (" + clicks + " clicks)");
            System.exit(0);
        } catch (Throwable t) {
            System.out.println(t instanceof AssertionError ? t.getMessage() : "FAIL  " + t);
            System.exit(1);
        }
    }

    // ---------- offline map stand-ins ----------

    private static void installOfflineMaps() {
        RealMapPanel.loader = (z, x, y) -> new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        GeoService.lookup = new GeoService.Lookup() {
            @Override
            public double[] geocode(String address) {
                return new double[] {42.3445, -71.0318};
            }

            @Override
            public List<double[]> route(double[] from, double[] to) {
                return List.of(from, new double[] {from[0], to[1]}, to);
            }
        };
    }

    // ---------- tracker states ----------

    private static void trackerStates() throws Exception {
        EcoSystem system = SharedDemoData.create();
        DonationService donations = new DonationService(system);
        FoodBankService bank = new FoodBankService(system);
        LogisticsService logistics = new LogisticsService(system);
        SafetyService safety = new SafetyService(system);
        UserAccount manager = account(system, "donor.manager");
        UserAccount prep = account(system, "prep.staff");
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount dispatcher = account(system, "dispatcher");
        UserAccount driver = account(system, "driver");
        UserAccount inventory = account(system, "inventory.staff");
        UserAccount inspector = account(system, "inspector");
        UserAccount compliance = account(system, "compliance.officer");
        DriverProfile profile = logistics.getDrivers(dispatcher).stream()
                .filter(d -> d.getAccount() == driver).findFirst().orElseThrow();
        Instant expires = Instant.now().plus(Duration.ofDays(3));

        FoodListing soup = donations.publishListing(manager, "Test Soup", "Canned Goods", BigDecimal.valueOf(20), expires);
        expectState(system, soup, "Available", 0, "PARKED", List.of("Listed by donor"));
        bank.claimListing(coordinator, soup);
        expectState(system, soup, "Claimed, waiting for pickup", 1, "PARKED", List.of("Listed by donor", "Claimed by food bank"));
        donations.markReadyForPickup(prep, soup);
        expectState(system, soup, "Claimed, waiting for pickup", 1, "PARKED", null);
        PickupRequest trip = bank.requestPickup(coordinator, soup, dispatcher.getOrganization());
        expectState(system, soup, "Claimed, waiting for pickup", 1, "PARKED",
                List.of("Listed by donor", "Claimed by food bank", "Pickup requested"));
        logistics.assignDriver(dispatcher, trip, profile);
        expectState(system, soup, "Driver heading to donor", 2, "TO_DONOR",
                List.of("Listed by donor", "Claimed by food bank", "Pickup requested", "Driver assigned"));
        logistics.markPickedUp(driver, trip);
        expectState(system, soup, "On the way to the food bank", 3, "TO_BANK",
                List.of("Listed by donor", "Claimed by food bank", "Pickup requested", "Driver assigned", "Picked up"));
        logistics.markDelivered(driver, trip);
        List<String> delivered = List.of("Listed by donor", "Claimed by food bank", "Pickup requested",
                "Driver assigned", "Picked up", "Delivered");
        expectState(system, soup, "Delivered", 4, "ARRIVED", delivered);
        Thread.sleep(5);
        bank.confirmReceipt(inventory, trip);
        expectState(system, soup, "Delivered", 4, "ARRIVED", delivered);
        SafetyAlert late = safety.issueSafetyAlert(inspector, soup, "Dented cans found at intake.");
        List<String> alerted = new ArrayList<>(delivered);
        alerted.add("Safety alert issued");
        expectState(system, soup, "Delivered, then put on hold", 4, "ARRIVED", alerted);
        safety.resolveSafetyAlert(compliance, late, SafetyAlert.Outcome.REJECT, "Cans discarded.");
        alerted.add("Alert resolved: food rejected");
        expectState(system, soup, "Delivered, then put on hold", 4, "ARRIVED", alerted);

        FoodListing apples = donations.publishListing(manager, "Test Apples", "Produce", BigDecimal.valueOf(15), expires);
        SafetyAlert early = safety.issueSafetyAlert(inspector, apples, "Bruised fruit reported.");
        expectState(system, apples, "On hold by City Health", 0, "PARKED", List.of("Listed by donor", "Safety alert issued"));
        safety.resolveSafetyAlert(compliance, early, SafetyAlert.Outcome.RELEASE, "Checked and safe.");
        expectState(system, apples, "Available", 0, "PARKED",
                List.of("Listed by donor", "Safety alert issued", "Alert resolved: food released"));

        FoodListing rice = donations.publishListing(manager, "Test Rice", "Grains", BigDecimal.valueOf(25), expires);
        bank.claimListing(coordinator, rice);
        donations.markReadyForPickup(prep, rice);
        PickupRequest failed = bank.requestPickup(coordinator, rice, dispatcher.getOrganization());
        logistics.assignDriver(dispatcher, failed, profile);
        logistics.reportFailure(driver, failed, "Gate was locked.");
        expectState(system, rice, "Trip failed", 2, "STOPPED",
                List.of("Listed by donor", "Claimed by food bank", "Pickup requested", "Driver assigned", "Trip failed"));
        try {
            Thread.sleep(5);
            PickupRequest again = bank.requestPickup(coordinator, rice, dispatcher.getOrganization());
            check(again != null, "second pickup created");
            List<String> titles = titles(snapshot(system, rice, Instant.now()));
            check(titles.contains("New pickup requested"), "Second pickup is labelled 'New pickup requested': " + titles);
        } catch (IllegalArgumentException | IllegalStateException notAllowed) {
            System.out.println("      (info) a second pickup after a failed trip is not allowed: " + notAllowed.getMessage());
        }

        FoodListing beans = donations.publishListing(manager, "Test Beans", "Legumes", BigDecimal.valueOf(30), expires);
        bank.claimListing(coordinator, beans);
        donations.markReadyForPickup(prep, beans);
        PickupRequest held = bank.requestPickup(coordinator, beans, dispatcher.getOrganization());
        logistics.assignDriver(dispatcher, held, profile);
        safety.issueSafetyAlert(inspector, beans, "Temperature log missing.");
        expectState(system, beans, "On hold by City Health", 2, "PARKED", null);

        FoodListing bread = donations.publishListing(manager, "Test Bread", "Bakery", BigDecimal.valueOf(10), expires);
        donations.withdrawListing(manager, bread);
        expectState(system, bread, "Withdrawn", 0, "PARKED", List.of("Listed by donor"));

        FoodListing milk = donations.publishListing(manager, "Test Oats", "Grains", BigDecimal.valueOf(12), expires);
        Object later = snapshot(system, milk, expires.plus(Duration.ofDays(1)));
        check("Expired".equals(get(later, "headline")), "Expired listing shows 'Expired', got " + get(later, "headline"));

        String donorSafety = (String) get(snapshot(system, milk, Instant.now()), "donorSafety");
        check(donorSafety.startsWith("Approved donor.") && donorSafety.contains("Last inspection passed")
                && donorSafety.contains("waiting for the Inspector"), "Donor safety before follow-up: " + donorSafety);
        InspectionRequest pending = inspector.getOrganization().getWorkQueue().getInboxFor(inspector).stream()
                .filter(InspectionRequest.class::isInstance).map(InspectionRequest.class::cast)
                .filter(i -> i.getResult() == null).findFirst().orElseThrow();
        Thread.sleep(5);
        safety.recordInspectionResult(inspector, pending, InspectionRequest.Result.FAIL, "Cooler above 41F.");
        donorSafety = (String) get(snapshot(system, milk, Instant.now()), "donorSafety");
        check(donorSafety.contains("Last inspection failed") && donorSafety.contains("Cooler above 41F.")
                && !donorSafety.contains("waiting for the Inspector"), "Donor safety after failed follow-up: " + donorSafety);
        for (String title : titles(snapshot(system, milk, Instant.now()))) {
            check(!title.toLowerCase().contains("inspection"), "Inspections stay out of item history: " + title);
        }
        finish("tracker states");
    }

    private static void demoHistoriesInOrder() throws Exception {
        EcoSystem system = SharedDemoData.create();
        List<String> order = List.of("Listed by donor", "Claimed by food bank", "Pickup requested",
                "Driver assigned", "Picked up", "Delivered");
        int count = 0;
        for (FoodListing listing : allListings(system)) {
            List<String> titles = titles(snapshot(system, listing, Instant.now()));
            check(!titles.isEmpty() && titles.get(0).equals("Listed by donor"), listing.getName() + " starts with Listed: " + titles);
            int last = -1;
            for (String title : titles) {
                int at = order.indexOf(title);
                if (at >= 0) {
                    check(at > last, listing.getName() + " history out of order: " + titles);
                    last = at;
                }
            }
            count++;
        }
        check(count > 0, "Demo has listings");
        finish("demo history order");
    }

    private static void expectState(EcoSystem system, FoodListing listing, String headline, int stage, String leg,
            List<String> history) throws Exception {
        Object s = snapshot(system, listing, Instant.now());
        String where = listing.getName() + ": ";
        check(headline.equals(get(s, "headline")), where + "headline '" + headline + "' but got '" + get(s, "headline") + "'");
        check(stage == (int) get(s, "stage"), where + "step " + stage + " but got " + get(s, "stage"));
        check(leg.equals(((Enum<?>) get(s, "leg")).name()), where + "truck " + leg + " but got " + get(s, "leg"));
        if (history != null) {
            check(history.equals(titles(s)), where + "history " + history + " but got " + titles(s));
        }
    }

    // ---------- map behaviour ----------

    private static void mapBehaviour() throws Exception {
        RealMapPanel map = onEdt(RealMapPanel::new);
        SwingUtilities.invokeAndWait(() -> {
            map.setSize(600, 400);
            map.setCenter(42.35, -71.05, 14);
        });
        int start = map.getZoom();
        for (int i = 0; i < 5; i++) {
            wheel(map, -0.1);
        }
        check(map.getZoom() == start, "Small trackpad scrolls should not zoom yet, zoom went " + start + " -> " + map.getZoom());
        for (int i = 0; i < 20; i++) {
            wheel(map, 0.0);
        }
        check(map.getZoom() == start, "Zero-size scroll events must not zoom out, zoom went " + start + " -> " + map.getZoom());
        for (int i = 0; i < 6; i++) {
            wheel(map, -0.1);
        }
        check(map.getZoom() == start + 1, "A full scroll step zooms in one level, expected " + (start + 1) + " got " + map.getZoom());
        wheel(map, -1.0);
        wheel(map, -1.0);
        check(map.getZoom() == start + 1, "Two very fast scroll steps zoom at most once, got " + map.getZoom());
        Thread.sleep(200);
        wheel(map, -1.0);
        check(map.getZoom() == start + 2, "After a short pause the next scroll step zooms again, got " + map.getZoom());

        SwingUtilities.invokeAndWait(map::resetView);
        java.awt.geom.Point2D home = onEdt(() -> map.toScreen(42.35, -71.05));
        check(map.getZoom() == start && Math.abs(home.getX() - 300) < 1 && Math.abs(home.getY() - 200) < 1,
                "Reset view returns to the starting position, got zoom " + map.getZoom() + " at " + home);

        RealMapPanel.TileLoader original = RealMapPanel.loader;
        java.util.concurrent.atomic.AtomicInteger calls = new java.util.concurrent.atomic.AtomicInteger();
        RealMapPanel.loader = (z, x, y) -> {
            calls.incrementAndGet();
            throw new java.io.IOException("offline");
        };
        try {
            RealMapPanel offline = onEdt(RealMapPanel::new);
            SwingUtilities.invokeAndWait(() -> {
                offline.setSize(512, 512);
                offline.setCenter(10.0, 10.0, 9);
            });
            BufferedImage canvas = new BufferedImage(512, 512, BufferedImage.TYPE_INT_RGB);
            SwingUtilities.invokeAndWait(() -> offline.paint(canvas.getGraphics()));
            Thread.sleep(300);
            int firstRound = calls.get();
            for (int i = 0; i < 20; i++) {
                SwingUtilities.invokeAndWait(() -> offline.paint(canvas.getGraphics()));
                Thread.sleep(25);
            }
            check(firstRound > 0, "Offline map tried to load tiles");
            check(calls.get() == firstRound, "Failed tiles must wait before retrying: " + firstRound + " requests, then "
                    + calls.get() + " after repainting for half a second");
        } finally {
            RealMapPanel.loader = original;
        }
        finish("map behaviour");
    }

    private static void wheel(RealMapPanel map, double amount) throws Exception {
        SwingUtilities.invokeAndWait(() -> map.dispatchEvent(new java.awt.event.MouseWheelEvent(map,
                java.awt.event.MouseEvent.MOUSE_WHEEL, System.currentTimeMillis(), 0, 300, 200, 300, 200, 0, false,
                java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, (int) amount, amount)));
    }

    private static void buttonsFitOnScreen() throws Exception {
        EcoSystem system = SharedDemoData.create();
        JPanel dispatch = onEdt(() -> new DispatcherWorkAreaJPanel(system, account(system, "dispatcher")));
        JPanel driving = onEdt(() -> new DriverWorkAreaJPanel(system, account(system, "driver")));
        for (JPanel panel : List.of(dispatch, driving)) {
            for (String name : List.of("btnViewMap", "btnTrackItem")) {
                JButton button = button(panel, name);
                boolean[] fits = new boolean[1];
                String[] where = new String[1];
                SwingUtilities.invokeAndWait(() -> {
                    JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(panel);
                    frame.setSize(620, 540);
                    frame.validate();
                    java.awt.Rectangle inPanel = SwingUtilities.convertRectangle(button.getParent(), button.getBounds(), panel);
                    fits[0] = button.isShowing() && button.getWidth() > 0
                            && inPanel.x >= 0 && inPanel.x + inPanel.width <= panel.getWidth()
                            && button.getX() + button.getWidth() <= button.getParent().getWidth()
                            && button.getY() >= 0 && button.getY() + button.getHeight() <= button.getParent().getHeight();
                    where[0] = button.getBounds() + " in a row " + button.getParent().getWidth() + "x" + button.getParent().getHeight();
                });
                check(fits[0], panel.getClass().getSimpleName() + " " + name + " is cut off: " + where[0]);
            }
        }
        finish("button layout");
    }

    // ---------- every button on every screen ----------

    private static void screenButtons() throws Exception {
        EcoSystem system = SharedDemoData.create();
        DialogCatcher catcher = new DialogCatcher();
        SwingUtilities.invokeAndWait(catcher::start);

        UserAccount officer = account(system, "approval.officer");
        ApprovalOfficerWorkAreaJPanel approval = onEdt(() -> new ApprovalOfficerWorkAreaJPanel(system, officer));
        JTable approvals = field(approval, "tblApprovals");
        eachRow(approvals, true, row -> {
            DonorApprovalRequest request = (DonorApprovalRequest) approvals.getModel().getValueAt(row, 0);
            expectMap(catcher, button(approval, "btnViewMap"), request.getDonor().getAddress(), "Approval Officer row " + row);
        });
        expectWarning(catcher, approvals, button(approval, "btnViewMap"), "Approval Officer View on map");

        UserAccount inspector = account(system, "inspector");
        InspectorWorkAreaJPanel inspection = onEdt(() -> new InspectorWorkAreaJPanel(system, inspector));
        JTable inspections = field(inspection, "tblInspections");
        eachRow(inspections, true, row -> {
            InspectionRequest request = (InspectionRequest) inspections.getModel().getValueAt(row, 0);
            expectMap(catcher, button(inspection, "btnViewDonorMap"), request.getDonor().getAddress(), "Inspector inspection row " + row);
        });
        expectWarning(catcher, inspections, button(inspection, "btnViewDonorMap"), "Inspector donor map");
        JTable inspectorListings = field(inspection, "tblListings");
        eachRow(inspectorListings, true, row -> {
            FoodListing listing = (FoodListing) inspectorListings.getModel().getValueAt(row, 0);
            expectMap(catcher, button(inspection, "btnViewListingMap"), listing.getDonor().getAddress(), "Inspector listing row " + row);
            expectTracker(catcher, button(inspection, "btnTrackItem"), listing, "Inspector listing row " + row);
        });
        expectWarning(catcher, inspectorListings, button(inspection, "btnViewListingMap"), "Inspector listing map");
        expectWarning(catcher, inspectorListings, button(inspection, "btnTrackItem"), "Inspector Track item");

        UserAccount compliance = account(system, "compliance.officer");
        ComplianceOfficerWorkAreaJPanel complianceScreen = onEdt(() -> new ComplianceOfficerWorkAreaJPanel(system, compliance));
        JTable alerts = field(complianceScreen, "tblAlerts");
        eachRow(alerts, true, row -> {
            SafetyAlert alert = (SafetyAlert) alerts.getModel().getValueAt(row, 0);
            expectTracker(catcher, button(complianceScreen, "btnTrackItem"), alert.getListing(), "Compliance alert row " + row);
        });
        expectWarning(catcher, alerts, button(complianceScreen, "btnTrackItem"), "Compliance Track item");

        UserAccount manager = account(system, "donor.manager");
        DonorManagerWorkAreaJPanel donor = onEdt(() -> new DonorManagerWorkAreaJPanel(system, manager));
        JTable donorListings = field(donor, "tblListings");
        FoodDonorEnterprise donorEnterprise = (FoodDonorEnterprise) manager.getEnterprise();
        for (boolean sorted : new boolean[] {false, true}) {
            if (sorted) {
                SwingUtilities.invokeAndWait(() -> {
                    RowSorter<?> sorter = donorListings.getRowSorter();
                    if (sorter != null) {
                        sorter.setSortKeys(List.of(new RowSorter.SortKey(1, SortOrder.DESCENDING)));
                    }
                });
            }
            eachRow(donorListings, true, row -> {
                String id = donorListings.getModel().getValueAt(donorListings.convertRowIndexToModel(row), 0).toString();
                FoodListing listing = donorEnterprise.getListings().stream()
                        .filter(l -> l.getId().equals(id)).findFirst().orElseThrow();
                expectTracker(catcher, button(donor, "btnTrackItem"), listing, "Donor Manager row " + row + (sorted ? " (sorted)" : ""));
            });
        }
        expectWarning(catcher, donorListings, button(donor, "btnTrackItem"), "Donor Manager Track item");

        UserAccount dispatcher = account(system, "dispatcher");
        DispatcherWorkAreaJPanel dispatch = onEdt(() -> new DispatcherWorkAreaJPanel(system, dispatcher));
        JTable pickups = field(dispatch, "tblPickups");
        List<PickupRequest> pickupList = field(dispatch, "pickups");
        eachRow(pickups, true, row -> {
            PickupRequest pickup = pickupList.get(pickups.convertRowIndexToModel(row));
            expectMap(catcher, button(dispatch, "btnViewMap"), pickup.getPickupAddress(), "Dispatcher row " + row);
            expectTracker(catcher, button(dispatch, "btnTrackItem"), pickup.getListing(), "Dispatcher row " + row);
        });
        expectWarning(catcher, pickups, button(dispatch, "btnViewMap"), "Dispatcher View on map");
        expectWarning(catcher, pickups, button(dispatch, "btnTrackItem"), "Dispatcher Track item");

        UserAccount driver = account(system, "driver");
        DriverWorkAreaJPanel driving = onEdt(() -> new DriverWorkAreaJPanel(system, driver));
        JTable trips = field(driving, "tblTrips");
        List<PickupRequest> tripList = field(driving, "trips");
        eachRow(trips, true, row -> {
            PickupRequest pickup = tripList.get(trips.convertRowIndexToModel(row));
            expectMap(catcher, button(driving, "btnViewMap"), pickup.getPickupAddress(), "Driver row " + row);
            expectTracker(catcher, button(driving, "btnTrackItem"), pickup.getListing(), "Driver row " + row);
        });
        expectWarning(catcher, trips, button(driving, "btnViewMap"), "Driver View on map");
        expectWarning(catcher, trips, button(driving, "btnTrackItem"), "Driver Track item");

        FoodBankService bank = new FoodBankService(system);
        UserAccount coordinator = account(system, "bank.coordinator");
        UserAccount inventory = account(system, "inventory.staff");
        int details = 0;
        for (UserAccount actor : List.of(coordinator, inventory)) {
            List<PickupRequest> visible = actor == coordinator ? bank.getPickupRequests(actor) : bank.getReceivablePickups(actor);
            for (PickupRequest pickup : visible) {
                PickupRequestDetailsJPanel panel = onEdt(() -> new PickupRequestDetailsJPanel(system, actor, pickup, () -> { }, x -> { }));
                String where = "Pickup details " + pickup.getId() + " as " + actor.getUsername();
                expectMap(catcher, button(panel, "btnViewMap"), pickup.getPickupAddress(), where);
                expectTracker(catcher, button(panel, "btnTrackItem"), pickup.getListing(), where);
                details++;
            }
        }
        List<FoodListing> bankListings = new ArrayList<>(bank.getAvailableListings(coordinator));
        bankListings.addAll(bank.getClaimedListings(coordinator));
        for (FoodListing listing : bankListings) {
            FoodListingDetailsJPanel panel = onEdt(() -> new FoodListingDetailsJPanel(system, coordinator, listing, null,
                    () -> { }, x -> { }, (x, y) -> { }));
            String where = "Listing details " + listing.getId();
            expectMap(catcher, button(panel, "btnViewMap"), listing.getDonor().getAddress(), where);
            expectTracker(catcher, button(panel, "btnTrackItem"), listing, where);
            details++;
        }
        check(details > 0, "Food bank detail screens were opened");
        SwingUtilities.invokeAndWait(catcher::stop);
        finish("screen buttons");
    }

    private interface RowAction {
        void run(int row) throws Exception;
    }

    private static void eachRow(JTable table, boolean mustHaveRows, RowAction action) throws Exception {
        int rows = onEdt(table::getRowCount);
        if (mustHaveRows) {
            check(rows > 0, "Table " + table.getName() + " has rows to test");
        }
        for (int row = 0; row < rows; row++) {
            int r = row;
            SwingUtilities.invokeAndWait(() -> table.setRowSelectionInterval(r, r));
            action.run(row);
        }
        SwingUtilities.invokeAndWait(table::clearSelection);
    }

    private static void expectMap(DialogCatcher catcher, JButton button, String address, String where) throws Exception {
        List<Opened> opened = click(catcher, button);
        if (opened.size() != 1 || !"map".equals(opened.get(0).kind)) {
            fail(where + ": View on map should open one map popup, got " + opened);
            return;
        }
        check(opened.get(0).labels.contains(address.strip()), where + ": map should show '" + address + "', got " + opened.get(0).labels);
        check(opened.get(0).error == null, where + ": map popup failed to draw: " + opened.get(0).error);
    }

    private static void expectTracker(DialogCatcher catcher, JButton button, FoodListing listing, String where) throws Exception {
        List<Opened> opened = click(catcher, button);
        if (opened.size() != 1 || !"tracker".equals(opened.get(0).kind)) {
            fail(where + ": Track item should open one tracker, got " + opened);
            return;
        }
        check(opened.get(0).listing == listing, where + ": tracker opened " + opened.get(0).listing + " instead of " + listing.getId());
        check(opened.get(0).error == null, where + ": tracker failed to draw: " + opened.get(0).error);
    }

    private static void expectWarning(DialogCatcher catcher, JTable table, JButton button, String where) throws Exception {
        SwingUtilities.invokeAndWait(table::clearSelection);
        List<Opened> opened = click(catcher, button);
        check(opened.size() == 1 && "message".equals(opened.get(0).kind),
                where + " with nothing selected should show a warning, got " + opened);
    }

    private static List<Opened> click(DialogCatcher catcher, JButton button) throws Exception {
        clicks++;
        catcher.opened.clear();
        SwingUtilities.invokeAndWait(button::doClick);
        SwingUtilities.invokeAndWait(() -> { });
        return new ArrayList<>(catcher.opened);
    }

    // ---------- closes each popup and records what it showed ----------

    private static final class Opened {
        String kind;
        FoodListing listing;
        List<String> labels = new ArrayList<>();
        String error;

        @Override
        public String toString() {
            return kind + (listing == null ? "" : " " + listing.getId()) + (labels.isEmpty() ? "" : " " + labels);
        }
    }

    private static final class DialogCatcher {
        final List<Opened> opened = new ArrayList<>();
        private final java.util.Map<JDialog, Long> firstSeen = new java.util.IdentityHashMap<>();
        private Timer timer;

        private boolean mapReady(JDialog dialog) {
            if (dialog instanceof ItemTrackerDialog) {
                Object map = field(dialog, "map");
                return field(map, "donor") != null;
            }
            if ("View on map".equals(dialog.getTitle())) {
                List<String> labels = new ArrayList<>();
                collectLabels(dialog.getContentPane(), labels);
                return !labels.contains("Finding the address...");
            }
            return true;
        }

        void start() {
            timer = new Timer(40, e -> sweep());
            timer.start();
        }

        void stop() {
            timer.stop();
        }

        private void sweep() {
            for (Window window : Window.getWindows()) {
                if (!(window instanceof JDialog dialog) || !dialog.isShowing()) {
                    continue;
                }
                long seen = firstSeen.computeIfAbsent(dialog, d -> System.currentTimeMillis());
                if (!mapReady(dialog) && System.currentTimeMillis() - seen < 5000) {
                    continue;
                }
                firstSeen.remove(dialog);
                Opened o = new Opened();
                if (!mapReady(dialog)) {
                    o.error = "map never finished loading";
                }
                try {
                    if (dialog instanceof ItemTrackerDialog) {
                        o.kind = "tracker";
                        o.listing = field(dialog, "listing");
                        Object map = field(dialog, "map");
                        Method tick = map.getClass().getDeclaredMethod("tick");
                        tick.setAccessible(true);
                        for (int i = 0; i < 40; i++) {
                            tick.invoke(map);
                        }
                    } else if (find(dialog, JOptionPane.class) != null) {
                        o.kind = "message";
                        o.labels.add(String.valueOf(find(dialog, JOptionPane.class).getMessage()));
                    } else if ("View on map".equals(dialog.getTitle())) {
                        o.kind = "map";
                    } else {
                        o.kind = "other:" + dialog.getTitle();
                    }
                    collectLabels(dialog.getContentPane(), o.labels);
                    paint(dialog);
                } catch (Throwable t) {
                    o.error = t.toString();
                }
                opened.add(o);
                dialog.dispose();
            }
        }
    }

    private static void paint(JDialog dialog) {
        Container pane = dialog.getContentPane();
        int w = Math.max(1, pane.getWidth());
        int h = Math.max(1, pane.getHeight());
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        pane.paint(g);
        g.dispose();
    }

    private static void collectLabels(Container container, List<String> into) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel label && label.getText() != null) {
                into.add(label.getText());
            }
            if (c instanceof Container child) {
                collectLabels(child, into);
            }
        }
    }

    private static <T> T find(Container container, Class<T> type) {
        for (Component c : container.getComponents()) {
            if (type.isInstance(c)) {
                return type.cast(c);
            }
            if (c instanceof Container child) {
                T found = find(child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    // ---------- helpers ----------

    private static Object snapshot(EcoSystem system, FoodListing listing, Instant now) throws Exception {
        Class<?> type = Class.forName("foodrescue.ui.ItemTrackerDialog$Snapshot");
        Method of = type.getDeclaredMethod("of", EcoSystem.class, FoodListing.class, Instant.class);
        of.setAccessible(true);
        return of.invoke(null, system, listing, now);
    }

    private static List<String> titles(Object snapshot) throws Exception {
        List<String> titles = new ArrayList<>();
        for (Object event : (List<?>) get(snapshot, "events")) {
            Method title = event.getClass().getDeclaredMethod("title");
            title.setAccessible(true);
            titles.add((String) title.invoke(event));
        }
        return titles;
    }

    private static Object get(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @SuppressWarnings("unchecked")
    private static <T> T field(Object target, String name) {
        try {
            Class<?> type = target.getClass();
            while (type != null) {
                try {
                    Field f = type.getDeclaredField(name);
                    f.setAccessible(true);
                    return (T) f.get(target);
                } catch (NoSuchFieldException next) {
                    type = type.getSuperclass();
                }
            }
            throw new NoSuchFieldException(name);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Missing field " + name + " in " + target.getClass().getSimpleName());
        }
    }

    private static JButton button(Object panel, String name) {
        return field(panel, name);
    }

    private interface EdtCall<T> {
        T call() throws Exception;
    }

    private static <T> T onEdt(EdtCall<T> call) throws Exception {
        Object[] result = new Object[1];
        Exception[] error = new Exception[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                result[0] = call.call();
                if (result[0] instanceof JPanel panel) {
                    JFrame frame = new JFrame();
                    frame.setContentPane(panel);
                    frame.pack();
                    frame.setVisible(true);
                }
            } catch (Exception e) {
                error[0] = e;
            }
        });
        if (error[0] != null) {
            throw error[0];
        }
        @SuppressWarnings("unchecked")
        T value = (T) result[0];
        return value;
    }

    private static List<FoodListing> allListings(EcoSystem system) {
        List<FoodListing> listings = new ArrayList<>();
        for (Network network : system.getNetworks()) {
            for (Enterprise enterprise : network.getEnterprises()) {
                if (enterprise instanceof FoodDonorEnterprise donor) {
                    listings.addAll(donor.getListings());
                }
            }
        }
        return listings;
    }

    private static UserAccount account(EcoSystem system, String username) {
        return system.findAccount(username).orElseThrow(() -> new AssertionError("Missing account " + username));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            fail(message);
        }
    }

    private static void fail(String message) {
        failures.add(message);
    }

    private static void finish(String part) {
        if (!failures.isEmpty()) {
            StringBuilder text = new StringBuilder("FAIL  " + part + ":");
            for (String f : failures) {
                text.append("\n      - ").append(f);
            }
            throw new AssertionError(text.toString());
        }
    }
}
