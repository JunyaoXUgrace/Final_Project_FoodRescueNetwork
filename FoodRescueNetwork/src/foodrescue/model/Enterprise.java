package foodrescue.model;

import foodrescue.model.organization.AdminOrganization;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Shared Component — Ownership TBD. Eda and Neelaveni coordinate organization and enterprise CRUD here. */
public abstract class Enterprise implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final Network network;
    private String name;
    private final EnterpriseType type;
    private final List<Organization> organizations = new ArrayList<>();
    private final AdminOrganization adminOrganization;

    protected Enterprise(Network network, String name, EnterpriseType type) {
        this.network = Objects.requireNonNull(network);
        this.name = EcoSystem.requiredName(name);
        this.type = Objects.requireNonNull(type);
        this.id = network.getEcoSystem().nextId("ENT");
        this.adminOrganization = new AdminOrganization(this);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void rename(String newName) { name = EcoSystem.requiredName(newName); }
    public Network getNetwork() { return network; }
    public EnterpriseType getType() { return type; }

    /** The eight operational organizations in Boston are counted separately from admin offices. */
    public List<Organization> getOrganizations() { return List.copyOf(organizations); }
    public AdminOrganization getAdminOrganization() { return adminOrganization; }

    /** Enterprise Admin (Eda Imer). The dedicated admin office lives with its enterprise. */
    public void removeOrganization(Organization organization) {
        EcoSystem system = network.getEcoSystem();
        synchronized (system) {
            if (!organizations.contains(organization)) throw new IllegalArgumentException("Unknown operational organization.");
            AdminReferences.requireUnusedOrganization(system, organization);
            organizations.remove(organization);
        }
    }

    public void addOrganization(Organization organization) {
        Objects.requireNonNull(organization, "Organization is required.");
        if (organization instanceof AdminOrganization || organization.getEnterprise() != this
                || organizations.contains(organization)) {
            throw new IllegalArgumentException("Add a new operational organization belonging to this enterprise.");
        }
        organizations.add(organization);
    }
}
