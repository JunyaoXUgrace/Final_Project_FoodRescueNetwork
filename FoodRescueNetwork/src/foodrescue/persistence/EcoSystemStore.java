package foodrescue.persistence;

import foodrescue.model.EcoSystem;
import java.io.IOException;
import java.util.Optional;

// Shared dependency: Loading must restore shared request identity across organization and account queues.
// Shared Component — Ownership TBD. Implementations represent a single running local application.
/** Local storage boundary. An empty result means this is the first run. */
public interface EcoSystemStore {
    Optional<EcoSystem> load() throws IOException;
    void save(EcoSystem system) throws IOException;
}
