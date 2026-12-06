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

    public sealed interface SignInResult {

        record SignedIn(UserAccount account) implements SignInResult {

        }

        enum Failure implements SignInResult {
            INVALID_CREDENTIALS, DEACTIVATED
        }
    }

    // The caller owns the char array and should clear it after this call.
    public Optional<UserAccount> authenticate(String username, char[] password) {
        SignInResult result = signIn(username, password);
        return result instanceof SignInResult.SignedIn success
                ? Optional.of(success.account()) : Optional.empty();
    }

    // Only report deactivation after the supplied password has been verified.
    public SignInResult signIn(String username, char[] password) {
        UserAccount account = system.findAccount(username).orElse(null);
        if (account == null || !account.verifiesPassword(password)) {
            return SignInResult.Failure.INVALID_CREDENTIALS;
        }
        if (!account.isActive()) {
            return SignInResult.Failure.DEACTIVATED;
        }
        return new SignInResult.SignedIn(account);
    }
}
