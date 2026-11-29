package foodrescue.model;

/** Shared Component — Ownership TBD. Test-only model with a field reachable from the saved ecosystem. */
public final class SnapshotFieldOrganization extends Organization {
    private static final long serialVersionUID = 1L;
    private final Object value;

    public SnapshotFieldOrganization(Enterprise enterprise, Object value) {
        super(enterprise, "Snapshot field fixture", RoleType.DONOR_MANAGER);
        this.value = value;
    }

    public Object getValue() { return value; }
}
