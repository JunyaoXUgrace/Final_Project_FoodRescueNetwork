package foodrescue.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Shared Component — Ownership TBD. Neelaveni Ambati owns System Admin changes to networks and enterprises. */
public final class Network implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String name;
    private final EcoSystem ecoSystem;
    private final List<Enterprise> enterprises = new ArrayList<>();

    Network(EcoSystem ecoSystem, String name) {
        this.ecoSystem = Objects.requireNonNull(ecoSystem);
        this.name = EcoSystem.requiredName(name);
        this.id = ecoSystem.nextId("NET");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void rename(String newName) { name = EcoSystem.requiredName(newName); }
    public EcoSystem getEcoSystem() { return ecoSystem; }
    public List<Enterprise> getEnterprises() { return List.copyOf(enterprises); }

    /** System Admin (Neelaveni Ambati). Empty child offices leave with their enterprise. */
    public void removeEnterprise(Enterprise enterprise) {
        synchronized (ecoSystem) {
            if (!enterprises.contains(enterprise)) throw new IllegalArgumentException("Unknown enterprise.");
            AdminReferences.requireUnusedEnterprise(ecoSystem, enterprise);
            enterprises.remove(enterprise);
        }
    }

    public void addEnterprise(Enterprise enterprise) {
        Objects.requireNonNull(enterprise, "Enterprise is required.");
        if (enterprise.getNetwork() != this || enterprises.contains(enterprise)) {
            throw new IllegalArgumentException("The enterprise must be new and belong to this network.");
        }
        enterprises.add(enterprise);
    }
}
