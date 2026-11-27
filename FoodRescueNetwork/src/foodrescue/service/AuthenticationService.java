package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;
import java.util.Objects;
import java.util.Optional;

public final class AuthenticationService {
    private final EcoSystem system;

    public AuthenticationService(EcoSystem system) {
        this.system = Objects.requireNonNull(system);
    }

    /** The caller owns the char array and should clear it after this call. */
    public Optional<UserAccount> authenticate(String username, char[] password) {
        return system.findAccount(username)
                .filter(UserAccount::isActive)
                .filter(account -> account.verifiesPassword(password));
    }
}
