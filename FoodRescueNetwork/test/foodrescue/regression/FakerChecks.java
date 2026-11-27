package foodrescue.regression;

import com.github.javafaker.Faker;
import java.util.Locale;
import java.util.Random;

/** Shared Component — Ownership TBD. Verify the local jars before adding enterprise-specific fixtures. */
final class FakerChecks {
    private FakerChecks() {}

    static void run() {
        Faker faker = new Faker(Locale.ENGLISH, new Random(5100));
        String name = faker.name().fullName();
        Checks.that(!name.isBlank() && !name.contains("#{"), "Faker resolves a name from its packaged YAML");
        String reference = faker.regexify("[A-Z]{2}[0-9]{4}");
        Checks.that(reference.matches("[A-Z]{2}[0-9]{4}"), "Faker resolves its regex dependencies");
    }
}
