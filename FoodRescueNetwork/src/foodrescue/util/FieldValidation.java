package foodrescue.util;

import java.util.regex.Pattern;

/** Shared Component — Ownership TBD. Methods return validated display values for forms and models. */
public final class FieldValidation {
    private static final Pattern LOCAL_PART = Pattern.compile("[A-Za-z0-9!#$%&'*+/=?^_`{|}~.-]+");
    private static final Pattern DOMAIN_LABEL = Pattern.compile("[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?");
    private static final Pattern PHONE = Pattern.compile("\\+?[0-9 ().-]+");

    private FieldValidation() {}

    public static String name(String input) {
        String value = input == null ? "" : input.strip();
        if (value.isEmpty() || value.codePoints().noneMatch(Character::isLetter)
                || value.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Enter a name using printable characters.");
        }
        return value;
    }

    /** Email and phone are optional. A supplied address must have a mailbox and a dotted domain. */
    public static String email(String input) {
        String value = input == null ? "" : input.strip();
        if (value.isEmpty()) return "";
        int at = value.indexOf('@');
        if (at < 1 || at > 64 || value.length() > 254 || at != value.lastIndexOf('@')) throw invalidEmail();
        String mailbox = value.substring(0, at);
        if (!LOCAL_PART.matcher(mailbox).matches() || mailbox.startsWith(".") || mailbox.endsWith(".")
                || mailbox.contains("..")) throw invalidEmail();
        String[] labels = value.substring(at + 1).split("\\.", -1);
        if (labels.length < 2) throw invalidEmail();
        for (String label : labels) {
            if (!DOMAIN_LABEL.matcher(label).matches()) throw invalidEmail();
        }
        return value;
    }

    private static IllegalArgumentException invalidEmail() {
        return new IllegalArgumentException("Enter an email address such as name@example.org.");
    }

    public static String phone(String input) {
        String value = input == null ? "" : input.strip();
        if (value.isEmpty()) return "";
        long digits = value.chars().filter(Character::isDigit).count();
        if (digits < 7 || digits > 15 || !PHONE.matcher(value).matches()) {
            throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
        }
        return value;
    }
}
