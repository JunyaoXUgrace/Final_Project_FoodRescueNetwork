package foodrescue.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

// Shared dependency: All four enterprises use this instance for identity, accounts and live records.
// Collaboration: Coordinate changes to ID generation and account lookup across the four branches.
/** Single application root, passed to every work area. Usernames are unique across all networks. */
public final class EcoSystem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Network> networks = new ArrayList<>();
    private final Map<String, UserAccount> accounts = new LinkedHashMap<>();
    private long sequence;

    public synchronized String nextId(String prefix) {
        return requiredName(prefix).toUpperCase(Locale.ROOT) + "-" + (++sequence);
    }

    public synchronized List<Network> getNetworks() {
        return List.copyOf(networks);
    }

    public synchronized Network createNetwork(String name) {
        Network network = new Network(this, name);
        networks.add(network);
        return network;
    }

    /** System Admin (Neelaveni Ambati). An attached enterprise must be removed explicitly first. */
    public synchronized void removeNetwork(Network network) {
        if (!networks.contains(network)) throw new IllegalArgumentException("Unknown network.");
        if (!network.getEnterprises().isEmpty()) throw new IllegalStateException("The network still has enterprises.");
        networks.remove(network);
    }

    public synchronized List<UserAccount> getAccounts() {
        return List.copyOf(accounts.values());
    }

    public synchronized Optional<UserAccount> findAccount(String username) {
        if (username == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(accounts.get(normalizeUsername(username)));
    }

    /** Use a null organization only for an ecosystem-level System Admin. */
    public synchronized UserAccount createAccount(String username, char[] password, String displayName,
                                                  RoleType role, Organization organization) {
        return createAccount(username, password, UserProfile.named(displayName), role, organization);
    }

    /** Shared Component — Ownership TBD. Enterprise and System Admin share profile validation. */
    public synchronized UserAccount createAccount(String username, char[] password, UserProfile profile,
                                                  RoleType role, Organization organization) {
        return registerAccount(username, profile, role, organization, () -> PasswordCredential.forPassword(password));
    }

    /** A demo fixture can seed only its own new ecosystem, using each username as its initial password. */
    public static final class DemoSetup {
        private final EcoSystem system = new EcoSystem();

        public EcoSystem getSystem() {
            return system;
        }

        public UserAccount createAccount(String username, String displayName, RoleType role, Organization organization) {
            return system.registerAccount(username, UserProfile.named(displayName), role, organization,
                    () -> PasswordCredential.forDemoUsername(normalizeUsername(username)));
        }
    }

    private synchronized UserAccount registerAccount(String username, UserProfile profile, RoleType role,
                                                     Organization organization, Supplier<PasswordCredential> credential) {
        Objects.requireNonNull(profile, "Profile is required.");
        String key = normalizeUsername(Objects.requireNonNull(username, "Username is required."));
        if (!key.matches("[a-z][a-z0-9._-]{2,39}")) {
            throw new IllegalArgumentException("Use a letter followed by 2–39 letters, digits, dots, hyphens or underscores.");
        }
        if (accounts.containsKey(key)) {
            throw new IllegalArgumentException("This username already exists.");
        }
        Objects.requireNonNull(role, "Role is required.");
        if (role == RoleType.SYSTEM_ADMIN) {
            if (organization != null) {
                throw new IllegalArgumentException("System Admin belongs to the ecosystem.");
            }
        } else if (!contains(organization) || !organization.supports(role)) {
            throw new IllegalArgumentException("Choose an organization in this ecosystem that supports this role.");
        }
        UserAccount account = new UserAccount(nextId("ACC"), key, credential.get(), profile,
                role.createRole(), organization);
        accounts.put(key, account);
        return account;
    }

    /** AdministrationService authorizes the acting admin before this directory operation. */
    public synchronized void removeAccount(UserAccount account) {
        if (account == null || accounts.get(account.getUsername()) != account) {
            throw new IllegalArgumentException("Choose a registered account in this ecosystem.");
        }
        if (account.getRole().getType() == RoleType.SYSTEM_ADMIN) {
            throw new IllegalArgumentException("System Admin accounts are outside the managed account types.");
        }
        AdminReferences.requireUnusedAccount(this, account);
        account.setActive(false);
        accounts.remove(account.getUsername());
    }

    private boolean contains(Organization organization) {
        if (organization == null) {
            return false;
        }
        Enterprise enterprise = organization.getEnterprise();
        Network network = enterprise.getNetwork();
        return networks.contains(network) && network.getEnterprises().contains(enterprise)
                && (organization == enterprise.getAdminOrganization()
                    || enterprise.getOrganizations().contains(organization));
    }

    private static String normalizeUsername(String username) {
        return username.strip().toLowerCase(Locale.ROOT);
    }

    static String requiredName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A nonblank name is required.");
        }
        return value.strip();
    }
}
