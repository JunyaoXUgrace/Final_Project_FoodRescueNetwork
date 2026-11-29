package foodrescue.regression;

import foodrescue.model.EcoSystem;
import foodrescue.model.UserAccount;

final class Checks {
    private Checks() {}

    static UserAccount account(EcoSystem system, String username) {
        return system.findAccount(username).orElseThrow(() -> new AssertionError("Missing account " + username));
    }

    static void that(boolean condition, String expectation) {
        if (!condition) throw new AssertionError(expectation);
    }

    static void rejects(Runnable operation, String expectation) {
        try {
            operation.run();
        } catch (IllegalArgumentException | IllegalStateException | SecurityException expected) {
            return;
        }
        throw new AssertionError("Expected rejection: " + expectation);
    }
}
