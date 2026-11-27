package foodrescue.ui;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** A role panel adds its feature screens with addPage. The signed-in session is shared. */
public abstract class RoleWorkArea extends JPanel {
    protected final EcoSystem system;
    protected final UserAccount account;
    private final JPanel pages = new JPanel(new CardLayout());
    private final JPanel menu = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
    private final ButtonGroup group = new ButtonGroup();

    protected RoleWorkArea(EcoSystem system, UserAccount account, String... responsibilities) {
        super(new BorderLayout(0, 14));
        this.system = system;
        this.account = account;
        setBackground(Theme.PAPER);
        setBorder(new EmptyBorder(25, 22, 20, 22));

        JPanel top = Theme.column(Theme.PAPER);
        top.add(Theme.label(account.getRole().getName(), 26, true, Theme.INK));
        top.add(Box.createVerticalStrut(5));
        String scope = account.getEnterprise() == null ? "Food Rescue Network"
                : account.getEnterprise().getName() + "  /  " + account.getOrganization().getName();
        top.add(Theme.label(scope, 14, false, Theme.MUTED));
        top.add(Box.createVerticalStrut(16));
        menu.setOpaque(false);
        menu.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(menu);
        add(top, BorderLayout.NORTH);
        pages.setOpaque(false);
        add(pages, BorderLayout.CENTER);

        JPanel overview = Theme.column(Color.WHITE);
        overview.setBorder(new EmptyBorder(20, 18, 20, 18));
        overview.add(Theme.label("Role responsibilities", 18, true, Theme.INK));
        for (String item : responsibilities) {
            overview.add(Box.createVerticalStrut(12));
            JTextArea text = new JTextArea(item);
            text.setWrapStyleWord(true);
            text.setLineWrap(true);
            text.setEditable(false);
            text.setFocusable(false);
            text.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            text.setForeground(Theme.MUTED);
            text.setOpaque(false);
            text.setMaximumSize(new Dimension(Integer.MAX_VALUE, 49));
            text.setAlignmentX(Component.LEFT_ALIGNMENT);
            overview.add(text);
        }
        addPage("Overview", overview);
        RoleType role = account.getRole().getType();
        if (role == RoleType.SYSTEM_ADMIN || role == RoleType.ENTERPRISE_ADMIN) {
            addPage("Account directory", new DirectoryPanel(system, account));
        } else {
            addPage("Work queue", new QueuePanel(account));
        }
    }

    /** Attach a Swing panel, including a JPanel Form created in NetBeans. */
    protected final void addPage(String title, JPanel panel) {
        pages.add(panel, title);
        JToggleButton button = new JToggleButton(title);
        button.addActionListener(event -> {
            if (panel instanceof QueuePanel queue) queue.refresh();
            ((CardLayout) pages.getLayout()).show(pages, title);
        });
        group.add(button);
        menu.add(button);
        if (group.getButtonCount() == 1) button.setSelected(true);
    }
}
