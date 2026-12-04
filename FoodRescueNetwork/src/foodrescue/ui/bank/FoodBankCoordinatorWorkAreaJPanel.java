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
        scrAvailable = new javax.swing.JScrollPane();
        tblAvailable = new javax.swing.JTable();
        pnlClaimed = new javax.swing.JPanel();
        pnlPickupActions = new javax.swing.JPanel();
        lblDispatch = new javax.swing.JLabel();
        cmbDispatch = new javax.swing.JComboBox<>();
        btnRequestPickup = new javax.swing.JButton();
        scrClaimed = new javax.swing.JScrollPane();
        tblClaimed = new javax.swing.JTable();
        pnlHistory = new javax.swing.JPanel();
        scrHistory = new javax.swing.JScrollPane();
        tblHistory = new javax.swing.JTable();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                formComponentShown(evt);
            }
        });
        setLayout(new java.awt.BorderLayout());

        pnlMenu.setPreferredSize(new java.awt.Dimension(836, 70));
        pnlMenu.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 20, 18));

        btnAvailable.setText("Available listings");
        btnAvailable.setPreferredSize(new java.awt.Dimension(150, 30));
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

        pnlClaimActions.setPreferredSize(new java.awt.Dimension(836, 48));
        pnlClaimActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 0, 15));

        btnClaim.setText("Claim entire listing");
        btnClaim.setPreferredSize(new java.awt.Dimension(180, 30));
        btnClaim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnClaimActionPerformed(evt);
            }
        });
        pnlClaimActions.add(btnClaim);

        pnlAvailable.add(pnlClaimActions, java.awt.BorderLayout.PAGE_END);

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

        pnlPickupActions.setPreferredSize(new java.awt.Dimension(836, 60));
        pnlPickupActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEADING, 10, 10));

        lblDispatch.setFont(new java.awt.Font("Helvetica Neue", 0, 14)); // NOI18N
        lblDispatch.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblDispatch.setLabelFor(cmbDispatch);
        lblDispatch.setText("Dispatch office");
        pnlPickupActions.add(lblDispatch);

        cmbDispatch.setPreferredSize(new java.awt.Dimension(260, 30));
        cmbDispatch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDispatchActionPerformed(evt);
            }
        });
        pnlPickupActions.add(cmbDispatch);

        btnRequestPickup.setText("Request pickup");
        btnRequestPickup.setPreferredSize(new java.awt.Dimension(130, 30));
        btnRequestPickup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRequestPickupActionPerformed(evt);
            }
        });
        pnlPickupActions.add(btnRequestPickup);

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
    private javax.swing.JButton btnClaim;
    private javax.swing.JButton btnClaimed;
    private javax.swing.JButton btnHistory;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRequestPickup;
    private javax.swing.JComboBox<String> cmbDispatch;
    private javax.swing.JLabel lblDispatch;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JPanel pnlAvailable;
    private javax.swing.JPanel pnlCards;
    private javax.swing.JPanel pnlClaimActions;
    private javax.swing.JPanel pnlClaimed;
    private javax.swing.JPanel pnlHistory;
    private javax.swing.JPanel pnlMenu;
    private javax.swing.JPanel pnlPickupActions;
    private javax.swing.JScrollPane scrAvailable;
    private javax.swing.JScrollPane scrClaimed;
    private javax.swing.JScrollPane scrHistory;
    private javax.swing.JTable tblAvailable;
    private javax.swing.JTable tblClaimed;
    private javax.swing.JTable tblHistory;
    // End of variables declaration//GEN-END:variables

}
