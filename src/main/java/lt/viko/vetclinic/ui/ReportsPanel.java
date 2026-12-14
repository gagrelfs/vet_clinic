package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.AppContext;
import lt.viko.vetclinic.exception.ClinicException;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.repository.ReportRepository.RevenueRow;
import lt.viko.vetclinic.util.Parsers;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Report screen: revenue per veterinarian (with CSV export), clinic statistics and vaccinations that need attention. */
class ReportsPanel extends JPanel {
    private final AppContext ctx;
    private final JTextField from = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 9);
    private final JTextField to = new JTextField(LocalDate.now().toString(), 9);
    private final JTextArea output = new JTextArea();
    private List<RevenueRow> lastRevenue = List.of();

    ReportsPanel(AppContext ctx) {
        super(new BorderLayout());
        this.ctx = ctx;

        JButton revenue = new JButton("Revenue by veterinarian");
        JButton due = new JButton("Vaccinations to repeat");
        JButton stats = new JButton("Animals by species");
        JButton export = new JButton("Export revenue to CSV");
        revenue.addActionListener(e -> run(this::showRevenue));
        due.addActionListener(e -> run(this::showDueVaccinations));
        stats.addActionListener(e -> run(this::showSpecies));
        export.addActionListener(e -> run(this::exportCsv));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("From:"));
        top.add(from);
        top.add(new JLabel("To:"));
        top.add(to);
        top.add(revenue);
        top.add(export);
        top.add(due);
        top.add(stats);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
        output.setText("Choose a report using the buttons above.");
    }

    private void run(Runnable action) {
        try {
            action.run();
        } catch (ClinicException e) {
            Dialogs.error(this, e);
        } catch (RuntimeException e) {
            Dialogs.unexpected(this, e);
        }
    }

    private void showRevenue() {
        LocalDate fromDate = Parsers.date(from.getText(), "From");
        LocalDate toDate = Parsers.date(to.getText(), "To");
        lastRevenue = ctx.reports.revenueByVet(fromDate, toDate);
        StringBuilder sb = new StringBuilder();
        sb.append("REVENUE BY VETERINARIAN  ").append(fromDate).append(" .. ").append(toDate).append("\n\n");
        sb.append(String.format("%-28s %16s %14s%n", "Veterinarian", "Completed visits", "Revenue (EUR)"));
        sb.append("-".repeat(60)).append('\n');
        for (RevenueRow row : lastRevenue) {
            sb.append(String.format("%-28s %16d %14s%n", row.vetName(), row.completedVisits(), row.total().toPlainString()));
        }
        sb.append("-".repeat(60)).append('\n');
        sb.append(String.format("%-28s %16s %14s%n", "Total", "", ctx.reports.totalRevenue(lastRevenue).toPlainString()));
        output.setText(sb.toString());
        output.setCaretPosition(0);
    }

    private void showDueVaccinations() {
        List<Vaccination> due = ctx.reports.dueVaccinations(VaccinationsPanel.DUE_SOON_DAYS);
        LocalDate today = LocalDate.now();
        StringBuilder sb = new StringBuilder("VACCINATIONS OVERDUE OR DUE WITHIN ")
                .append(VaccinationsPanel.DUE_SOON_DAYS).append(" DAYS\n\n");
        sb.append(String.format("%-14s %-16s %-12s %s%n", "Animal", "Vaccine", "Next due", "State"));
        sb.append("-".repeat(60)).append('\n');
        for (Vaccination v : due) {
            long days = v.daysUntilDue(today);
            String state = days < 0 ? "OVERDUE by " + (-days) + " days" : "in " + days + " days";
            sb.append(String.format("%-14s %-16s %-12s %s%n", v.getAnimalName(), v.getVaccineName(), v.getNextDue(), state));
        }
        if (due.isEmpty()) {
            sb.append("Nothing to repeat in this period.\n");
        }
        output.setText(sb.toString());
        output.setCaretPosition(0);
    }

    private void showSpecies() {
        Map<Species, Integer> counts = ctx.reports.animalsBySpecies();
        StringBuilder sb = new StringBuilder("ANIMALS BY SPECIES\n\n");
        counts.forEach((species, count) -> sb.append(String.format("%-10s %d%n", species, count)));
        output.setText(sb.toString());
    }

    private void exportCsv() {
        if (lastRevenue.isEmpty()) {
            showRevenue();
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("revenue.csv"));
        if (chooser.showSaveDialog(SwingUtilities.getWindowAncestor(this)) == JFileChooser.APPROVE_OPTION) {
            ctx.reports.exportRevenueCsv(chooser.getSelectedFile().toPath(), lastRevenue);
            Dialogs.info(this, "Report saved to " + chooser.getSelectedFile());
        }
    }
}
