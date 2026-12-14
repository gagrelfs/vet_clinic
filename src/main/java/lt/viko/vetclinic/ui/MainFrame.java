package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.AppContext;
import lt.viko.vetclinic.event.VaccinationDueEvent;
import lt.viko.vetclinic.event.VisitStatusChangedEvent;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.User;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

/** Main window. Tabs depend on the permissions of the signed-in user; the status bar shows event notifications. */
public class MainFrame extends JFrame {
    private final JLabel status = new JLabel(" ");
    private int overdueCount;
    private int dueSoonCount;

    public MainFrame(AppContext ctx) {
        User user = ctx.session.getUser();
        setTitle("Veterinary clinic - " + user.getFullName() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 620);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        OwnersPanel owners = new OwnersPanel(ctx);
        AnimalsPanel animals = new AnimalsPanel(ctx);
        VisitsPanel visits = new VisitsPanel(ctx);
        VaccinationsPanel vaccinations = new VaccinationsPanel(ctx);
        tabs.addTab("Owners", owners);
        tabs.addTab("Animals", animals);
        tabs.addTab("Visits", visits);
        tabs.addTab("Vaccinations", vaccinations);
        if (ctx.session.can(Permission.VIEW_REPORTS)) {
            tabs.addTab("Reports", new ReportsPanel(ctx));
        }
        // data may have been changed on another tab, so reload when a tab is opened
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() instanceof BaseTablePanel<?> panel) {
                panel.refresh();
            }
        });

        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        // events: services publish, the UI only listens
        ctx.events.subscribe(VaccinationDueEvent.class, e -> {
            if (e.isOverdue()) {
                overdueCount++;
            } else {
                dueSoonCount++;
            }
            status.setText("Vaccination reminders: " + overdueCount + " overdue, " + dueSoonCount
                    + " due within " + VaccinationsPanel.DUE_SOON_DAYS + " days");
        });
        ctx.events.subscribe(VisitStatusChangedEvent.class, e -> status.setText(
                "Visit of " + e.visit().getAnimalName() + " changed: " + e.oldStatus() + " -> " + e.newStatus()));
    }
}
