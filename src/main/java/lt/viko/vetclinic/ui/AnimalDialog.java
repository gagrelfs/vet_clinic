package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.AnimalFactory;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.service.AnimalService;
import lt.viko.vetclinic.service.OwnerService;
import lt.viko.vetclinic.util.Parsers;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Window;

/** Dialog 3: add or edit an animal. The species cannot be changed after the animal is created. */
public class AnimalDialog extends FormDialog {
    private final AnimalService service;
    private final Animal existing;
    private final JComboBox<Species> species = new JComboBox<>(Species.values());
    private final JTextField name = new JTextField(20);
    private final JTextField birthDate = new JTextField(20);
    private final JTextField weight = new JTextField(20);
    private final JTextField microchip = new JTextField(20);
    private final JComboBox<Owner> owner = new JComboBox<>();

    public AnimalDialog(Window parent, AnimalService service, OwnerService owners, Animal existing) {
        super(parent, existing == null ? "New animal" : "Edit animal");
        this.service = service;
        this.existing = existing;

        for (Owner o : owners.search("")) {
            owner.addItem(o);
            if (existing != null && o.getId() == existing.getOwnerId()) {
                owner.setSelectedItem(o);
            }
        }
        if (existing != null) {
            species.setSelectedItem(existing.getSpecies());
            species.setEnabled(false);
            name.setText(existing.getName());
            birthDate.setText(existing.getBirthDate().toString());
            weight.setText(String.valueOf(existing.getWeightKg()));
            microchip.setText(existing.getMicrochip());
        } else {
            birthDate.setText("yyyy-MM-dd");
            birthDate.selectAll();
        }
        addField("Species:", species);
        addField("Name:", name);
        addField("Birth date:", birthDate);
        addField("Weight (kg):", weight);
        addField("Microchip:", microchip);
        addField("Owner:", owner);
    }

    @Override
    protected void apply() {
        Owner selectedOwner = (Owner) owner.getSelectedItem();
        if (selectedOwner == null) {
            throw new ValidationException("Add an owner first, then register the animal.");
        }
        var date = Parsers.date(birthDate.getText(), "Birth date");
        double kg = Parsers.number(weight.getText(), "Weight");
        if (existing == null) {
            Animal created = AnimalFactory.create((Species) species.getSelectedItem(), 0, name.getText(),
                    date, kg, microchip.getText(), selectedOwner.getId());
            service.save(created);
        } else {
            existing.setName(name.getText());
            existing.setBirthDate(date);
            existing.setWeightKg(kg);
            existing.setMicrochip(microchip.getText());
            existing.setOwnerId(selectedOwner.getId());
            service.save(existing);
        }
    }
}
