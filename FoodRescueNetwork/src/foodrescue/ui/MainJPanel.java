package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.service.AuthenticationService;
import java.awt.CardLayout;
import java.util.Arrays;
import foodrescue.service.AuthenticationService.SignInResult;
import java.util.concurrent.ExecutionException;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.GroupLayout;
import javax.swing.LayoutStyle;

/** The application owns one EcoSystem for the lifetime of this panel, across logins. */
public final class MainJPanel extends JPanel {
    private final EcoSystem system;
    private final AuthenticationService authentication;
    private JPanel activeArea;
    private JPanel sharedView;

    public MainJPanel() {
        this(new EcoSystem());
    }

    private final javax.swing.JLabel sessionRole
            = new javax.swing.JLabel("", javax.swing.SwingConstants.CENTER);

    public MainJPanel(EcoSystem system) {
        this.system = system;
        authentication = new AuthenticationService(system);
        initComponents();
        workAreaContainer.add(createLogoLabel(400), "loginLogo");
        styleSessionSidebar();
        showLogin();
    }

    private JLabel createLogoLabel(int width) {
        JLabel label = new JLabel("", JLabel.CENTER);
        URL url = getClass().getResource("/foodrescue/resources/logo.png");
        if (url == null) {
            label.setText("Food Rescue Network");
            return label;
        }

        ImageIcon original = new ImageIcon(url);
        Image scaled = original.getImage().getScaledInstance(width, -1, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(scaled));
        return label;
    }

    
    // Display the Food Rescue Network logo on the login screen.
    private void initializeLogo() {
        JLabel logoLabel = new JLabel();
        logoLabel.setHorizontalAlignment(JLabel.CENTER);
        logoLabel.setVerticalAlignment(JLabel.CENTER);

        URL logoUrl = getClass().getResource(
                "/foodrescue/resources/logo.png");

        if (logoUrl != null) {
            ImageIcon original = new ImageIcon(logoUrl);

            int width = 400;
            int height = (int) ((double) original.getIconHeight()
                    / original.getIconWidth() * width);

            Image scaled = original.getImage().getScaledInstance(
                    width, height, Image.SCALE_SMOOTH);

            logoLabel.setIcon(new ImageIcon(scaled));
        } else {
            logoLabel.setText("Food Rescue Network");
        }

        workAreaContainer.add(logoLabel, "loginLogo");
    }
    
    // Display a smaller logo in the sidebar after login.
    private void initializeSidebarLogo() {
        JLabel sidebarLogo = new JLabel();
        sidebarLogo.setHorizontalAlignment(JLabel.CENTER);

        URL logoUrl = getClass().getResource(
                "/foodrescue/resources/logo.png");

        if (logoUrl == null) {
            return;
        }

        ImageIcon original = new ImageIcon(logoUrl);

        int width = 160;
        int height = (int) ((double) original.getIconHeight()
                / original.getIconWidth() * width);

        Image scaled = original.getImage().getScaledInstance(
                width, height, Image.SCALE_SMOOTH);

        sidebarLogo.setIcon(new ImageIcon(scaled));

        GroupLayout layout = new GroupLayout(sessionPanel);
        sessionPanel.setLayout(layout);

        layout.setHorizontalGroup(
            layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(
                        GroupLayout.Alignment.LEADING)
                    .addComponent(signedInAs)
                    .addComponent(workAreaButton)
                    .addComponent(sharedViewButton)
                    .addComponent(signOut)
                    .addComponent(sidebarLogo))
                .addContainerGap()
        );

        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(signedInAs)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(workAreaButton)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sharedViewButton)
                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(signOut)
                .addGap(25)
                .addComponent(sidebarLogo)
                .addContainerGap(0, Short.MAX_VALUE)
        );
    }

    private void styleSessionSidebar() {
        sessionPanel.setLayout(new java.awt.GridBagLayout());
        sessionPanel.setBackground(new java.awt.Color(0xDDE7DD));
        sessionPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 16, 12, 16));

        java.awt.Color buttonGreen = new java.awt.Color(0x285447);
        for (var button : new javax.swing.JButton[]{workAreaButton, sharedViewButton, signOut}) {
            button.setBackground(buttonGreen);
            button.setForeground(java.awt.Color.WHITE);
            button.setOpaque(true);
            button.setBorder(javax.swing.BorderFactory.createLineBorder(buttonGreen));
        }

        sessionRole.setFont(signedInAs.getFont().deriveFont(java.awt.Font.BOLD, 17f));
        sessionRole.setForeground(new java.awt.Color(31, 64, 50));
        signedInAs.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        signedInAs.setFont(signedInAs.getFont().deriveFont(java.awt.Font.PLAIN, 13f));

        java.awt.GridBagConstraints row = new java.awt.GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.fill = java.awt.GridBagConstraints.HORIZONTAL;
        sessionPanel.add(sessionRole, row);

        row.gridy++;
        row.insets = new java.awt.Insets(3, 0, 8, 0);
        sessionPanel.add(signedInAs, row);

        row.insets = new java.awt.Insets(6, 0, 0, 0);
        for (var button : new javax.swing.JButton[]{workAreaButton, sharedViewButton, signOut}) {
            row.gridy++;
            button.setPreferredSize(new java.awt.Dimension(168, 34));
            sessionPanel.add(button, row);
        }

        row.gridy++;
        row.insets = new java.awt.Insets(25, 0, 0, 0);
        sessionPanel.add(createLogoLabel(160), row);

        row.gridy++;
        row.weighty = 1;
        row.insets = new java.awt.Insets(0, 0, 0, 0);
        sessionPanel.add(javax.swing.Box.createVerticalGlue(), row);
    }

    private void showLogin() {
        if (activeArea != null) {
            workAreaContainer.remove(activeArea);
            workAreaContainer.remove(sharedView);
            activeArea = null;
            sharedView = null;
        }
        username.setText("");
        password.setText("");
        sessionRole.setText("");
        signedInAs.setText("");
        ((CardLayout) controlsPanel.getLayout()).show(controlsPanel, "loginPanel");
        if (getRootPane() != null) getRootPane().setDefaultButton(signIn);
        
        showContent("loginLogo");
        
        workAreaContainer.revalidate();
        workAreaContainer.repaint();
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private void authenticate() {
        if (!signIn.isEnabled()) return;
        String name = username.getText();
        char[] secret = password.getPassword();
        password.setText("");
        signIn.setEnabled(false);
        username.setEnabled(false);
        password.setEnabled(false);
        new SwingWorker<SignInResult, Void>() {
            @Override
            protected SignInResult doInBackground() {
                try {
                    return authentication.signIn(name, secret);
                } finally {
                    Arrays.fill(secret, '\0');
                }
            }

            @Override protected void done() {
                signIn.setEnabled(true);
                username.setEnabled(true);
                password.setEnabled(true);
                try {
                    SignInResult result = get();
                    if (result instanceof SignInResult.SignedIn success) {
                        openArea(success.account());
                    } else {
                        String message = result == SignInResult.Failure.DEACTIVATED
                                ? "This account is deactivated. Contact your administrator."
                                : "Check your username and password.";
                        Dialogs.warning(MainJPanel.this, "Sign-in failed", message);
                        password.requestFocusInWindow();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Dialogs.error(MainJPanel.this, "Sign-in failed", "Sign-in could not be completed.");
                }
            }
        }.execute();
    }

    private void openArea(UserAccount account) {
        activeArea = account.getRole().createWorkArea(system, account);
        RoleType role = account.getRole().getType();
        boolean admin = role == RoleType.SYSTEM_ADMIN || role == RoleType.ENTERPRISE_ADMIN;
        sharedView = admin ? new DirectoryJPanel(system, account) : new QueueJPanel(account);
        sharedViewButton.setText(admin ? "Account directory" : "Work queue");
        workAreaContainer.add(activeArea, "workArea");
        workAreaContainer.add(sharedView, "sharedView");
        sessionRole.setText(account.getRole().getName());
        signedInAs.setText(account.getUsername());
        ((CardLayout) controlsPanel.getLayout()).show(controlsPanel, "sessionPanel");
        showContent("workArea");
        if (getRootPane() != null) getRootPane().setDefaultButton(null);
    }

    private void showContent(String name) {
        ((CardLayout) workAreaContainer.getLayout()).show(workAreaContainer, name);
    }

    @Override public void addNotify() {
        super.addNotify();
        if (getRootPane() != null && activeArea == null) getRootPane().setDefaultButton(signIn);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        controlsPanel = new javax.swing.JPanel();
        loginPanel = new javax.swing.JPanel();
        usernameLabel = new javax.swing.JLabel();
        username = new javax.swing.JTextField();
        passwordLabel = new javax.swing.JLabel();
        password = new javax.swing.JPasswordField();
        signIn = new javax.swing.JButton();
        sessionPanel = new javax.swing.JPanel();
        signedInAs = new javax.swing.JLabel();
        workAreaButton = new javax.swing.JButton();
        sharedViewButton = new javax.swing.JButton();
        signOut = new javax.swing.JButton();
        workAreaContainer = new javax.swing.JPanel();

        setLayout(new java.awt.BorderLayout());

        controlsPanel.setLayout(new java.awt.CardLayout());

        loginPanel.setBackground(new java.awt.Color(40, 119, 91));

        usernameLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        usernameLabel.setLabelFor(username);
        usernameLabel.setText("Username");

        username.setColumns(15);

        passwordLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        passwordLabel.setLabelFor(password);
        passwordLabel.setText("Password");

        password.setColumns(15);

        signIn.setText("Sign in");
        signIn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signInActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout loginPanelLayout = new javax.swing.GroupLayout(loginPanel);
        loginPanel.setLayout(loginPanelLayout);
        loginPanelLayout.setHorizontalGroup(
            loginPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(loginPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(loginPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(usernameLabel)
                    .addComponent(username, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(passwordLabel)
                    .addComponent(password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(signIn))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        loginPanelLayout.setVerticalGroup(
            loginPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(loginPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(usernameLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(username, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(passwordLabel)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(password, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(signIn)
                .addContainerGap(341, Short.MAX_VALUE))
        );

        controlsPanel.add(loginPanel, "loginPanel");

        signedInAs.setText("Signed in");

        workAreaButton.setText("Work area");
        workAreaButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                workAreaButtonActionPerformed(evt);
            }
        });

        sharedViewButton.setText("Work queue");
        sharedViewButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sharedViewButtonActionPerformed(evt);
            }
        });

        signOut.setText("Sign out");
        signOut.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                signOutActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout sessionPanelLayout = new javax.swing.GroupLayout(sessionPanel);
        sessionPanel.setLayout(sessionPanelLayout);
        sessionPanelLayout.setHorizontalGroup(
            sessionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sessionPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(sessionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(signedInAs)
                    .addComponent(workAreaButton)
                    .addComponent(sharedViewButton)
                    .addComponent(signOut))
                .addContainerGap(85, Short.MAX_VALUE))
        );
        sessionPanelLayout.setVerticalGroup(
            sessionPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sessionPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(signedInAs)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(workAreaButton)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sharedViewButton)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(signOut)
                .addContainerGap(364, Short.MAX_VALUE))
        );

        controlsPanel.add(sessionPanel, "sessionPanel");

        add(controlsPanel, java.awt.BorderLayout.WEST);

        workAreaContainer.setLayout(new java.awt.CardLayout());
        add(workAreaContainer, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void signInActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signInActionPerformed
        authenticate();
    }//GEN-LAST:event_signInActionPerformed

    private void workAreaButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_workAreaButtonActionPerformed
        showContent("workArea");
    }//GEN-LAST:event_workAreaButtonActionPerformed

    private void sharedViewButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sharedViewButtonActionPerformed
        if (sharedView instanceof QueueJPanel queue) queue.refresh();
        showContent("sharedView");
    }//GEN-LAST:event_sharedViewButtonActionPerformed

    private void signOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_signOutActionPerformed
        showLogin();
    }//GEN-LAST:event_signOutActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel controlsPanel;
    private javax.swing.JPanel loginPanel;
    private javax.swing.JPasswordField password;
    private javax.swing.JLabel passwordLabel;
    private javax.swing.JPanel sessionPanel;
    private javax.swing.JButton sharedViewButton;
    private javax.swing.JButton signIn;
    private javax.swing.JButton signOut;
    private javax.swing.JLabel signedInAs;
    private javax.swing.JTextField username;
    private javax.swing.JLabel usernameLabel;
    private javax.swing.JButton workAreaButton;
    private javax.swing.JPanel workAreaContainer;
    // End of variables declaration//GEN-END:variables
}
