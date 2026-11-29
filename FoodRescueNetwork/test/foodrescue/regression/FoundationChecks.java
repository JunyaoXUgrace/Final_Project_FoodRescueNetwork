package foodrescue.regression;

import foodrescue.model.PasswordPolicy;
import foodrescue.model.UserProfile;
import foodrescue.util.BostonTime;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import static foodrescue.regression.Checks.*;

/** Shared Component — Ownership TBD. These field and time contracts apply across all four branches. */
final class FoundationChecks {
    private FoundationChecks() {}

    static void run() {
        UserProfile profile = new UserProfile("  李 O’Connor  ", "login+test@example.org", "+1 (617) 555-0147");
        that(profile.getName().equals("李 O’Connor") && profile.getEmail().equals("login+test@example.org")
                && profile.getPhone().equals("+1 (617) 555-0147"), "Validated contact details");
        that(UserProfile.named("Robin Ellis").getPhone().isEmpty(), "Name-only accounts remain supported");
        rejects(() -> UserProfile.named(" "), "Empty name");
        rejects(() -> new UserProfile("A Li", "example@-example.org", ""), "Malformed email domain");
        rejects(() -> new UserProfile("A Li", "two..dots@example.org", ""), "Malformed mailbox");
        rejects(() -> new UserProfile("A Li", "", "extension abc"), "Malformed phone");

        PasswordPolicy.validate("a long memorable passphrase".toCharArray());
        PasswordPolicy.validate("abcDEF123!xy".toCharArray());
        rejects(() -> PasswordPolicy.validate("abcDEF123!x".toCharArray()), "Eleven characters is too short");
        rejects(() -> PasswordPolicy.validate("aaaaaaaaaaaa".toCharArray()), "Repeated character");
        rejects(() -> PasswordPolicy.validate("              ".toCharArray()), "Only spaces");
        rejects(() -> PasswordPolicy.validate("long pass\nphrase".toCharArray()), "Embedded control character");

        Instant summer = Instant.parse("2026-07-01T16:00:00Z");
        LocalDateTime noon = LocalDateTime.of(2026, 7, 1, 12, 0);
        that(BostonTime.toLocal(summer).equals(noon) && BostonTime.toInstant(noon).equals(summer),
                "Ordinary Boston time round trip");
        rejects(() -> BostonTime.toInstant(LocalDateTime.of(2026, 3, 8, 2, 30)), "Spring gap");
        LocalDateTime overlap = LocalDateTime.of(2026, 11, 1, 1, 30);
        rejects(() -> BostonTime.toInstant(overlap), "Fall overlap needs an offset");
        Instant first = BostonTime.toInstant(overlap, ZoneOffset.ofHours(-4));
        Instant second = BostonTime.toInstant(overlap, ZoneOffset.ofHours(-5));
        that(first.plusSeconds(3600).equals(second) && BostonTime.toLocal(second).equals(overlap),
                "Both fall occurrences round-trip through their chosen offsets");
        rejects(() -> BostonTime.toInstant(overlap, ZoneOffset.UTC), "Non-Boston offset");
    }
}
