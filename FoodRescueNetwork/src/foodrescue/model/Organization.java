package foodrescue.model;

import foodrescue.model.work.WorkQueue;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Shared Component — Ownership TBD. Eda Imer manages organization metadata for each enterprise team. */
public abstract class Organization implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private final Enterprise enterprise;
    private final Set<RoleType> supportedRoles;
    private final WorkQueue workQueue = new WorkQueue();

    protected Organization(Enterprise enterprise, String name, RoleType... roles) {
        this.enterprise = Objects.requireNonNull(enterprise);
        this.name = EcoSystem.requiredName(name);
        this.supportedRoles = Collections.unmodifiableSet(EnumSet.copyOf(Arrays.asList(roles)));
        this.id = enterprise.getNetwork().getEcoSystem().nextId("ORG");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void rename(String newName) { name = EcoSystem.requiredName(newName); }
    public Enterprise getEnterprise() { return enterprise; }
    public WorkQueue getWorkQueue() { return workQueue; }
    public Set<RoleType> getSupportedRoles() { return supportedRoles; }
    public boolean supports(RoleType role) { return supportedRoles.contains(role); }

    /** Derive membership from the single account directory so both views stay consistent. */
    public List<UserAccount> getAccounts() {
        return enterprise.getNetwork().getEcoSystem().getAccounts().stream()
                .filter(account -> account.getOrganization() == this)
                .toList();
    }
}
