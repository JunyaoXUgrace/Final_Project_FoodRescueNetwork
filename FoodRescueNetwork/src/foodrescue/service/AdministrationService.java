package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.Enterprise;
import foodrescue.model.Network;
import foodrescue.model.Organization;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.model.UserProfile;
import java.util.List;
import java.util.Objects;
import foodrescue.model.CityHealthDepartmentEnterprise;
import foodrescue.model.EnterpriseType;
import foodrescue.model.FoodBankEnterprise;
import foodrescue.model.FoodDonorEnterprise;
import foodrescue.model.VolunteerLogisticsEnterprise;
import foodrescue.model.domain.DonorProfile;
import foodrescue.model.domain.ModelValues;

// Primary Owners: Neelaveni Ambati (System Admin) and Eda Imer (Enterprise Admin), in their respective scopes.
// Development TODO: Keep future CRUD writes within the same account and organization boundaries.
/**
 * Shared entry points for the two future admin screens. IDs, account roles and
 * parent links stay stable.
 */
public final class AdministrationService {

    private final EcoSystem system;

    public AdministrationService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
    }

    public List<Network> visibleNetworks(UserAccount actor) {
        synchronized (system) {
            requireAdmin(actor);
            return actor.getRole().getType() == RoleType.SYSTEM_ADMIN ? system.getNetworks()
                    : List.of(actor.getEnterprise().getNetwork());
        }
    }

    public List<Enterprise> visibleEnterprises(UserAccount actor, Network network) {
        synchronized (system) {
            if (!visibleNetworks(actor).contains(network)) {
                throw new IllegalArgumentException("Network outside admin scope.");
            }
            return actor.getRole().getType() == RoleType.SYSTEM_ADMIN ? network.getEnterprises() : List.of(actor.getEnterprise());
        }
    }

    /**
     * Operational organizations for CRUD screens. Each enterprise also exposes
     * its separate admin office.
     */
    public List<Organization> visibleOrganizations(UserAccount actor, Enterprise enterprise) {
        synchronized (system) {
            requireEnterprise(enterprise);
            if (!visibleEnterprises(actor, enterprise.getNetwork()).contains(enterprise)) {
                throw new IllegalArgumentException("Enterprise outside admin scope.");
            }
            return enterprise.getOrganizations();
        }
    }

    public List<UserAccount> visibleAccounts(UserAccount administrator) {
        synchronized (system) {
            requireAdmin(administrator);
            if (administrator.getRole().getType() == RoleType.SYSTEM_ADMIN) {
                return system.getAccounts();
            }
            return system.getAccounts().stream()
                    .filter(account -> account.getEnterprise() == administrator.getEnterprise()).toList();
        }
    }

    // System Admin — Neelaveni Ambati. Register an existing typed enterprise so its role map stays intact.
    public Network createNetwork(UserAccount actor, String name) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireUniqueNetworkName(name, null);
            return system.createNetwork(name);
        }
    }

    public void renameNetwork(UserAccount actor, Network network, String name) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireNetwork(network);
            requireUniqueNetworkName(name, network);
            network.rename(name);
        }
    }

    public void deleteNetwork(UserAccount actor, Network network) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            system.removeNetwork(network);
        }
    }

    /**
     * System Admin (Neelaveni Ambati). Builds the right typed enterprise so its
     * organizations and role map are created with it. A Food Donor enterprise
     * also needs its donor's pickup address.
     */
    public Enterprise createEnterprise(UserAccount actor, Network network, EnterpriseType type,
            String name, String donorAddress) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireNetwork(network);
            if (type == null) {
                throw new IllegalArgumentException("Choose an enterprise type.");
            }
            requireUniqueEnterpriseName(network, name, null);
            Enterprise enterprise = switch (type) {
                case FOOD_DONOR ->
                    new FoodDonorEnterprise(network, name,
                    new DonorProfile(system.nextId("DONOR"), name, donorAddress));
                case FOOD_BANK ->
                    new FoodBankEnterprise(network, name);
                case VOLUNTEER_LOGISTICS ->
                    new VolunteerLogisticsEnterprise(network, name);
                case CITY_HEALTH_DEPARTMENT ->
                    new CityHealthDepartmentEnterprise(network, name);
            };
            return createEnterprise(actor, enterprise);
        }
    }

    public <T extends Enterprise> T createEnterprise(UserAccount actor, T enterprise) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            Objects.requireNonNull(enterprise, "Enterprise is required.");
            requireNetwork(enterprise.getNetwork());
            enterprise.getNetwork().addEnterprise(enterprise);
            return enterprise;
        }
    }

    public void renameEnterprise(UserAccount actor, Enterprise enterprise, String name) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireEnterprise(enterprise);
            requireUniqueEnterpriseName(enterprise.getNetwork(), name, enterprise);
            renameWithDonor(enterprise, name);
        }
    }

    public void updateDonorAddress(UserAccount actor, Enterprise enterprise, String address) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireEnterprise(enterprise);

            if (!(enterprise instanceof FoodDonorEnterprise donor)) {
                throw new IllegalArgumentException("Pickup address can only be updated for Food Donor enterprises.");
            }

            donor.getDonorProfile().updateAddress(address);
        }
    }

    public void updateEnterpriseDetails(UserAccount actor, Enterprise enterprise,
            String name, String address) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireEnterprise(enterprise);

            // Validate the enterprise name first.
            String validName = ModelValues.text(name, "Enterprise name");
            requireUniqueEnterpriseName(enterprise.getNetwork(), validName, enterprise);

            // Validate the donor address before changing either field.
            DonorProfile donorProfile = null;
            String validAddress = null;

            if (enterprise instanceof FoodDonorEnterprise donor) {
                donorProfile = donor.getDonorProfile();
                validAddress = ModelValues.text(address, "Pickup address");
            }

            renameWithDonor(enterprise, validName);

            if (donorProfile != null) {
                donorProfile.updateAddress(validAddress);
            }
        }
    }

    public void deleteEnterprise(UserAccount actor, Enterprise enterprise) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.SYSTEM_ADMIN);
            requireEnterprise(enterprise);
            enterprise.getNetwork().removeEnterprise(enterprise);
        }
    }

    // Enterprise Admin — Eda Imer. A typed organization supplies the allowed operational roles.
    public <T extends Organization> T createOrganization(UserAccount actor, T org, String name) {
        synchronized (system) {
            ServiceAccess.require(system, actor, RoleType.ENTERPRISE_ADMIN);
            if (org == null || org.getEnterprise() != actor.getEnterprise()
                    || org.supports(RoleType.ENTERPRISE_ADMIN) || actor.getEnterprise().getOrganizations().contains(org)) {
                throw new IllegalArgumentException("Choose a new operational organization in your enterprise.");
            }
            org.rename(name);
            actor.getEnterprise().addOrganization(org);
            return org;
        }
    }

    public void renameOrganization(UserAccount actor, Organization org, String name) {
        synchronized (system) {
            requireManagedOrganization(actor, org);
            org.rename(name);
        }
    }

    public void deleteOrganization(UserAccount actor, Organization org) {
        synchronized (system) {
            requireManagedOrganization(actor, org);
            actor.getEnterprise().removeOrganization(org);
        }
    }

    /**
     * System Admin manages enterprise admins. An Enterprise Admin manages only
     * their own operational users.
     */
    public UserAccount createAccount(UserAccount actor, String username, char[] password, UserProfile profile,
            RoleType role, Organization org) {
        synchronized (system) {
            requireAccountScope(actor, role, org);
            return system.createAccount(username, password, profile, role, org);
        }
    }

    public void updateAccount(UserAccount actor, UserAccount target, UserProfile profile, boolean active) {
        synchronized (system) {
            requireManagedAccount(actor, target);
            target.setProfile(profile);
            target.setActive(active);
        }
    }

    public void resetPassword(UserAccount actor, UserAccount target, char[] password) {
        synchronized (system) {
            requireManagedAccount(actor, target);
            target.changePassword(password);
        }
    }

    public void deleteAccount(UserAccount actor, UserAccount target) {
        synchronized (system) {
            requireManagedAccount(actor, target);
            system.removeAccount(target);
        }
    }

    private static void renameWithDonor(Enterprise enterprise, String newName) {
        if (enterprise instanceof FoodDonorEnterprise donor
                && donor.getDonorProfile().getName().equals(enterprise.getName())) {
            donor.getDonorProfile().rename(newName);
        }
        enterprise.rename(newName);
    }

    private void requireAdmin(UserAccount actor) {
        if (actor == null || !actor.isActive() || system.findAccount(actor.getUsername()).orElse(null) != actor
                || (actor.getRole().getType() != RoleType.SYSTEM_ADMIN && actor.getRole().getType() != RoleType.ENTERPRISE_ADMIN)) {
            throw new IllegalArgumentException("An active registered administrator is required.");
        }
    }

    private void requireNetwork(Network network) {
        if (network == null || !system.getNetworks().contains(network)) {
            throw new IllegalArgumentException("Choose a registered network in this ecosystem.");
        }
    }

    private void requireEnterprise(Enterprise enterprise) {
        if (enterprise == null) {
            throw new IllegalArgumentException("An enterprise is required.");
        }
        requireNetwork(enterprise.getNetwork());
        if (!enterprise.getNetwork().getEnterprises().contains(enterprise)) {
            throw new IllegalArgumentException("Choose a registered enterprise.");
        }
    }

    private void requireManagedOrganization(UserAccount actor, Organization org) {
        ServiceAccess.require(system, actor, RoleType.ENTERPRISE_ADMIN);
        if (org == null || !actor.getEnterprise().getOrganizations().contains(org)) {
            throw new IllegalArgumentException("Choose an operational organization in your enterprise.");
        }
    }

    private void requireAccountScope(UserAccount actor, RoleType role, Organization org) {
        requireAdmin(actor);
        if (org == null || role == null || role == RoleType.SYSTEM_ADMIN) {
            throw new IllegalArgumentException("Choose a managed role and organization.");
        }
        if (actor.getRole().getType() == RoleType.SYSTEM_ADMIN) {
            requireEnterprise(org.getEnterprise());
            if (role != RoleType.ENTERPRISE_ADMIN || org != org.getEnterprise().getAdminOrganization()) {
                throw new IllegalArgumentException("System Admin manages enterprise-admin accounts.");
            }
        } else {
            requireManagedOrganization(actor, org);
            if (role == RoleType.ENTERPRISE_ADMIN || !org.supports(role)) {
                throw new IllegalArgumentException("Choose an operational role supported by this organization.");
            }
        }
    }

    private void requireUniqueNetworkName(String name, Network except) {
        if (name == null || name.isBlank()) {
            return;
        }
        for (Network other : system.getNetworks()) {
            if (other != except && other.getName().equalsIgnoreCase(name.strip())) {
                throw new IllegalArgumentException("A network named \"" + other.getName() + "\" already exists.");
            }
        }
    }

    private void requireUniqueEnterpriseName(Network network, String name, Enterprise except) {
        if (name == null || name.isBlank()) {
            return;
        }
        for (Enterprise other : network.getEnterprises()) {
            if (other != except && other.getName().equalsIgnoreCase(name.strip())) {
                throw new IllegalArgumentException("An enterprise named \"" + other.getName()
                        + "\" already exists in this network.");
            }
        }
    }

    private void requireManagedAccount(UserAccount actor, UserAccount target) {
        if (target == null || system.findAccount(target.getUsername()).orElse(null) != target) {
            throw new IllegalArgumentException("Choose a registered account.");
        }
        requireAccountScope(actor, target.getRole().getType(), target.getOrganization());
    }
}
