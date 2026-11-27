package foodrescue.model;

import java.io.Serializable;
import foodrescue.model.work.WorkQueue;
import java.util.Objects;

/** Shared Component — Ownership TBD. Both admin scopes work with these stable account identities. */
public final class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String username;
    private UserProfile profile;
    private PasswordCredential credential;
    private final Role role;
    private final Organization organization;
    private final WorkQueue workQueue = new WorkQueue();
    private boolean active = true;

    UserAccount(String id, String username, PasswordCredential credential, UserProfile profile, Role role,
                Organization organization) {
        this.id = id;
        this.username = username;
        this.credential = credential;
        this.profile = Objects.requireNonNull(profile, "Profile");
        this.role = role;
        this.organization = organization;
    }

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getDisplayName() { return profile.getName(); }
    public UserProfile getProfile() { return profile; }

    /** Admin services check the actor and target before replacing the complete validated profile. */
    public void setProfile(UserProfile profile) { this.profile = Objects.requireNonNull(profile, "Profile"); }

    /** A failed validation leaves the old credential intact. Every successful reset uses a new salt. */
    public void changePassword(char[] password) { credential = PasswordCredential.forPassword(password); }
    public Role getRole() { return role; }
    public WorkQueue getWorkQueue() { return workQueue; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /** System Admin has ecosystem-wide scope and returns null for both organization and enterprise. */
    public Organization getOrganization() { return organization; }
    public Enterprise getEnterprise() {
        return organization == null ? null : organization.getEnterprise();
    }

    public boolean verifiesPassword(char[] password) {
        return credential.matches(password);
    }
}
