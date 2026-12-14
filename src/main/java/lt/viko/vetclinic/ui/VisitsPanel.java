package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.AppContext;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import lt.viko.vetclinic.util.Parsers;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.List;

class VisitsPanel extends BaseTablePanel<Visit> {
    private final AppContext ctx;
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final JTextField from = new JTextField(8);
    private final JTextField to = new JTextField(8);

    VisitsPanel(AppContext ctx) {
        super(new String[]{"ID", "Date and time", "Animal", "Veterinarian", "Reason", "Diagnosis", "Status", "Price (EUR)"});
        this.ctx = ctx;
        statusFilter.addItem("All statuses");
        for (VisitStatus s : VisitStatus.values()) {
            statusFilter.addItem(s);
        }
        statusFilter.addActionListener(e -> refresh());
        from.setToolTipText("yyyy-MM-dd");
        to.setToolTipText("yyyy-MM-dd");
        from.addActionListener(e -> refresh());
        to.addActionListener(e -> refresh());
        filterBar.add(new JLabel("Status:"));
        filterBar.add(statusFilter);
        filterBar.add(new JLabel("From:"));
        filterBar.add(from);
        filterBar.add(new JLabel("To:"));
        filterBar.add(to);
        refresh();
    }

    @Override
    protected List<Visit> fetch(String text) {
        Object status = statusFilter.getSelectedItem();
        LocalDate fromDate = from.getText().isBlank() ? null : Parsers.date(from.getText(), "From");
        LocalDate toDate = to.getText().isBlank() ? null : Parsers.date(to.getText(), "To");
        return ctx.visits.search(text, status instanceof VisitStatus s ? s : null, fromDate, toDate);
    }

    @Override
    protected Object cell(Visit v, int column) {
        return switch (column) {
            case 0 -> v.getId();
            case 1 -> v.getVisitTime().format(Parsers.DATE_TIME);
            case 2 -> v.getAnimalName();
            case 3 -> v.getVetName();
            case 4 -> v.getReason();
            case 5 -> v.getDiagnosis();
            case 6 -> v.getStatus();
            default -> v.getPrice();
        };
    }

    @Override
    protected void clearFilters() {
        statusFilter.setSelectedIndex(0);
        from.setText("");
        to.setText("");
    }

    @Override
    protected boolean openEditor(Visit item) {
        return new VisitDialog(SwingUtilities.getWindowAncestor(this), ctx.visits, ctx.animals, ctx.auth, item).showDialog();
    }

    @Override
    protected void remove(Visit item) {
        ctx.visits.delete(item);
    }

    @Override
    protected boolean canEdit() {
        return ctx.session.can(Permission.MANAGE_VISITS);
    }

    @Override
    protected boolean canDelete() {
        return ctx.session.can(Permission.DELETE_RECORDS);
    }
}
