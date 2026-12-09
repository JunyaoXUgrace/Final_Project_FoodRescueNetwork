package foodrescue.ui.admin;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.Network;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.UserProfile;
import foodrescue.service.AdministrationService;
import foodrescue.ui.Dialogs;
import java.awt.BorderLayout;
import foodrescue.ui.Theme;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * Primary Owner: Neelaveni Ambati. The System Admin manages the login of each
 * enterprise's administrator here; each Enterprise Admin then manages their own
 * enterprise's users. All rules live in AdministrationService.
 */
public final class EnterpriseAdminsJPanel extends JPanel {

    private static final Color MUTED = Theme.MUTED;
    private static final Color GOOD = new Color(0x1B6E3C);

    private final EcoSystem system;
    private final UserAccount account;
    private final AdministrationService admin;
    /**
     * Where success messages go. The System Admin screen shows them on its one
     * status line.
     */
    private final Consumer<String> statusSink;

    private List<UserAccount> admins = List.of();
    private List<Enterprise> enterprises = List.of();

    private final JTable table = new JTable(new DefaultTableModel(
            new String[]{"Username", "Name", "Email", "Phone", "Enterprise", "Network", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    });
    private final JLabel count = muted(" ");
    private final JLabel mode = new JLabel(" ");
    private final JLabel status = new JLabel(" ");
    private final JComboBox<String> cmbEnterprise = new JComboBox<>();
    private final JTextField txtUsername = new JTextField(18);
    private final JTextField txtName = new JTextField(18);
    private final JTextField txtEmail = new JTextField(18);
    private final JTextField txtPhone = new JTextField(14);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JPasswordField txtConfirm = new JPasswordField(18);
    private final JCheckBox chkActive = new JCheckBox("Account is active", true);
    private final JLabel hint = muted(" ");
    private final JButton btnAdd = new JButton("Add Administrator");
    private final JButton btnSave = new JButton("Save Changes");
    private final JButton btnReset = new JButton("Reset Password");
    private final JButton btnDelete = new JButton("Delete Selected");

    public EnterpriseAdminsJPanel() {
        this(null, null);
    }

    public EnterpriseAdminsJPanel(EcoSystem system, UserAccount account) {
        this(system, account, null);
    }

    /**
     * With a status sink, messages appear on the parent's status line and this
     * panel shows none of its own.
     */
    public EnterpriseAdminsJPanel(EcoSystem system, UserAccount account, Consumer<String> statusSink) {
        this.system = system;
        this.account = account;
        this.statusSink = statusSink;
        this.admin = system == null ? null : new AdministrationService(system);
        build();
        refresh();
        Theme.apply(this);
    }

    // ------------------------------------------------------------------ layout
    private void build() {
        setLayout(new BorderLayout());
        ScrollableContent content = new ScrollableContent(new BorderLayout(0, 10));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JScrollPane pageScroll = new JScrollPane(content);
        pageScroll.setBorder(BorderFactory.createEmptyBorder());
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(pageScroll, BorderLayout.CENTER);

        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillForm();
            }
        });

        JPanel listing = titled("Enterprise administrator accounts");
        listing.setLayout(new BorderLayout(0, 6));
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(700, 180));
        listing.add(tableScroll, BorderLayout.CENTER);
        listing.add(count, BorderLayout.SOUTH);
        content.add(listing, BorderLayout.CENTER);

        JPanel form = titled("Account details");
        form.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 4;
        mode.setFont(mode.getFont().deriveFont(Font.BOLD));
        form.add(mode, c);
        c.gridwidth = 1;
        row(form, c, 1, "Enterprise:", cmbEnterprise, "Username:", txtUsername);
        row(form, c, 2, "Full name:", txtName, "Email:", txtEmail);
        row(form, c, 3, "Phone:", txtPhone, "", chkActive);
        row(form, c, 4, "Password:", txtPassword, "Confirm password:", txtConfirm);
        c.gridx = 0;
        c.gridy = 5;
        c.gridwidth = 4;
        form.add(hint, c);
        btnAdd.addActionListener(e -> add());
        btnSave.addActionListener(e -> save());
        btnReset.addActionListener(e -> resetPassword());
        btnDelete.addActionListener(e -> delete());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        buttons.add(btnAdd);
        buttons.add(btnSave);
        buttons.add(btnReset);
        buttons.add(btnDelete);
        buttons.add(button("Clear Form", e -> clearForm()));
        buttons.add(button("Refresh", e -> refresh()));
        DocumentListener changes = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateButtons();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateButtons();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateButtons();
            }
        };
        for (JTextField field : List.of(txtName, txtEmail, txtPhone, txtPassword, txtConfirm)) {
            field.getDocument().addDocumentListener(changes);
        }
        chkActive.addActionListener(e -> updateButtons());
        c.gridy = 6;
        form.add(buttons, c);
        c.gridx = 4;
        c.gridy = 0;
        c.gridwidth = 1;
        c.weightx = 1;
        form.add(Box.createHorizontalGlue(), c);

        JPanel south = new JPanel(new BorderLayout());
        south.add(form, BorderLayout.CENTER);
        if (statusSink == null) {
            status.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));
            status.setForeground(MUTED);
            south.add(status, BorderLayout.SOUTH);
        }
        content.add(south, BorderLayout.SOUTH);
        setMode();
    }

    private static void row(JPanel form, GridBagConstraints c, int y, String leftLabel, java.awt.Component left,
            String rightLabel, java.awt.Component right) {
        c.gridy = y;
        c.gridx = 0;
        form.add(new JLabel(leftLabel), c);
        c.gridx = 1;
        form.add(left, c);
        c.gridx = 2;
        form.add(new JLabel(rightLabel), c);
        c.gridx = 3;
        form.add(right, c);
    }

    // ------------------------------------------------------------------ data
    private void refresh() {
        UserAccount previous = selected();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        admins = List.of();
        enterprises = new ArrayList<>();
        if (admin == null) {
            return;
        }
        try {
            admins = admin.visibleAccounts(account).stream()
                    .filter(member -> member.getRole().getType() == RoleType.ENTERPRISE_ADMIN).toList();
            for (Network network : admin.visibleNetworks(account)) {
                enterprises.addAll(admin.visibleEnterprises(account, network));
            }
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Could not load administrators", ex.getMessage());
            return;
        }
        for (UserAccount member : admins) {
            Enterprise enterprise = member.getEnterprise();
            model.addRow(new Object[]{member.getUsername(), member.getDisplayName(),
                blank(member.getProfile().getEmail()), blank(member.getProfile().getPhone()),
                enterprise.getName(), enterprise.getNetwork().getName(), member.isActive() ? "Active" : "Inactive"});
        }
        count.setText(admins.size() + (admins.size() == 1 ? " administrator" : " administrators"));
        cmbEnterprise.removeAllItems();
        for (Enterprise enterprise : enterprises) {
            cmbEnterprise.addItem(enterprise.getName() + " (" + enterprise.getNetwork().getName() + ")");
        }
        int keep = previous == null ? -1 : admins.indexOf(previous);
        if (keep >= 0) {
            table.setRowSelectionInterval(keep, keep);
        }
        setMode();
    }

    private UserAccount selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= admins.size() ? null : admins.get(table.convertRowIndexToModel(row));
    }

    private void fillForm() {
        UserAccount member = selected();
        if (member != null) {
            txtUsername.setText(member.getUsername());
            txtName.setText(member.getDisplayName());
            txtEmail.setText(member.getProfile().getEmail());
            txtPhone.setText(member.getProfile().getPhone());
            chkActive.setSelected(member.isActive());
            int index = enterprises.indexOf(member.getEnterprise());
            if (index >= 0) {
                cmbEnterprise.setSelectedIndex(index);
            }
            txtPassword.setText("");
            txtConfirm.setText("");
        }
        setMode();
    }

    private void setMode() {
        UserAccount member = selected();
        boolean editing = member != null;
        txtUsername.setEnabled(!editing);
        cmbEnterprise.setEnabled(!editing);
        mode.setText(editing ? "Editing " + member.getUsername() + " (username and enterprise cannot change)"
                : "Adding a new enterprise administrator");
        updateButtons();
    }

    /**
     * Each action is available only when it applies: Add for a new account,
     * Save for profile changes, Reset Password when a password is typed.
     * Profile edits and a password are never mixed, so Save cannot silently
     * ignore a typed password.
     */
    private void updateButtons() {
        UserAccount member = selected();
        boolean editing = member != null;
        boolean passwordTyped = txtPassword.getPassword().length > 0 || txtConfirm.getPassword().length > 0;
        boolean profileChanged = editing && (!txtName.getText().trim().equals(Objects.toString(member.getDisplayName(), ""))
                || !txtEmail.getText().trim().equals(Objects.toString(member.getProfile().getEmail(), ""))
                || !txtPhone.getText().trim().equals(Objects.toString(member.getProfile().getPhone(), ""))
                || chkActive.isSelected() != member.isActive());
        btnAdd.setEnabled(!editing);
        btnDelete.setEnabled(editing);
        btnSave.setEnabled(editing && profileChanged && !passwordTyped);
        btnReset.setEnabled(editing && passwordTyped && !profileChanged);
        if (!editing) {
            hint.setText("Fill in the details and a password of at least 12 characters, then click Add Administrator.");
        } else if (passwordTyped && profileChanged) {
            hint.setText("Change the profile or the password, not both at once. Save one first, then the other.");
        } else if (passwordTyped) {
            hint.setText("Type the new password twice, then click Reset Password.");
        } else if (profileChanged) {
            hint.setText("Click Save Changes to keep the new profile details.");
        } else {
            hint.setText("Edit the profile to enable Save Changes, or type a new password to enable Reset Password.");
        }
    }

    // ------------------------------------------------------------------ actions
    private void add() {
        if (selected() != null) {
            Dialogs.error(this, "Cannot add administrator", "An account is selected. Click Clear Form to add a new administrator.");
            return;
        }
        int index = cmbEnterprise.getSelectedIndex();
        if (index < 0) {
            Dialogs.error(this, "Cannot add administrator", "Choose the enterprise this administrator will manage.");
            return;
        }
        if (txtUsername.getText().trim().isEmpty()) {
            Dialogs.error(this, "Cannot add administrator", "Enter a username for the new administrator.");
            txtUsername.requestFocusInWindow();
            return;
        }
        char[] password = txtPassword.getPassword();
        try {
            requireMatchingPasswords(password);
            Enterprise enterprise = enterprises.get(index);
            UserProfile profile = new UserProfile(txtName.getText(), txtEmail.getText(), txtPhone.getText());
            UserAccount created = admin.createAccount(account, txtUsername.getText(), password, profile,
                    RoleType.ENTERPRISE_ADMIN, enterprise.getAdminOrganization());
            if (!chkActive.isSelected()) {
                admin.updateAccount(account, created, profile, false);
            }
            clearForm();
            setStatus("Added administrator " + created.getUsername() + " for " + enterprise.getName() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot add administrator", ex.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
        refresh();
    }

    private void save() {
        UserAccount member = requireSelection();
        if (member == null) {
            return;
        }
        if (!chkActive.isSelected() && member.isActive() && isLastActiveAdmin(member)) {
            Dialogs.error(this, "Keep one administrator",
                    member.getEnterprise().getName() + " needs at least one active administrator. Add another first.");
            return;
        }
        try {
            admin.updateAccount(account, member, new UserProfile(txtName.getText(), txtEmail.getText(), txtPhone.getText()),
                    chkActive.isSelected());
            setStatus("Saved changes to " + member.getUsername() + (member.isActive() ? "." : " (now inactive, cannot sign in)."));
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot save changes", ex.getMessage());
        }
        refresh();
    }

    private void resetPassword() {
        UserAccount member = requireSelection();
        if (member == null) {
            return;
        }
        char[] password = txtPassword.getPassword();
        try {
            requireMatchingPasswords(password);
            admin.resetPassword(account, member, password);
            txtPassword.setText("");
            txtConfirm.setText("");
            setStatus("Reset the password for " + member.getUsername() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot reset password", ex.getMessage());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private void delete() {
        UserAccount member = requireSelection();
        if (member == null) {
            return;
        }
        if (member.isActive() && isLastActiveAdmin(member)) {
            Dialogs.error(this, "Keep one administrator",
                    member.getEnterprise().getName() + " needs at least one active administrator. Add another first.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete the administrator account " + member.getUsername() + "?",
                "Confirm delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            admin.deleteAccount(account, member);
            clearForm();
            setStatus("Deleted administrator " + member.getUsername() + ".");
        } catch (RuntimeException ex) {
            Dialogs.error(this, "Cannot delete administrator", ex.getMessage());
        }
        refresh();
    }

    private void clearForm() {
        table.clearSelection();
        txtUsername.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtPhone.setText("");
        txtPassword.setText("");
        txtConfirm.setText("");
        chkActive.setSelected(true);
        setMode();
    }

    private UserAccount requireSelection() {
        UserAccount member = selected();
        if (member == null) {
            Dialogs.error(this, "Select an administrator", "Select an administrator in the table first.");
        }
        return member;
    }

    /**
     * An enterprise with no active administrator could not manage its own
     * users.
     */
    private boolean isLastActiveAdmin(UserAccount member) {
        return admins.stream().noneMatch(other -> other != member && other.isActive()
                && other.getEnterprise() == member.getEnterprise());
    }

    private void requireMatchingPasswords(char[] password) {
        if (!Arrays.equals(password, txtConfirm.getPassword())) {
            throw new IllegalArgumentException("The password and its confirmation do not match.");
        }
    }

    // ------------------------------------------------------------------ helpers
    private void setStatus(String message) {
        if (statusSink != null) {
            statusSink.accept(message);
            return;
        }
        status.setForeground(GOOD);
        status.setText(message);
    }

    private static String blank(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private static JPanel titled(String title) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        return panel;
    }

    private static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    private static JButton button(String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        return button;
    }

    /**
     * A panel that fills the viewport when there is room and scrolls when the
     * window is smaller than the form needs.
     */
    private static final class ScrollableContent extends JPanel implements Scrollable {

        ScrollableContent(LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? visibleRect.height : visibleRect.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport viewport && viewport.getWidth() > getPreferredSize().width;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport && viewport.getHeight() > getPreferredSize().height;
        }
    }
}