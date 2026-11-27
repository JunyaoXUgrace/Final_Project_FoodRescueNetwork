package foodrescue.ui;

import foodrescue.config.ConfigureSystem;
import foodrescue.model.EcoSystem;
import foodrescue.persistence.EcoSystemStore;
import foodrescue.persistence.FileEcoSystemStore;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Shared Component — Ownership TBD. One local session owns all four enterprise work areas. */
public final class MainJFrame extends JFrame {
    private EcoSystem system;
    private MainPanel workspace;
    private boolean saving;

    private MainJFrame() {
        super("Food Rescue Network");
        setMinimumSize(new Dimension(850, 540));
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    /** Keep the V2 entry point for callers supplying their own in-memory ecosystem. */
    public MainJFrame(EcoSystem system) {
        this();
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        showWorkspace(system);
    }

    private void showWorkspace(EcoSystem loaded) {
        system = loaded;
        workspace = new MainPanel(system);
        setContentPane(workspace);
        revalidate();
        repaint();
    }

    private void status(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(32, 32, 32, 32));
        panel.add(Theme.label(message, 20, true, Theme.INK), BorderLayout.NORTH);
        setContentPane(panel);
        revalidate();
        repaint();
    }

    private <T> void background(Callable<T> task, Consumer<T> success, Consumer<Throwable> failure) {
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                if (!isDisplayable()) return;
                try { success.accept(get()); }
                catch (ExecutionException e) { failure.accept(e.getCause()); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    failure.accept(e);
                }
            }
        }.execute();
    }

    private void open(EcoSystemStore store, Path file) {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent event) { saveAndClose(store, file); }
        });
        status("Opening Food Rescue Network…");
        setVisible(true);
        background(() -> store.load().orElseGet(ConfigureSystem::create), this::showWorkspace, error -> {
            status("The local session could not be opened.");
            Dialogs.error(this, "Cannot open session", file + "\n" + error.getMessage());
        });
    }

    private void saveAndClose(EcoSystemStore store, Path file) {
        if (saving) return;
        if (system == null) {
            dispose();
            return;
        }
        saving = true;
        status("Saving the local session…");
        background(() -> { store.save(system); return true; }, ignored -> dispose(), error -> {
            saving = false;
            setContentPane(workspace);
            revalidate();
            repaint();
            Dialogs.error(this, "Could not save", "Your session is still open.\n" + file + "\n" + error.getMessage());
        });
    }

    public static void main(String[] args) {
        Path file = Path.of(System.getProperty("foodrescue.store", "data/ecosystem.frn")).toAbsolutePath().normalize();
        SwingUtilities.invokeLater(() -> new MainJFrame().open(new FileEcoSystemStore(file), file));
    }
}
