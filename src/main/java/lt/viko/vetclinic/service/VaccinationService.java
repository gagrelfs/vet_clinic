package lt.viko.vetclinic.service;

import lt.viko.vetclinic.event.EventBus;
import lt.viko.vetclinic.event.VaccinationDueEvent;
import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.repository.AnimalRepository;
import lt.viko.vetclinic.repository.VaccinationRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

public class VaccinationService {
    private final VaccinationRepository vaccinations;
    private final AnimalRepository animals;
    private final Session session;
    private final EventBus events;
    private final Clock clock;

    public VaccinationService(VaccinationRepository vaccinations, AnimalRepository animals,
                              Session session, EventBus events, Clock clock) {
        this.vaccinations = vaccinations;
        this.animals = animals;
        this.session = session;
        this.events = events;
        this.clock = clock;
    }

    public List<Vaccination> search(String text, boolean onlyDueSoon, int daysAhead) {
        LocalDate until = onlyDueSoon ? LocalDate.now(clock).plusDays(daysAhead) : null;
        return vaccinations.search(text, until);
    }

    /**
     * Saves a vaccination. The next-due date is always calculated from the animal's species
     * (polymorphic {@link Animal#calculateNextVaccinationDate}), so it cannot be entered inconsistently.
     */
    public Vaccination save(Vaccination vaccination) {
        session.require(Permission.MANAGE_VACCINATIONS);
        Animal animal = animals.findById(vaccination.getAnimalId())
                .orElseThrow(() -> new ValidationException("The selected animal does not exist."));
        if (vaccination.getDateGiven().isAfter(LocalDate.now(clock))) {
            throw new ValidationException("Vaccination date must not be in the future.");
        }
        vaccination.setNextDue(animal.calculateNextVaccinationDate(vaccination.getDateGiven()));
        return vaccinations.save(vaccination);
    }

    public void delete(Vaccination vaccination) {
        session.require(Permission.DELETE_RECORDS);
        vaccinations.delete(vaccination.getId());
    }

    /**
     * Publishes a {@link VaccinationDueEvent} for every overdue vaccination and for every one
     * due within {@code daysAhead} days. Returns the number of events published.
     */
    public int publishDueReminders(int daysAhead) {
        LocalDate today = LocalDate.now(clock);
        List<Vaccination> due = vaccinations.search("", today.plusDays(daysAhead));
        for (Vaccination vaccination : due) {
            events.publish(new VaccinationDueEvent(vaccination, vaccination.daysUntilDue(today)));
        }
        return due.size();
    }
}
