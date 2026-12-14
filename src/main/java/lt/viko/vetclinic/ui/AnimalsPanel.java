package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.AppContext;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Species;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.util.List;

class AnimalsPanel extends BaseTablePanel<Animal> {
    private final AppContext ctx;
    private final JComboBox<Object> speciesFilter = new JComboBox<>();

    AnimalsPanel(AppContext ctx) {
        super(new String[]{"ID", "Species", "Name", "Birth date", "Age", "Weight (kg)", "Microchip", "Owner", "Exam fee"});
        this.ctx = ctx;
        speciesFilter.addItem("All species");
        for (Species s : Species.values()) {
            speciesFilter.addItem(s);
        }
        speciesFilter.addActionListener(e -> refresh());
        filterBar.add(new JLabel("Species:"));
        filterBar.add(speciesFilter);
        refresh();
    }

    @Override
    protected List<Animal> fetch(String text) {
        Object selected = speciesFilter.getSelectedItem();
        return ctx.animals.search(text, selected instanceof Species s ? s : null);
    }

    @Override
    protected Object cell(Animal a, int column) {
        return switch (column) {
            case 0 -> a.getId();
            case 1 -> a.getSpecies();
            case 2 -> a.getName();
            case 3 -> a.getBirthDate();
            case 4 -> a.getAgeYears();
            case 5 -> a.getWeightKg();
            case 6 -> a.getMicrochip();
            case 7 -> a.getOwnerName();
            default -> a.calculateExamFee();
        };
    }

    @Override
    protected void clearFilters() {
        speciesFilter.setSelectedIndex(0);
    }

    @Override
    protected boolean openEditor(Animal item) {
        return new AnimalDialog(SwingUtilities.getWindowAncestor(this), ctx.animals, ctx.owners, item).showDialog();
    }

    @Override
    protected void remove(Animal item) {
        ctx.animals.delete(item);
    }

    @Override
    protected boolean canEdit() {
        return ctx.session.can(Permission.MANAGE_ANIMALS);
    }

    @Override
    protected boolean canDelete() {
        return ctx.session.can(Permission.DELETE_RECORDS);
    }
}
