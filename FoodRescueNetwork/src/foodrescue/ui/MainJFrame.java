package foodrescue.ui;

import foodrescue.config.ConfigureSystem;
import foodrescue.model.EcoSystem;
import foodrescue.persistence.EcoSystemStore;
import foodrescue.persistence.FileEcoSystemStore;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

/** Shared Component — Ownership TBD. One local session owns all four enterprise work areas. */
public final class MainJFrame extends JFrame {
    private EcoSystem system;
    private MainJPanel workspace;
    private boolean saving;

    public MainJFrame() {
        initComponents();
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    public MainJFrame(EcoSystem system) {
        this();
        showWorkspace(system);
    }

    private void showWorkspace(EcoSystem loaded) {
        system = loaded;
        workspace = new MainJPanel(system);
        contentHost.add(workspace, "workspace");
        ((CardLayout) contentHost.getLayout()).show(contentHost, "workspace");
    }

    private void status(String message) {
        statusLabel.setText(message);
        ((CardLayout) contentHost.getLayout()).show(contentHost, "status");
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
            ((CardLayout) contentHost.getLayout()).show(contentHost, "workspace");
            Dialogs.error(this, "Could not save", "Your session is still open.\n" + file + "\n" + error.getMessage());
        });
    }

    public static void main(String[] args) {
        Path file = Path.of(System.getProperty("foodrescue.store", "data/ecosystem.frn")).toAbsolutePath().normalize();
        SwingUtilities.invokeLater(() -> new MainJFrame().open(new FileEcoSystemStore(file), file));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        contentHost = new javax.swing.JPanel();
        statusLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Food Rescue Network");
        setMinimumSize(new java.awt.Dimension(850, 540));

        contentHost.setLayout(new java.awt.CardLayout());
        contentHost.add(statusLabel, "status");

        getContentPane().add(contentHost, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel contentHost;
    private javax.swing.JLabel statusLabel;
    // End of variables declaration//GEN-END:variables
}
