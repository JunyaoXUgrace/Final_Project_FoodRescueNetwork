package foodrescue.ui.donor;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.service.DonationService;
import javax.swing.JOptionPane;
import foodrescue.model.domain.FoodListing;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.util.regex.Pattern;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import javax.swing.JTextField;
import java.time.YearMonth;
import java.util.Locale;
import foodrescue.ui.ItemTrackerDialog;

// Primary Owner: Eda Imer.
// Donor Manager dashboard for submitting approval applications,
// managing food listings, searching donations, managing profiles,
// and generating monthly reports.
// Business operations are handled through DonationService.
// Route new business actions through DonationService using the signed-in system and account.
public final class DonorManagerWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;

    public DonorManagerWorkAreaJPanel() {
        this(null, null);
    }

    public DonorManagerWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
        populateDonorInformation();
        populateListings();
        populateReportMonths();
    }

    // Displays information for the signed-in donor enterprise.
    private void populateDonorInformation() {
        if (account == null) {
            return;
        }

        if (account.getEnterprise() instanceof FoodDonorEnterprise donor) {
            lblDonorNameValue.setText(donor.getDonorProfile().getName());
            lblNetworkValue.setText(donor.getNetwork().getName());
            lblApprovalStatusValue.setText(donor.getDonorProfile().getApprovalStatus().toString());
            // Displays donor enterprise information and the signed-in manager's name.
            lblManagerName.setText(account.getDisplayName());
        }
    }
    
    // Displays food listings belonging to the signed-in donor enterprise.
    private void populateListings() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Food", "Category", "Lbs", "Expiry", "Status"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblListings.setModel(model);
        // Enables sorting and filtering of food listings.
        tblListings.setRowSorter(new TableRowSorter<>(model));

        if (account == null) {
            return;
        }

        if (account.getEnterprise() instanceof FoodDonorEnterprise donor) {
            donor.getListings().stream().forEach(listing -> {
                model.addRow(new Object[]{
                    listing.getId(),
                    listing.getName(),
                    listing.getCategory(),
                    listing.getQuantityLbs(),
                    listing.getExpiresAt(),
                    listing.getStatus()
                });
            });
        }
    }
    
    // Retrieves the selected listing using its unique ID.
    private FoodListing getSelectedListing() {
        int row = tblListings.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a food listing first.");
            return null;
        }

        // Retrieve the listing ID from the underlying model regardless of table order.
        int modelRow = tblListings.convertRowIndexToModel(row);
        String id = tblListings.getModel().getValueAt(modelRow, 0).toString();

        if (account.getEnterprise() instanceof FoodDonorEnterprise donor) {
            return donor.getListings().stream()
                    .filter(listing -> listing.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        return null;
    }
    
    // Populates the report selector with the current and previous 11 months.
    private void populateReportMonths() {
        cmbReportMonth.removeAllItems();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH);

        YearMonth currentMonth =
                YearMonth.now(ZoneId.of("America/New_York"));

        for (int i = 0; i < 12; i++) {
            cmbReportMonth.addItem(
                    currentMonth.minusMonths(i).format(formatter));
        }
    }
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblDonorName = new javax.swing.JLabel();
        lblNetwork = new javax.swing.JLabel();
        lblApprovalStatus = new javax.swing.JLabel();
        lblFoodListings = new javax.swing.JLabel();
        btnSubmitApplication = new javax.swing.JButton();
        cmbSearchBy = new javax.swing.JComboBox<>();
        lblDonorNameValue = new javax.swing.JLabel();
        lblNetworkValue = new javax.swing.JLabel();
        lblApprovalStatusValue = new javax.swing.JLabel();
        btnSearch = new javax.swing.JButton();
        btnReset = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblListings = new javax.swing.JTable();
        btnCreateListing = new javax.swing.JButton();
        btnEditListing = new javax.swing.JButton();
        btnWithdrawListing = new javax.swing.JButton();
        btnTrackItem = new javax.swing.JButton();
        lblMonthlyReports = new javax.swing.JLabel();
        cmbReportMonth = new javax.swing.JComboBox<>();
        btnGenerateReport = new javax.swing.JButton();
        txtSearch = new javax.swing.JTextField();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblReport = new javax.swing.JTable();
        btnManageProfile = new javax.swing.JButton();
        lblManagerNameTitle = new javax.swing.JLabel();
        lblManagerName = new javax.swing.JLabel();

        setBackground(new java.awt.Color(252, 232, 238));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setText("Donor Manager Dashboard");

        lblDonorName.setText("Donor Name:");

        lblNetwork.setText("Network:");

        lblApprovalStatus.setText("Approval Status:");

        lblFoodListings.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblFoodListings.setText("Food Listings");

        btnSubmitApplication.setText("Submit Application");
        btnSubmitApplication.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSubmitApplicationActionPerformed(evt);
            }
        });

        cmbSearchBy.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Name", "Listing ID", "Category" }));

        lblDonorNameValue.setText("-");

        lblNetworkValue.setText("-");

        lblApprovalStatusValue.setText("-");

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

        tblListings.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Food", "Category", "Lbs", "Expiry", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblListings);

        btnCreateListing.setText("Create Listing");
        btnCreateListing.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCreateListingActionPerformed(evt);
            }
        });

        btnEditListing.setText("Edit Listing");
        btnEditListing.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditListingActionPerformed(evt);
            }
        });

        btnWithdrawListing.setText("Withdraw Listing");
        btnWithdrawListing.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnWithdrawListingActionPerformed(evt);
            }
        });

        btnTrackItem.setText("Track item");
        btnTrackItem.setToolTipText("Follow this food from donor to food bank on a live map");
        btnTrackItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTrackItemActionPerformed(evt);
            }
        });

        lblMonthlyReports.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblMonthlyReports.setText("Monthly Reports");

        cmbReportMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Month" }));

        btnGenerateReport.setText("Generate Report");
        btnGenerateReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerateReportActionPerformed(evt);
            }
        });

        tblReport.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Metric", "Value"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Object.class
            };
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblReport);

        btnManageProfile.setText("Manage Profile");
        btnManageProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageProfileActionPerformed(evt);
            }
        });

        lblManagerNameTitle.setText("Manager Name:");

        lblManagerName.setText("-");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(141, 141, 141)
                        .addComponent(lblTitle, javax.swing.GroupLayout.PREFERRED_SIZE, 285, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(37, 37, 37)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnCreateListing)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnEditListing)
                                .addGap(27, 27, 27)
                                .addComponent(btnWithdrawListing)
                                .addGap(27, 27, 27)
                                .addComponent(btnTrackItem))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 538, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblMonthlyReports)
                            .addComponent(lblFoodListings)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(cmbReportMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnGenerateReport))
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 567, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(cmbSearchBy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnSearch)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(btnReset))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                    .addGap(16, 16, 16)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addComponent(lblManagerNameTitle)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(lblManagerName, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(0, 0, Short.MAX_VALUE))
                                        .addGroup(layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addGroup(layout.createSequentialGroup()
                                                    .addComponent(lblNetwork)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                    .addComponent(lblNetworkValue, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(layout.createSequentialGroup()
                                                    .addComponent(lblDonorName)
                                                    .addGap(18, 18, 18)
                                                    .addComponent(lblDonorNameValue, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(layout.createSequentialGroup()
                                                    .addComponent(lblApprovalStatus)
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                    .addComponent(lblApprovalStatusValue, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(btnManageProfile)))))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(369, 369, 369)
                                .addComponent(btnSubmitApplication)))))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(lblTitle)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDonorName)
                    .addComponent(lblDonorNameValue))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNetwork)
                    .addComponent(lblNetworkValue)
                    .addComponent(btnManageProfile))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblApprovalStatus)
                    .addComponent(lblApprovalStatusValue))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSubmitApplication)
                    .addComponent(lblManagerNameTitle)
                    .addComponent(lblManagerName))
                .addGap(30, 30, 30)
                .addComponent(lblFoodListings)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbSearchBy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch)
                    .addComponent(btnReset)
                    .addComponent(txtSearch, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCreateListing)
                    .addComponent(btnEditListing)
                    .addComponent(btnWithdrawListing)
                    .addComponent(btnTrackItem))
                .addGap(28, 28, 28)
                .addComponent(lblMonthlyReports)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbReportMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGenerateReport))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnSubmitApplicationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitApplicationActionPerformed
        // Submit the donor application through the donation service.
    try {
        DonationService donationService = new DonationService(system);
        donationService.submitApprovalRequest(account);

        populateDonorInformation();

        JOptionPane.showMessageDialog(this,"Donor application submitted successfully!");

    } catch (IllegalArgumentException | IllegalStateException e) {
        JOptionPane.showMessageDialog(this,e.getMessage(),"Application Error",JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnSubmitApplicationActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // Filters listings using the selected search method.
        String keyword = txtSearch.getText().trim();
        String searchBy = cmbSearchBy.getSelectedItem().toString();

        int column;

        switch (searchBy) {
            case "Listing ID":
                column = 0;
                break;
            case "Name":
                column = 1;
                break;
            case "Category":
                column = 2;
                break;
            default:
                return;
        }

        TableRowSorter<?> sorter =
                (TableRowSorter<?>) tblListings.getRowSorter();

        sorter.setRowFilter(RowFilter.regexFilter(
                "(?i)" + Pattern.quote(keyword), column));
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnResetActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetActionPerformed
        // Clears the search and restores all donor listings.
        txtSearch.setText("");
        cmbSearchBy.setSelectedItem("Name");
        populateListings();
    }//GEN-LAST:event_btnResetActionPerformed

    private void btnCreateListingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCreateListingActionPerformed
        // Prevent unapproved donors from publishing food listings.
        populateDonorInformation();

        if (account.getEnterprise() instanceof FoodDonorEnterprise donor
                && !donor.getDonorProfile().getApprovalStatus().name().equals("APPROVED")) {
            JOptionPane.showMessageDialog(this,"Your donor application must be approved first.");
            return;
        }

        // Collect food listing details.
        JTextField name = new JTextField();
        JTextField category = new JTextField();
        JTextField quantity = new JTextField();
        JTextField expiry = new JTextField();

        Object[] fields = {
            "Food Name:", name,
            "Category:", category,
            "Quantity (lbs):", quantity,
            "Expiration (YYYY-MM-DD HH:mm):", expiry
        };

        int result = JOptionPane.showConfirmDialog(this,fields,"Create Food Listing",JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        // Publish the listing through the donation service.
        try {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                            .withResolverStyle(java.time.format.ResolverStyle.STRICT);

            DonationService donationService = new DonationService(system);

            donationService.publishListing(
                    account,
                    name.getText().trim(),
                    category.getText().trim(),
                    new BigDecimal(quantity.getText().trim()),
                    LocalDateTime.parse(expiry.getText().trim(), formatter)
                            .atZone(ZoneId.of("America/New_York"))
                            .toInstant()
            );

            populateListings();

            JOptionPane.showMessageDialog(this,"Food listing created successfully!");

        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,"Enter a valid expiration date using YYYY-MM-DD HH:mm.","Invalid Date",JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this,e.getMessage(),"Listing Error",JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnCreateListingActionPerformed

    private void btnEditListingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditListingActionPerformed
                FoodListing listing = getSelectedListing();

        if (listing == null) {
            return;
        }

        // Only available listings can be edited.
        if (listing.getStatus() != FoodListing.Status.AVAILABLE) {
            JOptionPane.showMessageDialog(this,
                    "Only available listings can be edited.");
            return;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                        .withResolverStyle(java.time.format.ResolverStyle.STRICT);

        ZoneId zone = ZoneId.of("America/New_York");

        // Prepopulate the form with existing listing details.
        JTextField name = new JTextField(listing.getName());
        JTextField category = new JTextField(listing.getCategory());
        JTextField quantity = new JTextField(
                listing.getQuantityLbs().toString());
        JTextField expiry = new JTextField(
                formatter.format(listing.getExpiresAt().atZone(zone)));

        Object[] fields = {
            "Food Name:", name,
            "Category:", category,
            "Quantity (lbs):", quantity,
            "Expiration (YYYY-MM-DD HH:mm):", expiry
        };

        int result = JOptionPane.showConfirmDialog(this,
                fields,
                "Edit Food Listing",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        // Save changes through the donation service.
        try {
            DonationService donationService = new DonationService(system);

            donationService.editListing(
                    account,
                    listing,
                    name.getText().trim(),
                    category.getText().trim(),
                    new BigDecimal(quantity.getText().trim()),
                    LocalDateTime.parse(expiry.getText().trim(), formatter)
                            .atZone(zone)
                            .toInstant()
            );

            populateListings();

            JOptionPane.showMessageDialog(this,
                    "Food listing updated successfully!");

        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid expiration date using YYYY-MM-DD HH:mm.",
                    "Invalid Date",
                    JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Listing Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditListingActionPerformed

    private void btnWithdrawListingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnWithdrawListingActionPerformed
                FoodListing listing = getSelectedListing();

        if (listing == null) {
            return;
        }

        // Only available listings can be withdrawn.
        if (listing.getStatus() != FoodListing.Status.AVAILABLE) {
            JOptionPane.showMessageDialog(this,
                    "Only available listings can be withdrawn.");
            return;
        }

        // Confirm before withdrawing the selected listing.
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to withdraw " 
                        + listing.getName() + "?",
                "Confirm Withdrawal",
                JOptionPane.YES_NO_OPTION);

        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        // Withdraw the listing through the donation service.
        try {
            DonationService donationService = new DonationService(system);
            donationService.withdrawListing(account, listing);

            populateListings();

            JOptionPane.showMessageDialog(this,
                    "Food listing withdrawn successfully!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Withdrawal Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnWithdrawListingActionPerformed

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerateReportActionPerformed
        // Generate a monthly summary of the donor's food listings.
        if (!(account.getEnterprise() instanceof FoodDonorEnterprise donor)) {
            return;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMMM uuuu", Locale.ENGLISH);

        YearMonth selectedMonth = YearMonth.parse(
                cmbReportMonth.getSelectedItem().toString(), formatter);

        ZoneId zone = ZoneId.of("America/New_York");

        int total = 0;
        int available = 0;
        int claimed = 0;
        int ready = 0;
        int withdrawn = 0;
        int other = 0;
        int missingCreationDate = 0;

        BigDecimal totalQuantity = BigDecimal.ZERO;

        for (FoodListing listing : donor.getListings().stream().toList()) {

            // Track older records that cannot be assigned to a reporting month.
            if (listing.getCreatedAt() == null) {
                missingCreationDate++;
                continue;
            }

            YearMonth listingMonth =
                    YearMonth.from(listing.getCreatedAt().atZone(zone));

            if (!listingMonth.equals(selectedMonth)) {
                continue;
            }

            total++;
            totalQuantity = totalQuantity.add(listing.getQuantityLbs());

            switch (listing.getStatus()) {
                case AVAILABLE:
                    available++;
                    break;
                case CLAIMED:
                    claimed++;
                    break;
                case READY_FOR_PICKUP:
                    ready++;
                    break;
                case WITHDRAWN:
                    withdrawn++;
                    break;
                default:
                    // Include any future listing statuses in the report.
                    other++;
                    break;
            }
        }

        // Display the calculated metrics in a read-only table.
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Metric", "Value"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        model.addRow(new Object[]{"Total Listings", total});
        model.addRow(new Object[]{"Available Listings", available});
        model.addRow(new Object[]{"Claimed Listings", claimed});
        model.addRow(new Object[]{"Ready for Pickup", ready});
        model.addRow(new Object[]{"Withdrawn Listings", withdrawn});
        model.addRow(new Object[]{"Other Statuses", other});
        model.addRow(new Object[]{"Total Listed Quantity (lbs)", totalQuantity});
        model.addRow(new Object[]{"Excluded Undated Listings (All Months)", missingCreationDate});

        tblReport.setModel(model);
    }//GEN-LAST:event_btnGenerateReportActionPerformed

    private void btnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProfileActionPerformed
        // Open the profile dialog and refresh information after saving.
        if (DonorProfileDialog.showDialog(this, account)) {
            populateDonorInformation();
        }
    }//GEN-LAST:event_btnManageProfileActionPerformed


    private void btnTrackItemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTrackItemActionPerformed
        FoodListing selected = getSelectedListing();
        if (selected == null) {
            return;
        }
        ItemTrackerDialog.open(this, system, selected);
    }//GEN-LAST:event_btnTrackItemActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCreateListing;
    private javax.swing.JButton btnEditListing;
    private javax.swing.JButton btnGenerateReport;
    private javax.swing.JButton btnManageProfile;
    private javax.swing.JButton btnReset;
    private javax.swing.JButton btnSearch;
    private javax.swing.JButton btnSubmitApplication;
    private javax.swing.JButton btnTrackItem;
    private javax.swing.JButton btnWithdrawListing;
    private javax.swing.JComboBox<String> cmbReportMonth;
    private javax.swing.JComboBox<String> cmbSearchBy;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblApprovalStatus;
    private javax.swing.JLabel lblApprovalStatusValue;
    private javax.swing.JLabel lblDonorName;
    private javax.swing.JLabel lblDonorNameValue;
    private javax.swing.JLabel lblFoodListings;
    private javax.swing.JLabel lblManagerName;
    private javax.swing.JLabel lblManagerNameTitle;
    private javax.swing.JLabel lblMonthlyReports;
    private javax.swing.JLabel lblNetwork;
    private javax.swing.JLabel lblNetworkValue;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblListings;
    private javax.swing.JTable tblReport;
    private javax.swing.JTextField txtSearch;
    // End of variables declaration//GEN-END:variables

}
