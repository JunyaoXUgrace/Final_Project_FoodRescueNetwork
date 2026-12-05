package foodrescue.ui.bank;

import foodrescue.model.EcoSystem;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.model.domain.FoodListing;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.work.RequestStatus;
import foodrescue.service.FoodBankService;
import foodrescue.util.BostonTime;
import java.awt.CardLayout;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

// [Junyao Xu] Food Bank coordinators claim whole donations and request pickup from Dispatch.
public final class FoodBankCoordinatorWorkAreaJPanel extends javax.swing.JPanel
        implements ListSelectionListener {

    private final UserAccount account;
    private FoodBankService service;

    private List<FoodListing> available = new ArrayList<>();
    private List<FoodListing> claimed = new ArrayList<>();
    private List<Organization> offices = new ArrayList<>();
    private List<PickupRequest> pickups = new ArrayList<>();

    public FoodBankCoordinatorWorkAreaJPanel() {
        this(null, null);
    }

    public FoodBankCoordinatorWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.account = account;

        if (system != null && account != null) {
            service = new FoodBankService(system);
        }

        initComponents();

        tblAvailable.getSelectionModel().addListSelectionListener(this);
        tblClaimed.getSelectionModel().addListSelectionListener(this);

        configureTable(tblAvailable, 5, 4);
        configureTable(tblClaimed, 6, 3);
        configureTable(tblHistory, 7, -1);

        refreshPage();
    }

    // [Junyao Xu] Sort pounds and dates by value and display times in Boston local time.
    private void configureTable(JTable table, int dateColumn, int poundsColumn) {
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<?> sorter = (TableRowSorter<?>) table.getRowSorter();
        sorter.setComparator(dateColumn, Comparator.naturalOrder());

        if (poundsColumn >= 0) {
            sorter.setComparator(poundsColumn, Comparator.naturalOrder());
        }

        DefaultTableCellRenderer timeDisplay = new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                if (value == null) {
                    setText("");
                } else {
                    setText(BostonTime.formatQueueTime((Instant) value));
                }
            }
        };

        table.getColumnModel().getColumn(dateColumn).setCellRenderer(timeDisplay);
    }

    private DefaultTableModel clearTable(JTable table) {
        table.clearSelection();
        table.getSelectionModel().setAnchorSelectionIndex(-1);
        table.getSelectionModel().setLeadSelectionIndex(-1);

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        return model;
    }

    private void populateAvailableTable() {
        DefaultTableModel model = clearTable(tblAvailable);

        for (FoodListing listing : available) {
            model.addRow(new Object[]{
                listing.getId(),
                listing.getName(),
                listing.getDonor().getName(),
                listing.getCategory(),
                listing.getQuantityLbs(),
                listing.getExpiresAt(),
                listing.getDonor().getAddress()
            });
        }
    }

    // [Junyao Xu] The pickup list is ordered from newest to oldest.
    private PickupRequest findLatestPickup(FoodListing listing) {
        for (PickupRequest pickup : pickups) {
            if (pickup.getListing() == listing) {
                return pickup;
            }
        }
        return null;
    }

    private void populateClaimedTable() {
        DefaultTableModel model = clearTable(tblClaimed);

        for (FoodListing listing : claimed) {
            String preparation = "Claimed";
            if (listing.getStatus() == FoodListing.Status.READY_FOR_PICKUP) {
                preparation = "Ready for pickup";
            }

            String tripStatus = "Not requested";
            PickupRequest pickup = findLatestPickup(listing);
            if (pickup != null) {
                tripStatus = pickup.getStatus().toString();
            }

            model.addRow(new Object[]{
                listing.getId(),
                listing.getName(),
                listing.getDonor().getName(),
                listing.getQuantityLbs(),
                preparation,
                tripStatus,
                listing.getExpiresAt()
            });
        }
    }

    private void populateHistoryTable() {
        DefaultTableModel model = clearTable(tblHistory);

        for (PickupRequest pickup : pickups) {
            String driver = "Unassigned";
            if (pickup.getAssignedTo() != null) {
                driver = pickup.getAssignedTo().getDisplayName();
            }

            String received = "No";
            if (pickup.isReceiptConfirmed()) {
                received = "Yes";
            }

            model.addRow(new Object[]{
                pickup.getId(),
                pickup.getListing().getId(),
                pickup.getListing().getName(),
                pickup.getReceiverOrganization().getName(),
                driver,
                pickup.getStatus().toString(),
                received,
                pickup.getUpdatedAt(),
                pickup.getFailureReason()
            });
        }
    }

    private Organization selectedOffice() {
        int index = cmbDispatch.getSelectedIndex();
        if (index < 0 || index >= offices.size()) {
            return null;
        }
        return offices.get(index);
    }

    private void refreshPage() {
        if (service == null) {
            updateButtons();
            return;
        }

        Organization previousOffice = selectedOffice();
        String message;

        try {
            available = service.getAvailableListings(account);
            claimed = service.getClaimedListings(account);
            offices = service.getDispatchOrganizations(account);
            pickups = new ArrayList<>(service.getPickupRequests(account));

            Collections.sort(pickups, new Comparator<PickupRequest>() {
                @Override
                public int compare(PickupRequest first, PickupRequest second) {
                    return second.getCreatedAt().compareTo(first.getCreatedAt());
                }
            });

            if (pnlClaimed.isVisible()) {
                message = "Claimed listings: " + claimed.size();
                if (offices.isEmpty()) {
                    message += " | No dispatch office is available.";
                }
            } else if (pnlHistory.isVisible()) {
                message = "Pickup requests: " + pickups.size();
            } else {
                message = "Available listings: " + available.size();
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            available = new ArrayList<>();
            claimed = new ArrayList<>();
            offices = new ArrayList<>();
            pickups = new ArrayList<>();
            message = "Could not refresh: " + ex.getMessage();
        }

        populateAvailableTable();
        populateClaimedTable();
        populateHistoryTable();

        cmbDispatch.removeAllItems();
        for (Organization office : offices) {
            cmbDispatch.addItem(office.getName() + " (" + office.getEnterprise().getName() + ")");
        }

        if (previousOffice != null && offices.contains(previousOffice)) {
            cmbDispatch.setSelectedIndex(offices.indexOf(previousOffice));
        }

        lblStatus.setText(message);
        updateButtons();
    }

    // [Junyao Xu] Match the selected screen row to the original listing after sorting.
    private FoodListing selectedListing(JTable table, List<FoodListing> listings) {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow >= listings.size()) {
            return null;
        }

        return listings.get(modelRow);
    }

    @Override
    public void valueChanged(ListSelectionEvent event) {
        if (!event.getValueIsAdjusting()) {
            updateButtons();
        }
    }

    private void updateButtons() {
        btnClaim.setEnabled(selectedListing(tblAvailable, available) != null);

        FoodListing listing = selectedListing(tblClaimed, claimed);
        boolean canRequest = false;

        if (listing != null && selectedOffice() != null) {
            PickupRequest previous = findLatestPickup(listing);
            canRequest = previous == null || previous.getStatus() == RequestStatus.FAILED;
        }

        btnRequestPickup.setEnabled(canRequest);
    }

    private void showCard(String name) {
        CardLayout layout = (CardLayout) pnlCards.getLayout();
        layout.show(pnlCards, name);
        refreshPage();
    }

    private void showActionResult(String message, int messageType) {
        refreshPage();
        lblStatus.setText(message);
        JOptionPane.showMessageDialog(this, message, "Food Bank Coordinator", messageType);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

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
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 16, 0, 12));
        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 80));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 4, 4));

        btnAvailable.setText("Available listings");
        btnAvailable.setPreferredSize(new java.awt.Dimension(156, 30));
        btnAvailable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAvailableActionPerformed(evt);
            }
        });
        pnlMenu.add(btnAvailable);

        btnClaimed.setText("Claimed listings");
        btnClaimed.setPreferredSize(new java.awt.Dimension(150, 30));
        btnClaimed.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimedActionPerformed(evt);
            }
        });
        pnlMenu.add(btnClaimed);

        btnHistory.setText("Pickup history");
        btnHistory.setPreferredSize(new java.awt.Dimension(150, 30));
        btnHistory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHistoryActionPerformed(evt);
            }
        });
        pnlMenu.add(btnHistory);

        btnRefresh.setText("Refresh");
        btnRefresh.setPreferredSize(new java.awt.Dimension(100, 30));
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });
        pnlMenu.add(btnRefresh);

        add(pnlMenu, java.awt.BorderLayout.PAGE_START);

        lblStatus.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        lblStatus.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblStatus.setText("Available listings: 0");
        lblStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        lblStatus.setPreferredSize(new java.awt.Dimension(836, 36));
        add(lblStatus, java.awt.BorderLayout.PAGE_END);

        pnlCards.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 20, 0, 20));
        pnlCards.setLayout(new java.awt.CardLayout());

        pnlAvailable.setLayout(new java.awt.BorderLayout());

        btnClaim.setText("Claim entire listing");
        btnClaim.setPreferredSize(new java.awt.Dimension(180, 30));
        btnClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimActionPerformed(evt);
            }
        });

        btnAvailableDetails.setText("View details");
        btnAvailableDetails.setEnabled(false);

        lblAvailableShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlClaimActionsLayout = new javax.swing.GroupLayout(pnlClaimActions);
        pnlClaimActions.setLayout(pnlClaimActionsLayout);
        pnlClaimActionsLayout.setHorizontalGroup(
            pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClaimActionsLayout.createSequentialGroup()
                .addComponent(btnClaim, 180, 180, 180)
                .addGap(8, 8, 8)
                .addComponent(btnAvailableDetails, 124, 124, 124)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlClaimActionsLayout.createSequentialGroup()
                .addComponent(lblAvailableShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlClaimActionsLayout.setVerticalGroup(
            pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClaimActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnClaim, 30, 30, 30)
                    .addComponent(btnAvailableDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlClaimActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblAvailableShowing, 16, 16, 16)))
        );

        pnlAvailable.add(pnlClaimActions, java.awt.BorderLayout.PAGE_END);

        pnlAvailableFilters.setPreferredSize(new java.awt.Dimension(836, 82));
        pnlAvailableFilters.setLayout(new java.awt.GridLayout(2, 1));

        lblAvailableSearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblAvailableSearch.setText("Search:");
        lblAvailableSearch.setPreferredSize(new java.awt.Dimension(59, 30));
        lblAvailableSearch.setLabelFor(txtAvailableSearch);

        txtAvailableSearch.setToolTipText("Search by food name, Listing ID or donor");
        txtAvailableSearch.setPreferredSize(new java.awt.Dimension(260, 30));

        btnAvailableSearch.setPreferredSize(new java.awt.Dimension(85, 30));
        btnAvailableSearch.setText("Search");

        btnAvailableClear.setText("Clear");
        btnAvailableClear.setPreferredSize(new java.awt.Dimension(85, 30));

        javax.swing.GroupLayout pnlAvailableSearchLayout = new javax.swing.GroupLayout(pnlAvailableSearch);
        pnlAvailableSearch.setLayout(pnlAvailableSearchLayout);
        pnlAvailableSearchLayout.setHorizontalGroup(
            pnlAvailableSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableSearchLayout.createSequentialGroup()
                .addComponent(lblAvailableSearch, 64, 64, 64)
                .addGap(8, 8, 8)
                .addComponent(txtAvailableSearch, 64, 260, 260)
                .addGap(8, 8, 8)
                .addComponent(btnAvailableSearch, 85, 85, 85)
                .addGap(8, 8, 8)
                .addComponent(btnAvailableClear, 85, 85, 85)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlAvailableSearchLayout.setVerticalGroup(
            pnlAvailableSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableSearchLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlAvailableSearchLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblAvailableSearch, 30, 30, 30)
                    .addComponent(txtAvailableSearch, 30, 30, 30)
                    .addComponent(btnAvailableSearch, 30, 30, 30)
                    .addComponent(btnAvailableClear, 30, 30, 30)))
        );

        pnlAvailableFilters.add(pnlAvailableSearch);

        lblAvailableCategory.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblAvailableCategory.setText("Category:");
        lblAvailableCategory.setPreferredSize(new java.awt.Dimension(59, 30));
        lblAvailableCategory.setLabelFor(cmbAvailableCategory);

        cmbAvailableCategory.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All" }));
        cmbAvailableCategory.setPreferredSize(new java.awt.Dimension(180, 30));

        lblAvailableSort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblAvailableSort.setText("Sort by:");
        lblAvailableSort.setPreferredSize(new java.awt.Dimension(72, 30));
        lblAvailableSort.setRequestFocusEnabled(false);
        lblAvailableSort.setLabelFor(cmbAvailableSort);

        cmbAvailableSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first", "Food name (A-Z)", "Food name (Z-A)" }));
        cmbAvailableSort.setPreferredSize(new java.awt.Dimension(178, 30));

        javax.swing.GroupLayout pnlAvailableOptionsLayout = new javax.swing.GroupLayout(pnlAvailableOptions);
        pnlAvailableOptions.setLayout(pnlAvailableOptionsLayout);
        pnlAvailableOptionsLayout.setHorizontalGroup(
            pnlAvailableOptionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableOptionsLayout.createSequentialGroup()
                .addComponent(lblAvailableCategory, 64, 64, 64)
                .addGap(8, 8, 8)
                .addComponent(cmbAvailableCategory, 100, 180, 180)
                .addGap(8, 8, 8)
                .addComponent(lblAvailableSort, 72, 72, 72)
                .addGap(8, 8, 8)
                .addComponent(cmbAvailableSort, 168, 178, 178)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlAvailableOptionsLayout.setVerticalGroup(
            pnlAvailableOptionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAvailableOptionsLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlAvailableOptionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblAvailableCategory, 30, 30, 30)
                    .addComponent(cmbAvailableCategory, 30, 30, 30)
                    .addComponent(lblAvailableSort, 30, 30, 30)
                    .addComponent(cmbAvailableSort, 30, 30, 30)))
        );

        pnlAvailableFilters.add(pnlAvailableOptions);

        pnlAvailable.add(pnlAvailableFilters, java.awt.BorderLayout.PAGE_START);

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
        scrAvailable.setViewportView(tblAvailable);

        pnlAvailable.add(scrAvailable, java.awt.BorderLayout.CENTER);

        pnlCards.add(pnlAvailable, "available");

        pnlClaimed.setLayout(new java.awt.BorderLayout());

        lblDispatch.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        lblDispatch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDispatch.setLabelFor(cmbDispatch);
        lblDispatch.setText("Dispatch office");

        cmbDispatch.setPreferredSize(new java.awt.Dimension(260, 30));
        cmbDispatch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDispatchActionPerformed(evt);
            }
        });

        btnRequestPickup.setText("Request pickup");
        btnRequestPickup.setPreferredSize(new java.awt.Dimension(130, 30));
        btnRequestPickup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestPickupActionPerformed(evt);
            }
        });

        btnClaimedDetails.setText("View details");
        btnClaimedDetails.setEnabled(false);

        lblClaimedShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlPickupActionsLayout = new javax.swing.GroupLayout(pnlPickupActions);
        pnlPickupActions.setLayout(pnlPickupActionsLayout);
        pnlPickupActionsLayout.setHorizontalGroup(
            pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                .addComponent(lblDispatch, 104, 104, 104)
                .addGap(8, 8, 8)
                .addComponent(cmbDispatch, 296, 336, 336)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                .addComponent(btnRequestPickup, 146, 146, 146)
                .addGap(8, 8, 8)
                .addComponent(btnClaimedDetails, 124, 124, 124)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlPickupActionsLayout.createSequentialGroup()
                .addComponent(lblClaimedShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, Short.MAX_VALUE))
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
                .addGroup(pnlPickupActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblClaimedShowing, 16, 16, 16)))
        );

        pnlClaimed.add(pnlPickupActions, java.awt.BorderLayout.PAGE_END);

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
        scrClaimed.setViewportView(tblClaimed);

        pnlClaimed.add(scrClaimed, java.awt.BorderLayout.CENTER);

        txtClaimedSearch.setToolTipText("Search by food name, listing ID, or donor.");

        lblClaimedSearch.setText("Search:");
        lblClaimedSearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblClaimedSearch.setLabelFor(txtClaimedSearch);

        btnClaimedSearch.setText("Search");

        btnClaimedClear.setText("Clear");

        lblClaimedPreparation.setText("Preparation:");
        lblClaimedPreparation.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblClaimedPreparation.setLabelFor(cmbClaimedPreparation);

        cmbClaimedPreparation.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Claimed", "Ready for pickup" }));

        lblClaimedTripStatus.setText("Trip status:");
        lblClaimedTripStatus.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblClaimedTripStatus.setLabelFor(cmbClaimedTripStatus);

        cmbClaimedTripStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Not requested", "Requested", "Assigned", "Picked Up", "Delivered", "Failed" }));

        lblClaimedSort.setText("Sort by:");
        lblClaimedSort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblClaimedSort.setLabelFor(cmbClaimedSort);

        cmbClaimedSort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest claimed first", "Oldest claimed first" }));

        javax.swing.GroupLayout pnlClaimedFiltersLayout = new javax.swing.GroupLayout(pnlClaimedFilters);
        pnlClaimedFilters.setLayout(pnlClaimedFiltersLayout);
        pnlClaimedFiltersLayout.setHorizontalGroup(
            pnlClaimedFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClaimedFiltersLayout.createSequentialGroup()
                .addComponent(lblClaimedSearch, 87, 87, 87)
                .addGap(8, 8, 8)
                .addComponent(txtClaimedSearch, 64, 260, 260)
                .addGap(8, 8, 8)
                .addComponent(btnClaimedSearch, 85, 85, 85)
                .addGap(8, 8, 8)
                .addComponent(btnClaimedClear, 85, 85, 85)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlClaimedFiltersLayout.createSequentialGroup()
                .addComponent(lblClaimedPreparation, 87, 87, 87)
                .addGap(8, 8, 8)
                .addComponent(cmbClaimedPreparation, 166, 178, 178)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlClaimedFiltersLayout.createSequentialGroup()
                .addComponent(lblClaimedTripStatus, 87, 87, 87)
                .addGap(8, 8, 8)
                .addComponent(cmbClaimedTripStatus, 150, 155, 155)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlClaimedFiltersLayout.createSequentialGroup()
                .addComponent(lblClaimedSort, 87, 87, 87)
                .addGap(8, 8, 8)
                .addComponent(cmbClaimedSort, 189, 189, 189)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlClaimedFiltersLayout.setVerticalGroup(
            pnlClaimedFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClaimedFiltersLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlClaimedFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblClaimedSearch, 30, 30, 30)
                    .addComponent(txtClaimedSearch, 30, 30, 30)
                    .addComponent(btnClaimedSearch, 30, 30, 30)
                    .addComponent(btnClaimedClear, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlClaimedFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblClaimedPreparation, 30, 30, 30)
                    .addComponent(cmbClaimedPreparation, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlClaimedFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblClaimedTripStatus, 30, 30, 30)
                    .addComponent(cmbClaimedTripStatus, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlClaimedFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblClaimedSort, 30, 30, 30)
                    .addComponent(cmbClaimedSort, 30, 30, 30))
                .addGap(12, 12, 12))
        );

        pnlClaimed.add(pnlClaimedFilters, java.awt.BorderLayout.PAGE_START);

        pnlCards.add(pnlClaimed, "claimed");

        pnlHistory.setLayout(new java.awt.BorderLayout());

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
        scrHistory.setViewportView(tblHistory);
        if (tblHistory.getColumnModel().getColumnCount() > 0) {
            tblHistory.getColumnModel().getColumn(3).setPreferredWidth(90);
            tblHistory.getColumnModel().getColumn(6).setPreferredWidth(110);
            tblHistory.getColumnModel().getColumn(8).setPreferredWidth(90);
        }

        pnlHistory.add(scrHistory, java.awt.BorderLayout.CENTER);

        txtHistorySearch.setToolTipText("Search by food name, request ID, listing ID, driver, or dispatch office.");

        lblHistorySearch.setText("Search:");
        lblHistorySearch.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblHistorySearch.setLabelFor(txtHistorySearch);

        btnHistorySearch.setText("Search");

        btnHistoryClear.setText("Clear");

        lblHistoryTripStatus.setText("Trip status:");
        lblHistoryTripStatus.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblHistoryTripStatus.setLabelFor(cmbHistoryTripStatus);

        cmbHistoryTripStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Requested", "Assigned", "Picked Up", "Delivered", "Failed" }));

        lblHistoryReceipt.setText("Receipt confirmed:");
        lblHistoryReceipt.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblHistoryReceipt.setLabelFor(cmbHistoryReceipt);

        cmbHistoryReceipt.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "All", "Yes", "No" }));

        lblHistorySort.setText("Sort by:");
        lblHistorySort.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblHistorySort.setLabelFor(cmbHistorySort);

        cmbHistorySort.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Newest first", "Oldest first" }));

        javax.swing.GroupLayout pnlHistoryFiltersLayout = new javax.swing.GroupLayout(pnlHistoryFilters);
        pnlHistoryFilters.setLayout(pnlHistoryFiltersLayout);
        pnlHistoryFiltersLayout.setHorizontalGroup(
            pnlHistoryFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryFiltersLayout.createSequentialGroup()
                .addComponent(lblHistorySearch, 75, 75, 75)
                .addGap(8, 8, 8)
                .addComponent(txtHistorySearch, 64, 260, 260)
                .addGap(8, 8, 8)
                .addComponent(btnHistorySearch, 85, 85, 85)
                .addGap(8, 8, 8)
                .addComponent(btnHistoryClear, 85, 85, 85)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlHistoryFiltersLayout.createSequentialGroup()
                .addComponent(lblHistoryTripStatus, 75, 75, 75)
                .addGap(8, 8, 8)
                .addComponent(cmbHistoryTripStatus, 112, 150, 150)
                .addGap(16, 16, 16)
                .addComponent(lblHistoryReceipt, 123, 123, 123)
                .addGap(8, 8, 8)
                .addComponent(cmbHistoryReceipt, 72, 118, 118)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlHistoryFiltersLayout.createSequentialGroup()
                .addComponent(lblHistorySort, 75, 75, 75)
                .addGap(8, 8, 8)
                .addComponent(cmbHistorySort, 168, 178, 178)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlHistoryFiltersLayout.setVerticalGroup(
            pnlHistoryFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryFiltersLayout.createSequentialGroup()
                .addGap(3, 3, 3)
                .addGroup(pnlHistoryFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHistorySearch, 30, 30, 30)
                    .addComponent(txtHistorySearch, 30, 30, 30)
                    .addComponent(btnHistorySearch, 30, 30, 30)
                    .addComponent(btnHistoryClear, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlHistoryFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHistoryTripStatus, 30, 30, 30)
                    .addComponent(cmbHistoryTripStatus, 30, 30, 30)
                    .addComponent(lblHistoryReceipt, 30, 30, 30)
                    .addComponent(cmbHistoryReceipt, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlHistoryFiltersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHistorySort, 30, 30, 30)
                    .addComponent(cmbHistorySort, 30, 30, 30))
                .addGap(12, 12, 12))
        );

        pnlHistory.add(pnlHistoryFilters, java.awt.BorderLayout.PAGE_START);

        btnHistoryDetails.setText("View details");
        btnHistoryDetails.setEnabled(false);

        lblHistoryShowing.setToolTipText("Filtered record count");

        javax.swing.GroupLayout pnlHistoryActionsLayout = new javax.swing.GroupLayout(pnlHistoryActions);
        pnlHistoryActions.setLayout(pnlHistoryActionsLayout);
        pnlHistoryActionsLayout.setHorizontalGroup(
            pnlHistoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryActionsLayout.createSequentialGroup()
                .addComponent(btnHistoryDetails, 124, 124, 124)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(pnlHistoryActionsLayout.createSequentialGroup()
                .addComponent(lblHistoryShowing, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlHistoryActionsLayout.setVerticalGroup(
            pnlHistoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistoryActionsLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlHistoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnHistoryDetails, 30, 30, 30))
                .addGap(6, 6, 6)
                .addGroup(pnlHistoryActionsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblHistoryShowing, 16, 16, 16)))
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
        FoodListing listing = selectedListing(tblAvailable, available);
        if (listing == null) {
            return;
        }

        String message;
        int messageType = JOptionPane.INFORMATION_MESSAGE;

        try {
            String id = service.claimListing(account, listing).getId();
            message = "Claim " + id + " confirmed. Open Claimed listings to request pickup.";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            message = "Could not claim listing: " + ex.getMessage();
            messageType = JOptionPane.ERROR_MESSAGE;
        }

        showActionResult(message, messageType);
        
    }//GEN-LAST:event_btnClaimActionPerformed

    private void btnRequestPickupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRequestPickupActionPerformed
        // TODO add your handling code here:
        FoodListing listing = selectedListing(tblClaimed, claimed);
        Organization office = selectedOffice();

        if (listing == null || office == null) {
            return;
        }

        String message;
        int messageType = JOptionPane.INFORMATION_MESSAGE;

        try {
            PickupRequest pickup = service.requestPickup(account, listing, office);
            message = "Pickup " + pickup.getId() + " sent to " + office.getName() + ". See Pickup history.";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            message = "Could not request pickup: " + ex.getMessage();
            messageType = JOptionPane.ERROR_MESSAGE;
        }

        showActionResult(message, messageType);
        
    }//GEN-LAST:event_btnRequestPickupActionPerformed

    private void cmbDispatchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDispatchActionPerformed
        // TODO add your handling code here:
        updateButtons();
        
    }//GEN-LAST:event_cmbDispatchActionPerformed

    private void formComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_formComponentShown
        // TODO add your handling code here:
        refreshPage();
        
    }//GEN-LAST:event_formComponentShown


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
