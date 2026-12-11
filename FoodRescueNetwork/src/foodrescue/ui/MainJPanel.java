package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.service.AuthenticationService;
import foodrescue.service.AuthenticationService.SignInResult;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.net.URL;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 *
 * @author junyaoxu
 */
public final class MainJPanel extends JPanel {

    private static final Color BUTTON_GREEN = new Color(0x285447);
    private static final Color CURRENT_PAGE_GREEN = new Color(0x456F5F);

    // Everyone in this session uses the same data when they switch accounts.
    private final EcoSystem system;
    private final AuthenticationService authentication;
    private final JLabel sessionRole = new JLabel("", JLabel.CENTER);
    private JPanel activeArea;
    private JPanel sharedView;

    public MainJPanel() {
        this(new EcoSystem());
    }

    public MainJPanel(EcoSystem system) {
        this.system = system;
        authentication = new AuthenticationService(system);
        initComponents();
        workAreaContainer.add(createLogoLabel(400), "loginLogo");
        styleSessionSidebar();
        showLogin();
    }

    // Both screens use the same logo. The sidebar just needs a smaller copy.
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

    /*
     * NOTE: Why the sidebar doesn't have its own Design form
     *
     * The login box and the sidebar are both in this form. In Design view,
     * controlsPanel has two cards: loginPanel and sessionPanel. I laid out
     * the login box in Design view. For the sidebar, I only placed the
     * buttons and the username label there. This method arranges and
     * colors them when the app runs, so the sidebar looks plain in
     * Design view. That's expected.
     *
     * I didn't give the sidebar its own form because its buttons control
     * this panel. They switch the page on the right and sign you out.
     * If they lived in another form, that form would have to call back
     * into MainJPanel for every click. Most of the sidebar also changes
     * after sign-in: the role, the username, Work queue vs. Account
     * directory, and the highlight. Design view can't set those ahead
     * of time anyway.
     *
     * If you want to change how the sidebar looks, change it here.
     * Layout or colors set on sessionPanel in Design view get replaced
     * when this method runs.
     */
    private void styleSessionSidebar() {
        sessionPanel.setLayout(new GridBagLayout());
        sessionPanel.setBackground(new Color(0xDDE7DD));
        sessionPanel.setBorder(BorderFactory.createEmptyBorder(20, 16, 12, 16));

        // Put the role above the username so it's easy to see who you're signed in as.
        sessionRole.setFont(signedInAs.getFont().deriveFont(Font.BOLD, 17f));
        sessionRole.setForeground(new Color(31, 64, 50));
        signedInAs.setHorizontalAlignment(JLabel.CENTER);
        signedInAs.setFont(signedInAs.getFont().deriveFont(Font.PLAIN, 13f));

        GridBagConstraints row = new GridBagConstraints();
        row.gridx = 0;
        row.gridy = 0;
        row.weightx = 1;
        row.fill = GridBagConstraints.HORIZONTAL;
        sessionPanel.add(sessionRole, row);

        row.gridy++;
        row.insets = new Insets(3, 0, 8, 0);
        sessionPanel.add(signedInAs, row);

        // Use one column so even the longer Account directory button lines up.
        row.insets = new Insets(6, 0, 0, 0);
        for (JButton button : new JButton[]{workAreaButton, sharedViewButton, signOut}) {
            row.gridy++;
            button.setPreferredSize(new Dimension(168, 34));
            button.setOpaque(true);
            button.setBackground(BUTTON_GREEN);
            button.setForeground(Color.WHITE);
            button.setBorder(BorderFactory.createLineBorder(BUTTON_GREEN));
            // Some looks make every button bold. Start plain so only the current page is bold.
            button.setFont(button.getFont().deriveFont(Font.PLAIN));
            sessionPanel.add(button, row);
        }

        row.gridy++;
        row.insets = new Insets(25, 0, 0, 0);
        sessionPanel.add(createLogoLabel(160), row);

        // Leave extra space below the logo when the window gets taller.
        row.gridy++;
        row.weighty = 1;
        row.insets = new Insets(0, 0, 0, 0);
        sessionPanel.add(Box.createVerticalGlue(), row);
    }

    private void showLogin() {
        // The next person gets their own pages, even if they have the same role.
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
        showContent("loginLogo");

        if (getRootPane() != null) {
            getRootPane().setDefaultButton(signIn);
        }
        workAreaContainer.revalidate();
        workAreaContainer.repaint();
        SwingUtilities.invokeLater(username::requestFocusInWindow);
    }

    private void authenticate() {
        // Ignore extra clicks while the first sign-in is running.
        if (!signIn.isEnabled()) {
            return;
        }

        String name = username.getText();
        char[] secret = password.getPassword();
        password.setText("");
        signIn.setEnabled(false);
        username.setEnabled(false);
        password.setEnabled(false);

        // Check the password in the background so the window stays responsive.
        new SwingWorker<SignInResult, Void>() {
            @Override
            protected SignInResult doInBackground() {
                try {
                    return authentication.signIn(name, secret);
                } finally {
                    // Clear our copy of the password as soon as the check finishes.
                    Arrays.fill(secret, '\0');
                }
            }

            @Override
            protected void done() {
                signIn.setEnabled(true);
                username.setEnabled(true);
                password.setEnabled(true);
                try {
                    SignInResult result = get();
                    if (result instanceof SignInResult.SignedIn success) {
                        openArea(success.account());
                    } else {
                        // Only a correct password should reveal that an account is deactivated.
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

        // Admins use the second button for the account directory. Other roles use the queue.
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

        // Enter belongs to the open page once the sign-in form is hidden.
        if (getRootPane() != null) {
            getRootPane().setDefaultButton(null);
        }
    }

    // The highlight follows whatever page is open. Work area lights up right
    // after sign in. Work queue stays lit while you look at a request's
    // details, because the details page opens inside the queue.
    private void showContent(String name) {
        ((CardLayout) workAreaContainer.getLayout()).show(workAreaContainer, name);

        stylePageButton(workAreaButton, activeArea != null && activeArea.isVisible());
        stylePageButton(sharedViewButton, sharedView != null && sharedView.isVisible());
    }

    private void stylePageButton(JButton button, boolean current) {
        // Bold text makes the current page easy to spot even when the greens look similar.
        button.setBackground(current ? CURRENT_PAGE_GREEN : BUTTON_GREEN);
        button.setFont(button.getFont().deriveFont(current ? Font.BOLD : Font.PLAIN));
    }

    @Override
    public void addNotify() {
        super.addNotify();
        // The window can attach this panel after showLogin has already run.
        if (getRootPane() != null && activeArea == null) {
            getRootPane().setDefaultButton(signIn);
        }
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

        loginPanel.setBackground(new java.awt.Color(45, 89, 74));

        usernameLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        usernameLabel.setForeground(new java.awt.Color(231, 240, 231));
        usernameLabel.setLabelFor(username);
        usernameLabel.setText("Username");

        username.setColumns(15);

        passwordLabel.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        passwordLabel.setForeground(new java.awt.Color(231, 240, 231));
        passwordLabel.setLabelFor(password);
        passwordLabel.setText("Password");

        password.setColumns(15);

        signIn.setBackground(new java.awt.Color(45, 89, 74));
        signIn.setFont(new java.awt.Font("Helvetica Neue", 1, 13)); // NOI18N
        signIn.setForeground(new java.awt.Color(255, 255, 255));
        signIn.setText("Sign in");
        signIn.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(150, 176, 161)));
        signIn.setOpaque(true);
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
                .addGroup(loginPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(signIn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(usernameLabel, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(username)
                    .addComponent(passwordLabel, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(password))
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
                .addGap(18, 18, 18)
                .addComponent(signIn, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(324, Short.MAX_VALUE))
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

        workAreaContainer.setBackground(new java.awt.Color(238, 242, 234));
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
        // Requests may have changed while the user was in their work area.
        if (sharedView instanceof QueueJPanel queue) {
            queue.refresh();
        }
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
