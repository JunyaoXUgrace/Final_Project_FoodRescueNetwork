package foodrescue.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Records keep their insertion order in Swing tables and have unique IDs within the directory. */
final class RecordDirectory<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, T> records = new LinkedHashMap<>();
    // Shared Component — Ownership TBD. Persist only the ID-to-record map, never an ID-extractor lambda.
    void add(String id, T record) {
        Objects.requireNonNull(id, "Record ID is required.");
        Objects.requireNonNull(record, "Record is required.");
        if (records.putIfAbsent(id, record) != null) {
            throw new IllegalArgumentException("Duplicate record ID: " + id);
        }
    }

    List<T> all() {
        return List.copyOf(records.values());
    }
}
