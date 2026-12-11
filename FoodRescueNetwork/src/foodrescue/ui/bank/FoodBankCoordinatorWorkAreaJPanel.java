package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.Color;
import java.awt.image.BufferedImage;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.SortOrder;
import javax.swing.Icon;
import javax.swing.ImageIcon;

// [Junyao] The coordinator uses these three tabs to claim food and track pickups.
public final class FoodBankCoordinatorWorkAreaJPanel extends JPanel implements ListSelectionListener {

    private final EcoSystem system;
    private final UserAccount account;
    private final FoodBankService service;
    private final SafetyService safety;
    private final Font navigationFont;

    private List<FoodListing> available = List.of(), claimed = List.of();
    private List<PickupRequest> pickups = List.of();
    private List<Organization> offices = List.of();
    private final Map<FoodListing, PickupRequest> latestPickup = new HashMap<>();
    private final Set<FoodListing> hasSuccessfulOrOpenTrip = new HashSet<>();

    // [Junyao] Keep the records behind each table so a click opens the right item.
    private List<FoodListing> availableRows = List.of(), claimedRows = List.of();
    private List<PickupRequest> historyRows = List.of();
    private String page = "available";
    private String availableQuery = "", claimedQuery = "", historyQuery = "";
    private boolean updating;
    private JPanel details;

    public FoodBankCoordinatorWorkAreaJPanel() {
        this(null, null);
    }

    public FoodBankCoordinatorWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        service = system == null || account == null ? null : new FoodBankService(system);
        safety = service == null ? null : new SafetyService(system);
        initComponents();
        styleAvailability(true, btnClaim, btnRequestPickup);
        styleAvailability(false, btnAvailableDetails, btnClaimedDetails, btnHistoryDetails);
        navigationFont = btnAvailable.getFont();

        configureTable(tblAvailable, 5, 4);
        configureTable(tblClaimed, 6, 3);
        configureTable(tblHistory, 7, -1);

        // [Junyao] Pressing Enter does the same search as clicking Search on that tab.
        txtAvailableSearch.addActionListener(e -> search("available"));
        txtClaimedSearch.addActionListener(e -> search("claimed"));
        txtHistorySearch.addActionListener(e -> search("history"));

        for (JComboBox<?> filter : List.of(cmbAvailableCategory, cmbClaimedPreparation,
                cmbClaimedTripStatus, cmbHistoryTripStatus, cmbHistoryReceipt)) {
            filter.addActionListener(e -> renderTables());
        }

        cmbAvailableSort.addActionListener(e -> changeSort(tblAvailable));
        cmbClaimedSort.addActionListener(e -> changeSort(tblClaimed));
        cmbHistorySort.addActionListener(e -> changeSort(tblHistory));
        showCard("available");
    }

    private void configureTable(JTable table, int dateColumn, int poundsColumn) {
        styleTableHeader(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(this);

        // [Junyao] Sort dates and weights by their values, then show dates in Boston time.
        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
        sorter.setComparator(dateColumn, Comparator.naturalOrder());
        if (poundsColumn >= 0) {
            sorter.setComparator(poundsColumn, Comparator.naturalOrder());
        }
        table.getColumnModel().getColumn(dateColumn).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(value == null ? "" : BostonTime.formatQueueTime((Instant) value));
            }
        });
    }

    private static <T> T selected(JTable table, List<T> modelRows) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }

        // [Junyao] Clicking a column header can move a row on screen. Look up its original row.
        int row = table.convertRowIndexToModel(viewRow);
        return row < 0 || row >= modelRows.size() ? null : modelRows.get(row);
    }

    private static <T> void fill(JTable table, List<T> rows, T previous,
            Function<T, Object[]> cells) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        table.clearSelection();
        table.getSelectionModel().setAnchorSelectionIndex(-1);
        table.getSelectionModel().setLeadSelectionIndex(-1);
        model.setRowCount(0);

        for (T record : rows) {
            model.addRow(cells.apply(record));
        }

        // [Junyao] After a refresh, select the same record again if it's still on the list.
        int index = previous == null ? -1 : rows.indexOf(previous);
        if (index >= 0) {
            int view = table.convertRowIndexToView(index);
            if (view >= 0) {
                table.setRowSelectionInterval(view, view);
            }
        }
    }

    private static <T> Comparator<T> byDate(Function<T, Instant> time, boolean oldestFirst) {
        Comparator<Instant> dates = oldestFirst ? Comparator.naturalOrder() : Comparator.reverseOrder();
        return Comparator.comparing(time, Comparator.nullsLast(dates));
    }

    private static String query(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    private static boolean matches(String query, String... values) {
        if (query.isEmpty()) {
            return true;
        }
        for (String value : values) {
            if (value != null && value.toLowerCase(Locale.ROOT).contains(query)) {
                return true;
            }
        }
        return false;
    }

    private static boolean accepts(JComboBox<String> box, String value) {
        return box.getSelectedIndex() <= 0 || value.equalsIgnoreCase((String) box.getSelectedItem());
    }

    private Comparator<FoodListing> availableOrder() {
        Comparator<FoodListing> names = Comparator.comparing(FoodListing::getName, String.CASE_INSENSITIVE_ORDER);
        return switch (cmbAvailableSort.getSelectedIndex()) {
            case 2 ->
                names;
            case 3 ->
                names.reversed();
            default ->
                byDate(FoodListing::getCreatedAt, cmbAvailableSort.getSelectedIndex() == 1);
        };
    }

    // [Junyao] On the Claimed tab, show whether the donor has the food ready yet.
    private static String preparation(FoodListing item) {
        return item.getStatus() == FoodListing.Status.READY_FOR_PICKUP ? "Ready for pickup" : "Claimed";
    }

    private String tripStatus(FoodListing item) {
        PickupRequest pickup = latestPickup.get(item);
        return pickup == null ? "Not requested" : pickup.getStatus().toString();
    }

    private static String driver(PickupRequest pickup) {
        return pickup.getAssignedTo() == null ? "Unassigned" : pickup.getAssignedTo().getDisplayName();
    }

    private static String receipt(PickupRequest pickup) {
        return pickup.isReceiptConfirmed() ? "Yes" : "No";
    }

    private static void count(JLabel label, int showing, int total, String type) {
        label.setText("Showing " + showing + " of " + total + " " + type);
    }

    private void renderTables() {
        if (updating) {
            return;
        }
        updating = true;
        try {
            FoodListing oldAvailable = selected(tblAvailable, availableRows);
            FoodListing oldClaimed = selected(tblClaimed, claimedRows);
            PickupRequest oldHistory = selected(tblHistory, historyRows);

            // [Junyao] Available listings can be searched by food, listing ID, or donor.
            availableRows = available.stream()
                    .filter(i -> matches(availableQuery, i.getName(), i.getId(), i.getDonor().getName()))
                    .filter(i -> accepts(cmbAvailableCategory, i.getCategory()))
                    .sorted(availableOrder()).toList();
            fill(tblAvailable, availableRows, oldAvailable, i -> new Object[]{
                i.getId(), i.getName(), i.getDonor().getName(), i.getCategory(), i.getQuantityLbs(),
                i.getExpiresAt(), i.getDonor().getAddress()
            });

            // [Junyao] Sort claimed food by when the bank claimed it.
            claimedRows = claimed.stream()
                    .filter(i -> matches(claimedQuery, i.getName(), i.getId(), i.getDonor().getName()))
                    .filter(i -> accepts(cmbClaimedPreparation, preparation(i)))
                    .filter(i -> accepts(cmbClaimedTripStatus, tripStatus(i)))
                    .sorted(byDate(i -> i.getClaim().getCreatedAt(), cmbClaimedSort.getSelectedIndex() == 1))
                    .toList();
            fill(tblClaimed, claimedRows, oldClaimed, i -> new Object[]{
                i.getId(), i.getName(), i.getDonor().getName(), i.getQuantityLbs(), preparation(i),
                tripStatus(i), i.getExpiresAt()
            });

            // [Junyao] In pickup history, staff can also search by driver or dispatch office.
            historyRows = pickups.stream()
                    .filter(p -> matches(historyQuery, p.getListing().getName(), p.getId(), p.getListing().getId(),
                    driver(p), p.getReceiverOrganization().getName()))
                    .filter(p -> accepts(cmbHistoryTripStatus, p.getStatus().toString()))
                    .filter(p -> accepts(cmbHistoryReceipt, receipt(p)))
                    .sorted(byDate(PickupRequest::getCreatedAt, cmbHistorySort.getSelectedIndex() == 1))
                    .toList();
            fill(tblHistory, historyRows, oldHistory, p -> new Object[]{
                p.getId(), p.getListing().getId(), p.getListing().getName(), p.getReceiverOrganization().getName(),
                driver(p), p.getStatus().toString(), receipt(p), p.getUpdatedAt(), p.getFailureReason()
            });

            count(lblAvailableShowing, availableRows.size(), available.size(), "available listings");
            count(lblClaimedShowing, claimedRows.size(), claimed.size(), "claimed listings");
            count(lblHistoryShowing, historyRows.size(), pickups.size(), "pickup requests");
        } finally {
            updating = false;
        }
        updateButtons();
    }

    private void search(String name) {
        switch (name) {
            case "available" ->
                availableQuery = query(txtAvailableSearch.getText());
            case "claimed" ->
                claimedQuery = query(txtClaimedSearch.getText());
            case "history" ->
                historyQuery = query(txtHistorySearch.getText());
            default ->
                throw new IllegalArgumentException(name);
        }
        renderTables();
    }

    private void changeSort(JTable table) {
        if (updating) {
            return;
        }

        // [Junyao] Let the Sort by dropdown take over after someone sorts a column by hand.
        table.getRowSorter().setSortKeys(List.of());
        renderTables();
    }

    private void clearSearch(String name) {
        // [Junyao] Clear just this tab so the other tabs keep their searches.
        updating = true;
        try {
            switch (name) {
                case "available" -> {
                    txtAvailableSearch.setText("");
                    cmbAvailableCategory.setSelectedIndex(0);
                    cmbAvailableSort.setSelectedIndex(0);
                    tblAvailable.getRowSorter().setSortKeys(List.of());
                }
                case "claimed" -> {
                    txtClaimedSearch.setText("");
                    cmbClaimedPreparation.setSelectedIndex(0);
                    cmbClaimedTripStatus.setSelectedIndex(0);
                    cmbClaimedSort.setSelectedIndex(0);
                    tblClaimed.getRowSorter().setSortKeys(List.of());
                }
                case "history" -> {
                    txtHistorySearch.setText("");
                    cmbHistoryTripStatus.setSelectedIndex(0);
                    cmbHistoryReceipt.setSelectedIndex(0);
                    cmbHistorySort.setSelectedIndex(0);
                    tblHistory.getRowSorter().setSortKeys(List.of());
                }
                default ->
                    throw new IllegalArgumentException(name);
            }
        } finally {
            updating = false;
        }
        search(name);
    }

    private Organization selectedOffice() {
        int index = cmbDispatch.getSelectedIndex();
        return index < 0 || index >= offices.size() ? null : offices.get(index);
    }

    private void refreshChoices(Organization oldOffice) {
        String category = cmbAvailableCategory.getSelectedIndex() > 0
                ? (String) cmbAvailableCategory.getSelectedItem() : null;
        Set<String> categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (FoodListing food : available) {
            categories.add(food.getCategory());
        }

        // [Junyao] Keep the chosen category even if its last listing was just claimed.
        if (category != null) {
            categories.add(category);
        }
        cmbAvailableCategory.removeAllItems();
        cmbAvailableCategory.addItem("All");
        for (String value : categories) {
            cmbAvailableCategory.addItem(value);
        }
        if (category != null) {
            cmbAvailableCategory.setSelectedItem(category);
        }

        cmbDispatch.removeAllItems();
        for (Organization office : offices) {
            cmbDispatch.addItem(office.getName() + " (" + office.getEnterprise().getName() + ")");
        }
        if (oldOffice != null && offices.contains(oldOffice)) {
            cmbDispatch.setSelectedIndex(offices.indexOf(oldOffice));
        }
    }

    private void refreshPage() {
        Organization oldOffice = selectedOffice();
        String message = "Sign in as a Food Bank Coordinator to view listings.";
        updating = true;
        try {
            if (service != null) {
                available = service.getAvailableListings(account);
                claimed = service.getClaimedListings(account);
                offices = service.getDispatchOrganizations(account);
                pickups = service.getPickupRequests(account).stream()
                        .sorted(byDate(PickupRequest::getCreatedAt, false)).toList();

                message = switch (page) {
                    case "claimed" ->
                        "Claimed listings: " + claimed.size()
                        + (offices.isEmpty() ? " | No dispatch office is available." : "");
                    case "history" ->
                        "Pickup requests: " + pickups.size();
                    default ->
                        "Available listings: " + available.size();
                };
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            available = List.of();
            claimed = List.of();
            pickups = List.of();
            offices = List.of();
            message = "Could not refresh: " + ex.getMessage();
        } finally {
            latestPickup.clear();
            hasSuccessfulOrOpenTrip.clear();

            // [Junyao] Trips are newest first, so the first one we see is the latest for that food.
            for (PickupRequest pickup : pickups) {
                latestPickup.putIfAbsent(pickup.getListing(), pickup);
                if (pickup.getStatus() != RequestStatus.FAILED) {
                    hasSuccessfulOrOpenTrip.add(pickup.getListing());
                }
            }
            refreshChoices(oldOffice);
            updating = false;
        }

        renderTables();
        lblStatus.setText(message);
        lblStatus.setToolTipText(message);
    }

    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!updating && !event.getValueIsAdjusting()) {
            updateButtons();
        }
    }

    private boolean usable(FoodListing listing) {
        return service != null && listing != null && account.getEnterprise() != null
                && safety.isUsable(account.getEnterprise().getNetwork(), listing, Instant.now());
    }

    private void updateButtons() {
        if (updating) {
            return;
        }
        FoodListing free = selected(tblAvailable, availableRows);
        FoodListing taken = selected(tblClaimed, claimedRows);
        btnAvailableDetails.setEnabled(free != null);
        btnClaimedDetails.setEnabled(taken != null);
        btnHistoryDetails.setEnabled(selected(tblHistory, historyRows) != null);
        btnClaim.setEnabled(usable(free) && free.getStatus() == FoodListing.Status.AVAILABLE);

        // [Junyao] A failed trip can be retried. An open or successful trip already covers this food.
        btnRequestPickup.setEnabled(usable(taken) && selectedOffice() != null
                && !hasSuccessfulOrOpenTrip.contains(taken));
    }

    private void highlight(JButton button, boolean current) {
        button.setSelected(current);
        button.setBackground(new Color(current ? 0x285447 : 0x6F947F));
        button.setForeground(new Color(current ? 0xFFFFFF : 0x0B2118));
        button.setFont(current ? navigationFont.deriveFont(Map.of(TextAttribute.UNDERLINE,
                TextAttribute.UNDERLINE_ON, TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD)) : navigationFont);
    }

    private void showCard(String name) {
        page = name;
        if (details != null) {
            pnlCards.remove(details);
            details = null;
        }
        pnlMenu.setVisible(true);
        lblStatus.setVisible(true);
        ((CardLayout) pnlCards.getLayout()).show(pnlCards, page);
        highlight(btnAvailable, page.equals("available"));
        highlight(btnClaimed, page.equals("claimed"));
        highlight(btnHistory, page.equals("history"));
        refreshPage();
        revalidate();
        repaint();
    }

    private void showDetails(JPanel panel) {
        // [Junyao] Keep track of the list tab so Back can return to the same place.
        details = panel;
        pnlCards.add(panel, "details");
        pnlMenu.setVisible(false);
        lblStatus.setVisible(false);
        ((CardLayout) pnlCards.getLayout()).show(pnlCards, "details");
        revalidate();
        repaint();
    }

    private void backToList() {
        showCard(page);
    }

    private void openListingDetails(String from) {
        FoodListing listing = from.equals("available")
                ? selected(tblAvailable, availableRows) : selected(tblClaimed, claimedRows);
        if (listing == null) {
            return;
        }
        try {
            showDetails(new FoodListingDetailsJPanel(system, account, listing, selectedOffice(),
                    this::backToList, this::claimListing, this::requestPickup));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report("Could not open listing: " + ex.getMessage(), null, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openPickupDetails() {
        PickupRequest pickup = selected(tblHistory, historyRows);
        if (pickup == null) {
            return;
        }
        try {
            showDetails(new PickupRequestDetailsJPanel(system, account, pickup, this::backToList, null));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report("Could not open pickup: " + ex.getMessage(), null, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void report(String status, String explanation, int type) {
        backToList();
        lblStatus.setText(status);
        lblStatus.setToolTipText(status);
        String message = explanation == null ? status : status + "\n\n" + explanation;
        JOptionPane.showMessageDialog(this, message, "Food Bank Coordinator", type);
    }

    private void claimListing(FoodListing listing) {
        if (listing == null) {
            return;
        }
        try {
            String id = service.claimListing(account, listing).getId();
            String status = listing.getName() + " (" + id + "): Successfully claimed.";
            report(status, "Claimed " + listing.getQuantityLbs().toPlainString()
                    + " lb. Open Claimed listings to request pickup. A driver can be assigned once the food is ready.",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report("Could not claim " + listing.getName() + ": " + ex.getMessage(), null, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void requestPickup(FoodListing listing, Organization office) {
        if (listing == null || office == null) {
            return;
        }
        try {
            PickupRequest pickup = service.requestPickup(account, listing, office);

            // [Junyao] Tell the coordinator whether we're waiting on the donor or on a driver.
            boolean ready = listing.getStatus() == FoodListing.Status.READY_FOR_PICKUP;
            String next = ready ? "Awaiting driver assignment." : "Awaiting food preparation.";
            String status = listing.getName() + " (" + pickup.getId() + "): Pickup requested. " + next;
            String message = "Sent to " + office.getName() + ". "
                    + (ready ? "" : "A driver can be assigned once the food is marked Ready for pickup. ")
                    + "See Pickup history to track this request.";
            report(status, message, JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            report("Could not request pickup for " + listing.getName() + ": " + ex.getMessage(),
                    null, JOptionPane.ERROR_MESSAGE);
        }
    }


    // Swing normally paints disabled text in the system gray. Use our disabled colors
    // while the action is unavailable, then give it its usual button behavior back.
    private static void styleAvailability(boolean primary, JButton... buttons) {
        Color enabledBackground = new Color(primary ? 0x285447 : 0x6F947F);
        Color enabledText = new Color(primary ? 0xFFFFFF : 0x0B2118);
        for (JButton button : buttons) {
            var normalUI = button.getUI();
            var font = button.getFont();
            var border = button.getBorder();
            var disabledUI = new javax.swing.plaf.metal.MetalButtonUI() {
                @Override
                protected Color getDisabledTextColor() {
                    return button.getForeground();
                }
            };
            Runnable update = () -> {
                boolean enabled = button.isEnabled();
                var ui = enabled ? normalUI : disabledUI;
                if (button.getUI() != ui) {
                    button.setUI(ui);
                    button.setFont(font);
                    button.setBorder(border);
                }
                button.setBackground(enabled ? enabledBackground : new Color(0xE0E7DF));
                button.setForeground(enabled ? enabledText : new Color(0x66736B));
            };
            button.addPropertyChangeListener("enabled", event -> update.run());
            update.run();
        }
    }

    // Aqua paints its own header even when the table has custom colors. Keep the
    // sorter in charge of the order and show its current direction on the green header.
    private static void styleTableHeader(JTable table) {
        var header = table.getTableHeader();
        header.setBackground(new Color(0x285447));
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 13f));
        var label = new JLabel("", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(header.getBackground());
        label.setForeground(header.getForeground());
        label.setFont(header.getFont());
        label.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(0xC7D5C9)));
        label.setHorizontalTextPosition(SwingConstants.LEADING);
        var up = headerArrow(true);
        var down = headerArrow(false);

        header.setDefaultRenderer((source, value, selected, focus, row, column) -> {
            label.setText(value == null ? "" : value.toString());
            label.setIcon(null);
            var sorter = source.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()) {
                var key = sorter.getSortKeys().get(0);
                if (key.getColumn() == source.convertColumnIndexToModel(column)) {
                    if (key.getSortOrder() == SortOrder.ASCENDING) label.setIcon(up);
                    if (key.getSortOrder() == SortOrder.DESCENDING) label.setIcon(down);
                }
            }
            // Leave the column widths alone. A long heading can use a little less
            // space between letters, especially when it also has the sort arrow.
            Font font = header.getFont();
            label.setFont(font);
            int available = source.getColumnModel().getColumn(column).getWidth() - 2;
            if (label.getIcon() != null) {
                available -= label.getIcon().getIconWidth() + label.getIconTextGap();
            }
            int needed = label.getFontMetrics(font).stringWidth(label.getText());
            if (available > 0 && needed > available) {
                double scale = (double) (available - 1) / needed;
                label.setFont(font.deriveFont(java.awt.geom.AffineTransform
                        .getScaleInstance(Math.max(0.70, scale), 1)));
            }
            return label;
        });
    }

    private static Icon headerArrow(boolean ascending) {
        var image = new BufferedImage(9, 5, BufferedImage.TYPE_INT_ARGB);
        var pen = image.createGraphics();
        pen.setColor(Color.WHITE);
        int[] heights = ascending ? new int[]{5, 0, 5} : new int[]{0, 5, 0};
        pen.fillPolygon(new int[]{0, 4, 9}, heights, 3);
        pen.dispose();
        return new ImageIcon(image);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        pnlMenu = new javax.swing.JPanel();
        btnAvailable = new javax.swing.JButton();
        btnClaimed = new javax.swing.JButton();
        btnHistory = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        pnlCards = new javax.swing.JPanel();
        pnlAvailable = new javax.swing.JPanel();
        pnlClaimActions = new javax.swing.JPanel();
        btnClaim = new javax.swing.JButton();
        btnAvailableDetails = new javax.swing.JButton();
        lblAvailableShowing = new javax.swing.JLabel();
        pnlAvailableFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrAvailableFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlAvailableFilterGrid = new javax.swing.JPanel();
        pnlAvailableSearch = new javax.swing.JPanel();
        lblAvailableSearch = new javax.swing.JLabel();
        txtAvailableSearch = new javax.swing.JTextField();
        btnAvailableSearch = new javax.swing.JButton();
        btnAvailableClear = new javax.swing.JButton();
        pnlAvailableOptions = new javax.swing.JPanel();
        lblAvailableCategory = new javax.swing.JLabel();
        cmbAvailableCategory = new javax.swing.JComboBox<>();
        lblAvailableSort = new javax.swing.JLabel();
        cmbAvailableSort = new javax.swing.JComboBox<>();
        scrAvailable = new javax.swing.JScrollPane();
        tblAvailable = new javax.swing.JTable();
        pnlClaimed = new javax.swing.JPanel();
        pnlPickupActions = new javax.swing.JPanel();
        lblDispatch = new javax.swing.JLabel();
        cmbDispatch = new javax.swing.JComboBox<>();
        btnRequestPickup = new javax.swing.JButton();
        btnClaimedDetails = new javax.swing.JButton();
        lblClaimedShowing = new javax.swing.JLabel();
        scrClaimed = new javax.swing.JScrollPane();
        tblClaimed = new javax.swing.JTable();
        pnlClaimedFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrClaimedFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlClaimedFilterGrid = new javax.swing.JPanel();
        txtClaimedSearch = new javax.swing.JTextField();
        lblClaimedSearch = new javax.swing.JLabel();
        btnClaimedSearch = new javax.swing.JButton();
        btnClaimedClear = new javax.swing.JButton();
        lblClaimedPreparation = new javax.swing.JLabel();
        cmbClaimedPreparation = new javax.swing.JComboBox<>();
        lblClaimedTripStatus = new javax.swing.JLabel();
        cmbClaimedTripStatus = new javax.swing.JComboBox<>();
        lblClaimedSort = new javax.swing.JLabel();
        cmbClaimedSort = new javax.swing.JComboBox<>();
        pnlHistory = new javax.swing.JPanel();
        scrHistory = new javax.swing.JScrollPane();
        tblHistory = new javax.swing.JTable();
        pnlHistoryFilters = new javax.swing.JPanel();
        javax.swing.JScrollPane scrHistoryFilterLayout = new javax.swing.JScrollPane();
        javax.swing.JPanel pnlHistoryFilterGrid = new javax.swing.JPanel();
        txtHistorySearch = new javax.swing.JTextField();
        lblHistorySearch = new javax.swing.JLabel();
        btnHistorySearch = new javax.swing.JButton();
        btnHistoryClear = new javax.swing.JButton();
        lblHistoryTripStatus = new javax.swing.JLabel();
        cmbHistoryTripStatus = new javax.swing.JComboBox<>();
        lblHistoryReceipt = new javax.swing.JLabel();
        cmbHistoryReceipt = new javax.swing.JComboBox<>();
        lblHistorySort = new javax.swing.JLabel();
        cmbHistorySort = new javax.swing.JComboBox<>();
        pnlHistoryActions = new javax.swing.JPanel();
        btnHistoryDetails = new javax.swing.JButton();
        lblHistoryShowing = new javax.swing.JLabel();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setBackground(new java.awt.Color(238, 242, 234));
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setBackground(new java.awt.Color(238, 242, 234));
        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 16, 0, 12));
        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 80));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 4, 4));

        btnAvailable.setBackground(new java.awt.Color(40, 84, 71));
        btnAvailable.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnAvailable.setForeground(new java.awt.Color(255, 255, 255));
        btnAvailable.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnAvailable.setContentAreaFilled(true);
        btnAvailable.setOpaque(true);
        btnAvailable.setText("Available listings");
        btnAvailable.setPreferredSize(new java.awt.Dimension(156, 30));
        btnAvailable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvailableActionPerformed(evt);
            }
        });
        pnlMenu.add(btnAvailable);

        btnClaimed.setBackground(new java.awt.Color(111, 148, 127));
        btnClaimed.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnClaimed.setForeground(new java.awt.Color(11, 33, 24));
        btnClaimed.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnClaimed.setContentAreaFilled(true);
        btnClaimed.setOpaque(true);
        btnClaimed.setText("Claimed listings");
        btnClaimed.setPreferredSize(new java.awt.Dimension(150, 30));
        btnClaimed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimedActionPerformed(evt);
            }
        });
        pnlMenu.add(btnClaimed);

        btnHistory.setBackground(new java.awt.Color(111, 148, 127));
        btnHistory.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnHistory.setForeground(new java.awt.Color(11, 33, 24));
        btnHistory.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnHistory.setContentAreaFilled(true);
        btnHistory.setOpaque(true);
        btnHistory.setText("Pickup history");
        btnHistory.setPreferredSize(new java.awt.Dimension(150, 30));
        btnHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistoryActionPerformed(evt);
            }
        });
        pnlMenu.add(btnHistory);

        btnRefresh.setBackground(new java.awt.Color(40, 84, 71));
        btnRefresh.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRefresh.setForeground(new java.awt.Color(255, 255, 255));
        btnRefresh.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRefresh.setContentAreaFilled(true);
        btnRefresh.setOpaque(true);
        btnRefresh.setText("Refresh");
        btnRefresh.setPreferredSize(new java.awt.Dimension(100, 30));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRefresh);

        add(pnlMenu, java.awt.BorderLayout.PAGE_START);

        lblStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblStatus.setText("Available listings: 0");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        lblStatus.setPreferredSize(new java.awt.Dimension(836, 36));
        add(lblStatus, java.awt.BorderLayout.PAGE_END);

        pnlCards.setBackground(new java.awt.Color(238, 242, 234));
        pnlCards.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        pnlCards.setLayout(new java.awt.CardLayout());

        pnlAvailable.setBackground(new java.awt.Color(238, 242, 234));
        pnlAvailable.setLayout(new java.awt.BorderLayout());

        btnClaim.setBackground(new java.awt.Color(40, 84, 71));
        btnClaim.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnClaim.setForeground(new java.awt.Color(255, 255, 255));
        btnClaim.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnClaim.setContentAreaFilled(true);
        btnClaim.setOpaque(true);
        btnClaim.setText("Claim entire listing");
        btnClaim.setPreferredSize(new java.awt.Dimension(180, 30));
        btnClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimActionPerformed(evt);
            }
        });

        btnAvailableDetails.setBackground(new java.awt.Color(224, 231, 223));
        btnAvailableDetails.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnAvailableDetails.setForeground(new java.awt.Color(102, 115, 107));
        btnAvailableDetails.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnAvailableDetails.setContentAreaFilled(true);
        btnAvailableDetails.setOpaque(true);
        btnAvailableDetails.setText("View details");
        btnAvailableDetails.setEnabled(false);
        btnAvailableDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvailableDetailsActionPerformed(evt);
            }
        });

        lblAvailableShowing.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblAvailableShowing.setForeground(new java.awt.Color(31, 64, 50));
        lblAvailableShowing.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAvailableShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlClaimActionsLayout = new javax.swing.GroupLayout(pnlClaimActions);
        pnlClaimActions.setBackground(new java.awt.Color(238, 242, 234));
        pnlClaimActions.setLayout(pnlClaimActionsLayout);
        pnlClaimActionsLayout.setHorizontalGroup(
            pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClaimActionsLayout.createSequentialGroup()
                .addComponent(btnClaim, 180, 180, 180)
                .addGap(8, 8, 8)
                .addComponent(btnAvailableDetails, 124, 124, 124)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(lblAvailableShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlClaimActionsLayout.setVerticalGroup(
            pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClaimActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnClaim, 30, 30, 30)
                    .addComponent(btnAvailableDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblAvailableShowing, 16, 16, 16))
        );

        pnlAvailable.add(pnlClaimActions, java.awt.BorderLayout.PAGE_END);

        pnlAvailableFilters.setBackground(new java.awt.Color(238, 242, 234));
        pnlAvailableFilters.setLayout(new java.awt.BorderLayout());

        scrAvailableFilterLayout.setBackground(new java.awt.Color(238, 242, 234));
        scrAvailableFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrAvailableFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlAvailableFilterGrid.setBackground(new java.awt.Color(238, 242, 234));
        pnlAvailableFilterGrid.setLayout(new java.awt.GridBagLayout());

        pnlAvailableSearch.setBackground(new java.awt.Color(238, 242, 234));
        pnlAvailableSearch.setLayout(new java.awt.GridBagLayout());

        lblAvailableSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAvailableSearch.setForeground(new java.awt.Color(31, 64, 50));
        lblAvailableSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAvailableSearch.setLabelFor(txtAvailableSearch);
        lblAvailableSearch.setText("Search:");
        lblAvailableSearch.setMinimumSize(new java.awt.Dimension(95, 30));
        lblAvailableSearch.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlAvailableSearch.add(lblAvailableSearch, gridBagConstraints);

        txtAvailableSearch.setBackground(new java.awt.Color(255, 255, 255));
        txtAvailableSearch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtAvailableSearch.setForeground(new java.awt.Color(11, 33, 24));
        txtAvailableSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtAvailableSearch.setToolTipText("Search by food name, Listing ID or donor");
        txtAvailableSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtAvailableSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlAvailableSearch.add(txtAvailableSearch, gridBagConstraints);

        btnAvailableSearch.setBackground(new java.awt.Color(40, 84, 71));
        btnAvailableSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnAvailableSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnAvailableSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnAvailableSearch.setContentAreaFilled(true);
        btnAvailableSearch.setOpaque(true);
        btnAvailableSearch.setText("Search");
        btnAvailableSearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnAvailableSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnAvailableSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvailableSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlAvailableSearch.add(btnAvailableSearch, gridBagConstraints);

        btnAvailableClear.setBackground(new java.awt.Color(111, 148, 127));
        btnAvailableClear.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnAvailableClear.setForeground(new java.awt.Color(11, 33, 24));
        btnAvailableClear.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnAvailableClear.setContentAreaFilled(true);
        btnAvailableClear.setOpaque(true);
        btnAvailableClear.setText("Clear");
        btnAvailableClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnAvailableClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnAvailableClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvailableClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlAvailableSearch.add(btnAvailableClear, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlAvailableFilterGrid.add(pnlAvailableSearch, gridBagConstraints);

        pnlAvailableOptions.setBackground(new java.awt.Color(238, 242, 234));
        pnlAvailableOptions.setLayout(new java.awt.GridBagLayout());

        lblAvailableCategory.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAvailableCategory.setForeground(new java.awt.Color(31, 64, 50));
        lblAvailableCategory.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAvailableCategory.setLabelFor(cmbAvailableCategory);
        lblAvailableCategory.setText("Category:");
        lblAvailableCategory.setMinimumSize(new java.awt.Dimension(95, 30));
        lblAvailableCategory.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlAvailableOptions.add(lblAvailableCategory, gridBagConstraints);

        cmbAvailableCategory.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbAvailableCategory.setForeground(new java.awt.Color(11, 33, 24));
        cmbAvailableCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All" }));
        cmbAvailableCategory.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbAvailableCategory.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlAvailableOptions.add(cmbAvailableCategory, gridBagConstraints);

        lblAvailableSort.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblAvailableSort.setForeground(new java.awt.Color(31, 64, 50));
        lblAvailableSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblAvailableSort.setLabelFor(cmbAvailableSort);
        lblAvailableSort.setText("Sort by:");
        lblAvailableSort.setMinimumSize(new java.awt.Dimension(95, 30));
        lblAvailableSort.setPreferredSize(new java.awt.Dimension(95, 30));
        lblAvailableSort.setRequestFocusEnabled(false);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlAvailableOptions.add(lblAvailableSort, gridBagConstraints);

        cmbAvailableSort.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbAvailableSort.setForeground(new java.awt.Color(11, 33, 24));
        cmbAvailableSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first", "Food name (A-Z)", "Food name (Z-A)" }));
        cmbAvailableSort.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbAvailableSort.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 18, 0);
        pnlAvailableOptions.add(cmbAvailableSort, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        pnlAvailableFilterGrid.add(pnlAvailableOptions, gridBagConstraints);

        scrAvailableFilterLayout.setViewportView(pnlAvailableFilterGrid);
        scrAvailableFilterLayout.getViewport().setBackground(scrAvailableFilterLayout.getBackground());

        pnlAvailableFilters.add(scrAvailableFilterLayout, java.awt.BorderLayout.CENTER);

        pnlAvailable.add(pnlAvailableFilters, java.awt.BorderLayout.PAGE_START);

        tblAvailable.setBackground(new java.awt.Color(255, 255, 255));
        tblAvailable.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblAvailable.setForeground(new java.awt.Color(11, 33, 24));
        tblAvailable.setGridColor(new java.awt.Color(199, 213, 201));
        tblAvailable.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblAvailable.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblAvailable.setShowHorizontalLines(true);
        tblAvailable.setShowVerticalLines(true);
        tblAvailable.setAutoCreateRowSorter(true);
        tblAvailable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Listing ID", "Food", "Donor", "Category", "Pounds", "Expires", "Pickup address"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblAvailable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblAvailable.setFillsViewportHeight(true);
        tblAvailable.setRowHeight(28);
        scrAvailable.setBackground(new java.awt.Color(255, 255, 255));
        scrAvailable.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrAvailable.setViewportView(tblAvailable);
        scrAvailable.getViewport().setBackground(scrAvailable.getBackground());

        pnlAvailable.add(scrAvailable, java.awt.BorderLayout.CENTER);

        pnlCards.add(pnlAvailable, "available");

        pnlClaimed.setBackground(new java.awt.Color(238, 242, 234));
        pnlClaimed.setLayout(new java.awt.BorderLayout());

        lblDispatch.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblDispatch.setForeground(new java.awt.Color(31, 64, 50));
        lblDispatch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDispatch.setLabelFor(cmbDispatch);
        lblDispatch.setText("Dispatch office");

        cmbDispatch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbDispatch.setForeground(new java.awt.Color(11, 33, 24));
        cmbDispatch.setPreferredSize(new java.awt.Dimension(260, 30));
        cmbDispatch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDispatchActionPerformed(evt);
            }
        });

        btnRequestPickup.setBackground(new java.awt.Color(40, 84, 71));
        btnRequestPickup.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnRequestPickup.setForeground(new java.awt.Color(255, 255, 255));
        btnRequestPickup.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRequestPickup.setContentAreaFilled(true);
        btnRequestPickup.setOpaque(true);
        btnRequestPickup.setText("Request pickup");
        btnRequestPickup.setPreferredSize(new java.awt.Dimension(130, 30));
        btnRequestPickup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestPickupActionPerformed(evt);
            }
        });

        btnClaimedDetails.setBackground(new java.awt.Color(224, 231, 223));
        btnClaimedDetails.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnClaimedDetails.setForeground(new java.awt.Color(102, 115, 107));
        btnClaimedDetails.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnClaimedDetails.setContentAreaFilled(true);
        btnClaimedDetails.setOpaque(true);
        btnClaimedDetails.setText("View details");
        btnClaimedDetails.setEnabled(false);
        btnClaimedDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimedDetailsActionPerformed(evt);
            }
        });

        lblClaimedShowing.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblClaimedShowing.setForeground(new java.awt.Color(31, 64, 50));
        lblClaimedShowing.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblClaimedShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlPickupActionsLayout = new javax.swing.GroupLayout(pnlPickupActions);
        pnlPickupActions.setBackground(new java.awt.Color(238, 242, 234));
        pnlPickupActions.setLayout(pnlPickupActionsLayout);
        pnlPickupActionsLayout.setHorizontalGroup(
            pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblClaimedShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                .addGroup(pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                        .addComponent(lblDispatch, 104, 104, 104)
                        .addGap(8, 8, 8)
                        .addComponent(cmbDispatch, 296, 336, 336))
                    .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                        .addComponent(btnRequestPickup, 146, 146, 146)
                        .addGap(8, 8, 8)
                        .addComponent(btnClaimedDetails, 124, 124, 124)))
                .addGap(0, 387, Short.MAX_VALUE))
        );
        pnlPickupActionsLayout.setVerticalGroup(
            pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDispatch, 30, 30, 30)
                    .addComponent(cmbDispatch, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRequestPickup, 30, 30, 30)
                    .addComponent(btnClaimedDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addComponent(lblClaimedShowing, 16, 16, 16))
        );

        pnlClaimed.add(pnlPickupActions, java.awt.BorderLayout.PAGE_END);

        tblClaimed.setBackground(new java.awt.Color(255, 255, 255));
        tblClaimed.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblClaimed.setForeground(new java.awt.Color(11, 33, 24));
        tblClaimed.setGridColor(new java.awt.Color(199, 213, 201));
        tblClaimed.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblClaimed.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblClaimed.setShowHorizontalLines(true);
        tblClaimed.setShowVerticalLines(true);
        tblClaimed.setAutoCreateRowSorter(true);
        tblClaimed.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Listing ID", "Food", "Donor", "Pounds", "Preparation", "Trip status", "Expires"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClaimed.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblClaimed.setFillsViewportHeight(true);
        tblClaimed.setRowHeight(28);
        scrClaimed.setBackground(new java.awt.Color(255, 255, 255));
        scrClaimed.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrClaimed.setViewportView(tblClaimed);
        scrClaimed.getViewport().setBackground(scrClaimed.getBackground());

        pnlClaimed.add(scrClaimed, java.awt.BorderLayout.CENTER);

        pnlClaimedFilters.setBackground(new java.awt.Color(238, 242, 234));
        pnlClaimedFilters.setLayout(new java.awt.BorderLayout());

        scrClaimedFilterLayout.setBackground(new java.awt.Color(238, 242, 234));
        scrClaimedFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrClaimedFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlClaimedFilterGrid.setBackground(new java.awt.Color(238, 242, 234));
        pnlClaimedFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtClaimedSearch.setBackground(new java.awt.Color(255, 255, 255));
        txtClaimedSearch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtClaimedSearch.setForeground(new java.awt.Color(11, 33, 24));
        txtClaimedSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtClaimedSearch.setToolTipText("Search by food name, listing ID, or donor.");
        txtClaimedSearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtClaimedSearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlClaimedFilterGrid.add(txtClaimedSearch, gridBagConstraints);

        lblClaimedSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblClaimedSearch.setForeground(new java.awt.Color(31, 64, 50));
        lblClaimedSearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblClaimedSearch.setLabelFor(txtClaimedSearch);
        lblClaimedSearch.setText("Search:");
        lblClaimedSearch.setMinimumSize(new java.awt.Dimension(95, 30));
        lblClaimedSearch.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlClaimedFilterGrid.add(lblClaimedSearch, gridBagConstraints);

        btnClaimedSearch.setBackground(new java.awt.Color(40, 84, 71));
        btnClaimedSearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnClaimedSearch.setForeground(new java.awt.Color(255, 255, 255));
        btnClaimedSearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnClaimedSearch.setContentAreaFilled(true);
        btnClaimedSearch.setOpaque(true);
        btnClaimedSearch.setText("Search");
        btnClaimedSearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnClaimedSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnClaimedSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimedSearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 8, 0);
        pnlClaimedFilterGrid.add(btnClaimedSearch, gridBagConstraints);

        btnClaimedClear.setBackground(new java.awt.Color(111, 148, 127));
        btnClaimedClear.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnClaimedClear.setForeground(new java.awt.Color(11, 33, 24));
        btnClaimedClear.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnClaimedClear.setContentAreaFilled(true);
        btnClaimedClear.setOpaque(true);
        btnClaimedClear.setText("Clear");
        btnClaimedClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnClaimedClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnClaimedClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimedClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlClaimedFilterGrid.add(btnClaimedClear, gridBagConstraints);

        lblClaimedPreparation.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblClaimedPreparation.setForeground(new java.awt.Color(31, 64, 50));
        lblClaimedPreparation.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblClaimedPreparation.setLabelFor(cmbClaimedPreparation);
        lblClaimedPreparation.setText("Preparation:");
        lblClaimedPreparation.setMinimumSize(new java.awt.Dimension(95, 30));
        lblClaimedPreparation.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlClaimedFilterGrid.add(lblClaimedPreparation, gridBagConstraints);

        cmbClaimedPreparation.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbClaimedPreparation.setForeground(new java.awt.Color(11, 33, 24));
        cmbClaimedPreparation.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Claimed", "Ready for pickup" }));
        cmbClaimedPreparation.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbClaimedPreparation.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlClaimedFilterGrid.add(cmbClaimedPreparation, gridBagConstraints);

        lblClaimedTripStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblClaimedTripStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblClaimedTripStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblClaimedTripStatus.setLabelFor(cmbClaimedTripStatus);
        lblClaimedTripStatus.setText("Trip status:");
        lblClaimedTripStatus.setMinimumSize(new java.awt.Dimension(95, 30));
        lblClaimedTripStatus.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlClaimedFilterGrid.add(lblClaimedTripStatus, gridBagConstraints);

        cmbClaimedTripStatus.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbClaimedTripStatus.setForeground(new java.awt.Color(11, 33, 24));
        cmbClaimedTripStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Not requested", "Requested", "Assigned", "Picked Up", "Delivered", "Failed" }));
        cmbClaimedTripStatus.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbClaimedTripStatus.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 18, 0);
        pnlClaimedFilterGrid.add(cmbClaimedTripStatus, gridBagConstraints);

        lblClaimedSort.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblClaimedSort.setForeground(new java.awt.Color(31, 64, 50));
        lblClaimedSort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblClaimedSort.setLabelFor(cmbClaimedSort);
        lblClaimedSort.setText("Sort by:");
        lblClaimedSort.setMinimumSize(new java.awt.Dimension(95, 30));
        lblClaimedSort.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlClaimedFilterGrid.add(lblClaimedSort, gridBagConstraints);

        cmbClaimedSort.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbClaimedSort.setForeground(new java.awt.Color(11, 33, 24));
        cmbClaimedSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest claimed first", "Oldest claimed first" }));
        cmbClaimedSort.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbClaimedSort.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlClaimedFilterGrid.add(cmbClaimedSort, gridBagConstraints);

        scrClaimedFilterLayout.setViewportView(pnlClaimedFilterGrid);
        scrClaimedFilterLayout.getViewport().setBackground(scrClaimedFilterLayout.getBackground());

        pnlClaimedFilters.add(scrClaimedFilterLayout, java.awt.BorderLayout.CENTER);

        pnlClaimed.add(pnlClaimedFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlClaimed, "claimed");

        pnlHistory.setBackground(new java.awt.Color(238, 242, 234));
        pnlHistory.setLayout(new java.awt.BorderLayout());

        tblHistory.setBackground(new java.awt.Color(255, 255, 255));
        tblHistory.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        tblHistory.setForeground(new java.awt.Color(11, 33, 24));
        tblHistory.setGridColor(new java.awt.Color(199, 213, 201));
        tblHistory.setSelectionBackground(new java.awt.Color(221, 231, 221));
        tblHistory.setSelectionForeground(new java.awt.Color(11, 33, 24));
        tblHistory.setShowHorizontalLines(true);
        tblHistory.setShowVerticalLines(true);
        tblHistory.setAutoCreateRowSorter(true);
        tblHistory.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Request ID", "Listing ID", "Food", "Dispatch office", "Driver", "Trip status", "Receipt confirmed", "Updated", "Failure reason"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHistory.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_ALL_COLUMNS);
        tblHistory.setFillsViewportHeight(true);
        tblHistory.setRowHeight(28);
        scrHistory.setBackground(new java.awt.Color(255, 255, 255));
        scrHistory.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrHistory.setViewportView(tblHistory);
        scrHistory.getViewport().setBackground(scrHistory.getBackground());
        if (tblHistory.getColumnModel().getColumnCount() > 0) {
            tblHistory.getColumnModel().getColumn(3).setPreferredWidth(90);
            tblHistory.getColumnModel().getColumn(6).setPreferredWidth(110);
            tblHistory.getColumnModel().getColumn(8).setPreferredWidth(90);
        }

        pnlHistory.add(scrHistory, java.awt.BorderLayout.CENTER);

        pnlHistoryFilters.setBackground(new java.awt.Color(238, 242, 234));
        pnlHistoryFilters.setLayout(new java.awt.BorderLayout());

        scrHistoryFilterLayout.setBackground(new java.awt.Color(238, 242, 234));
        scrHistoryFilterLayout.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrHistoryFilterLayout.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        pnlHistoryFilterGrid.setBackground(new java.awt.Color(238, 242, 234));
        pnlHistoryFilterGrid.setLayout(new java.awt.GridBagLayout());

        txtHistorySearch.setBackground(new java.awt.Color(255, 255, 255));
        txtHistorySearch.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        txtHistorySearch.setForeground(new java.awt.Color(11, 33, 24));
        txtHistorySearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtHistorySearch.setToolTipText("Search by food name, request ID, listing ID, driver, or dispatch office.");
        txtHistorySearch.setMinimumSize(new java.awt.Dimension(280, 30));
        txtHistorySearch.setPreferredSize(new java.awt.Dimension(280, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlHistoryFilterGrid.add(txtHistorySearch, gridBagConstraints);

        lblHistorySearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblHistorySearch.setForeground(new java.awt.Color(31, 64, 50));
        lblHistorySearch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHistorySearch.setLabelFor(txtHistorySearch);
        lblHistorySearch.setText("Search:");
        lblHistorySearch.setMinimumSize(new java.awt.Dimension(95, 30));
        lblHistorySearch.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlHistoryFilterGrid.add(lblHistorySearch, gridBagConstraints);

        btnHistorySearch.setBackground(new java.awt.Color(40, 84, 71));
        btnHistorySearch.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnHistorySearch.setForeground(new java.awt.Color(255, 255, 255));
        btnHistorySearch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnHistorySearch.setContentAreaFilled(true);
        btnHistorySearch.setOpaque(true);
        btnHistorySearch.setText("Search");
        btnHistorySearch.setMinimumSize(new java.awt.Dimension(85, 30));
        btnHistorySearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnHistorySearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistorySearchActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 2, 8, 0);
        pnlHistoryFilterGrid.add(btnHistorySearch, gridBagConstraints);

        btnHistoryClear.setBackground(new java.awt.Color(111, 148, 127));
        btnHistoryClear.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnHistoryClear.setForeground(new java.awt.Color(11, 33, 24));
        btnHistoryClear.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnHistoryClear.setContentAreaFilled(true);
        btnHistoryClear.setOpaque(true);
        btnHistoryClear.setText("Clear");
        btnHistoryClear.setMinimumSize(new java.awt.Dimension(85, 30));
        btnHistoryClear.setPreferredSize(new java.awt.Dimension(85, 30));
        btnHistoryClear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistoryClearActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 8, 8, 0);
        pnlHistoryFilterGrid.add(btnHistoryClear, gridBagConstraints);

        lblHistoryTripStatus.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblHistoryTripStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblHistoryTripStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHistoryTripStatus.setLabelFor(cmbHistoryTripStatus);
        lblHistoryTripStatus.setText("Trip status:");
        lblHistoryTripStatus.setMinimumSize(new java.awt.Dimension(95, 30));
        lblHistoryTripStatus.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlHistoryFilterGrid.add(lblHistoryTripStatus, gridBagConstraints);

        cmbHistoryTripStatus.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbHistoryTripStatus.setForeground(new java.awt.Color(11, 33, 24));
        cmbHistoryTripStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Requested", "Assigned", "Picked Up", "Delivered", "Failed" }));
        cmbHistoryTripStatus.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbHistoryTripStatus.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlHistoryFilterGrid.add(cmbHistoryTripStatus, gridBagConstraints);

        lblHistoryReceipt.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblHistoryReceipt.setForeground(new java.awt.Color(31, 64, 50));
        lblHistoryReceipt.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHistoryReceipt.setLabelFor(cmbHistoryReceipt);
        lblHistoryReceipt.setText("Received:");
        lblHistoryReceipt.setMinimumSize(new java.awt.Dimension(95, 30));
        lblHistoryReceipt.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 18, 0);
        pnlHistoryFilterGrid.add(lblHistoryReceipt, gridBagConstraints);

        cmbHistoryReceipt.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbHistoryReceipt.setForeground(new java.awt.Color(11, 33, 24));
        cmbHistoryReceipt.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Yes", "No" }));
        cmbHistoryReceipt.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbHistoryReceipt.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 18, 0);
        pnlHistoryFilterGrid.add(cmbHistoryReceipt, gridBagConstraints);

        lblHistorySort.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        lblHistorySort.setForeground(new java.awt.Color(31, 64, 50));
        lblHistorySort.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHistorySort.setLabelFor(cmbHistorySort);
        lblHistorySort.setText("Sort by:");
        lblHistorySort.setMinimumSize(new java.awt.Dimension(95, 30));
        lblHistorySort.setPreferredSize(new java.awt.Dimension(95, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlHistoryFilterGrid.add(lblHistorySort, gridBagConstraints);

        cmbHistorySort.setFont(new java.awt.Font("Helvetica Neue", 0, 13)); // NOI18N
        cmbHistorySort.setForeground(new java.awt.Color(11, 33, 24));
        cmbHistorySort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first" }));
        cmbHistorySort.setMinimumSize(new java.awt.Dimension(291, 30));
        cmbHistorySort.setPreferredSize(new java.awt.Dimension(291, 30));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.insets = new java.awt.Insets(0, 3, 8, 0);
        pnlHistoryFilterGrid.add(cmbHistorySort, gridBagConstraints);

        scrHistoryFilterLayout.setViewportView(pnlHistoryFilterGrid);
        scrHistoryFilterLayout.getViewport().setBackground(scrHistoryFilterLayout.getBackground());

        pnlHistoryFilters.add(scrHistoryFilterLayout, java.awt.BorderLayout.CENTER);

        pnlHistory.add(pnlHistoryFilters, java.awt.BorderLayout.PAGE_START);

        btnHistoryDetails.setBackground(new java.awt.Color(224, 231, 223));
        btnHistoryDetails.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        btnHistoryDetails.setForeground(new java.awt.Color(102, 115, 107));
        btnHistoryDetails.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnHistoryDetails.setContentAreaFilled(true);
        btnHistoryDetails.setOpaque(true);
        btnHistoryDetails.setText("View details");
        btnHistoryDetails.setEnabled(false);
        btnHistoryDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistoryDetailsActionPerformed(evt);
            }
        });

        lblHistoryShowing.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblHistoryShowing.setForeground(new java.awt.Color(31, 64, 50));
        lblHistoryShowing.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblHistoryShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlHistoryActionsLayout = new javax.swing.GroupLayout(pnlHistoryActions);
        pnlHistoryActions.setBackground(new java.awt.Color(238, 242, 234));
        pnlHistoryActions.setLayout(pnlHistoryActionsLayout);
        pnlHistoryActionsLayout.setHorizontalGroup(
            pnlHistoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryActionsLayout.createSequentialGroup()
                .addComponent(btnHistoryDetails, 124, 124, 124)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(lblHistoryShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlHistoryActionsLayout.setVerticalGroup(
            pnlHistoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(btnHistoryDetails, 30, 30, 30)
                .addGap(6, 6, 6)
                .addComponent(lblHistoryShowing, 16, 16, 16))
        );

        pnlHistory.add(pnlHistoryActions, java.awt.BorderLayout.PAGE_END);

        pnlCards.add(pnlHistory, "history");

        add(pnlCards, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void btnAvailableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvailableActionPerformed
        // TODO add your handling code here:
        showCard("available");
        
    }//GEN-LAST:event_btnAvailableActionPerformed

    private void btnClaimedActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimedActionPerformed
        // TODO add your handling code here:
       showCard("claimed");
       
    }//GEN-LAST:event_btnClaimedActionPerformed

    private void btnHistoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryActionPerformed
        // TODO add your handling code here:
        showCard("history");
        
    }//GEN-LAST:event_btnHistoryActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        refreshPage();
        
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnClaimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimActionPerformed
        // TODO add your handling code here:
        claimListing(selected(tblAvailable, availableRows));
        
    }//GEN-LAST:event_btnClaimActionPerformed

    private void btnRequestPickupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestPickupActionPerformed
        // TODO add your handling code here:
        requestPickup(selected(tblClaimed, claimedRows), selectedOffice());
        
    }//GEN-LAST:event_btnRequestPickupActionPerformed

    private void cmbDispatchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDispatchActionPerformed
        // TODO add your handling code here:
        updateButtons();
        
    }//GEN-LAST:event_cmbDispatchActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        if (details == null)
            refreshPage();
        else
            backToList();
        
    }//GEN-LAST:event_formComponentShown

    private void btnAvailableSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvailableSearchActionPerformed
        // TODO add your handling code here:
        search("available");
        
    }//GEN-LAST:event_btnAvailableSearchActionPerformed

    private void btnClaimedSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimedSearchActionPerformed
        // TODO add your handling code here:
        search("claimed");
        
    }//GEN-LAST:event_btnClaimedSearchActionPerformed

    private void btnHistorySearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistorySearchActionPerformed
        // TODO add your handling code here:
        search("history");
        
    }//GEN-LAST:event_btnHistorySearchActionPerformed

    private void btnAvailableClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvailableClearActionPerformed
        // TODO add your handling code here:
        clearSearch("available");
        
    }//GEN-LAST:event_btnAvailableClearActionPerformed

    private void btnClaimedClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimedClearActionPerformed
        // TODO add your handling code here:
        clearSearch("claimed");
        
    }//GEN-LAST:event_btnClaimedClearActionPerformed

    private void btnHistoryClearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryClearActionPerformed
        // TODO add your handling code here:
        clearSearch("history");
        
    }//GEN-LAST:event_btnHistoryClearActionPerformed

    private void btnAvailableDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvailableDetailsActionPerformed
        // TODO add your handling code here:
        openListingDetails("available");
        
    }//GEN-LAST:event_btnAvailableDetailsActionPerformed

    private void btnClaimedDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimedDetailsActionPerformed
        // TODO add your handling code here:
        openListingDetails("claimed");
        
    }//GEN-LAST:event_btnClaimedDetailsActionPerformed

    private void btnHistoryDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistoryDetailsActionPerformed
        // TODO add your handling code here:
        openPickupDetails();
        
    }//GEN-LAST:event_btnHistoryDetailsActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAvailable;
    private javax.swing.JButton btnAvailableClear;
    private javax.swing.JButton btnAvailableDetails;
    private javax.swing.JButton btnAvailableSearch;
    private javax.swing.JButton btnClaim;
    private javax.swing.JButton btnClaimed;
    private javax.swing.JButton btnClaimedClear;
    private javax.swing.JButton btnClaimedDetails;
    private javax.swing.JButton btnClaimedSearch;
    private javax.swing.JButton btnHistory;
    private javax.swing.JButton btnHistoryClear;
    private javax.swing.JButton btnHistoryDetails;
    private javax.swing.JButton btnHistorySearch;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequestPickup;
    private javax.swing.JComboBox<String> cmbAvailableCategory;
    private javax.swing.JComboBox<String> cmbAvailableSort;
    private javax.swing.JComboBox<String> cmbClaimedPreparation;
    private javax.swing.JComboBox<String> cmbClaimedSort;
    private javax.swing.JComboBox<String> cmbClaimedTripStatus;
    private javax.swing.JComboBox<String> cmbDispatch;
    private javax.swing.JComboBox<String> cmbHistoryReceipt;
    private javax.swing.JComboBox<String> cmbHistorySort;
    private javax.swing.JComboBox<String> cmbHistoryTripStatus;
    private javax.swing.JLabel lblAvailableCategory;
    private javax.swing.JLabel lblAvailableSearch;
    private javax.swing.JLabel lblAvailableShowing;
    private javax.swing.JLabel lblAvailableSort;
    private javax.swing.JLabel lblClaimedPreparation;
    private javax.swing.JLabel lblClaimedSearch;
    private javax.swing.JLabel lblClaimedShowing;
    private javax.swing.JLabel lblClaimedSort;
    private javax.swing.JLabel lblClaimedTripStatus;
    private javax.swing.JLabel lblDispatch;
    private javax.swing.JLabel lblHistoryReceipt;
    private javax.swing.JLabel lblHistorySearch;
    private javax.swing.JLabel lblHistoryShowing;
    private javax.swing.JLabel lblHistorySort;
    private javax.swing.JLabel lblHistoryTripStatus;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlAvailable;
    private javax.swing.JPanel pnlAvailableFilters;
    private javax.swing.JPanel pnlAvailableOptions;
    private javax.swing.JPanel pnlAvailableSearch;
    private javax.swing.JPanel pnlCards;
    private javax.swing.JPanel pnlClaimActions;
    private javax.swing.JPanel pnlClaimed;
    private javax.swing.JPanel pnlClaimedFilters;
    private javax.swing.JPanel pnlHistory;
    private javax.swing.JPanel pnlHistoryActions;
    private javax.swing.JPanel pnlHistoryFilters;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlPickupActions;
    private javax.swing.JScrollPane scrAvailable;
    private javax.swing.JScrollPane scrClaimed;
    private javax.swing.JScrollPane scrHistory;
    private javax.swing.JTable tblAvailable;
    private javax.swing.JTable tblClaimed;
    private javax.swing.JTable tblHistory;
    private javax.swing.JTextField txtAvailableSearch;
    private javax.swing.JTextField txtClaimedSearch;
    private javax.swing.JTextField txtHistorySearch;
    // End of variables declaration//GEN-END:variables

}
