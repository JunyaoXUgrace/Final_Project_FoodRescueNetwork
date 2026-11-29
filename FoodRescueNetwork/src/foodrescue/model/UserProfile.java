package foodrescue.model;

import foodrescue.util.FieldValidation;
import java.io.Serializable;

/** Shared Component — Ownership TBD. Admin screens in both scopes use the same contact fields. */
public final class UserProfile implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String name;
    private final String email;
    private final String phone;

    public UserProfile(String name, String email, String phone) {
        this.name = FieldValidation.name(name);
        this.email = FieldValidation.email(email);
        this.phone = FieldValidation.phone(phone);
    }

    /** Name-only fixtures and existing creation APIs need no placeholder contact details. */
    public static UserProfile named(String name) { return new UserProfile(name, "", ""); }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
