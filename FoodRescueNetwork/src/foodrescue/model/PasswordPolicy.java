package foodrescue.model;

/** Shared Component — Ownership TBD. Apply on creation or reset. Verification accepts the stored credential. */
public final class PasswordPolicy {
    private PasswordPolicy() {}

    /** Passphrases and spaces are supported. Passwords are used exactly as entered. */
    public static void validate(char[] password) {
        if (password == null || Character.codePointCount(password, 0, password.length) < 12) {
            throw new IllegalArgumentException("Use at least 12 characters for the password.");
        }
        boolean varied = false;
        boolean visible = false;
        int first = Character.codePointAt(password, 0);
        for (int index = 0; index < password.length;) {
            int point = Character.codePointAt(password, index);
            if (Character.isISOControl(point)) throw new IllegalArgumentException("Control characters are not allowed.");
            varied |= point != first;
            visible |= !Character.isWhitespace(point) && !Character.isSpaceChar(point);
            index += Character.charCount(point);
        }
        if (!varied || !visible) throw new IllegalArgumentException("Choose a password with more than one distinct character and some visible text.");
    }
}
