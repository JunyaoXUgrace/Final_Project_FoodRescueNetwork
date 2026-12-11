package foodrescue.ui.donor;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.domain.FoodListing;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import foodrescue.service.DonationService;
import foodrescue.model.work.PickupRequest;
import foodrescue.model.VolunteerLogisticsEnterprise;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import foodrescue.ui.Theme;

// Primary Owner: Eda Imer.
// Preparation Staff dashboard for managing claimed donations,
// viewing pickup details, and marking donations ready for pickup.
// Business operations are handled through DonationService.
// Route new business actions through DonationService using the signed-in system and account.
public final class PreparationStaffWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    // Track the listings displayed in the donations table.
    private final List<FoodListing> displayedListings = new ArrayList<>();

    public PreparationStaffWorkAreaJPanel() {
        this(null, null);
    }

    public PreparationStaffWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
        populateStaffInformation();
        populateClaimedDonations();
        populateReportMonths();
        
        // Apply the shared Soft Sage theme.
        setBackground(Theme.BACKGROUND);
        Theme.apply(this);

        lblTitle.setForeground(Theme.PRIMARY);
        lblClaimedDonations.setForeground(Theme.PRIMARY);
        lblMonthlyReports.setForeground(Theme.PRIMARY);
    }

    // Display information for the signed-in preparation staff member.
    private void populateStaffInformation() {
        if (account == null) {
            return;
        }

        lblStaffName.setText(account.getDisplayName());

        if (account.getEnterprise() instanceof FoodDonorEnterprise donor) {
            lblDonorName.setText(donor.getDonorProfile().getName());
            lblNetwork.setText(donor.getNetwork().getName());
        }
    }

    // Display claimed donations belonging to the staff member's enterprise.
    private void populateClaimedDonations() {
        displayedListings.clear();

        if (account != null
                && account.getEnterprise() instanceof FoodDonorEnterprise donor) {

            for (FoodListing listing : donor.getListings().stream().toList()) {
                if (listing.getStatus() == FoodListing.Status.CLAIMED
                        || listing.getStatus() == FoodListing.Status.READY_FOR_PICKUP) {

                    displayedListings.add(listing);
                }
            }
        }

        displayDonationsTable();
    }
    // Populate the report filter with the current and previous 11 months.
    private void populateReportMonths() {
        cmbReportMonth.removeAllItems();

        YearMonth currentMonth = YearMonth.now(
                ZoneId.of("America/New_York"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "MMMM uuuu", Locale.ENGLISH);

        for (int i = 0; i < 12; i++) {
            cmbReportMonth.addItem(
                    currentMonth.minusMonths(i).format(formatter));
        }
    }

    // Display the selected listings in a read-only table.
    private void displayDonationsTable() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Food", "Lbs", "Food Bank", "Status"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (FoodListing listing : displayedListings) {
            String foodBank = listing.getClaim() == null
                    ? "-"
                    : listing.getClaim().getFoodBank().getName();

            model.addRow(new Object[]{
                listing.getId(),
                listing.getName(),
                listing.getQuantityLbs(),
                foodBank,
                listing.getStatus()
            });
        }

        tblClaimedDonations.setModel(model);
    }

       // Retrieve the donation selected by the staff member.
    private FoodListing getSelectedListing() {
        int selectedRow = tblClaimedDonations.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a donation first.");
            return null;
        }

        int modelRow = tblClaimedDonations.convertRowIndexToModel(selectedRow);
        return displayedListings.get(modelRow);
    }

    // Find existing pickup requests for the selected donation.
    private List<PickupRequest> findPickupRequests(FoodListing listing) {
        List<PickupRequest> pickups = new ArrayList<>();

        for (var enterprise : account.getEnterprise()
                .getNetwork().getEnterprises()) {

            if (enterprise instanceof VolunteerLogisticsEnterprise logistics) {
                for (var organization : logistics.getOrganizations()) {
                    for (var request : organization.getWorkQueue().getRequests()) {

                        if (request instanceof PickupRequest pickup
                                && pickup.getListing() == listing
                                && !pickups.contains(pickup)) {

                            pickups.add(pickup);
                        }
                    }
                }
            }
        }

        return pickups;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblDonorNameTitle = new javax.swing.JLabel();
        lblNetworkTitle = new javax.swing.JLabel();
        lblStaffNameTitle = new javax.swing.JLabel();
        lblDonorName = new javax.swing.JLabel();
        lblNetwork = new javax.swing.JLabel();
        lblStaffName = new javax.swing.JLabel();
        btnManageProfile = new javax.swing.JButton();
        lblClaimedDonations = new javax.swing.JLabel();
        cmbSearchType = new javax.swing.JComboBox<>();
        txtSearch = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblClaimedDonations = new javax.swing.JTable();
        btnViewPickupDetails = new javax.swing.JButton();
        btnMarkforPickup = new javax.swing.JButton();
        lblMonthlyReports = new javax.swing.JLabel();
        cmbReportMonth = new javax.swing.JComboBox<>();
        btnGenerateReport = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblMonthlyReports = new javax.swing.JTable();
        btnSearch = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();

        setBackground(new java.awt.Color(252, 232, 238));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setText("Preparation Staff Dashboard");

        lblDonorNameTitle.setText("Donor Name:");

        lblNetworkTitle.setText("Network:");

        lblStaffNameTitle.setText("Staff Name:");

        lblDonorName.setText("-");

        lblNetwork.setText("-");

        lblStaffName.setText("-");

        btnManageProfile.setText("Manage Profile");
        btnManageProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageProfileActionPerformed(evt);
            }
        });

        lblClaimedDonations.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblClaimedDonations.setText("Claimed Donations");

        cmbSearchType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Name", "Listing ID", "Food Bank" }));

        tblClaimedDonations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Food", "Lbs", "Food Bank", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblClaimedDonations);

        btnViewPickupDetails.setText("View Pickup Details");
        btnViewPickupDetails.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewPickupDetailsActionPerformed(evt);
            }
        });

        btnMarkforPickup.setText("Mark Ready for Pickup");
        btnMarkforPickup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMarkforPickupActionPerformed(evt);
            }
        });

        lblMonthlyReports.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblMonthlyReports.setText("Monthly Preparation Report (by Listing Creation Month)");

        cmbReportMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnGenerateReport.setText("Generate Report");
        btnGenerateReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerateReportActionPerformed(evt);
            }
        });

        tblMonthlyReports.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Metric", "Value"
            }
        ));
        jScrollPane2.setViewportView(tblMonthlyReports);

        btnSearch.setText("Search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });

        btnReset.setText("Reset");
        btnReset.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(176, 176, 176)
                        .addComponent(lblTitle))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(jScrollPane2))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 567, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(lblMonthlyReports)
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(cmbReportMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(btnGenerateReport))
                                            .addGroup(layout.createSequentialGroup()
                                                .addComponent(cmbSearchType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addGap(18, 18, 18)
                                                .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addComponent(btnManageProfile)
                                                    .addGroup(layout.createSequentialGroup()
                                                        .addComponent(btnSearch)
                                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                        .addComponent(btnReset)))))
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblNetworkTitle)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblNetwork, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(lblClaimedDonations)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblDonorNameTitle)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblDonorName, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblStaffNameTitle)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblStaffName, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addGap(11, 11, 11))
            .addGroup(layout.createSequentialGroup()
                .addGap(151, 151, 151)
                .addComponent(btnViewPickupDetails)
                .addGap(27, 27, 27)
                .addComponent(btnMarkforPickup)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(lblTitle)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDonorNameTitle)
                    .addComponent(lblDonorName))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNetworkTitle)
                    .addComponent(lblNetwork)
                    .addComponent(btnManageProfile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblStaffNameTitle)
                    .addComponent(lblStaffName))
                .addGap(29, 29, 29)
                .addComponent(lblClaimedDonations)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbSearchType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch)
                    .addComponent(btnReset))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnViewPickupDetails)
                    .addComponent(btnMarkforPickup))
                .addGap(18, 18, 18)
                .addComponent(lblMonthlyReports)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbReportMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerateReport))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(23, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // Filter claimed donations using the selected search criteria.
        populateClaimedDonations();

        String searchType = cmbSearchType.getSelectedItem().toString();
        String keyword = txtSearch.getText().trim().toLowerCase(Locale.ROOT);

        displayedListings.removeIf(listing -> {
            String value = switch (searchType) {
                case "Listing ID" -> listing.getId();
                case "Food Bank" -> listing.getClaim() == null
                        ? "" : listing.getClaim().getFoodBank().getName();
                default -> listing.getName();
            };

            return !value.toLowerCase(Locale.ROOT).contains(keyword);
        });

        displayDonationsTable();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        // Clear search criteria and restore all claimed donations.
        txtSearch.setText("");
        cmbSearchType.setSelectedIndex(0);
        populateClaimedDonations();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnMarkforPickupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarkforPickupActionPerformed
        // Mark the selected donation ready through the donation service.
        FoodListing listing = getSelectedListing();

        if (listing == null) {
            return;
        }

        try {
            DonationService service = new DonationService(system);
            service.markReadyForPickup(account, listing);

            populateClaimedDonations();

            JOptionPane.showMessageDialog(this,
                    "Donation successfully marked ready for pickup!");

        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Unable to Mark Ready",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnMarkforPickupActionPerformed

    private void btnViewPickupDetailsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewPickupDetailsActionPerformed
        // Display donation and logistics information for the selected listing.
        FoodListing listing = getSelectedListing();

        if (listing == null) {
            return;
        }

        String foodBank = listing.getClaim() == null
                ? "Not assigned"
                : listing.getClaim().getFoodBank().getName();

        StringBuilder details = new StringBuilder();

        details.append("Listing ID: ").append(listing.getId()).append("\n");
        details.append("Food: ").append(listing.getName()).append("\n");
        details.append("Category: ").append(listing.getCategory()).append("\n");
        details.append("Quantity: ").append(listing.getQuantityLbs()).append(" lbs\n");
        details.append("Food Bank: ").append(foodBank).append("\n");
        details.append("Pickup Location: ").append(listing.getDonor().getAddress()).append("\n");
        details.append("Donation Status: ").append(listing.getStatus()).append("\n");

        List<PickupRequest> pickups = findPickupRequests(listing);

        if (pickups.isEmpty()) {
            details.append("\nPickup Status: Not requested yet");
        } else {
            for (PickupRequest pickup : pickups) {
                String driver = pickup.getAssignedTo() == null
                        ? "Not assigned yet"
                        : pickup.getAssignedTo().getDisplayName();

                details.append("\nPickup Request: ").append(pickup.getId());
                details.append("\nPickup Status: ").append(pickup.getStatus());
                details.append("\nAssigned Driver: ").append(driver).append("\n");
            }
        }

        JOptionPane.showMessageDialog(this,details.toString(),"Pickup Details",JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btnViewPickupDetailsActionPerformed

    private void btnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProfileActionPerformed
        // Open the staff profile editor and refresh the displayed name.
        if (DonorProfileDialog.showDialog(this, account)) {
            populateStaffInformation();
        }
    }//GEN-LAST:event_btnManageProfileActionPerformed

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateReportActionPerformed
        // Generate a monthly summary of claimed and ready donations.
        if (account == null || !(account.getEnterprise()
                instanceof FoodDonorEnterprise donor)) {
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                "MMMM uuuu", Locale.ENGLISH);

        YearMonth selectedMonth = YearMonth.parse(
                cmbReportMonth.getSelectedItem().toString(), formatter);

        ZoneId zone = ZoneId.of("America/New_York");

        int totalClaimed = 0;
        int awaitingPreparation = 0;
        int readyForPickup = 0;
        int undatedListings = 0;

        BigDecimal totalClaimedLbs = BigDecimal.ZERO;
        BigDecimal readyLbs = BigDecimal.ZERO;

        // Filter donations by creation month and current status.
        for (FoodListing listing : donor.getListings().stream().toList()) {

            if (listing.getStatus() != FoodListing.Status.CLAIMED
                    && listing.getStatus() != FoodListing.Status.READY_FOR_PICKUP) {
                continue;
            }

            if (listing.getCreatedAt() == null) {
                undatedListings++;
                continue;
            }

            YearMonth listingMonth = YearMonth.from(
                    listing.getCreatedAt().atZone(zone));

            if (!listingMonth.equals(selectedMonth)) {
                continue;
            }

            totalClaimed++;
            totalClaimedLbs = totalClaimedLbs.add(listing.getQuantityLbs());

            if (listing.getStatus() == FoodListing.Status.CLAIMED) {
                awaitingPreparation++;
            } else {
                readyForPickup++;
                readyLbs = readyLbs.add(listing.getQuantityLbs());
            }
        }

        // Display the results in a read-only report table.
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Metric", "Value"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.addRow(new Object[]{"Total Claimed Donations", totalClaimed});
        model.addRow(new Object[]{"Awaiting Preparation", awaitingPreparation});
        model.addRow(new Object[]{"Donations Marked Ready", readyForPickup});
        model.addRow(new Object[]{"Total Claimed Food (lbs)", totalClaimedLbs});
        model.addRow(new Object[]{"Food Marked Ready (lbs)", readyLbs});
        model.addRow(new Object[]{"Excluded Undated Listings (All Months)", undatedListings});

        tblMonthlyReports.setModel(model);
    }//GEN-LAST:event_btnGenerateReportActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGenerateReport;
    private javax.swing.JButton btnManageProfile;
    private javax.swing.JButton btnMarkforPickup;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnViewPickupDetails;
    private javax.swing.JComboBox<String> cmbReportMonth;
    private javax.swing.JComboBox<String> cmbSearchType;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblClaimedDonations;
    private javax.swing.JLabel lblDonorName;
    private javax.swing.JLabel lblDonorNameTitle;
    private javax.swing.JLabel lblMonthlyReports;
    private javax.swing.JLabel lblNetwork;
    private javax.swing.JLabel lblNetworkTitle;
    private javax.swing.JLabel lblStaffName;
    private javax.swing.JLabel lblStaffNameTitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblClaimedDonations;
    private javax.swing.JTable tblMonthlyReports;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables

}
