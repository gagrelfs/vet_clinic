package lt.viko.vetclinic.service;

import lt.viko.vetclinic.TestFixture;
import lt.viko.vetclinic.event.VisitStatusChangedEvent;
import lt.viko.vetclinic.exception.AccessDeniedException;
import lt.viko.vetclinic.exception.InvalidVisitException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VisitServiceTest {
    @TempDir
    Path tempDir;
    TestFixture fx;
    Animal animal;
    /** "Now" of the fixed clock in local time. */
    final LocalDateTime now = LocalDateTime.now(TestFixture.CLOCK);

    @BeforeEach
    void setUp() {
        fx = new TestFixture(tempDir);
        animal = fx.newAnimal(Species.DOG, "Rex", fx.newOwner("Owner").getId());
    }

    private Visit visit(int vetId, LocalDateTime time, VisitStatus status, String diagnosis) {
        return new Visit(0, animal.getId(), vetId, time, "Check", diagnosis, new BigDecimal("30.00"), status);
    }

    @Test
    void schedulesFutureVisit() {
        Visit saved = fx.ctx.visits.save(visit(fx.vet.getId(), now.plusDays(1), VisitStatus.SCHEDULED, null));
        assertEquals(1, fx.ctx.visits.search("", VisitStatus.SCHEDULED, null, null).size());
        assertEquals("Rex", fx.ctx.visits.search("", null, null, null).get(0).getAnimalName());
        assertEquals(saved.getId(), fx.ctx.visits.search("", null, null, null).get(0).getId());
    }

    @Test
    void rejectsNewVisitInThePast() {
        assertThrows(InvalidVisitException.class,
                () -> fx.ctx.visits.save(visit(fx.vet.getId(), now.minusMinutes(1), VisitStatus.SCHEDULED, null)));
    }

    @Test
    void acceptsVisitExactlyNowBoundary() {
        // exactly "now" is not before now, so it is allowed
        fx.ctx.visits.save(visit(fx.vet.getId(), now, VisitStatus.SCHEDULED, null));
    }

    @Test
    void rejectsSecondVisitInsideThirtyMinutesButAllowsAtThirty() {
        LocalDateTime ten = now.plusDays(2).withHour(10).withMinute(0);
        fx.ctx.visits.save(visit(fx.vet.getId(), ten, VisitStatus.SCHEDULED, null));

        assertThrows(InvalidVisitException.class,
                () -> fx.ctx.visits.save(visit(fx.vet.getId(), ten.plusMinutes(15), VisitStatus.SCHEDULED, null)));
        fx.ctx.visits.save(visit(fx.vet.getId(), ten.plusMinutes(30), VisitStatus.SCHEDULED, null));
        // another vet is free at the same time
        fx.ctx.visits.save(visit(fx.vet2.getId(), ten, VisitStatus.SCHEDULED, null));
    }

    @Test
    void editingAVisitDoesNotConflictWithItself() {
        Visit saved = fx.ctx.visits.save(visit(fx.vet.getId(), now.plusDays(1), VisitStatus.SCHEDULED, null));
        saved.setReason("Changed reason");
        fx.ctx.visits.save(saved);
    }

    @Test
    void visitMustBeAssignedToVeterinarian() {
        assertThrows(InvalidVisitException.class,
                () -> fx.ctx.visits.save(visit(fx.receptionist.getId(), now.plusDays(1), VisitStatus.SCHEDULED, null)));
    }

    @Test
    void completedVisitRequiresDiagnosis() {
        assertThrows(InvalidVisitException.class,
                () -> fx.ctx.visits.save(visit(fx.vet.getId(), now.minusDays(1), VisitStatus.COMPLETED, null)));
        fx.ctx.visits.save(visit(fx.vet.getId(), now.minusDays(1), VisitStatus.COMPLETED, "Healthy"));
    }

    @Test
    void statusChangePublishesEvent() {
        List<VisitStatusChangedEvent> received = new ArrayList<>();
        fx.ctx.events.subscribe(VisitStatusChangedEvent.class, received::add);

        Visit saved = fx.ctx.visits.save(visit(fx.vet.getId(), now.plusDays(1), VisitStatus.SCHEDULED, null));
        assertEquals(0, received.size(), "creating a visit is not a status change");

        saved.setDiagnosis("Done");
        saved.setStatus(VisitStatus.COMPLETED);
        fx.ctx.visits.save(saved);

        assertEquals(1, received.size());
        assertEquals(VisitStatus.SCHEDULED, received.get(0).oldStatus());
        assertEquals(VisitStatus.COMPLETED, received.get(0).newStatus());
    }

    @Test
    void suggestedPriceFollowsSpecies() {
        assertEquals(new BigDecimal("30.00"), fx.ctx.visits.suggestedPrice(animal));
    }

    @Test
    void receptionistMayScheduleButNotDelete() {
        fx.signIn(fx.receptionist);
        Visit saved = fx.ctx.visits.save(visit(fx.vet.getId(), now.plusDays(1), VisitStatus.SCHEDULED, null));
        assertThrows(AccessDeniedException.class, () -> fx.ctx.visits.delete(saved));
    }
}
