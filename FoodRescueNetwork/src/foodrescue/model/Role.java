package foodrescue.model;

import foodrescue.ui.WorkAreas;
import java.io.Serializable;
import java.util.Objects;
import javax.swing.JPanel;

/** A signed-in account opens a work area for its own role. */
public abstract class Role implements Serializable {
    private static final long serialVersionUID = 1L;

    private final RoleType type;

    protected Role(RoleType type) {
        this.type = Objects.requireNonNull(type);
    }

    public final RoleType getType() {
        return type;
    }

    public final String getName() {
        return type.getName();
    }

    public final JPanel createWorkArea(EcoSystem system, UserAccount account) {
        Objects.requireNonNull(system);
        if (account == null || account.getRole() != this || !account.isActive()
                || system.findAccount(account.getUsername()).orElse(null) != account) {
            throw new IllegalArgumentException("A current account with this role is required.");
        }
        return WorkAreas.create(system, account);
    }
}
