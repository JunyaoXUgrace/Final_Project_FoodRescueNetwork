package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.service.AdministrationService;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;
import java.util.List;
import foodrescue.model.RoleType;
import foodrescue.ui.donor.DonorProfileDialog;
import foodrescue.model.Enterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.organization.*;
import javax.swing.JOptionPane;
import foodrescue.model.UserProfile;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.GridLayout;
import java.util.Arrays;
import javax.swing.JCheckBox;
import foodrescue.ui.Theme;


// Primary Owner: Eda Imer.
// Manages organizations and user accounts within the signed-in enterprise.
public final class EnterpriseAdminWorkAreaJPanel extends javax.swing.JPanel {
    private final EcoSystem system;
    private final UserAccount account;
    private final List<Organization> displayedOrganizations = new ArrayList<>();
    private final List<UserAccount> displayedAccounts = new ArrayList<>();

    public EnterpriseAdminWorkAreaJPanel() {
        this(null, null);
    }

    public EnterpriseAdminWorkAreaJPanel(EcoSystem system, UserAccount account) {
        this.system = system;
        this.account = account;
        initComponents();
        populateEnterpriseInformation();
        populateOrganizations();
        populateUserAccounts();
        
        configureResponsiveLayout();
        
        // Apply the shared Soft Sage theme.
        setBackground(Theme.BACKGROUND);
        Theme.apply(this);

        lblTitle.setForeground(Theme.PRIMARY);
        lblManageOrganizations.setForeground(Theme.PRIMARY);
        lblManageUserAccounts.setForeground(Theme.PRIMARY);
    }

    // Rebuild the administration dashboard using a responsive layout.
    private void configureResponsiveLayout() {
        removeAll();
        setLayout(new java.awt.BorderLayout(0, 12));
        setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel header = new JPanel(new java.awt.BorderLayout());
        header.setOpaque(false);
        header.add(lblTitle, java.awt.BorderLayout.WEST);
        header.add(btnManageProfile, java.awt.BorderLayout.EAST);

        JPanel information = new JPanel(new java.awt.GridLayout(2, 2, 8, 5));
        information.setOpaque(false);
        information.add(lblEnterpriseTitle);
        information.add(lblEnterpriseName);
        information.add(lblNetworkTitle);
        information.add(lblNetworkName);

        JPanel details = new JPanel(new java.awt.BorderLayout());
        details.setOpaque(false);
        details.add(information, java.awt.BorderLayout.WEST);
        details.add(btnRefresh, java.awt.BorderLayout.EAST);

        JPanel top = new JPanel(new java.awt.BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(header, java.awt.BorderLayout.NORTH);
        top.add(details, java.awt.BorderLayout.CENTER);

        JPanel organizationButtons = new JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        organizationButtons.setOpaque(false);
        organizationButtons.add(btnAddOrganization);
        organizationButtons.add(btnRenameOrganization);
        organizationButtons.add(btnDeleteOrganization);

        JPanel organizationHeader = new JPanel(new java.awt.BorderLayout());
        organizationHeader.setOpaque(false);
        organizationHeader.add(lblManageOrganizations, java.awt.BorderLayout.NORTH);
        organizationHeader.add(organizationButtons, java.awt.BorderLayout.SOUTH);

        JPanel organizations = new JPanel(new java.awt.BorderLayout(0, 5));
        organizations.setOpaque(false);
        organizations.add(organizationHeader, java.awt.BorderLayout.NORTH);
        organizations.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        JPanel userButtons = new JPanel(
                new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        userButtons.setOpaque(false);
        userButtons.add(btnAddUser);
        userButtons.add(btnEditUser);
        userButtons.add(btnResetPassword);
        userButtons.add(btnDeleteUser);

        JPanel userHeader = new JPanel(new java.awt.BorderLayout());
        userHeader.setOpaque(false);
        userHeader.add(lblManageUserAccounts, java.awt.BorderLayout.NORTH);
        userHeader.add(userButtons, java.awt.BorderLayout.SOUTH);

        JPanel users = new JPanel(new java.awt.BorderLayout(0, 5));
        users.setOpaque(false);
        users.add(userHeader, java.awt.BorderLayout.NORTH);
        users.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        JPanel tables = new JPanel(new java.awt.GridLayout(2, 1, 0, 12));
        tables.setOpaque(false);
        tables.add(organizations);
        tables.add(users);

        add(top, java.awt.BorderLayout.NORTH);
        add(tables, java.awt.BorderLayout.CENTER);
    }
    // Display the signed-in administrator's enterprise and network.
    private void populateEnterpriseInformation() {
        if (account == null || account.getEnterprise() == null) {
            return;
        }

        lblEnterpriseName.setText(account.getEnterprise().getName());
        lblNetworkName.setText(account.getEnterprise().getNetwork().getName());
    }

    // Display operational organizations within the administrator's enterprise.
    private void populateOrganizations() {
        displayedOrganizations.clear();

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"ID", "Organization", "Roles"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (system != null && account != null) {
            AdministrationService service = new AdministrationService(system);

            displayedOrganizations.addAll(
                    service.visibleOrganizations(account, account.getEnterprise()));

            for (Organization org : displayedOrganizations) {
                model.addRow(new Object[]{
                    org.getId(),
                    org.getName(),
                    org.getSupportedRoles().toString()
                });
            }
        }

        tblOrganizations.setModel(model);
    }

    // Display operational user accounts within the administrator's enterprise.
    private void populateUserAccounts() {
        displayedAccounts.clear();

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Username", "Name", "Organization", "Role", "Active"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        if (system != null && account != null) {
            AdministrationService service = new AdministrationService(system);

            for (UserAccount user : service.visibleAccounts(account)) {
                // Enterprise admins manage operational users, not other admins.
                if (user.getRole().getType() == RoleType.ENTERPRISE_ADMIN) {
                    continue;
                }

                displayedAccounts.add(user);

                model.addRow(new Object[]{
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getOrganization().getName(),
                    user.getRole().getType(),
                    user.isActive() ? "Yes" : "No"
                });
            }
        }

        tblUserAccounts.setModel(model);
    }

    // Return the organization types supported by the current enterprise.
    private String[] getOrganizationTypes() {
        Enterprise enterprise = account.getEnterprise();

        if (enterprise instanceof FoodDonorEnterprise) {
            return new String[]{"Donor Management", "Food Preparation"};
        }

        if (enterprise instanceof FoodBankEnterprise) {
            return new String[]{"Food Intake", "Community Distribution"};
        }

        if (enterprise instanceof VolunteerLogisticsEnterprise) {
            return new String[]{"Dispatch", "Delivery"};
        }

        if (enterprise instanceof CityHealthDepartmentEnterprise) {
            return new String[]{"Donor Approval", "Safety & Inspection"};
        }

        return new String[0];
    }

    // Create the selected organization with its predefined operational roles.
    private Organization createOrganizationByType(String type) {
        Enterprise enterprise = account.getEnterprise();

        return switch (type) {
            case "Donor Management" ->
                new DonorManagementOrganization((FoodDonorEnterprise) enterprise);

            case "Food Preparation" ->
                new FoodPreparationOrganization((FoodDonorEnterprise) enterprise);

            case "Food Intake" ->
                new FoodIntakeOrganization((FoodBankEnterprise) enterprise);

            case "Community Distribution" ->
                new CommunityDistributionOrganization((FoodBankEnterprise) enterprise);

            case "Dispatch" ->
                new DispatchOrganization((VolunteerLogisticsEnterprise) enterprise);

            case "Delivery" ->
                new DeliveryOrganization((VolunteerLogisticsEnterprise) enterprise);

            case "Donor Approval" ->
                new DonorApprovalOrganization((CityHealthDepartmentEnterprise) enterprise);

            case "Safety & Inspection" ->
                new SafetyInspectionOrganization((CityHealthDepartmentEnterprise) enterprise);

            default ->
                throw new IllegalArgumentException("Invalid organization type.");
        };
    }

    // Retrieve the selected organization using its model row index.
    private Organization getSelectedOrganization() {
        int row = tblOrganizations.getSelectedRow();

        if (row == -1) {
            throw new IllegalArgumentException(
                    "Please select an organization first.");
        }

        int modelRow = tblOrganizations.convertRowIndexToModel(row);

        return displayedOrganizations.get(modelRow);
    }

    // Retrieve the selected account using its model row index.
    private UserAccount getSelectedAccount() {
        int row = tblUserAccounts.getSelectedRow();

        if (row == -1) {
            throw new IllegalArgumentException(
                    "Please select a user account first.");
        }

        int modelRow = tblUserAccounts.convertRowIndexToModel(row);

        return displayedAccounts.get(modelRow);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitle = new javax.swing.JLabel();
        lblEnterpriseTitle = new javax.swing.JLabel();
        lblNetworkTitle = new javax.swing.JLabel();
        lblEnterpriseName = new javax.swing.JLabel();
        lblNetworkName = new javax.swing.JLabel();
        lblManageOrganizations = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblOrganizations = new javax.swing.JTable();
        btnRefresh = new javax.swing.JButton();
        btnAddOrganization = new javax.swing.JButton();
        btnRenameOrganization = new javax.swing.JButton();
        btnDeleteOrganization = new javax.swing.JButton();
        lblManageUserAccounts = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblUserAccounts = new javax.swing.JTable();
        btnAddUser = new javax.swing.JButton();
        btnEditUser = new javax.swing.JButton();
        btnResetPassword = new javax.swing.JButton();
        btnDeleteUser = new javax.swing.JButton();
        btnManageProfile = new javax.swing.JButton();

        setBackground(new java.awt.Color(252, 232, 238));

        lblTitle.setFont(new java.awt.Font("Helvetica Neue", 1, 18)); // NOI18N
        lblTitle.setText("Enterprise Administration");

        lblEnterpriseTitle.setText("Enterprise:");

        lblNetworkTitle.setText("Network:");

        lblEnterpriseName.setText("-");

        lblNetworkName.setText("-");

        lblManageOrganizations.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblManageOrganizations.setText("Manage Organizations");

        tblOrganizations.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "Organization", "Roles"
            }
        ));
        jScrollPane1.setViewportView(tblOrganizations);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRefreshActionPerformed(evt);
            }
        });

        btnAddOrganization.setText("Add Organization");
        btnAddOrganization.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddOrganizationActionPerformed(evt);
            }
        });

        btnRenameOrganization.setText("Rename");
        btnRenameOrganization.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRenameOrganizationActionPerformed(evt);
            }
        });

        btnDeleteOrganization.setText("Delete");
        btnDeleteOrganization.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteOrganizationActionPerformed(evt);
            }
        });

        lblManageUserAccounts.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        lblManageUserAccounts.setText("Manage User Accounts");

        tblUserAccounts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Username", "Name", "Organization", "Role", "Active"
            }
        ));
        jScrollPane2.setViewportView(tblUserAccounts);

        btnAddUser.setText("Add User");
        btnAddUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddUserActionPerformed(evt);
            }
        });

        btnEditUser.setText("Edit User");
        btnEditUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditUserActionPerformed(evt);
            }
        });

        btnResetPassword.setText("Reset Password");
        btnResetPassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnResetPasswordActionPerformed(evt);
            }
        });

        btnDeleteUser.setText("Delete User");
        btnDeleteUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteUserActionPerformed(evt);
            }
        });

        btnManageProfile.setText("Manage Profile");
        btnManageProfile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageProfileActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblNetworkTitle)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblNetworkName, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(lblEnterpriseTitle)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(lblEnterpriseName, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(lblManageOrganizations))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 270, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnManageProfile)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                        .addComponent(btnRefresh)
                                        .addGap(20, 20, 20))))
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 589, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblManageUserAccounts)
                            .addComponent(lblTitle)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 589, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(156, 156, 156)
                        .addComponent(btnAddOrganization)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnRenameOrganization)
                        .addGap(18, 18, 18)
                        .addComponent(btnDeleteOrganization)))
                .addGap(0, 12, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(102, 102, 102)
                .addComponent(btnAddUser)
                .addGap(18, 18, 18)
                .addComponent(btnEditUser)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnResetPassword)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDeleteUser)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(lblTitle)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnRefresh, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblEnterpriseTitle)
                        .addComponent(lblEnterpriseName)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(btnManageProfile))
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblNetworkTitle)
                            .addComponent(lblNetworkName))))
                .addGap(12, 12, 12)
                .addComponent(lblManageOrganizations)
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddOrganization)
                    .addComponent(btnRenameOrganization)
                    .addComponent(btnDeleteOrganization))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblManageUserAccounts)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnAddUser)
                    .addComponent(btnEditUser)
                    .addComponent(btnResetPassword)
                    .addComponent(btnDeleteUser))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnManageProfileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageProfileActionPerformed
        // Reuse the shared profile dialog for the signed-in administrator.
        if (DonorProfileDialog.showDialog(this, account)) {
            populateEnterpriseInformation();
            populateUserAccounts();
        }
    }//GEN-LAST:event_btnManageProfileActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // Reload the enterprise information and both management tables.
        populateEnterpriseInformation();
        populateOrganizations();
        populateUserAccounts();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnAddOrganizationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddOrganizationActionPerformed
        // Allow the administrator to select a supported organization type.
        String[] types = getOrganizationTypes();

        String type = (String) JOptionPane.showInputDialog(
                this,
                "Select an organization type:",
                "Add Organization",
                JOptionPane.PLAIN_MESSAGE,
                null,
                types,
                types.length > 0 ? types[0] : null
        );

        if (type == null) {
            return;
        }

        // Request a name for the new organization.
        String name = JOptionPane.showInputDialog(
                this, "Enter organization name:", type);

        if (name == null) {
            return;
        }

        name = name.trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Organization name is required.");
            return;
        }

        // Prevent duplicate organization names within the enterprise.
        for (Organization org : account.getEnterprise().getOrganizations()) {
            if (org.getName().equalsIgnoreCase(name)) {
                JOptionPane.showMessageDialog(this,
                        "An organization with this name already exists.");
                return;
            }
        }

        try {
            AdministrationService service = new AdministrationService(system);

            Organization org = createOrganizationByType(type);
            service.createOrganization(account, org, name);

            populateOrganizations();

            JOptionPane.showMessageDialog(this,
                    "Organization created successfully.");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Cannot Create Organization",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnAddOrganizationActionPerformed

    private void btnRenameOrganizationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRenameOrganizationActionPerformed
            try {
                Organization org = getSelectedOrganization();

                // Display the current name as the default value.
                String name = JOptionPane.showInputDialog(
                        this, "Enter the new organization name:", org.getName());

                if (name == null) {
                    return;
                }

                name = name.trim();

                if (name.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Organization name is required.");
                }

                // Prevent duplicate names while excluding the selected organization.
                for (Organization existing : account.getEnterprise().getOrganizations()) {
                    if (existing != org && existing.getName().equalsIgnoreCase(name)) {
                        throw new IllegalArgumentException(
                                "An organization with this name already exists.");
                    }
                }

                AdministrationService service = new AdministrationService(system);
                service.renameOrganization(account, org, name);

                populateOrganizations();
                populateUserAccounts();

                JOptionPane.showMessageDialog(this,
                        "Organization renamed successfully.");

            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage(),
                        "Cannot Rename Organization",
                        JOptionPane.ERROR_MESSAGE);
            }
    }//GEN-LAST:event_btnRenameOrganizationActionPerformed

    private void btnDeleteOrganizationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteOrganizationActionPerformed
        try {
            Organization org = getSelectedOrganization();

            // Confirm deletion before modifying the enterprise.
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete " + org.getName() + "?",
                    "Delete Organization",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            AdministrationService service = new AdministrationService(system);
            service.deleteOrganization(account, org);

            populateOrganizations();
            populateUserAccounts();

            JOptionPane.showMessageDialog(this,
                    "Organization deleted successfully.");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Cannot Delete Organization",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnDeleteOrganizationActionPerformed

    private void btnAddUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddUserActionPerformed
        // Ensure an organization exists before creating an account.
        if (displayedOrganizations.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Create an organization before adding a user.");
            return;
        }

        // Display organizations belonging to the current enterprise.
        JComboBox<String> cmbOrganization = new JComboBox<>();

        for (Organization org : displayedOrganizations) {
            cmbOrganization.addItem(org.getName());
        }

        JComboBox<RoleType> cmbRole = new JComboBox<>();

        // Update available roles whenever the selected organization changes.
        Runnable updateRoles = () -> {
            cmbRole.removeAllItems();

            int index = cmbOrganization.getSelectedIndex();

            if (index >= 0) {
                Organization org = displayedOrganizations.get(index);

                for (RoleType role : org.getSupportedRoles()) {
                    cmbRole.addItem(role);
                }
            }
        };

        cmbOrganization.addActionListener(e -> updateRoles.run());
        updateRoles.run();

        // Create fields for the new account.
        JTextField txtUsername = new JTextField();
        JTextField txtName = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtPhone = new JTextField();
        JPasswordField txtPassword = new JPasswordField();

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

        panel.add(new JLabel("Organization:"));
        panel.add(cmbOrganization);

        panel.add(new JLabel("Role:"));
        panel.add(cmbRole);

        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);

        panel.add(new JLabel("Full Name:"));
        panel.add(txtName);

        panel.add(new JLabel("Email:"));
        panel.add(txtEmail);

        panel.add(new JLabel("Phone:"));
        panel.add(txtPhone);

        panel.add(new JLabel("Password:"));
        panel.add(txtPassword);

        // Allow the administrator to correct invalid inputs without losing entered details.
        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Add User Account",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            char[] password = txtPassword.getPassword();

            try {
                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                Organization org = displayedOrganizations.get(
                        cmbOrganization.getSelectedIndex());

                RoleType role = (RoleType) cmbRole.getSelectedItem();

                // Validate profile information using the shared model.
                UserProfile profile = new UserProfile(
                        txtName.getText(),
                        txtEmail.getText(),
                        txtPhone.getText());

                // Create the account through the permission-checked service.
                AdministrationService service = new AdministrationService(system);

                service.createAccount(
                        account,
                        txtUsername.getText().trim(),
                        password,
                        profile,
                        role,
                        org);

            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage()
                        + "\n\nYour entered information has been retained."
                        + "\nPlease reenter your password for security.",
                        "Cannot Create User",
                        JOptionPane.ERROR_MESSAGE);

                // Reopen the dialog so the administrator can correct the input.
                continue;

            } finally {
                // Clear temporary password data after every attempt.
                Arrays.fill(password, '\0');
                txtPassword.setText("");
            }

            populateUserAccounts();

            JOptionPane.showMessageDialog(this,
                    "User account created successfully.");

            // Exit the retry loop after successful account creation.
            return;
        }
    }//GEN-LAST:event_btnAddUserActionPerformed

    private void btnEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditUserActionPerformed
        try {
            UserAccount target = getSelectedAccount();
            UserProfile currentProfile = target.getProfile();

            // Display existing profile information for editing.
            JTextField txtName = new JTextField(currentProfile.getName());
            JTextField txtEmail = new JTextField(currentProfile.getEmail());
            JTextField txtPhone = new JTextField(currentProfile.getPhone());

            JCheckBox chkActive = new JCheckBox("Active", target.isActive());

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

            // Account identity and organization remain unchanged.
            panel.add(new JLabel("Username:"));
            panel.add(new JLabel(target.getUsername()));

            panel.add(new JLabel("Organization:"));
            panel.add(new JLabel(target.getOrganization().getName()));

            panel.add(new JLabel("Full Name:"));
            panel.add(txtName);

            panel.add(new JLabel("Email:"));
            panel.add(txtEmail);

            panel.add(new JLabel("Phone:"));
            panel.add(txtPhone);

            panel.add(new JLabel("Account Status:"));
            panel.add(chkActive);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Edit User Account",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            // Validate the updated profile before saving any changes.
            UserProfile updatedProfile = new UserProfile(
                    txtName.getText(),
                    txtEmail.getText(),
                    txtPhone.getText());

            AdministrationService service = new AdministrationService(system);

            service.updateAccount(
                    account,
                    target,
                    updatedProfile,
                    chkActive.isSelected());

            populateUserAccounts();

            JOptionPane.showMessageDialog(this,
                    "User account updated successfully.");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Cannot Update User",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEditUserActionPerformed

    private void btnResetPasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResetPasswordActionPerformed
        try {
            UserAccount target = getSelectedAccount();

            // Request and confirm the new password.
            JPasswordField txtPassword = new JPasswordField(20);
            JPasswordField txtConfirmPassword = new JPasswordField(20);

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

            panel.add(new JLabel("Username:"));
            panel.add(new JLabel(target.getUsername()));

            panel.add(new JLabel("New Password:"));
            panel.add(txtPassword);

            panel.add(new JLabel("Confirm Password:"));
            panel.add(txtConfirmPassword);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    panel,
                    "Reset Password",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            char[] password = txtPassword.getPassword();
            char[] confirmation = txtConfirmPassword.getPassword();

            try {
                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                // Ensure both password entries match.
                if (password.length == 0) {
                    throw new IllegalArgumentException(
                            "New password is required.");
                }

                if (!Arrays.equals(password, confirmation)) {
                    throw new IllegalArgumentException(
                            "Passwords do not match.");
                }

                // Reset the credential through the authorized service.
                AdministrationService service = new AdministrationService(system);
                service.resetPassword(account, target, password);

                JOptionPane.showMessageDialog(this,
                        "Password reset successfully.");

            } finally {
                // Clear temporary password data for security.
                Arrays.fill(password, '\0');
                Arrays.fill(confirmation, '\0');

                txtPassword.setText("");
                txtConfirmPassword.setText("");
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Cannot Reset Password",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnResetPasswordActionPerformed

    private void btnDeleteUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteUserActionPerformed
        try {
            UserAccount target = getSelectedAccount();

            // Confirm account deletion before modifying the system.
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to delete "
                            + target.getDisplayName()
                            + " (" + target.getUsername() + ")?",
                    "Delete User Account",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            // Delete the account through the permission-checked service.
            AdministrationService service = new AdministrationService(system);
            service.deleteAccount(account, target);

            populateUserAccounts();

            JOptionPane.showMessageDialog(this,
                    "User account deleted successfully.");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Cannot Delete User",
                    JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnDeleteUserActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddOrganization;
    private javax.swing.JButton btnAddUser;
    private javax.swing.JButton btnDeleteOrganization;
    private javax.swing.JButton btnDeleteUser;
    private javax.swing.JButton btnEditUser;
    private javax.swing.JButton btnManageProfile;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnRenameOrganization;
    private javax.swing.JButton btnResetPassword;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblEnterpriseName;
    private javax.swing.JLabel lblEnterpriseTitle;
    private javax.swing.JLabel lblManageOrganizations;
    private javax.swing.JLabel lblManageUserAccounts;
    private javax.swing.JLabel lblNetworkName;
    private javax.swing.JLabel lblNetworkTitle;
    private javax.swing.JLabel lblTitle;
    private javax.swing.JTable tblOrganizations;
    private javax.swing.JTable tblUserAccounts;
    // End of variables declaration//GEN-END:variables

}
