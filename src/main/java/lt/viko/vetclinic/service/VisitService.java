package lt.viko.vetclinic.service;

import lt.viko.vetclinic.event.EventBus;
import lt.viko.vetclinic.event.VisitStatusChangedEvent;
import lt.viko.vetclinic.exception.InvalidVisitException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import lt.viko.vetclinic.repository.AnimalRepository;
import lt.viko.vetclinic.repository.UserRepository;
import lt.viko.vetclinic.repository.VisitRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class VisitService {
    /** A vet cannot have two scheduled visits closer than this many minutes. */
    public static final int SLOT_MINUTES = 30;

    private final VisitRepository visits;
    private final AnimalRepository animals;
    private final UserRepository users;
    private final Session session;
    private final EventBus events;
    private final Clock clock;

    public VisitService(VisitRepository visits, AnimalRepository animals, UserRepository users,
                        Session session, EventBus events, Clock clock) {
        this.visits = visits;
        this.animals = animals;
        this.users = users;
        this.session = session;
        this.events = events;
        this.clock = clock;
    }

    public List<Visit> search(String text, VisitStatus status, LocalDate from, LocalDate to) {
        return visits.search(text, status, from, to);
    }

    /** Standard examination fee for the animal; used as the default price of a new visit. */
    public java.math.BigDecimal suggestedPrice(Animal animal) {
        return animal.calculateExamFee();
    }

    public Visit save(Visit visit) {
        session.require(Permission.MANAGE_VISITS);
        validate(visit);

        Optional<Visit> before = visit.getId() == 0 ? Optional.empty() : visits.findById(visit.getId());
        Visit saved = visits.save(visit);

        VisitStatus oldStatus = before.map(Visit::getStatus).orElse(null);
        if (oldStatus != null && oldStatus != saved.getStatus()) {
            events.publish(new VisitStatusChangedEvent(saved, oldStatus, saved.getStatus()));
        }
        return saved;
    }

    public void delete(Visit visit) {
        session.require(Permission.DELETE_RECORDS);
        visits.delete(visit.getId());
    }

    private void validate(Visit visit) {
        if (animals.findById(visit.getAnimalId()).isEmpty()) {
            throw new InvalidVisitException("The selected animal does not exist.");
        }
        Optional<User> vet = users.findById(visit.getVetId());
        if (vet.isEmpty() || vet.get().getRole() != Role.VET) {
            throw new InvalidVisitException("The selected person is not a veterinarian.");
        }
        if (visit.getStatus() == VisitStatus.SCHEDULED) {
            if (visit.getId() == 0 && visit.getVisitTime().isBefore(LocalDateTime.now(clock))) {
                throw new InvalidVisitException("A new visit cannot be scheduled in the past.");
            }
            if (visits.isVetBusy(visit.getVetId(), visit.getVisitTime(), SLOT_MINUTES, visit.getId())) {
                throw new InvalidVisitException("The veterinarian already has a visit within "
                        + SLOT_MINUTES + " minutes of this time.");
            }
        }
        if (visit.getStatus() == VisitStatus.COMPLETED && visit.getDiagnosis() == null) {
            throw new InvalidVisitException("A completed visit must have a diagnosis.");
        }
    }
}
