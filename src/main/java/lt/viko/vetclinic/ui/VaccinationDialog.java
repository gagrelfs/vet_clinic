package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.service.AnimalService;
import lt.viko.vetclinic.service.AuthService;
import lt.viko.vetclinic.service.VaccinationService;
import lt.viko.vetclinic.util.Parsers;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Window;
import java.time.LocalDate;

/** Dialog 5: record a vaccination. The next-due date is calculated from the animal's species. */
public class VaccinationDialog extends FormDialog {
    private final VaccinationService service;
    private final Vaccination existing;
    private final JComboBox<Animal> animal = new JComboBox<>();
    private final JComboBox<String> vaccine = new JComboBox<>();
    private final JTextField dateGiven = new JTextField(20);
    private final JComboBox<User> vet = new JComboBox<>();
    private final JLabel nextDue = new JLabel("-");

    public VaccinationDialog(Window parent, VaccinationService service, AnimalService animals,
                             AuthService auth, Vaccination existing) {
        super(parent, existing == null ? "Record vaccination" : "Edit vaccination");
        this.service = service;
        this.existing = existing;
        vaccine.setEditable(true);

        for (Animal a : animals.search("", null)) {
            animal.addItem(a);
            if (existing != null && a.getId() == existing.getAnimalId()) {
                animal.setSelectedItem(a);
            }
        }
        for (User v : auth.listVets()) {
            vet.addItem(v);
            if (existing != null && v.getId() == existing.getVetId()) {
                vet.setSelectedItem(v);
            }
        }
        loadVaccines();
        if (existing != null) {
            vaccine.setSelectedItem(existing.getVaccineName());
            dateGiven.setText(existing.getDateGiven().toString());
        } else {
            dateGiven.setText(LocalDate.now().toString());
        }
        animal.addActionListener(e -> {
            loadVaccines();
            updateNextDue();
        });
        dateGiven.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateNextDue(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateNextDue(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateNextDue(); }
        });
        updateNextDue();

        addField("Animal:", animal);
        addField("Vaccine:", vaccine);
        addField("Date given:", dateGiven);
        addField("Veterinarian:", vet);
        addField("Next due (calculated):", nextDue);
    }

    /** Offers the vaccines that are normally given to the selected animal's species. */
    private void loadVaccines() {
        Object current = vaccine.getSelectedItem();
        vaccine.removeAllItems();
        Animal selected = (Animal) animal.getSelectedItem();
        if (selected != null) {
            selected.getRequiredVaccines().forEach(vaccine::addItem);
        }
        if (current != null && !current.toString().isBlank()) {
            vaccine.setSelectedItem(current);
        }
    }

    private void updateNextDue() {
        Animal selected = (Animal) animal.getSelectedItem();
        try {
            LocalDate given = Parsers.date(dateGiven.getText(), "Date given");
            nextDue.setText(selected == null ? "-" : selected.calculateNextVaccinationDate(given).toString());
        } catch (ValidationException e) {
            nextDue.setText("-");
        }
    }

    @Override
    protected void apply() {
        Animal selectedAnimal = (Animal) animal.getSelectedItem();
        User selectedVet = (User) vet.getSelectedItem();
        if (selectedAnimal == null || selectedVet == null) {
            throw new ValidationException("Choose an animal and a veterinarian.");
        }
        LocalDate given = Parsers.date(dateGiven.getText(), "Date given");
        String vaccineName = String.valueOf(vaccine.getSelectedItem());
        // the service overwrites nextDue with the species-specific value
        LocalDate provisional = selectedAnimal.calculateNextVaccinationDate(given);
        Vaccination vaccination = new Vaccination(existing == null ? 0 : existing.getId(), selectedAnimal.getId(),
                selectedVet.getId(), vaccineName, given, provisional);
        service.save(vaccination);
    }
}
