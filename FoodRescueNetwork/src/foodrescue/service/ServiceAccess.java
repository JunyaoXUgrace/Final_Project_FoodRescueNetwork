package foodrescue.service;

import foodrescue.model.EcoSystem;
import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;

/** Common identity check for enterprise services. Each operation also checks its target record's owner. */
final class ServiceAccess {
    private ServiceAccess() {}

    static UserAccount require(EcoSystem system, UserAccount actor, RoleType role) {
        if (actor == null || !actor.isActive() || actor.getRole().getType() != role
                || system.findAccount(actor.getUsername()).orElse(null) != actor) {
            throw new IllegalArgumentException("An active " + role.getName() + " account in this ecosystem is required.");
        }
        return actor;
    }
}
