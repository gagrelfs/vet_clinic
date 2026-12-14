package lt.viko.vetclinic.ui;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import lt.viko.vetclinic.service.AnimalService;
import lt.viko.vetclinic.service.AuthService;
import lt.viko.vetclinic.service.VisitService;
import lt.viko.vetclinic.util.Parsers;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import java.awt.Window;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** Dialog 4: schedule, edit or complete a visit. The price is suggested from the animal's species. */
public class VisitDialog extends FormDialog {
    private final VisitService service;
    private final Visit existing;
    private final JComboBox<Animal> animal = new JComboBox<>();
    private final JComboBox<User> vet = new JComboBox<>();
    private final JTextField time = new JTextField(20);
    private final JTextField reason = new JTextField(20);
    private final JTextField diagnosis = new JTextField(20);
    private final JTextField price = new JTextField(20);
    private final JComboBox<VisitStatus> status = new JComboBox<>(VisitStatus.values());

    public VisitDialog(Window parent, VisitService service, AnimalService animals, AuthService auth, Visit existing) {
        super(parent, existing == null ? "Schedule visit" : "Edit visit");
        this.service = service;
        this.existing = existing;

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
        if (existing != null) {
            time.setText(existing.getVisitTime().format(Parsers.DATE_TIME));
            reason.setText(existing.getReason());
            diagnosis.setText(existing.getDiagnosis());
            price.setText(existing.getPrice().toPlainString());
            status.setSelectedItem(existing.getStatus());
        } else {
            time.setText(LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.HOURS).format(Parsers.DATE_TIME));
            status.setSelectedItem(VisitStatus.SCHEDULED);
            suggestPrice();
        }
        animal.addActionListener(e -> {
            if (existing == null) {
                suggestPrice();
            }
        });

        addField("Animal:", animal);
        addField("Veterinarian:", vet);
        addField("Date and time:", time);
        addField("Reason:", reason);
        addField("Diagnosis:", diagnosis);
        addField("Price (EUR):", price);
        addField("Status:", status);
    }

    private void suggestPrice() {
        Animal selected = (Animal) animal.getSelectedItem();
        if (selected != null) {
            price.setText(service.suggestedPrice(selected).toPlainString());
        }
    }

    @Override
    protected void apply() {
        Animal selectedAnimal = (Animal) animal.getSelectedItem();
        User selectedVet = (User) vet.getSelectedItem();
        if (selectedAnimal == null || selectedVet == null) {
            throw new ValidationException("Choose an animal and a veterinarian.");
        }
        LocalDateTime when = Parsers.dateTime(time.getText(), "Date and time");
        var cost = Parsers.money(price.getText(), "Price");
        VisitStatus newStatus = (VisitStatus) status.getSelectedItem();

        if (existing == null) {
            service.save(new Visit(0, selectedAnimal.getId(), selectedVet.getId(), when, reason.getText(),
                    diagnosis.getText(), cost, newStatus));
        } else {
            existing.setAnimalId(selectedAnimal.getId());
            existing.setVetId(selectedVet.getId());
            existing.setVisitTime(when);
            existing.setReason(reason.getText());
            existing.setDiagnosis(diagnosis.getText());
            existing.setPrice(cost);
            existing.setStatus(newStatus);
            service.save(existing);
        }
    }
}
