package lt.viko.vetclinic;

import com.formdev.flatlaf.FlatLightLaf;
import lt.viko.vetclinic.exception.ClinicException;
import lt.viko.vetclinic.repository.sqlite.Database;
import lt.viko.vetclinic.ui.Dialogs;
import lt.viko.vetclinic.ui.LoginDialog;
import lt.viko.vetclinic.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;

/**
 * Entry point.
 * <pre>
 *   java -jar vet-clinic-1.0.0.jar                 database in ./data/vetclinic.db
 *   java -jar vet-clinic-1.0.0.jar --demo          also fills an empty database with sample data
 *   java -jar vet-clinic-1.0.0.jar my.db --demo    use another database file
 * </pre>
 */
public class App {
    public static void main(String[] args) {
        Path dbFile = Arrays.stream(args).filter(a -> !a.startsWith("--")).findFirst()
                .map(Path::of).orElse(Path.of("data", "vetclinic.db"));
        boolean demo = Arrays.asList(args).contains("--demo");
        SwingUtilities.invokeLater(() -> start(dbFile, demo));
    }

    private static void start(Path dbFile, boolean demo) {
        try {
            FlatLightLaf.setup();
        } catch (Exception ignored) {
            // the default look and feel is fine
        }
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", true);
        AppContext ctx;
        try {
            ctx = new AppContext(new Database(dbFile), Clock.systemDefaultZone());
            if (demo) {
                DemoData.seed(ctx);
            }
        } catch (ClinicException e) {
            Dialogs.error(null, e);
            System.exit(1);
            return;
        }

        if (!new LoginDialog(null, ctx.auth).showDialog()) {
            System.exit(0);
        }
        MainFrame frame = new MainFrame(ctx);
        frame.setVisible(true);
        // after the window is shown, raise reminders; MainFrame listens and updates the status bar
        int reminders = ctx.vaccinations.publishDueReminders(30);
        if (reminders > 0) {
            Dialogs.info(frame, reminders + " vaccination(s) are overdue or due within 30 days. "
                    + "See the Vaccinations tab.");
        }
    }
}
