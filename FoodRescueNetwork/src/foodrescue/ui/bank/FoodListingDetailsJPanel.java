package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.ClaimRequest;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.service.SafetyService;
import foodrescue.util.BostonTime;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JButton;
import java.awt.Color;
import foodrescue.ui.MapLinks;
import foodrescue.ui.ItemTrackerDialog;

public final class FoodListingDetailsJPanel extends javax.swing.JPanel {

    private EcoSystem system;
    private FoodListing listing;
    private List<Organization> offices = List.of();
    private Runnable back;
    private Consumer<FoodListing> claim;
    private BiConsumer<FoodListing, Organization> pickup;

    // [Junyao] This builds the form before we have a food listing to show.
    public FoodListingDetailsJPanel() {
        initComponents();
        styleAvailability(true, btnClaim, btnRequestPickup);
        styleAvailability(false, btnBack);
        styleAvailability(false, btnViewMap);
        styleAvailability(false, btnTrackItem);
    }

    public FoodListingDetailsJPanel(EcoSystem system, UserAccount account, FoodListing listing,
            Organization preferredOffice, Runnable onBack, Consumer<FoodListing> onClaim,
            BiConsumer<FoodListing, Organization> onPickup) {
        this();
        this.system = system;
        FoodBankService bank = new FoodBankService(system);

        // [Junyao] Open the listing only if this food bank can still see it.
        boolean available = listing != null && bank.getAvailableListings(account).contains(listing);
        boolean claimed = listing != null && bank.getClaimedListings(account).contains(listing);
        if (!available && !claimed) {
            throw new IllegalStateException("This listing is no longer available to your food bank.");
        }
        this.listing = listing;
        back = onBack;
        claim = onClaim;
        pickup = onPickup;

        Network network = account.getEnterprise().getNetwork();
        SafetyService safety = new SafetyService(system);
        List<PickupRequest> trips = bank.getPickupRequests(account).stream()
                .filter(trip -> trip.getListing() == listing).toList();

        // [Junyao] A failed pickup can have a retry, so show the latest trip here.
        PickupRequest latest = trips.stream().max(Comparator.comparing(PickupRequest::getCreatedAt))
                .orElse(null);

        boolean blocked = listing.isBlocked() || safety.isCategoryProhibited(network, listing.getCategory());
        showListing(listing, latest, blocked);

        // [Junyao] Keep the dispatch office the coordinator picked on the list.
        offices = bank.getDispatchOrganizations(account);
        for (Organization office : offices) {
            cmbDispatch.addItem(office.getName() + " (" + office.getEnterprise().getName() + ")");
        }
        int preferredIndex = offices.indexOf(preferredOffice);
        if (preferredIndex >= 0) {
            cmbDispatch.setSelectedIndex(preferredIndex);
        }

        // [Junyao] Allow a pickup if this food is usable and any earlier trips failed.
        boolean canRequest = claimed && !offices.isEmpty() && safety.isUsable(network, listing, Instant.now())
                && trips.stream().allMatch(trip -> trip.getStatus() == RequestStatus.FAILED);

        btnBack.setEnabled(true);
        btnClaim.setEnabled(available);
        cmbDispatch.setEnabled(canRequest);
        btnRequestPickup.setEnabled(canRequest);
    }

    private void showListing(FoodListing item, PickupRequest latest, boolean blocked) {
        lblRole.setText("Food Bank Coordinator");
        lblRecordHeading.setText(item.getName() + " (" + item.getId() + ")");
        txtFood.setText(item.getName());
        txtListingId.setText(item.getId());
        txtCategory.setText(item.getCategory());
        txtQuantity.setText(item.getQuantityLbs().stripTrailingZeros().toPlainString());
        txtDonor.setText(item.getDonor().getName());
        txtSafety.setText(blocked ? "Blocked" : "Clear");
        txtPreparation.setText(switch (item.getStatus()) {
            case AVAILABLE ->
                "Available";
            case CLAIMED ->
                "Claimed";
            case READY_FOR_PICKUP ->
                "Ready for pickup";
            case WITHDRAWN ->
                "Withdrawn";
        });
        txtTripStatus.setText(latest == null ? "Not requested" : latest.getStatus().toString());
        txtCreated.setText(date(item.getCreatedAt()));
        txtExpires.setText(date(item.getExpiresAt()));
        txtPickupAddress.setText(item.getDonor().getAddress());
        txtPickupAddress.setCaretPosition(0);

        // [Junyao] If someone claimed the food, show who claimed it and when.
        ClaimRequest request = item.getClaim();
        String information = request == null ? "Not claimed" : String.join("\n",
                "Claim " + request.getId() + " (" + request.getStatus() + ")",
                "Food bank: " + request.getFoodBank().getName(),
                "Claimed by: " + request.getSenderUsername(),
                "Claimed on: " + date(request.getCreatedAt()));
        txtClaimInformation.setText(information);
        txtClaimInformation.setCaretPosition(0);
    }

    private static String date(Instant time) {
        return time == null ? "Not recorded" : BostonTime.formatQueueTime(time);
    }

    private void goBack() {
        if (back != null) {
            back.run();
        }
    }

    private void claimListing() {
        if (btnClaim.isEnabled()) {
            claim.accept(listing);
        }
    }

    private void requestPickup() {
        int index = cmbDispatch.getSelectedIndex();
        if (btnRequestPickup.isEnabled() && index >= 0 && index < offices.size()) {
            pickup.accept(listing, offices.get(index));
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

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        btnBack = new javax.swing.JButton();
        btnViewMap = new javax.swing.JButton();
        btnTrackItem = new javax.swing.JButton();
        lblTitle = new javax.swing.JLabel();
        lblRole = new javax.swing.JLabel();
        scrRecord = new javax.swing.JScrollPane();
        pnlRecord = new javax.swing.JPanel();
        lblRecordHeading = new javax.swing.JLabel();
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblListingId = new javax.swing.JLabel();
        txtListingId = new javax.swing.JTextField();
        lblCategory = new javax.swing.JLabel();
        txtCategory = new javax.swing.JTextField();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblDonor = new javax.swing.JLabel();
        txtDonor = new javax.swing.JTextField();
        lblSafety = new javax.swing.JLabel();
        txtSafety = new javax.swing.JTextField();
        lblPreparation = new javax.swing.JLabel();
        txtPreparation = new javax.swing.JTextField();
        lblTripStatus = new javax.swing.JLabel();
        txtTripStatus = new javax.swing.JTextField();
        lblCreated = new javax.swing.JLabel();
        txtCreated = new javax.swing.JTextField();
        lblExpires = new javax.swing.JLabel();
        txtExpires = new javax.swing.JTextField();
        lblPickupAddress = new javax.swing.JLabel();
        scrPickupAddress = new javax.swing.JScrollPane();
        txtPickupAddress = new javax.swing.JTextArea();
        lblClaimInformation = new javax.swing.JLabel();
        scrClaimInformation = new javax.swing.JScrollPane();
        txtClaimInformation = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        sepActions = new javax.swing.JSeparator();
        pnlActions = new javax.swing.JPanel();
        pnlCoordinatorActions = new javax.swing.JPanel();
        lblDispatch = new javax.swing.JLabel();
        cmbDispatch = new javax.swing.JComboBox<>();
        btnClaim = new javax.swing.JButton();
        btnRequestPickup = new javax.swing.JButton();

        setBackground(new java.awt.Color(238, 242, 234));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(238, 242, 234));

        btnBack.setBackground(new java.awt.Color(224, 231, 223));
        btnBack.setFont(btnBack.getFont().deriveFont((btnBack.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnBack.setForeground(new java.awt.Color(102, 115, 107));
        btnBack.setText("Back");
        btnBack.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnBack.setEnabled(false);
        btnBack.setOpaque(true);
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        btnViewMap.setBackground(new java.awt.Color(224, 231, 223));
        btnViewMap.setFont(btnViewMap.getFont().deriveFont((btnViewMap.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnViewMap.setForeground(new java.awt.Color(102, 115, 107));
        btnViewMap.setText("View on map");
        btnViewMap.setToolTipText("Open the pickup address in Google Maps");
        btnViewMap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnViewMap.setEnabled(true);
        btnViewMap.setOpaque(true);
        btnViewMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewMapActionPerformed(evt);
            }
        });

        btnTrackItem.setBackground(new java.awt.Color(224, 231, 223));
        btnTrackItem.setFont(btnTrackItem.getFont().deriveFont((btnTrackItem.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnTrackItem.setForeground(new java.awt.Color(102, 115, 107));
        btnTrackItem.setText("Track item");
        btnTrackItem.setToolTipText("Follow this food from donor to food bank on a live map");
        btnTrackItem.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnTrackItem.setEnabled(true);
        btnTrackItem.setOpaque(true);
        btnTrackItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTrackItemActionPerformed(evt);
            }
        });

        lblTitle.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblTitle.setForeground(new java.awt.Color(31, 64, 50));
        lblTitle.setText("Food Listing Details");

        lblRole.setFont(lblRole.getFont().deriveFont((lblRole.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        lblRole.setForeground(new java.awt.Color(104, 122, 112));

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addComponent(btnBack)
                .addGap(12, 12, 12)
                .addComponent(lblTitle)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnViewMap)
                .addGap(8, 8, 8)
                .addComponent(btnTrackItem)
                .addGap(12, 12, 12)
                .addComponent(lblRole))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnBack, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTitle)
                    .addComponent(btnViewMap, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTrackItem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblRole))
                .addGap(13, 13, 13))
        );

        add(pnlHeader, java.awt.BorderLayout.NORTH);

        scrRecord.setBackground(new java.awt.Color(238, 242, 234));
        scrRecord.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrRecord.getViewport().setBackground(scrRecord.getBackground());

        pnlRecord.setBackground(new java.awt.Color(238, 242, 234));

        lblRecordHeading.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblRecordHeading.setForeground(new java.awt.Color(31, 64, 50));

        lblFood.setFont(lblFood.getFont().deriveFont((lblFood.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblFood.setForeground(new java.awt.Color(31, 64, 50));
        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setEditable(false);
        txtFood.setBackground(new java.awt.Color(244, 247, 242));
        txtFood.setFont(txtFood.getFont().deriveFont((txtFood.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtFood.setForeground(new java.awt.Color(11, 33, 24));
        txtFood.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblListingId.setFont(lblListingId.getFont().deriveFont((lblListingId.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblListingId.setForeground(new java.awt.Color(31, 64, 50));
        lblListingId.setLabelFor(txtListingId);
        lblListingId.setText("Listing ID");

        txtListingId.setEditable(false);
        txtListingId.setBackground(new java.awt.Color(244, 247, 242));
        txtListingId.setFont(txtListingId.getFont().deriveFont((txtListingId.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtListingId.setForeground(new java.awt.Color(11, 33, 24));
        txtListingId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblCategory.setFont(lblCategory.getFont().deriveFont((lblCategory.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblCategory.setForeground(new java.awt.Color(31, 64, 50));
        lblCategory.setLabelFor(txtCategory);
        lblCategory.setText("Category");

        txtCategory.setEditable(false);
        txtCategory.setBackground(new java.awt.Color(244, 247, 242));
        txtCategory.setFont(txtCategory.getFont().deriveFont((txtCategory.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtCategory.setForeground(new java.awt.Color(11, 33, 24));
        txtCategory.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblQuantity.setFont(lblQuantity.getFont().deriveFont((lblQuantity.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblQuantity.setForeground(new java.awt.Color(31, 64, 50));
        lblQuantity.setLabelFor(txtQuantity);
        lblQuantity.setText("Quantity (lb)");

        txtQuantity.setEditable(false);
        txtQuantity.setBackground(new java.awt.Color(244, 247, 242));
        txtQuantity.setFont(txtQuantity.getFont().deriveFont((txtQuantity.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtQuantity.setForeground(new java.awt.Color(11, 33, 24));
        txtQuantity.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblDonor.setFont(lblDonor.getFont().deriveFont((lblDonor.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblDonor.setForeground(new java.awt.Color(31, 64, 50));
        lblDonor.setLabelFor(txtDonor);
        lblDonor.setText("Donor");

        txtDonor.setEditable(false);
        txtDonor.setBackground(new java.awt.Color(244, 247, 242));
        txtDonor.setFont(txtDonor.getFont().deriveFont((txtDonor.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtDonor.setForeground(new java.awt.Color(11, 33, 24));
        txtDonor.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblSafety.setFont(lblSafety.getFont().deriveFont((lblSafety.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblSafety.setForeground(new java.awt.Color(31, 64, 50));
        lblSafety.setLabelFor(txtSafety);
        lblSafety.setText("Safety");

        txtSafety.setEditable(false);
        txtSafety.setBackground(new java.awt.Color(244, 247, 242));
        txtSafety.setFont(txtSafety.getFont().deriveFont((txtSafety.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtSafety.setForeground(new java.awt.Color(11, 33, 24));
        txtSafety.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblPreparation.setFont(lblPreparation.getFont().deriveFont((lblPreparation.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblPreparation.setForeground(new java.awt.Color(31, 64, 50));
        lblPreparation.setLabelFor(txtPreparation);
        lblPreparation.setText("Preparation");

        txtPreparation.setEditable(false);
        txtPreparation.setBackground(new java.awt.Color(244, 247, 242));
        txtPreparation.setFont(txtPreparation.getFont().deriveFont((txtPreparation.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtPreparation.setForeground(new java.awt.Color(11, 33, 24));
        txtPreparation.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblTripStatus.setFont(lblTripStatus.getFont().deriveFont((lblTripStatus.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblTripStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblTripStatus.setLabelFor(txtTripStatus);
        lblTripStatus.setText("Trip status");

        txtTripStatus.setEditable(false);
        txtTripStatus.setBackground(new java.awt.Color(244, 247, 242));
        txtTripStatus.setFont(txtTripStatus.getFont().deriveFont((txtTripStatus.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtTripStatus.setForeground(new java.awt.Color(11, 33, 24));
        txtTripStatus.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblCreated.setFont(lblCreated.getFont().deriveFont((lblCreated.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblCreated.setForeground(new java.awt.Color(31, 64, 50));
        lblCreated.setLabelFor(txtCreated);
        lblCreated.setText("Created date");

        txtCreated.setEditable(false);
        txtCreated.setBackground(new java.awt.Color(244, 247, 242));
        txtCreated.setFont(txtCreated.getFont().deriveFont((txtCreated.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtCreated.setForeground(new java.awt.Color(11, 33, 24));
        txtCreated.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblExpires.setFont(lblExpires.getFont().deriveFont((lblExpires.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblExpires.setForeground(new java.awt.Color(31, 64, 50));
        lblExpires.setLabelFor(txtExpires);
        lblExpires.setText("Expires");

        txtExpires.setEditable(false);
        txtExpires.setBackground(new java.awt.Color(244, 247, 242));
        txtExpires.setFont(txtExpires.getFont().deriveFont((txtExpires.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtExpires.setForeground(new java.awt.Color(11, 33, 24));
        txtExpires.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));

        lblPickupAddress.setFont(lblPickupAddress.getFont().deriveFont((lblPickupAddress.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblPickupAddress.setForeground(new java.awt.Color(31, 64, 50));
        lblPickupAddress.setLabelFor(txtPickupAddress);
        lblPickupAddress.setText("Pickup address");

        scrPickupAddress.setBackground(new java.awt.Color(238, 242, 234));
        scrPickupAddress.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrPickupAddress.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrPickupAddress.getViewport().setBackground(scrPickupAddress.getBackground());

        txtPickupAddress.setBackground(new java.awt.Color(244, 247, 242));
        txtPickupAddress.setFont(txtPickupAddress.getFont().deriveFont((txtPickupAddress.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtPickupAddress.setForeground(new java.awt.Color(11, 33, 24));
        txtPickupAddress.setMargin(new java.awt.Insets(2, 4, 2, 4));
        txtPickupAddress.setEditable(false);
        txtPickupAddress.setRows(2);
        txtPickupAddress.setLineWrap(true);
        txtPickupAddress.setWrapStyleWord(true);
        scrPickupAddress.setViewportView(txtPickupAddress);

        lblClaimInformation.setFont(lblClaimInformation.getFont().deriveFont((lblClaimInformation.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblClaimInformation.setForeground(new java.awt.Color(31, 64, 50));
        lblClaimInformation.setLabelFor(txtClaimInformation);
        lblClaimInformation.setText("Claim information");

        scrClaimInformation.setBackground(new java.awt.Color(238, 242, 234));
        scrClaimInformation.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrClaimInformation.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrClaimInformation.getViewport().setBackground(scrClaimInformation.getBackground());

        txtClaimInformation.setBackground(new java.awt.Color(244, 247, 242));
        txtClaimInformation.setFont(txtClaimInformation.getFont().deriveFont((txtClaimInformation.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtClaimInformation.setForeground(new java.awt.Color(11, 33, 24));
        txtClaimInformation.setMargin(new java.awt.Insets(2, 4, 2, 4));
        txtClaimInformation.setEditable(false);
        txtClaimInformation.setRows(2);
        txtClaimInformation.setLineWrap(true);
        txtClaimInformation.setWrapStyleWord(true);
        scrClaimInformation.setViewportView(txtClaimInformation);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFood)
                    .addComponent(lblCategory)
                    .addComponent(lblDonor)
                    .addComponent(lblPreparation)
                    .addComponent(lblCreated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtFood, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCategory, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDonor, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtPreparation, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCreated, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblListingId)
                    .addComponent(lblQuantity)
                    .addComponent(lblSafety)
                    .addComponent(lblTripStatus)
                    .addComponent(lblExpires))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtListingId, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtQuantity, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtSafety, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTripStatus, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtExpires, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
            .addComponent(lblPickupAddress)
            .addComponent(scrPickupAddress, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblClaimInformation)
            .addComponent(scrClaimInformation, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26)
                    .addComponent(lblListingId)
                    .addComponent(txtListingId, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCategory)
                    .addComponent(txtCategory, 26, 26, 26)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDonor)
                    .addComponent(txtDonor, 26, 26, 26)
                    .addComponent(lblSafety)
                    .addComponent(txtSafety, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPreparation)
                    .addComponent(txtPreparation, 26, 26, 26)
                    .addComponent(lblTripStatus)
                    .addComponent(txtTripStatus, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCreated)
                    .addComponent(txtCreated, 26, 26, 26)
                    .addComponent(lblExpires)
                    .addComponent(txtExpires, 26, 26, 26))
                .addGap(10, 10, 10)
                .addComponent(lblPickupAddress)
                .addGap(4, 4, 4)
                .addComponent(scrPickupAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblClaimInformation)
                .addGap(4, 4, 4)
                .addComponent(scrClaimInformation, javax.swing.GroupLayout.DEFAULT_SIZE, 106, Short.MAX_VALUE)
                .addContainerGap())
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(238, 242, 234));

        sepActions.setBackground(new java.awt.Color(238, 242, 234));
        sepActions.setForeground(new java.awt.Color(199, 213, 201));

        pnlActions.setBackground(new java.awt.Color(238, 242, 234));
        pnlActions.setLayout(new java.awt.CardLayout());

        pnlCoordinatorActions.setBackground(new java.awt.Color(238, 242, 234));

        lblDispatch.setFont(lblDispatch.getFont().deriveFont((lblDispatch.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblDispatch.setForeground(new java.awt.Color(31, 64, 50));
        lblDispatch.setLabelFor(cmbDispatch);
        lblDispatch.setText("Dispatch office");

        cmbDispatch.setFont(cmbDispatch.getFont().deriveFont((cmbDispatch.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        cmbDispatch.setForeground(new java.awt.Color(11, 33, 24));

        btnClaim.setBackground(new java.awt.Color(224, 231, 223));
        btnClaim.setFont(btnClaim.getFont().deriveFont((btnClaim.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnClaim.setForeground(new java.awt.Color(102, 115, 107));
        btnClaim.setText("Claim entire listing");
        btnClaim.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnClaim.setEnabled(false);
        btnClaim.setOpaque(true);
        btnClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimActionPerformed(evt);
            }
        });

        btnRequestPickup.setBackground(new java.awt.Color(224, 231, 223));
        btnRequestPickup.setFont(btnRequestPickup.getFont().deriveFont((btnRequestPickup.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnRequestPickup.setForeground(new java.awt.Color(102, 115, 107));
        btnRequestPickup.setText("Request pickup");
        btnRequestPickup.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnRequestPickup.setEnabled(false);
        btnRequestPickup.setOpaque(true);
        btnRequestPickup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestPickupActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlCoordinatorActionsLayout = new javax.swing.GroupLayout(pnlCoordinatorActions);
        pnlCoordinatorActions.setLayout(pnlCoordinatorActionsLayout);
        pnlCoordinatorActionsLayout.setHorizontalGroup(
            pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCoordinatorActionsLayout.createSequentialGroup()
                .addComponent(lblDispatch)
                .addGap(8, 8, 8)
                .addComponent(cmbDispatch, 50, 170, Short.MAX_VALUE))
            .addGroup(pnlCoordinatorActionsLayout.createSequentialGroup()
                .addComponent(btnClaim)
                .addGap(8, 8, 8)
                .addComponent(btnRequestPickup)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlCoordinatorActionsLayout.setVerticalGroup(
            pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCoordinatorActionsLayout.createSequentialGroup()
                .addGroup(pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDispatch)
                    .addComponent(cmbDispatch, 28, 28, 28))
                .addGap(7, 7, 7)
                .addGroup(pnlCoordinatorActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(btnClaim, 30, 30, 30)
                    .addComponent(btnRequestPickup, 30, 30, 30))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlCoordinatorActions, "coordinator");

        javax.swing.GroupLayout pnlFooterLayout = new javax.swing.GroupLayout(pnlFooter);
        pnlFooter.setLayout(pnlFooterLayout);
        pnlFooterLayout.setHorizontalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sepActions, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlActions, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlFooterLayout.setVerticalGroup(
            pnlFooterLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFooterLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(sepActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(pnlActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        add(pnlFooter, java.awt.BorderLayout.SOUTH);
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        goBack();
        
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnClaimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClaimActionPerformed
        // TODO add your handling code here:
        claimListing();
        
    }//GEN-LAST:event_btnClaimActionPerformed

    private void btnRequestPickupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestPickupActionPerformed
        // TODO add your handling code here:
        requestPickup();
        
    }//GEN-LAST:event_btnRequestPickupActionPerformed

    private void btnViewMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewMapActionPerformed
        if (listing == null) {
            return;
        }
        MapLinks.open(this, listing.getDonor().getAddress());
    }//GEN-LAST:event_btnViewMapActionPerformed

    private void btnTrackItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTrackItemActionPerformed
        if (listing == null) {
            return;
        }
        ItemTrackerDialog.open(this, system, listing);
    }//GEN-LAST:event_btnTrackItemActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnClaim;
    private javax.swing.JButton btnRequestPickup;
    private javax.swing.JButton btnTrackItem;
    private javax.swing.JButton btnViewMap;
    private javax.swing.JComboBox<String> cmbDispatch;
    private javax.swing.JLabel lblCategory;
    private javax.swing.JLabel lblClaimInformation;
    private javax.swing.JLabel lblCreated;
    private javax.swing.JLabel lblDispatch;
    private javax.swing.JLabel lblDonor;
    private javax.swing.JLabel lblExpires;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblListingId;
    private javax.swing.JLabel lblPickupAddress;
    private javax.swing.JLabel lblPreparation;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblSafety;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTripStatus;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlCoordinatorActions;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrClaimInformation;
    private javax.swing.JScrollPane scrPickupAddress;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JSeparator sepActions;
    private javax.swing.JTextField txtCategory;
    private javax.swing.JTextArea txtClaimInformation;
    private javax.swing.JTextField txtCreated;
    private javax.swing.JTextField txtDonor;
    private javax.swing.JTextField txtExpires;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextField txtListingId;
    private javax.swing.JTextArea txtPickupAddress;
    private javax.swing.JTextField txtPreparation;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtSafety;
    private javax.swing.JTextField txtTripStatus;
    // End of variables declaration//GEN-END:variables
}
