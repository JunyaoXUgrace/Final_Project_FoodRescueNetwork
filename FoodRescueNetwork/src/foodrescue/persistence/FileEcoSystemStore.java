package foodrescue.persistence;

import foodrescue.model.EcoSystem;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.channels.Channels;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import java.util.Optional;

/**
 * Shared Component — Ownership TBD. All four enterprises restore one object graph in a single
 * local application. Model format changes must be checked against the round-trip regression.
 */
public final class FileEcoSystemStore implements EcoSystemStore {
    private static final String FORMAT = "FoodRescueNetwork";
    private static final int VERSION = 1;
    private static final long MAX_BYTES = 64L * 1024 * 1024;
    private static final ObjectInputFilter MODEL_FILTER = ObjectInputFilter.Config.createFilter(
            "maxdepth=256;maxrefs=1000000;maxarray=1000000;foodrescue.model.**;"
            + "java.base/java.lang.Object;java.base/java.lang.String;java.base/java.lang.Enum;"
            + "java.base/java.lang.Integer;java.base/java.lang.Boolean;"
            + "java.base/java.lang.Number;java.base/java.lang.String$CaseInsensitiveComparator;"
            + "java.base/java.math.BigDecimal;java.base/java.math.BigInteger;"
            + "java.base/java.time.Ser;java.base/java.time.Instant;java.base/java.time.LocalDate;"
            + "java.base/java.util.ArrayList;java.base/java.util.LinkedHashMap;java.base/java.util.HashMap;"
            + "java.base/java.util.Map$Entry;java.base/java.util.TreeSet;java.base/java.util.HashSet;"
            // List.of uses a serialization proxy. The restored implementation depends on the list size.
            + "java.base/java.util.CollSer;java.base/java.util.ImmutableCollections$List12;"
            + "java.base/java.util.ImmutableCollections$ListN;"
            + "java.base/java.util.EnumSet$SerializationProxy;java.base/java.util.EnumSet;"
            + "java.base/java.util.RegularEnumSet;java.base/java.util.Collections$UnmodifiableSet;"
            + "java.base/java.util.Collections$UnmodifiableCollection;!*");

    private final Path file;

    public FileEcoSystemStore(Path file) {
        this.file = Objects.requireNonNull(file, "Snapshot path").toAbsolutePath().normalize();
        if (this.file.getFileName() == null) throw new IllegalArgumentException("Choose a snapshot file.");
    }

    @Override
    public Optional<EcoSystem> load() throws IOException {
        try {
            return Optional.of(read(file));
        } catch (NoSuchFileException missing) {
            return Optional.empty();
        }
    }

    private static EcoSystem read(Path source) throws IOException {
        try (FileChannel channel = FileChannel.open(source, StandardOpenOption.READ)) {
            if (channel.size() > MAX_BYTES) throw new IOException("Snapshot exceeds the 64 MiB limit.");
            try (ObjectInputStream input = new ObjectInputStream(new BufferedInputStream(Channels.newInputStream(channel)))) {
                input.setObjectInputFilter(MODEL_FILTER);
                if (!FORMAT.equals(input.readUTF()) || input.readInt() != VERSION) {
                    throw new StreamCorruptedException("Unrecognized Food Rescue snapshot format or version.");
                }
                Object root = input.readObject();
                if (!(root instanceof EcoSystem ecosystem)) {
                    throw new StreamCorruptedException("The snapshot must contain an EcoSystem.");
                }
                return ecosystem;
            }
        } catch (ClassNotFoundException incompatible) {
            throw new IOException("This project cannot read a model class in the snapshot.", incompatible);
        }
    }

    @Override
    public void save(EcoSystem system) throws IOException {
        Objects.requireNonNull(system, "Ecosystem");
        Path directory = file.getParent();
        Files.createDirectories(directory);
        synchronized (system) {
            Path pending = Files.createTempFile(directory, ".foodrescue-", ".tmp");
            try {
                try (FileChannel channel = FileChannel.open(pending, StandardOpenOption.WRITE);
                     ObjectOutputStream output = new ObjectOutputStream(
                             new BufferedOutputStream(Channels.newOutputStream(channel)))) {
                    output.writeUTF(FORMAT);
                    output.writeInt(VERSION);
                    output.writeObject(system);
                    output.flush();
                    channel.force(true);
                }
                // A future model change must still pass the reader before replacing a working save.
                read(pending);
                Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(pending);
            }
        }
    }
}
