package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.AppContext;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Vaccination;

import javax.swing.JCheckBox;
import javax.swing.SwingUtilities;
import java.time.LocalDate;
import java.util.List;

class VaccinationsPanel extends BaseTablePanel<Vaccination> {
    static final int DUE_SOON_DAYS = 30;

    private final AppContext ctx;
    private final JCheckBox onlyDue = new JCheckBox("Only overdue / due within " + DUE_SOON_DAYS + " days");

    VaccinationsPanel(AppContext ctx) {
        super(new String[]{"ID", "Animal", "Vaccine", "Date given", "Next due", "Veterinarian", "State"});
        this.ctx = ctx;
        onlyDue.addActionListener(e -> refresh());
        filterBar.add(onlyDue);
        refresh();
    }

    @Override
    protected List<Vaccination> fetch(String text) {
        return ctx.vaccinations.search(text, onlyDue.isSelected(), DUE_SOON_DAYS);
    }

    @Override
    protected Object cell(Vaccination v, int column) {
        return switch (column) {
            case 0 -> v.getId();
            case 1 -> v.getAnimalName();
            case 2 -> v.getVaccineName();
            case 3 -> v.getDateGiven();
            case 4 -> v.getNextDue();
            case 5 -> v.getVetName();
            default -> stateOf(v);
        };
    }

    private static String stateOf(Vaccination v) {
        long days = v.daysUntilDue(LocalDate.now());
        if (days < 0) {
            return "Overdue by " + (-days) + " d";
        }
        return days <= DUE_SOON_DAYS ? "Due in " + days + " d" : "OK";
    }

    @Override
    protected void clearFilters() {
        onlyDue.setSelected(false);
    }

    @Override
    protected boolean openEditor(Vaccination item) {
        return new VaccinationDialog(SwingUtilities.getWindowAncestor(this), ctx.vaccinations, ctx.animals,
                ctx.auth, item).showDialog();
    }

    @Override
    protected void remove(Vaccination item) {
        ctx.vaccinations.delete(item);
    }

    @Override
    protected boolean canEdit() {
        return ctx.session.can(Permission.MANAGE_VACCINATIONS);
    }

    @Override
    protected boolean canDelete() {
        return ctx.session.can(Permission.DELETE_RECORDS);
    }
}
