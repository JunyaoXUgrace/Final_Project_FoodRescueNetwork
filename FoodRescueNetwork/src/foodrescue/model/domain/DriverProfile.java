package foodrescue.model.domain;

import foodrescue.model.RoleType;
import foodrescue.model.UserAccount;
import foodrescue.util.FieldValidation;
import java.io.Serializable;
import java.util.Objects;

// Primary Owner: Neelaveni Ambati (Volunteer Logistics).
// Shared dependency: Dispatcher assignments link this profile to an individual Driver login.
// Development TODO: Add the driver management form on the Logistics branch.
/** Driver contact details paired with the individual driver login. */
public final class DriverProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final UserAccount account;
    private String phone;
    private boolean available = true;
    private boolean active = true;

    public DriverProfile(String id, UserAccount account, String phone) {
        this.id = ModelValues.text(id, "Driver ID");
        this.account = Objects.requireNonNull(account, "Driver account");
        if (account.getRole().getType() != RoleType.DRIVER) {
            throw new IllegalArgumentException("Driver profile needs a Driver account");
        }
        this.phone = FieldValidation.phone(ModelValues.text(phone, "Phone"));
    }

    public String getId() {
        return id;
    }

    public UserAccount getAccount() {
        return account;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean isActive() {
        return active;
    }

    public void setPhone(String phone) {
        this.phone = FieldValidation.phone(ModelValues.text(phone, "Phone"));
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
