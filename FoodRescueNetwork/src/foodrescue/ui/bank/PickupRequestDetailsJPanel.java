package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.domain.InventoryBatch;
import foodrescue.model.work.PickupRequest;
import foodrescue.service.FoodBankService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import java.awt.Color;
import foodrescue.ui.MapLinks;
import foodrescue.ui.ItemTrackerDialog;

public final class PickupRequestDetailsJPanel extends javax.swing.JPanel {

    private EcoSystem system;
    private FoodBankService bank;
    private UserAccount account;
    private PickupRequest pickup;
    private Runnable onBack;
    private Consumer<String> onReceipt;

    // [Junyao] Build the form first. The selected pickup gets filled in below.
    public PickupRequestDetailsJPanel() {
        initComponents();
        styleAvailability(true, btnConfirmReceipt);
        styleAvailability(false, btnBack);
        styleAvailability(false, btnViewMap);
        styleAvailability(false, btnTrackItem);
    }

    public PickupRequestDetailsJPanel(EcoSystem system, UserAccount account, PickupRequest pickup,
            Runnable onBack, Consumer<String> onReceipt) {
        this();
        this.system = system;
        this.bank = new FoodBankService(system);
        this.account = Objects.requireNonNull(account);
        this.pickup = Objects.requireNonNull(pickup);
        this.onBack = Objects.requireNonNull(onBack);
        this.onReceipt = onReceipt;

        // [Junyao] Inventory opens this from Deliveries. The coordinator opens it from Pickup history.
        boolean inventory = account.getRole().getType() == RoleType.INVENTORY_STAFF;
        boolean visible = inventory
                ? bank.getReceivablePickups(account).contains(pickup)
                : bank.getPickupRequests(account).contains(pickup);
        if (!visible) {
            throw new IllegalStateException("This pickup is no longer in your list. Refresh and try again.");
        }

        displayPickup();

        // [Junyao] Only Inventory Staff should see the Confirm receipt button.
        ((CardLayout) pnlActions.getLayout()).show(pnlActions, inventory ? "inventory" : "coordinator");
        pnlFooter.setVisible(inventory);
        btnConfirmReceipt.setEnabled(inventory);
        btnBack.setEnabled(true);
    }

    private void displayPickup() {
        FoodListing listing = pickup.getListing();
        lblRole.setText(account.getRole().getName());
        lblRecordHeading.setText(listing.getName() + " (" + pickup.getId() + ")");
        txtPickupId.setText(pickup.getId());
        txtListingId.setText(listing.getId());
        txtFood.setText(listing.getName());
        txtQuantity.setText(listing.getQuantityLbs().stripTrailingZeros().toPlainString());
        txtDonor.setText(listing.getDonor().getName());
        txtDriver.setText(pickup.getAssignedDriver() == null ? "Unassigned"
                : pickup.getAssignedDriver().getAccount().getDisplayName());
        txtDispatch.setText(pickup.getReceiverOrganization().getName());
        txtTripStatus.setText(pickup.getStatus().toString());
        txtReceiptConfirmed.setText(pickup.isReceiptConfirmed() ? "Yes" : "No");
        txtCreated.setText(formatTime(pickup.getCreatedAt()));
        txtUpdated.setText(formatTime(pickup.getUpdatedAt()));
        txtDelivered.setText(formatTime(pickup.getDeliveredAt()));

        // [Junyao] Start long addresses and failure notes at the first line.
        txtPickupAddress.setText(pickup.getPickupAddress());
        txtPickupAddress.setCaretPosition(0);
        String reason = pickup.getFailureReason();
        txtFailureReason.setText(reason == null || reason.isBlank() ? "N/A" : reason);
        txtFailureReason.setCaretPosition(0);
    }

    private static String formatTime(Instant time) {
        return time == null ? "N/A" : BostonTime.formatQueueTime(time);
    }

    private void goBack() {
        if (onBack != null) {
            onBack.run();
        }
    }

    private void confirmReceipt() {
        if (account == null || account.getRole().getType() != RoleType.INVENTORY_STAFF
                || !btnConfirmReceipt.isEnabled()) {
            return;
        }

        // [Junyao] Turn the button off on the first click while the bank records the delivery.
        btnConfirmReceipt.setEnabled(false);
        InventoryBatch batch;
        try {
            batch = bank.confirmReceipt(account, pickup);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Inventory Staff", JOptionPane.ERROR_MESSAGE);
            goBack();
            return;
        }

        // [Junyao] Show the new batch ID so staff can find the food in inventory.
        String record = pickup.getListing().getName() + " (" + batch.getId() + ")";
        String pounds = batch.getReceivedLbs().stripTrailingZeros().toPlainString();
        JOptionPane.showMessageDialog(this,
                record + "\nReceipt confirmed. " + pounds
                + " lb added to inventory.\nOpen Inventory batches to see the new batch.",
                "Inventory Staff", JOptionPane.INFORMATION_MESSAGE);
        goBack();
        if (onReceipt != null) {
            onReceipt.accept(record + ": Receipt confirmed. " + pounds + " lb added.");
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
        lblPickupId = new javax.swing.JLabel();
        txtPickupId = new javax.swing.JTextField();
        lblListingId = new javax.swing.JLabel();
        txtListingId = new javax.swing.JTextField();
        lblFood = new javax.swing.JLabel();
        txtFood = new javax.swing.JTextField();
        lblQuantity = new javax.swing.JLabel();
        txtQuantity = new javax.swing.JTextField();
        lblDonor = new javax.swing.JLabel();
        txtDonor = new javax.swing.JTextField();
        lblDriver = new javax.swing.JLabel();
        txtDriver = new javax.swing.JTextField();
        lblDispatch = new javax.swing.JLabel();
        txtDispatch = new javax.swing.JTextField();
        lblTripStatus = new javax.swing.JLabel();
        txtTripStatus = new javax.swing.JTextField();
        lblReceiptConfirmed = new javax.swing.JLabel();
        txtReceiptConfirmed = new javax.swing.JTextField();
        lblDelivered = new javax.swing.JLabel();
        txtDelivered = new javax.swing.JTextField();
        lblCreated = new javax.swing.JLabel();
        txtCreated = new javax.swing.JTextField();
        lblUpdated = new javax.swing.JLabel();
        txtUpdated = new javax.swing.JTextField();
        lblPickupAddress = new javax.swing.JLabel();
        scrPickupAddress = new javax.swing.JScrollPane();
        txtPickupAddress = new javax.swing.JTextArea();
        lblFailureReason = new javax.swing.JLabel();
        scrFailureReason = new javax.swing.JScrollPane();
        txtFailureReason = new javax.swing.JTextArea();
        pnlFooter = new javax.swing.JPanel();
        sepActions = new javax.swing.JSeparator();
        pnlActions = new javax.swing.JPanel();
        pnlInventoryActions = new javax.swing.JPanel();
        btnConfirmReceipt = new javax.swing.JButton();
        pnlCoordinatorView = new javax.swing.JPanel();

        setBackground(new java.awt.Color(238, 242, 234));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        setLayout(new java.awt.BorderLayout());

        pnlHeader.setBackground(new java.awt.Color(238, 242, 234));

        btnBack.setBackground(new java.awt.Color(224, 231, 223));
        btnBack.setFont(btnBack.getFont().deriveFont((btnBack.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnBack.setForeground(new java.awt.Color(102, 115, 107));
        btnBack.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnBack.setOpaque(true);
        btnBack.setText("Back");
        btnBack.setEnabled(false);
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });

        btnViewMap.setBackground(new java.awt.Color(224, 231, 223));
        btnViewMap.setFont(btnViewMap.getFont().deriveFont((btnViewMap.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnViewMap.setForeground(new java.awt.Color(102, 115, 107));
        btnViewMap.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnViewMap.setOpaque(true);
        btnViewMap.setText("View on map");
        btnViewMap.setToolTipText("Open the pickup address in Google Maps");
        btnViewMap.setEnabled(true);
        btnViewMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewMapActionPerformed(evt);
            }
        });

        btnTrackItem.setBackground(new java.awt.Color(224, 231, 223));
        btnTrackItem.setFont(btnTrackItem.getFont().deriveFont((btnTrackItem.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnTrackItem.setForeground(new java.awt.Color(102, 115, 107));
        btnTrackItem.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnTrackItem.setOpaque(true);
        btnTrackItem.setText("Track item");
        btnTrackItem.setToolTipText("Follow this food from donor to food bank on a live map");
        btnTrackItem.setEnabled(true);
        btnTrackItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTrackItemActionPerformed(evt);
            }
        });

        lblTitle.setForeground(new java.awt.Color(31, 64, 50));
        lblTitle.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        lblTitle.setText("Pickup Request Details");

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

        lblRecordHeading.setForeground(new java.awt.Color(31, 64, 50));
        lblRecordHeading.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N

        lblPickupId.setFont(lblPickupId.getFont().deriveFont((lblPickupId.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblPickupId.setForeground(new java.awt.Color(31, 64, 50));
        lblPickupId.setLabelFor(txtPickupId);
        lblPickupId.setText("Pickup ID");

        txtPickupId.setBackground(new java.awt.Color(244, 247, 242));
        txtPickupId.setFont(txtPickupId.getFont().deriveFont((txtPickupId.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtPickupId.setForeground(new java.awt.Color(11, 33, 24));
        txtPickupId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtPickupId.setEditable(false);

        lblListingId.setFont(lblListingId.getFont().deriveFont((lblListingId.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblListingId.setForeground(new java.awt.Color(31, 64, 50));
        lblListingId.setLabelFor(txtListingId);
        lblListingId.setText("Listing ID");

        txtListingId.setBackground(new java.awt.Color(244, 247, 242));
        txtListingId.setFont(txtListingId.getFont().deriveFont((txtListingId.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtListingId.setForeground(new java.awt.Color(11, 33, 24));
        txtListingId.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtListingId.setEditable(false);

        lblFood.setFont(lblFood.getFont().deriveFont((lblFood.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblFood.setForeground(new java.awt.Color(31, 64, 50));
        lblFood.setLabelFor(txtFood);
        lblFood.setText("Food name");

        txtFood.setBackground(new java.awt.Color(244, 247, 242));
        txtFood.setFont(txtFood.getFont().deriveFont((txtFood.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtFood.setForeground(new java.awt.Color(11, 33, 24));
        txtFood.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtFood.setEditable(false);

        lblQuantity.setFont(lblQuantity.getFont().deriveFont((lblQuantity.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblQuantity.setForeground(new java.awt.Color(31, 64, 50));
        lblQuantity.setLabelFor(txtQuantity);
        lblQuantity.setText("Quantity (lb)");

        txtQuantity.setBackground(new java.awt.Color(244, 247, 242));
        txtQuantity.setFont(txtQuantity.getFont().deriveFont((txtQuantity.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtQuantity.setForeground(new java.awt.Color(11, 33, 24));
        txtQuantity.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtQuantity.setEditable(false);

        lblDonor.setFont(lblDonor.getFont().deriveFont((lblDonor.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblDonor.setForeground(new java.awt.Color(31, 64, 50));
        lblDonor.setLabelFor(txtDonor);
        lblDonor.setText("Donor");

        txtDonor.setBackground(new java.awt.Color(244, 247, 242));
        txtDonor.setFont(txtDonor.getFont().deriveFont((txtDonor.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtDonor.setForeground(new java.awt.Color(11, 33, 24));
        txtDonor.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtDonor.setEditable(false);

        lblDriver.setFont(lblDriver.getFont().deriveFont((lblDriver.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblDriver.setForeground(new java.awt.Color(31, 64, 50));
        lblDriver.setLabelFor(txtDriver);
        lblDriver.setText("Driver");

        txtDriver.setBackground(new java.awt.Color(244, 247, 242));
        txtDriver.setFont(txtDriver.getFont().deriveFont((txtDriver.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtDriver.setForeground(new java.awt.Color(11, 33, 24));
        txtDriver.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtDriver.setEditable(false);

        lblDispatch.setFont(lblDispatch.getFont().deriveFont((lblDispatch.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblDispatch.setForeground(new java.awt.Color(31, 64, 50));
        lblDispatch.setLabelFor(txtDispatch);
        lblDispatch.setText("Dispatch office");

        txtDispatch.setBackground(new java.awt.Color(244, 247, 242));
        txtDispatch.setFont(txtDispatch.getFont().deriveFont((txtDispatch.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtDispatch.setForeground(new java.awt.Color(11, 33, 24));
        txtDispatch.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtDispatch.setEditable(false);

        lblTripStatus.setFont(lblTripStatus.getFont().deriveFont((lblTripStatus.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblTripStatus.setForeground(new java.awt.Color(31, 64, 50));
        lblTripStatus.setLabelFor(txtTripStatus);
        lblTripStatus.setText("Trip status");

        txtTripStatus.setBackground(new java.awt.Color(244, 247, 242));
        txtTripStatus.setFont(txtTripStatus.getFont().deriveFont((txtTripStatus.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtTripStatus.setForeground(new java.awt.Color(11, 33, 24));
        txtTripStatus.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtTripStatus.setEditable(false);

        lblReceiptConfirmed.setFont(lblReceiptConfirmed.getFont().deriveFont((lblReceiptConfirmed.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblReceiptConfirmed.setForeground(new java.awt.Color(31, 64, 50));
        lblReceiptConfirmed.setLabelFor(txtReceiptConfirmed);
        lblReceiptConfirmed.setText("Receipt confirmed");

        txtReceiptConfirmed.setBackground(new java.awt.Color(244, 247, 242));
        txtReceiptConfirmed.setFont(txtReceiptConfirmed.getFont().deriveFont((txtReceiptConfirmed.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtReceiptConfirmed.setForeground(new java.awt.Color(11, 33, 24));
        txtReceiptConfirmed.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtReceiptConfirmed.setEditable(false);

        lblDelivered.setFont(lblDelivered.getFont().deriveFont((lblDelivered.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblDelivered.setForeground(new java.awt.Color(31, 64, 50));
        lblDelivered.setLabelFor(txtDelivered);
        lblDelivered.setText("Delivered date");

        txtDelivered.setBackground(new java.awt.Color(244, 247, 242));
        txtDelivered.setFont(txtDelivered.getFont().deriveFont((txtDelivered.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtDelivered.setForeground(new java.awt.Color(11, 33, 24));
        txtDelivered.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtDelivered.setEditable(false);

        lblCreated.setFont(lblCreated.getFont().deriveFont((lblCreated.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblCreated.setForeground(new java.awt.Color(31, 64, 50));
        lblCreated.setLabelFor(txtCreated);
        lblCreated.setText("Created date");

        txtCreated.setBackground(new java.awt.Color(244, 247, 242));
        txtCreated.setFont(txtCreated.getFont().deriveFont((txtCreated.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtCreated.setForeground(new java.awt.Color(11, 33, 24));
        txtCreated.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtCreated.setEditable(false);

        lblUpdated.setFont(lblUpdated.getFont().deriveFont((lblUpdated.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblUpdated.setForeground(new java.awt.Color(31, 64, 50));
        lblUpdated.setLabelFor(txtUpdated);
        lblUpdated.setText("Last updated");

        txtUpdated.setBackground(new java.awt.Color(244, 247, 242));
        txtUpdated.setFont(txtUpdated.getFont().deriveFont((txtUpdated.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtUpdated.setForeground(new java.awt.Color(11, 33, 24));
        txtUpdated.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(1, 4, 1, 4)));
        txtUpdated.setEditable(false);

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

        lblFailureReason.setFont(lblFailureReason.getFont().deriveFont((lblFailureReason.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        lblFailureReason.setForeground(new java.awt.Color(31, 64, 50));
        lblFailureReason.setLabelFor(txtFailureReason);
        lblFailureReason.setText("Failure reason");

        scrFailureReason.setBackground(new java.awt.Color(238, 242, 234));
        scrFailureReason.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)));
        scrFailureReason.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrFailureReason.getViewport().setBackground(scrFailureReason.getBackground());

        txtFailureReason.setBackground(new java.awt.Color(244, 247, 242));
        txtFailureReason.setFont(txtFailureReason.getFont().deriveFont((txtFailureReason.getFont().getStyle() & ~java.awt.Font.ITALIC) & ~java.awt.Font.BOLD, 13));
        txtFailureReason.setForeground(new java.awt.Color(11, 33, 24));
        txtFailureReason.setMargin(new java.awt.Insets(2, 4, 2, 4));
        txtFailureReason.setEditable(false);
        txtFailureReason.setRows(3);
        txtFailureReason.setLineWrap(true);
        txtFailureReason.setWrapStyleWord(true);
        scrFailureReason.setViewportView(txtFailureReason);

        javax.swing.GroupLayout pnlRecordLayout = new javax.swing.GroupLayout(pnlRecord);
        pnlRecord.setLayout(pnlRecordLayout);
        pnlRecordLayout.setHorizontalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblRecordHeading, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblPickupId)
                    .addComponent(lblFood)
                    .addComponent(lblDonor)
                    .addComponent(lblDispatch)
                    .addComponent(lblReceiptConfirmed)
                    .addComponent(lblCreated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtPickupId, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtFood, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDonor, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDispatch, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtReceiptConfirmed, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtCreated, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblListingId)
                    .addComponent(lblQuantity)
                    .addComponent(lblDriver)
                    .addComponent(lblTripStatus)
                    .addComponent(lblDelivered)
                    .addComponent(lblUpdated))
                .addGap(8, 8, 8)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtListingId, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtQuantity, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDriver, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTripStatus, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtDelivered, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtUpdated, 42, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
            .addComponent(lblPickupAddress)
            .addComponent(scrPickupAddress, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(lblFailureReason)
            .addComponent(scrFailureReason, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlRecordLayout.setVerticalGroup(
            pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRecordLayout.createSequentialGroup()
                .addComponent(lblRecordHeading)
                .addGap(4, 4, 4)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblPickupId)
                    .addComponent(txtPickupId, 26, 26, 26)
                    .addComponent(lblListingId)
                    .addComponent(txtListingId, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblFood)
                    .addComponent(txtFood, 26, 26, 26)
                    .addComponent(lblQuantity)
                    .addComponent(txtQuantity, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDonor)
                    .addComponent(txtDonor, 26, 26, 26)
                    .addComponent(lblDriver)
                    .addComponent(txtDriver, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblDispatch)
                    .addComponent(txtDispatch, 26, 26, 26)
                    .addComponent(lblTripStatus)
                    .addComponent(txtTripStatus, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblReceiptConfirmed)
                    .addComponent(txtReceiptConfirmed, 26, 26, 26)
                    .addComponent(lblDelivered)
                    .addComponent(txtDelivered, 26, 26, 26))
                .addGap(5, 5, 5)
                .addGroup(pnlRecordLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                    .addComponent(lblCreated)
                    .addComponent(txtCreated, 26, 26, 26)
                    .addComponent(lblUpdated)
                    .addComponent(txtUpdated, 26, 26, 26))
                .addGap(10, 10, 10)
                .addComponent(lblPickupAddress)
                .addGap(4, 4, 4)
                .addComponent(scrPickupAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(5, 5, 5)
                .addComponent(lblFailureReason)
                .addGap(4, 4, 4)
                .addComponent(scrFailureReason, javax.swing.GroupLayout.DEFAULT_SIZE, 110, Short.MAX_VALUE)
                .addContainerGap())
        );

        scrRecord.setViewportView(pnlRecord);

        add(scrRecord, java.awt.BorderLayout.CENTER);

        pnlFooter.setBackground(new java.awt.Color(238, 242, 234));

        sepActions.setBackground(new java.awt.Color(238, 242, 234));
        sepActions.setForeground(new java.awt.Color(199, 213, 201));

        pnlActions.setBackground(new java.awt.Color(238, 242, 234));
        pnlActions.setLayout(new java.awt.CardLayout());

        pnlInventoryActions.setBackground(new java.awt.Color(238, 242, 234));

        btnConfirmReceipt.setBackground(new java.awt.Color(224, 231, 223));
        btnConfirmReceipt.setFont(btnConfirmReceipt.getFont().deriveFont((btnConfirmReceipt.getFont().getStyle() & ~java.awt.Font.ITALIC) | java.awt.Font.BOLD, 13));
        btnConfirmReceipt.setForeground(new java.awt.Color(102, 115, 107));
        btnConfirmReceipt.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(199, 213, 201)), javax.swing.BorderFactory.createEmptyBorder(3, 7, 3, 7)));
        btnConfirmReceipt.setOpaque(true);
        btnConfirmReceipt.setText("Confirm receipt");
        btnConfirmReceipt.setEnabled(false);
        btnConfirmReceipt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmReceiptActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlInventoryActionsLayout = new javax.swing.GroupLayout(pnlInventoryActions);
        pnlInventoryActions.setLayout(pnlInventoryActionsLayout);
        pnlInventoryActionsLayout.setHorizontalGroup(
            pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addComponent(btnConfirmReceipt)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlInventoryActionsLayout.setVerticalGroup(
            pnlInventoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlInventoryActionsLayout.createSequentialGroup()
                .addComponent(btnConfirmReceipt, 30, 30, 30)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlActions.add(pnlInventoryActions, "inventory");

        pnlCoordinatorView.setBackground(new java.awt.Color(238, 242, 234));
        pnlCoordinatorView.setLayout(new java.awt.BorderLayout());
        pnlActions.add(pnlCoordinatorView, "coordinator");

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

    private void btnConfirmReceiptActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmReceiptActionPerformed
        // TODO add your handling code here:
        confirmReceipt();
        
    }//GEN-LAST:event_btnConfirmReceiptActionPerformed

    private void btnViewMapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewMapActionPerformed
        if (pickup == null) {
            return;
        }
        MapLinks.open(this, pickup.getPickupAddress());
    }//GEN-LAST:event_btnViewMapActionPerformed

    private void btnTrackItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTrackItemActionPerformed
        if (pickup == null) {
            return;
        }
        ItemTrackerDialog.open(this, system, pickup.getListing());
    }//GEN-LAST:event_btnTrackItemActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnConfirmReceipt;
    private javax.swing.JButton btnTrackItem;
    private javax.swing.JButton btnViewMap;
    private javax.swing.JLabel lblCreated;
    private javax.swing.JLabel lblDelivered;
    private javax.swing.JLabel lblDispatch;
    private javax.swing.JLabel lblDonor;
    private javax.swing.JLabel lblDriver;
    private javax.swing.JLabel lblFailureReason;
    private javax.swing.JLabel lblFood;
    private javax.swing.JLabel lblListingId;
    private javax.swing.JLabel lblPickupAddress;
    private javax.swing.JLabel lblPickupId;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblReceiptConfirmed;
    private javax.swing.JLabel lblRecordHeading;
    private javax.swing.JLabel lblRole;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JLabel lblTripStatus;
    private javax.swing.JLabel lblUpdated;
    private javax.swing.JPanel pnlActions;
    private javax.swing.JPanel pnlCoordinatorView;
    private javax.swing.JPanel pnlFooter;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlInventoryActions;
    private javax.swing.JPanel pnlRecord;
    private javax.swing.JScrollPane scrFailureReason;
    private javax.swing.JScrollPane scrPickupAddress;
    private javax.swing.JScrollPane scrRecord;
    private javax.swing.JSeparator sepActions;
    private javax.swing.JTextField txtCreated;
    private javax.swing.JTextField txtDelivered;
    private javax.swing.JTextField txtDispatch;
    private javax.swing.JTextField txtDonor;
    private javax.swing.JTextField txtDriver;
    private javax.swing.JTextArea txtFailureReason;
    private javax.swing.JTextField txtFood;
    private javax.swing.JTextField txtListingId;
    private javax.swing.JTextArea txtPickupAddress;
    private javax.swing.JTextField txtPickupId;
    private javax.swing.JTextField txtQuantity;
    private javax.swing.JTextField txtReceiptConfirmed;
    private javax.swing.JTextField txtTripStatus;
    private javax.swing.JTextField txtUpdated;
    // End of variables declaration//GEN-END:variables
}
