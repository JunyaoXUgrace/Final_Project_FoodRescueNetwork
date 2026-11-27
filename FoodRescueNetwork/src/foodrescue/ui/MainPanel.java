package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.UserAccount;
import foodrescue.service.AuthenticationService;
import java.awt.*;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** The application owns one EcoSystem for the lifetime of this panel, across logins. */
public final class MainPanel extends JPanel {
    private final EcoSystem system;
    private final AuthenticationService authentication;
    private final JPanel right = new JPanel(new CardLayout());
    private final JPanel sidebar = Theme.column(Theme.SIDEBAR);
    private final JTextField username = new JTextField(15);
    private final JPasswordField password = new JPasswordField(15);
    private final JButton signIn = Theme.primary("Sign in");
    private JPanel activeArea;

    public MainPanel(EcoSystem system) {
        this.system = system;
        authentication = new AuthenticationService(system);
        setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(28, 20, 20, 20));
        sidebar.setPreferredSize(new Dimension(230, 450));
        add(sidebar, BorderLayout.WEST);
        right.add(welcome(), "welcome");
        add(right, BorderLayout.CENTER);
        signIn.addActionListener(event -> authenticate());
        showLogin();
    }

    private JPanel welcome() {
        JPanel page = Theme.column(Theme.PAPER);
        page.setBorder(new EmptyBorder(35, 34, 25, 34));
        if (system.getNetworks().isEmpty()) {
            page.add(Theme.label("No networks configured", 24, true, Theme.INK));
            return page;
        }
        Network network = system.getNetworks().get(0);
        page.add(Theme.label(network.getName(), 29, true, Theme.INK));
        page.add(Box.createVerticalStrut(6));
        page.add(Theme.label("Participating enterprises", 15, false, Theme.MUTED));
        page.add(Box.createVerticalStrut(20));
        for (Enterprise enterprise : network.getEnterprises()) {
            JPanel row = Theme.column(Color.WHITE);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.GREEN),
                    new EmptyBorder(11, 15, 11, 15)));
            row.add(Theme.label(enterprise.getName(), 17, true, Theme.INK));
            row.add(Box.createVerticalStrut(4));
            String organizations = enterprise.getOrganizations().stream()
                    .map(Organization::getName).collect(Collectors.joining("   /   "));
            row.add(Theme.label(organizations, 13, false, Theme.MUTED));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            page.add(row);
            page.add(Box.createVerticalStrut(9));
        }
        return page;
    }

    private void sidebarHeader() {
        sidebar.removeAll();
        sidebar.add(Theme.label("Food Rescue", 24, true, Theme.GREEN));
        sidebar.add(Theme.label("Network", 24, true, Theme.GREEN));
        sidebar.add(Box.createVerticalStrut(32));
    }

    private void addField(String caption, JTextField field) {
        JLabel label = Theme.label(caption, 13, true, Theme.INK);
        label.setLabelFor(field);
        sidebar.add(label);
        sidebar.add(Box.createVerticalStrut(5));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(field);
        sidebar.add(Box.createVerticalStrut(14));
    }

    private void showLogin() {
        if (activeArea != null) {
            right.remove(activeArea);
            activeArea = null;
        }
        sidebarHeader();
        username.setText("");
        password.setText("");
        addField("Username", username);
        addField("Password", password);
        sidebar.add(signIn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(Theme.label("Demo accounts in README.md", 12, false, Theme.MUTED));
        if (getRootPane() != null) getRootPane().setDefaultButton(signIn);
        ((CardLayout) right.getLayout()).show(right, "welcome");
        refreshSidebar();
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
        new SwingWorker<Optional<UserAccount>, Void>() {
            @Override protected Optional<UserAccount> doInBackground() {
                try {
                    return authentication.authenticate(name, secret);
                } finally {
                    Arrays.fill(secret, '\0');
                }
            }

            @Override protected void done() {
                signIn.setEnabled(true);
                username.setEnabled(true);
                password.setEnabled(true);
                try {
                    Optional<UserAccount> result = get();
                    if (result.isPresent()) {
                        openArea(result.get());
                    } else {
                        Dialogs.warning(MainPanel.this, "Sign-in failed", "Check your username and password.");
                        password.requestFocusInWindow();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Dialogs.error(MainPanel.this, "Sign-in failed", "Sign-in could not be completed.");
                }
            }
        }.execute();
    }

    private void openArea(UserAccount account) {
        activeArea = account.getRole().createWorkArea(system, account);
        right.add(activeArea, "workspace");
        ((CardLayout) right.getLayout()).show(right, "workspace");
        sidebarHeader();
        sidebar.add(Theme.label("Signed in as", 13, false, Theme.MUTED));
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(Theme.label(account.getUsername(), 16, true, Theme.INK));
        sidebar.add(Box.createVerticalGlue());
        JButton logout = new JButton("Sign out");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.addActionListener(event -> showLogin());
        sidebar.add(logout);
        if (getRootPane() != null) getRootPane().setDefaultButton(null);
        refreshSidebar();
    }

    private void refreshSidebar() {
        sidebar.revalidate();
        sidebar.repaint();
        right.revalidate();
        right.repaint();
    }

    @Override public void addNotify() {
        super.addNotify();
        if (getRootPane() != null && activeArea == null) getRootPane().setDefaultButton(signIn);
    }
}
