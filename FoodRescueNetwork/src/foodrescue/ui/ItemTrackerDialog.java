package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.InspectionRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.model.work.SafetyAlert;
import foodrescue.model.work.WorkRequest;
import foodrescue.util.BostonTime;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

public final class ItemTrackerDialog extends JDialog {

    private static final Color PRIMARY = new Color(40, 84, 71);
    private static final Color SAGE = new Color(111, 148, 127);
    private static final Color BACKGROUND = new Color(238, 242, 234);
    private static final Color BORDER = new Color(199, 213, 201);
    private static final Color MUTED = new Color(104, 122, 112);
    private static final Color DARK = new Color(11, 33, 24);
    private static final Color RED = new Color(184, 58, 52);
    private static final Color AMBER = new Color(214, 140, 30);
    private static final Color GREEN = new Color(46, 139, 87);
    private static final String FONT = "Helvetica Neue";
    private static final String[] STAGES = {"Listed", "Claimed", "Driver assigned", "Picked up", "Delivered"};

    private final EcoSystem system;
    private final FoodListing listing;
    private final MapCanvas map;
    private final JPanel stepper = new JPanel(new GridLayout(1, STAGES.length, 6, 0));
    private final JPanel timeline = new JPanel();
    private final JLabel lblTitle = new JLabel();
    private final JLabel lblSubtitle = new JLabel();
    private final JLabel lblChip = new JLabel();
    private final JLabel lblDonorSafety = new JLabel();
    private final Timer animation;
    private final Timer refresh;
    private Snapshot snapshot;

    private ItemTrackerDialog(Window owner, EcoSystem system, FoodListing listing) {
        super(owner, "Track item", ModalityType.APPLICATION_MODAL);
        this.system = system;
        this.listing = listing;
        this.map = new MapCanvas(listing.getDonor().getAddress());
        buildLayout();
        reload();
        animation = new Timer(30, e -> map.tick());
        refresh = new Timer(3000, e -> reload());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                animation.start();
                refresh.start();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                animation.stop();
                refresh.stop();
            }
        });
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(owner);
    }

    public static void open(Component parent, EcoSystem system, FoodListing listing) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        new ItemTrackerDialog(owner, system, listing).setVisible(true);
    }

    static ItemTrackerDialog createForPreview(EcoSystem system, FoodListing listing) {
        return new ItemTrackerDialog(null, system, listing);
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        lblTitle.setFont(new Font(FONT, Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        lblSubtitle.setFont(new Font(FONT, Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(214, 228, 218));
        titles.add(lblTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(lblSubtitle);
        header.add(titles, BorderLayout.CENTER);
        lblChip.setOpaque(true);
        lblChip.setFont(new Font(FONT, Font.BOLD, 13));
        lblChip.setForeground(Color.WHITE);
        lblChip.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        JPanel chipHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        chipHolder.setOpaque(false);
        chipHolder.add(lblChip);
        header.add(chipHolder, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));
        stepper.setOpaque(false);
        stepper.setPreferredSize(new Dimension(10, 54));
        center.add(stepper, BorderLayout.NORTH);
        map.setBorder(BorderFactory.createLineBorder(BORDER));
        center.add(map, BorderLayout.CENTER);

        timeline.setLayout(new BoxLayout(timeline, BoxLayout.Y_AXIS));
        timeline.setBackground(Color.WHITE);
        timeline.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        JScrollPane scroll = new JScrollPane(timeline);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        JPanel side = new JPanel(new BorderLayout(0, 6));
        side.setOpaque(false);
        side.setPreferredSize(new Dimension(330, 10));
        JLabel lblHistory = new JLabel("Item history");
        lblHistory.setFont(new Font(FONT, Font.BOLD, 14));
        lblHistory.setForeground(PRIMARY);
        JLabel lblDonorTitle = new JLabel("Donor safety");
        lblDonorTitle.setFont(new Font(FONT, Font.BOLD, 14));
        lblDonorTitle.setForeground(PRIMARY);
        lblDonorSafety.setFont(new Font(FONT, Font.PLAIN, 12));
        lblDonorSafety.setForeground(DARK);
        lblDonorSafety.setOpaque(true);
        lblDonorSafety.setBackground(Color.WHITE);
        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        lblDonorTitle.setAlignmentX(LEFT_ALIGNMENT);
        lblDonorSafety.setAlignmentX(LEFT_ALIGNMENT);
        lblHistory.setAlignmentX(LEFT_ALIGNMENT);
        north.add(lblDonorTitle);
        north.add(Box.createVerticalStrut(4));
        north.add(lblDonorSafety);
        north.add(Box.createVerticalStrut(10));
        north.add(lblHistory);
        side.add(north, BorderLayout.NORTH);
        side.add(scroll, BorderLayout.CENTER);
        center.add(side, BorderLayout.EAST);
        root.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));
        JLabel lblLive = new JLabel("Live: updates every 3 seconds. Drag to move the map, scroll to zoom, Reset view to go back.");
        lblLive.setFont(new Font(FONT, Font.PLAIN, 12));
        lblLive.setForeground(MUTED);
        footer.add(lblLive, BorderLayout.WEST);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        JButton btnResetView = button("Reset view", SAGE, DARK);
        btnResetView.addActionListener(e -> map.resetView());
        JButton btnRefresh = button("Refresh", SAGE, DARK);
        btnRefresh.addActionListener(e -> reload());
        JButton btnClose = button("Close", PRIMARY, Color.WHITE);
        btnClose.addActionListener(e -> dispose());
        buttons.add(btnResetView);
        buttons.add(btnRefresh);
        buttons.add(btnClose);
        footer.add(buttons, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(new Font(FONT, Font.BOLD, 13));
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setFocusPainted(false);
        return button;
    }

    private void reload() {
        Snapshot next;
        synchronized (system) {
            next = Snapshot.of(system, listing, Instant.now());
        }
        boolean changed = snapshot == null || !next.signature().equals(snapshot.signature());
        snapshot = next;
        lblTitle.setText(listing.getName() + "  ·  " + listing.getId());
        lblSubtitle.setText(listing.getCategory() + " · " + listing.getQuantityLbs() + " lb · from "
                + listing.getDonor().getName() + " · expires " + BostonTime.formatQueueTime(listing.getExpiresAt()));
        lblChip.setText(next.headline);
        lblDonorSafety.setText("<html><div style='width:240px'>" + next.donorSafety.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;") + "</div></html>");
        lblDonorSafety.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, next.donorSafetyColor),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        lblChip.setBackground(next.headlineColor);
        if (changed) {
            rebuildStepper(next);
            rebuildTimeline(next);
            map.show(next);
        }
    }

    private void rebuildStepper(Snapshot s) {
        stepper.removeAll();
        for (int i = 0; i < STAGES.length; i++) {
            stepper.add(new StepCell(i, s));
        }
        stepper.revalidate();
        stepper.repaint();
    }

    private void rebuildTimeline(Snapshot s) {
        timeline.removeAll();
        if (s.events.isEmpty()) {
            JLabel empty = new JLabel("No activity yet.");
            empty.setForeground(MUTED);
            timeline.add(empty);
        }
        for (int i = s.events.size() - 1; i >= 0; i--) {
            timeline.add(new EventRow(s.events.get(i), i == s.events.size() - 1, i == 0));
        }
        timeline.add(Box.createVerticalGlue());
        timeline.revalidate();
        timeline.repaint();
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    private record Event(Instant time, int order, String title, String detail, Color color, boolean timeKnown) {
        Event(Instant time, int order, String title, String detail, Color color) {
            this(time, order, title, detail, color, true);
        }
    }

    private enum Leg {
        PARKED, TO_DONOR, TO_BANK, ARRIVED, STOPPED
    }

    private static final class Snapshot {
        private final List<Event> events = new ArrayList<>();
        private String donorName;
        private String bankName;
        private String logisticsName;
        private String driverName;
        private int stage;
        private boolean blocked;
        private boolean failed;
        private boolean expired;
        private boolean withdrawn;
        private Leg leg = Leg.PARKED;
        private String headline;
        private String donorSafety;
        private Color donorSafetyColor;
        private Color headlineColor;

        static Snapshot of(EcoSystem system, FoodListing listing, Instant now) {
            Snapshot s = new Snapshot();
            s.donorName = listing.getDonor().getName();
            s.blocked = listing.isBlocked();
            s.expired = listing.isExpiredAt(now);
            s.withdrawn = listing.getStatus() == FoodListing.Status.WITHDRAWN;
            Enterprise bank = listing.getClaimingBank();
            s.bankName = bank == null ? null : bank.getName();
            s.events.add(new Event(listing.getCreatedAt(), 0, "Listed by donor",
                    listing.getQuantityLbs() + " lb of " + listing.getName(), SAGE));

            PickupRequest pickup = null;
            List<InspectionRequest> inspections = new ArrayList<>();
            List<PickupRequest> pickups = new ArrayList<>();
            for (WorkRequest request : requestsIn(system)) {
                if (request instanceof ClaimRequest claim && claim.getListing() == listing) {
                    s.events.add(new Event(claim.getCreatedAt(), 3, "Claimed by food bank",
                            claim.getFoodBank().getName(), SAGE));
                    if (s.bankName == null) {
                        s.bankName = claim.getFoodBank().getName();
                    }
                } else if (request instanceof PickupRequest p && p.getListing() == listing) {
                    if (pickup == null || p.getCreatedAt().isAfter(pickup.getCreatedAt())) {
                        pickup = p;
                    }
                    pickups.add(p);
                } else if (request instanceof SafetyAlert alert && alert.getListing() == listing) {
                    s.events.add(new Event(alert.getCreatedAt(), 8, "Safety alert issued", alert.getReason(), RED));
                    if (alert.getStatus() == RequestStatus.RESOLVED) {
                        boolean released = alert.getOutcome() == SafetyAlert.Outcome.RELEASE;
                        String outcome = released ? "food released" : "food rejected";
                        s.events.add(new Event(alert.getUpdatedAt(), 9, "Alert resolved: " + outcome,
                                alert.getResolution() == null ? "" : alert.getResolution(), released ? GREEN : RED));
                    }
                } else if (request instanceof InspectionRequest inspection && inspection.getDonor() == listing.getDonor()) {
                    inspections.add(inspection);
                }
            }
            pickups.sort(Comparator.comparing(PickupRequest::getCreatedAt));
            for (int i = 0; i < pickups.size(); i++) {
                s.addPickupEvents(pickups.get(i), i > 0);
            }
            s.describeDonorSafety(listing, inspections);

            if (listing.getStatus() == FoodListing.Status.CLAIMED || listing.getStatus() == FoodListing.Status.READY_FOR_PICKUP) {
                s.stage = 1;
            }
            if (pickup != null) {
                s.logisticsName = pickup.getReceiverOrganization().getEnterprise().getName();
                s.driverName = pickup.getAssignedDriver() == null ? null
                        : pickup.getAssignedDriver().getAccount().getDisplayName();
                switch (pickup.getStatus()) {
                    case REQUESTED -> {
                        s.stage = 1;
                        s.leg = Leg.PARKED;
                    }
                    case ASSIGNED -> {
                        s.stage = 2;
                        s.leg = Leg.TO_DONOR;
                    }
                    case PICKED_UP -> {
                        s.stage = 3;
                        s.leg = Leg.TO_BANK;
                    }
                    case DELIVERED, COMPLETED -> {
                        s.stage = 4;
                        s.leg = Leg.ARRIVED;
                    }
                    case FAILED -> {
                        s.failed = true;
                        s.leg = Leg.STOPPED;
                        s.stage = pickup.getAssignedDriver() == null ? 1 : 2;
                    }
                    default -> {
                    }
                }
            }
            if (s.blocked && s.leg != Leg.ARRIVED) {
                s.leg = s.leg == Leg.TO_BANK ? Leg.STOPPED : Leg.PARKED;
            }
            s.events.sort(Comparator.comparing(Event::time).thenComparingInt(Event::order));
            s.decideHeadline();
            return s;
        }

        private void describeDonorSafety(FoodListing listing, List<InspectionRequest> inspections) {
            InspectionRequest latestDone = null;
            boolean pending = false;
            for (InspectionRequest inspection : inspections) {
                if (inspection.getResult() == null) {
                    pending = true;
                } else if (latestDone == null || inspection.getUpdatedAt().isAfter(latestDone.getUpdatedAt())) {
                    latestDone = inspection;
                }
            }
            String donor = listing.getDonor().getName();
            String approval = switch (listing.getDonor().getApprovalStatus()) {
                case APPROVED -> "Approved donor.";
                case REJECTED -> "Donor rejected.";
                default -> "Donor waiting for approval.";
            };
            String text;
            if (latestDone == null) {
                text = donor + " has not been inspected yet.";
                donorSafetyColor = AMBER;
            } else {
                boolean passed = latestDone.getResult() == InspectionRequest.Result.PASS;
                text = "Last inspection " + (passed ? "passed" : "failed") + " on "
                        + BostonTime.formatQueueTime(latestDone.getUpdatedAt()) + ".";
                String notes = latestDone.getNotes();
                if (notes != null && !notes.isBlank()) {
                    text += " Inspector's note: \u201c" + notes.strip() + "\u201d";
                }
                donorSafetyColor = passed ? GREEN : RED;
            }
            if (pending) {
                text += " A new inspection is waiting for the Inspector.";
                if (donorSafetyColor == GREEN) {
                    donorSafetyColor = AMBER;
                }
            }
            donorSafety = approval + " " + text;
        }

        private void addPickupEvents(PickupRequest p, boolean again) {
            String address = p.getPickupAddress();
            events.add(new Event(p.getCreatedAt(), 4, again ? "New pickup requested" : "Pickup requested",
                    address == null ? "" : address, SAGE));
            RequestStatus status = p.getStatus();
            String driver = p.getAssignedDriver() == null ? "A driver" : p.getAssignedDriver().getAccount().getDisplayName();
            Instant last = p.getUpdatedAt();
            if ((status == RequestStatus.DELIVERED || status == RequestStatus.COMPLETED) && p.getDeliveredAt() != null) {
                last = p.getDeliveredAt();
            }
            boolean wasAssigned = p.getAssignedDriver() != null && status != RequestStatus.ASSIGNED;
            boolean wasPickedUp = status == RequestStatus.DELIVERED || status == RequestStatus.COMPLETED;
            if (wasAssigned) {
                events.add(new Event(last, 5, "Driver assigned", driver, SAGE, false));
            }
            if (wasPickedUp) {
                events.add(new Event(last, 6, "Picked up", "Collected from the donor", SAGE, false));
            }
            if (status == RequestStatus.ASSIGNED) {
                events.add(new Event(p.getUpdatedAt(), 5, "Driver assigned", driver + " is heading to the donor", SAGE));
            } else if (status == RequestStatus.PICKED_UP) {
                events.add(new Event(p.getUpdatedAt(), 6, "Picked up", driver + " is driving to the food bank", SAGE));
            } else if (status == RequestStatus.DELIVERED || status == RequestStatus.COMPLETED) {
                Instant at = p.getDeliveredAt() == null ? p.getUpdatedAt() : p.getDeliveredAt();
                events.add(new Event(at, 7, "Delivered", "Dropped off by " + driver, GREEN));
            } else if (status == RequestStatus.FAILED) {
                events.add(new Event(p.getUpdatedAt(), 7, "Trip failed", p.getFailureReason() == null ? "" : p.getFailureReason(), RED));
            }
        }

        private void decideHeadline() {
            if (blocked && stage == 4) {
                headline = "Delivered, then put on hold";
                headlineColor = RED;
            } else if (blocked) {
                headline = "On hold by City Health";
                headlineColor = RED;
            } else if (failed) {
                headline = "Trip failed";
                headlineColor = RED;
            } else if (stage == 4) {
                headline = "Delivered";
                headlineColor = GREEN;
            } else if (withdrawn) {
                headline = "Withdrawn";
                headlineColor = MUTED;
            } else if (expired) {
                headline = "Expired";
                headlineColor = RED;
            } else if (stage == 3) {
                headline = "On the way to the food bank";
                headlineColor = SAGE;
            } else if (stage == 2) {
                headline = "Driver heading to donor";
                headlineColor = SAGE;
            } else if (stage == 1) {
                headline = "Claimed, waiting for pickup";
                headlineColor = AMBER;
            } else {
                headline = "Available";
                headlineColor = SAGE;
            }
        }

        String signature() {
            return donorSafety + "|" + stage + "|" + leg + "|" + blocked + "|" + failed + "|" + expired + "|" + events.size() + "|" + bankName + "|" + driverName;
        }

        private static List<WorkRequest> requestsIn(EcoSystem system) {
            Map<WorkRequest, Boolean> seen = new IdentityHashMap<>();
            List<WorkRequest> result = new ArrayList<>();
            for (Network network : system.getNetworks()) {
                collect(network, seen, result);
            }
            return result;
        }

        private static void collect(Network network, Map<WorkRequest, Boolean> seen, List<WorkRequest> result) {
            for (Enterprise enterprise : network.getEnterprises()) {
                List<Organization> orgs = new ArrayList<>(enterprise.getOrganizations());
                if (enterprise.getAdminOrganization() != null && !orgs.contains(enterprise.getAdminOrganization())) {
                    orgs.add(enterprise.getAdminOrganization());
                }
                for (Organization org : orgs) {
                    for (WorkRequest request : org.getWorkQueue().getRequests()) {
                        if (seen.put(request, Boolean.TRUE) == null) {
                            result.add(request);
                        }
                    }
                }
            }
        }
    }

    private final class StepCell extends JPanel {
        private final int index;
        private final Snapshot s;

        StepCell(int index, Snapshot s) {
            this.index = index;
            this.s = s;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth();
            int cy = 16;
            boolean done = index <= s.stage;
            boolean current = index == s.stage;
            Color color = done ? PRIMARY : BORDER;
            if (current && ((s.blocked && s.stage < 4) || s.failed)) {
                color = RED;
            }
            if (index > 0) {
                g2.setColor(index <= s.stage ? PRIMARY : BORDER);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(-6, cy, w / 2 - 12, cy);
            }
            if (index < STAGES.length - 1) {
                g2.setColor(index < s.stage ? PRIMARY : BORDER);
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(w / 2 + 12, cy, w + 6, cy);
            }
            g2.setColor(done ? color : Color.WHITE);
            g2.fill(new Ellipse2D.Double(w / 2.0 - 11, cy - 11, 22, 22));
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new Ellipse2D.Double(w / 2.0 - 11, cy - 11, 22, 22));
            g2.setFont(new Font(FONT, Font.BOLD, 12));
            String mark = done && !current ? "✓" : String.valueOf(index + 1);
            g2.setColor(done ? Color.WHITE : MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(mark, w / 2 - fm.stringWidth(mark) / 2, cy + fm.getAscent() / 2 - 1);
            g2.setFont(new Font(FONT, current ? Font.BOLD : Font.PLAIN, 12));
            fm = g2.getFontMetrics();
            g2.setColor(current ? color : (done ? DARK : MUTED));
            g2.drawString(STAGES[index], w / 2 - fm.stringWidth(STAGES[index]) / 2, cy + 30);
            g2.dispose();
        }
    }

    private static final class EventRow extends JPanel {
        private final Event event;
        private final boolean first;
        private final boolean last;

        EventRow(Event event, boolean first, boolean last) {
            this.event = event;
            this.first = first;
            this.last = last;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(2, 26, 10, 0));
            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel title = new JLabel(event.title());
            title.setFont(new Font(FONT, Font.BOLD, 13));
            title.setForeground(first ? event.color() : DARK);
            JLabel time = new JLabel(event.timeKnown() ? BostonTime.formatQueueTime(event.time()) : "Time not recorded");
            time.setFont(new Font(FONT, Font.PLAIN, 11));
            time.setForeground(MUTED);
            text.add(title);
            text.add(time);
            if (event.detail() != null && !event.detail().isBlank()) {
                JLabel detail = new JLabel("<html><div style='width:215px'>" + escape(event.detail()) + "</div></html>");
                detail.setFont(new Font(FONT, Font.PLAIN, 12));
                detail.setForeground(new Color(31, 64, 50));
                text.add(detail);
            }
            add(text, BorderLayout.CENTER);
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(2f));
            if (!last) {
                g2.drawLine(8, 12, 8, getHeight());
            }
            if (!first) {
                g2.drawLine(8, 0, 8, 6);
            }
            g2.setColor(event.color());
            g2.fill(new Ellipse2D.Double(2, 4, 12, 12));
            if (first) {
                g2.setColor(new Color(event.color().getRed(), event.color().getGreen(), event.color().getBlue(), 60));
                g2.fill(new Ellipse2D.Double(-2, 0, 20, 20));
            }
            g2.dispose();
        }

        private static String escape(String text) {
            return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }

    private static final class MapCanvas extends RealMapPanel {
        private static final double[] BANK = {42.3337, -71.0647};
        private static final double[] DEPOT = {42.3626, -71.0567};
        private static final double[] FALLBACK_DONOR = {42.3486, -71.0441};
        private Snapshot snapshot;
        private double progress;
        private double pulse;
        private double[] donor;
        private boolean donorApproximate;
        private List<double[]> toDonor;
        private List<double[]> toBank;

        MapCanvas(String donorAddress) {
            setPreferredSize(new Dimension(640, 440));
            setCenter(42.3480, -71.0560, 13);
            new SwingWorker<Void, Void>() {
                private double[] found;
                private List<double[]> first;
                private List<double[]> second;

                @Override
                protected Void doInBackground() {
                    found = GeoService.geocode(donorAddress);
                    double[] start = found == null ? FALLBACK_DONOR : found;
                    first = GeoService.route(DEPOT, start);
                    second = GeoService.route(start, BANK);
                    return null;
                }

                @Override
                protected void done() {
                    donorApproximate = found == null;
                    donor = found == null ? FALLBACK_DONOR : found;
                    toDonor = first;
                    toBank = second;
                    List<double[]> all = new ArrayList<>(first);
                    all.addAll(second);
                    fitTo(all, 80);
                    repaint();
                }
            }.execute();
        }

        void show(Snapshot s) {
            snapshot = s;
            progress = 0;
            repaint();
        }

        void tick() {
            pulse = (pulse + 0.04) % 1.0;
            if (snapshot != null && (snapshot.leg == Leg.TO_DONOR || snapshot.leg == Leg.TO_BANK)) {
                progress += 0.0035;
                if (progress > 1.15) {
                    progress = 0;
                }
            }
            repaint();
        }

        private List<Point2D> screen(List<double[]> path) {
            List<Point2D> points = new ArrayList<>();
            for (double[] p : path) {
                points.add(toScreen(p[0], p[1]));
            }
            return points;
        }

        @Override
        protected void paintOverlay(Graphics2D g2) {
            int w = getWidth();
            int h = getHeight();
            if (snapshot == null || donor == null) {
                pill(g2, w, h, "Finding the donor address and route...");
                return;
            }
            Snapshot s = snapshot;
            boolean claimed = s.bankName != null;
            List<Point2D> first = screen(toDonor);
            List<Point2D> second = screen(toBank);
            paintRoute(g2, first, s.leg == Leg.TO_DONOR ? SAGE : new Color(120, 140, 130),
                    s.leg == Leg.TO_DONOR, s.leg == Leg.TO_BANK || s.leg == Leg.ARRIVED);
            if (claimed) {
                paintRoute(g2, second, s.leg == Leg.TO_BANK ? PRIMARY : new Color(120, 140, 130),
                        s.leg == Leg.TO_BANK, s.leg == Leg.ARRIVED);
            }
            Point2D depotPoint = toScreen(DEPOT[0], DEPOT[1]);
            Point2D donorPoint = toScreen(donor[0], donor[1]);
            Point2D bankPoint = toScreen(BANK[0], BANK[1]);
            paintPin(g2, depotPoint, SAGE, "L", s.logisticsName == null ? "Volunteer Logistics" : s.logisticsName, "Depot");
            paintPin(g2, donorPoint, s.blocked ? RED : AMBER, "D", s.donorName,
                    donorApproximate ? "Address not found, approximate" : "Pickup point");
            if (claimed) {
                paintPin(g2, bankPoint, s.leg == Leg.ARRIVED ? GREEN : PRIMARY, "B", s.bankName, "Drop-off");
            } else {
                paintGhostPin(g2, bankPoint, "Waiting for a food bank to claim");
            }
            if (s.blocked) {
                paintHold(g2, donorPoint);
            }
            paintTruck(g2, first, second, s);
            paintLegend(g2, w, h, s);
        }

        private void pill(Graphics2D g2, int w, int h, String text) {
            g2.setFont(new Font(FONT, Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(text) + 24;
            g2.setColor(new Color(255, 255, 255, 240));
            g2.fill(new RoundRectangle2D.Double(12, h - 50, tw, 30, 14, 14));
            g2.setColor(BORDER);
            g2.draw(new RoundRectangle2D.Double(12, h - 50, tw, 30, 14, 14));
            g2.setColor(PRIMARY);
            g2.drawString(text, 24, h - 30);
        }

        private void paintRoute(Graphics2D g2, List<Point2D> pts, Color color, boolean active, boolean travelled) {
            Path2D path = new Path2D.Double();
            path.moveTo(pts.get(0).getX(), pts.get(0).getY());
            for (int i = 1; i < pts.size(); i++) {
                path.lineTo(pts.get(i).getX(), pts.get(i).getY());
            }
            if (travelled) {
                g2.setColor(new Color(40, 84, 71, 150));
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(path);
                return;
            }
            if (active) {
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 70));
                g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(path);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                        new float[] {14f, 10f}, (float) ((1 - pulse) * 24)));
                g2.draw(path);
            } else {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                        new float[] {6f, 8f}, 0f));
                g2.draw(path);
            }
        }

        private void paintPin(Graphics2D g2, Point2D p, Color color, String letter, String name, String role) {
            double x = p.getX();
            double y = p.getY();
            g2.setColor(new Color(0, 0, 0, 40));
            g2.fill(new Ellipse2D.Double(x - 9, y - 4, 18, 8));
            Path2D pin = new Path2D.Double();
            pin.moveTo(x, y);
            pin.curveTo(x - 6, y - 12, x - 16, y - 18, x - 16, y - 30);
            pin.curveTo(x - 16, y - 40, x - 9, y - 46, x, y - 46);
            pin.curveTo(x + 9, y - 46, x + 16, y - 40, x + 16, y - 30);
            pin.curveTo(x + 16, y - 18, x + 6, y - 12, x, y);
            g2.setColor(color);
            g2.fill(pin);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(pin);
            g2.setFont(new Font(FONT, Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(letter, (int) (x - fm.stringWidth(letter) / 2.0), (int) (y - 25));
            label(g2, x, y + 8, name, role);
        }

        private void paintGhostPin(Graphics2D g2, Point2D p, String text) {
            double x = p.getX();
            double y = p.getY();
            g2.setColor(new Color(104, 122, 112, 120));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[] {5f, 5f}, 0f));
            g2.draw(new Ellipse2D.Double(x - 16, y - 46, 32, 32));
            g2.setFont(new Font(FONT, Font.BOLD, 14));
            g2.drawString("?", (int) x - 4, (int) y - 25);
            label(g2, x, y - 6, text, null);
        }

        private void label(Graphics2D g2, double cx, double top, String name, String role) {
            g2.setFont(new Font(FONT, Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int width = fm.stringWidth(name) + 16;
            int height = role == null ? 22 : 36;
            if (role != null) {
                g2.setFont(new Font(FONT, Font.PLAIN, 11));
                width = Math.max(width, g2.getFontMetrics().stringWidth(role) + 16);
            }
            double left = cx - width / 2.0;
            g2.setColor(new Color(255, 255, 255, 235));
            g2.fill(new RoundRectangle2D.Double(left, top, width, height, 10, 10));
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(left, top, width, height, 10, 10));
            g2.setFont(new Font(FONT, Font.BOLD, 12));
            g2.setColor(DARK);
            g2.drawString(name, (float) (left + 8), (float) (top + 15));
            if (role != null) {
                g2.setFont(new Font(FONT, Font.PLAIN, 11));
                g2.setColor(MUTED);
                g2.drawString(role, (float) (left + 8), (float) (top + 29));
            }
        }

        private void paintHold(Graphics2D g2, Point2D donor) {
            double x = donor.getX() + 26;
            double y = donor.getY() - 64;
            double r = 14 + pulse * 10;
            g2.setColor(new Color(184, 58, 52, (int) (120 * (1 - pulse))));
            g2.fill(new Ellipse2D.Double(donor.getX() - r, donor.getY() - 30 - r, r * 2, r * 2));
            g2.setColor(RED);
            g2.fill(new RoundRectangle2D.Double(x, y, 150, 24, 12, 12));
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(FONT, Font.BOLD, 12));
            g2.drawString("Held by City Health", (float) (x + 12), (float) (y + 16));
        }

        private void paintTruck(Graphics2D g2, List<Point2D> first, List<Point2D> second, Snapshot s) {
            List<Point2D> route;
            double t;
            switch (s.leg) {
                case TO_DONOR -> {
                    route = first;
                    t = Math.min(progress, 1.0);
                }
                case TO_BANK -> {
                    route = second;
                    t = Math.min(progress, 1.0);
                }
                case ARRIVED -> {
                    route = second;
                    t = 0.97;
                }
                case STOPPED -> {
                    route = s.stage >= 3 ? second : first;
                    t = 0.55;
                }
                default -> {
                    route = first;
                    t = 0.04;
                }
            }
            double[] pos = along(route, t);
            double x = pos[0];
            double y = pos[1];
            double angle = pos[2];
            AffineTransform old = g2.getTransform();
            g2.translate(x, y);
            if (s.leg == Leg.TO_DONOR || s.leg == Leg.TO_BANK) {
                double r = 18 + pulse * 10;
                g2.setColor(new Color(40, 84, 71, (int) (90 * (1 - pulse))));
                g2.fill(new Ellipse2D.Double(-r, -r, r * 2, r * 2));
            }
            g2.rotate(angle);
            boolean flip = Math.cos(angle) < -0.1;
            if (flip) {
                g2.scale(1, -1);
            }
            Color body = s.failed ? RED : (s.leg == Leg.ARRIVED ? GREEN : PRIMARY);
            g2.setColor(new Color(0, 0, 0, 45));
            g2.fill(new RoundRectangle2D.Double(-17, -9, 36, 22, 6, 6));
            g2.setColor(body);
            g2.fill(new RoundRectangle2D.Double(-18, -11, 24, 20, 5, 5));
            g2.fill(new RoundRectangle2D.Double(6, -6, 12, 15, 5, 5));
            g2.setColor(new Color(214, 236, 242));
            g2.fill(new RoundRectangle2D.Double(10, -4, 6, 6, 2, 2));
            g2.setColor(DARK);
            g2.fill(new Ellipse2D.Double(-14, 6, 8, 8));
            g2.fill(new Ellipse2D.Double(8, 6, 8, 8));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(-14, -2, -2, -2);
            g2.setTransform(old);
            String tag = s.driverName == null ? (s.logisticsName == null ? "No pickup yet" : "Waiting for a driver") : s.driverName;
            if (s.failed) {
                tag = "Trip failed";
            } else if (s.leg == Leg.ARRIVED) {
                tag = "Delivered";
            }
            g2.setFont(new Font(FONT, Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(tag) + 14;
            g2.setColor(body);
            g2.fill(new RoundRectangle2D.Double(x - tw / 2.0, y - 36, tw, 18, 9, 9));
            g2.setColor(Color.WHITE);
            g2.drawString(tag, (float) (x - tw / 2.0 + 7), (float) (y - 23));
        }

        private static double[] along(List<Point2D> pts, double t) {
            double total = 0;
            double[] lengths = new double[pts.size() - 1];
            for (int i = 0; i < pts.size() - 1; i++) {
                lengths[i] = pts.get(i).distance(pts.get(i + 1));
                total += lengths[i];
            }
            double target = total * t;
            for (int i = 0; i < lengths.length; i++) {
                Point2D a = pts.get(i);
                Point2D b = pts.get(i + 1);
                if (target <= lengths[i] || i == lengths.length - 1) {
                    double f = lengths[i] == 0 ? 0 : Math.min(1, target / lengths[i]);
                    double angle = segmentAngle(pts, i);
                    return new double[] {a.getX() + (b.getX() - a.getX()) * f, a.getY() + (b.getY() - a.getY()) * f, angle};
                }
                target -= lengths[i];
            }
            return new double[] {pts.get(0).getX(), pts.get(0).getY(), 0};
        }

        private static double segmentAngle(List<Point2D> pts, int index) {
            for (int i = index; i < pts.size() - 1; i++) {
                Point2D a = pts.get(i);
                Point2D b = pts.get(i + 1);
                if (a.distance(b) > 0.5) {
                    return Math.atan2(b.getY() - a.getY(), b.getX() - a.getX());
                }
            }
            return 0;
        }

        private void paintLegend(Graphics2D g2, int w, int h, Snapshot s) {
            String text;
            switch (s.leg) {
                case TO_DONOR -> text = "Driver " + s.driverName + " is on the way to " + s.donorName;
                case TO_BANK -> text = "Food is on board, heading to " + s.bankName;
                case ARRIVED -> text = s.blocked ? "Delivered to " + s.bankName + ", then put on hold by City Health" : "Delivered to " + s.bankName;
                case STOPPED -> text = s.blocked ? "Trip stopped: City Health put this food on hold" : "Trip failed, the truck stopped";
                default -> text = s.blocked ? "City Health is holding this food at the donor"
                        : (s.logisticsName == null ? "No pickup requested yet" : "Pickup requested, waiting for a driver");
            }
            pill(g2, w, h, text);
            g2.setFont(new Font(FONT, Font.PLAIN, 10));
            g2.setColor(new Color(60, 60, 60));
            g2.drawString("Food bank and depot pins are approximate locations", 14, h - 5);
        }
    }
}
