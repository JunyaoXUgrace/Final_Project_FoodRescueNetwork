package foodrescue.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** Shared Component — Ownership TBD. All enterprises store instants and enter/display Boston local time. */
public final class BostonTime {
    public static final ZoneId ZONE = ZoneId.of("America/New_York");
    private static final DateTimeFormatter QUEUE_TIME =
            DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.ENGLISH).withZone(ZONE);

    private BostonTime() {}

    public static LocalDateTime toLocal(Instant instant) { return LocalDateTime.ofInstant(instant, ZONE); }

    public static Instant toInstant(LocalDateTime local) {
        List<ZoneOffset> offsets = ZONE.getRules().getValidOffsets(local);
        if (offsets.isEmpty()) throw new IllegalArgumentException("This Boston local time falls in the spring clock change.");
        if (offsets.size() > 1) throw new IllegalArgumentException("This Boston time occurs twice. Choose its UTC offset.");
        return local.toInstant(offsets.get(0));
    }

    /** During the fall overlap, the caller can select which occurrence was intended. */
    public static Instant toInstant(LocalDateTime local, ZoneOffset offset) {
        if (!ZONE.getRules().isValidOffset(local, offset)) throw new IllegalArgumentException("Invalid Boston offset for this time.");
        return local.toInstant(offset);
    }

    public static String formatQueueTime(Instant instant) { return QUEUE_TIME.format(instant); }
}
