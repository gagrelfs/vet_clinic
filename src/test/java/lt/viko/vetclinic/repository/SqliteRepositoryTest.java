package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.TestFixture;
import lt.viko.vetclinic.exception.DataAccessException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.AnimalFactory;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteRepositoryTest {
    @TempDir
    Path tempDir;
    TestFixture fx;

    @BeforeEach
    void setUp() {
        fx = new TestFixture(tempDir);
    }

    @Test
    void ownerCrudRoundTrip() {
        Owner saved = fx.ctx.ownerRepository.save(new Owner(0, "Jonas Jonaitis", "+370 600 11111", "j@example.com", "Vilnius"));
        assertNotEquals(0, saved.getId());

        saved.setPhone("+370 600 22222");
        fx.ctx.ownerRepository.save(saved);
        assertEquals("+370 600 22222", fx.ctx.ownerRepository.findById(saved.getId()).orElseThrow().getPhone());

        fx.ctx.ownerRepository.delete(saved.getId());
        assertTrue(fx.ctx.ownerRepository.findById(saved.getId()).isEmpty());
    }

    @Test
    void updatingMissingRecordFails() {
        Owner ghost = new Owner(999, "Ghost", "+370 600 00000", null, null);
        assertThrows(DataAccessException.class, () -> fx.ctx.ownerRepository.save(ghost));
    }

    @Test
    void animalIsLoadedAsCorrectSubclass() {
        Owner owner = fx.newOwner("Owner");
        fx.newAnimal(Species.DOG, "Rex", owner.getId());
        fx.newAnimal(Species.BIRD, "Kiwi", owner.getId());

        List<Animal> all = fx.ctx.animalRepository.findAll();
        assertEquals(2, all.size());
        assertEquals(Species.BIRD, all.stream().filter(a -> a.getName().equals("Kiwi")).findFirst().orElseThrow().getSpecies());
        assertEquals("Owner", all.get(0).getOwnerName());
    }

    @Test
    void searchFiltersBySpeciesAndText() {
        Owner anna = fx.newOwner("Anna Annaite");
        Owner bob = fx.newOwner("Bob Bobaitis");
        fx.newAnimal(Species.DOG, "Rex", anna.getId());
        fx.newAnimal(Species.CAT, "Luna", anna.getId());
        fx.newAnimal(Species.CAT, "Misa", bob.getId());

        assertEquals(2, fx.ctx.animalRepository.search("", Species.CAT).size());
        assertEquals(2, fx.ctx.animalRepository.search("annaite", null).size());
        assertEquals(1, fx.ctx.animalRepository.search("annaite", Species.DOG).size());
        assertEquals(0, fx.ctx.animalRepository.search("nobody", null).size());
    }

    @Test
    void searchTreatsWildcardCharactersAsPlainText() {
        Owner owner = fx.newOwner("Owner");
        fx.newAnimal(Species.DOG, "Rex", owner.getId());
        assertEquals(0, fx.ctx.animalRepository.search("%", null).size());
        assertEquals(0, fx.ctx.animalRepository.search("R_x", null).size());
    }

    @Test
    void searchIsSafeAgainstSqlInjectionText() {
        Owner owner = fx.newOwner("Owner");
        fx.newAnimal(Species.DOG, "Rex", owner.getId());
        assertEquals(0, fx.ctx.animalRepository.search("'; DROP TABLE animals; --", null).size());
        assertEquals(1, fx.ctx.animalRepository.findAll().size());
    }

    @Test
    void duplicateMicrochipViolatesUniqueConstraint() {
        Owner owner = fx.newOwner("Owner");
        fx.ctx.animalRepository.save(AnimalFactory.create(Species.DOG, 0, "A", LocalDate.of(2020, 1, 1), 10, "CHIP1", owner.getId()));
        Animal duplicate = AnimalFactory.create(Species.CAT, 0, "B", LocalDate.of(2020, 1, 1), 4, "CHIP1", owner.getId());
        DataAccessException e = assertThrows(DataAccessException.class, () -> fx.ctx.animalRepository.save(duplicate));
        assertTrue(e.getMessage().contains("unique"));
    }

    @Test
    void ownerWithAnimalsCannotBeDeletedByRepository() {
        Owner owner = fx.newOwner("Owner");
        fx.newAnimal(Species.DOG, "Rex", owner.getId());
        assertThrows(DataAccessException.class, () -> fx.ctx.ownerRepository.delete(owner.getId()));
    }

    @Test
    void animalWithMissingOwnerIsRejectedByForeignKey() {
        Animal orphan = AnimalFactory.create(Species.DOG, 0, "Orphan", LocalDate.of(2020, 1, 1), 10, null, 12345);
        assertThrows(DataAccessException.class, () -> fx.ctx.animalRepository.save(orphan));
    }

    @Test
    void deletingAnimalCascadesToVisitsAndVaccinations() {
        Owner owner = fx.newOwner("Owner");
        Animal animal = fx.newAnimal(Species.DOG, "Rex", owner.getId());
        fx.ctx.visitRepository.save(new Visit(0, animal.getId(), fx.vet.getId(), LocalDateTime.of(2026, 7, 1, 10, 0),
                "Check", null, BigDecimal.TEN, VisitStatus.SCHEDULED));
        fx.ctx.vaccinationRepository.save(new Vaccination(0, animal.getId(), fx.vet.getId(), "Rabies",
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 1, 1)));

        fx.ctx.animalRepository.delete(animal.getId());

        assertTrue(fx.ctx.visitRepository.findAll().isEmpty());
        assertTrue(fx.ctx.vaccinationRepository.findAll().isEmpty());
    }

    @Test
    void visitSearchFiltersByStatusAndDateRange() {
        Owner owner = fx.newOwner("Owner");
        Animal animal = fx.newAnimal(Species.DOG, "Rex", owner.getId());
        saveVisit(animal.getId(), LocalDateTime.of(2026, 5, 1, 10, 0), VisitStatus.COMPLETED, "10.00");
        saveVisit(animal.getId(), LocalDateTime.of(2026, 5, 20, 10, 0), VisitStatus.COMPLETED, "20.00");
        saveVisit(animal.getId(), LocalDateTime.of(2026, 7, 1, 10, 0), VisitStatus.SCHEDULED, "30.00");

        assertEquals(3, fx.ctx.visitRepository.search("", null, null, null).size());
        assertEquals(2, fx.ctx.visitRepository.search("", VisitStatus.COMPLETED, null, null).size());
        assertEquals(1, fx.ctx.visitRepository.search("", null, LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 31)).size());
        // boundary: both dates are inclusive
        assertEquals(1, fx.ctx.visitRepository.search("", null, LocalDate.of(2026, 5, 20), LocalDate.of(2026, 5, 20)).size());
    }

    @Test
    void vetBusyDetectionUsesTimeWindow() {
        Owner owner = fx.newOwner("Owner");
        Animal animal = fx.newAnimal(Species.DOG, "Rex", owner.getId());
        LocalDateTime ten = LocalDateTime.of(2026, 7, 1, 10, 0);
        saveVisit(animal.getId(), ten, VisitStatus.SCHEDULED, "10.00");

        assertTrue(fx.ctx.visitRepository.isVetBusy(fx.vet.getId(), ten.plusMinutes(29), 30, 0));
        assertTrue(!fx.ctx.visitRepository.isVetBusy(fx.vet.getId(), ten.plusMinutes(30), 30, 0));
        assertTrue(!fx.ctx.visitRepository.isVetBusy(fx.vet2.getId(), ten, 30, 0));
    }

    @Test
    void revenueReportCountsOnlyCompletedVisits() {
        Owner owner = fx.newOwner("Owner");
        Animal animal = fx.newAnimal(Species.DOG, "Rex", owner.getId());
        saveVisit(animal.getId(), LocalDateTime.of(2026, 5, 1, 10, 0), VisitStatus.COMPLETED, "10.50");
        saveVisit(animal.getId(), LocalDateTime.of(2026, 5, 2, 10, 0), VisitStatus.COMPLETED, "20.00");
        saveVisit(animal.getId(), LocalDateTime.of(2026, 5, 3, 10, 0), VisitStatus.CANCELLED, "99.00");

        var rows = fx.ctx.reportRepository.revenueByVet(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31));
        assertEquals(1, rows.size());
        assertEquals(2, rows.get(0).completedVisits());
        assertEquals(new BigDecimal("30.50"), rows.get(0).total());
    }

    @Test
    void dueSearchReturnsOnlyLatestDoseOfEachVaccine() {
        Owner owner = fx.newOwner("Owner");
        Animal animal = fx.newAnimal(Species.DOG, "Rex", owner.getId());
        // old dose (would be overdue) was repeated later, so only the new dose counts
        fx.ctx.vaccinationRepository.save(new Vaccination(0, animal.getId(), fx.vet.getId(), "Rabies",
                LocalDate.of(2024, 1, 1), LocalDate.of(2025, 1, 1)));
        fx.ctx.vaccinationRepository.save(new Vaccination(0, animal.getId(), fx.vet.getId(), "Rabies",
                LocalDate.of(2025, 1, 5), LocalDate.of(2026, 1, 5)));
        fx.ctx.vaccinationRepository.save(new Vaccination(0, animal.getId(), fx.vet.getId(), "DHPP",
                LocalDate.of(2025, 2, 1), LocalDate.of(2026, 2, 1)));

        List<Vaccination> due = fx.ctx.vaccinationRepository.search("", LocalDate.of(2026, 6, 10));
        assertEquals(2, due.size());
        assertEquals(3, fx.ctx.vaccinationRepository.search("", null).size());
    }

    private void saveVisit(int animalId, LocalDateTime time, VisitStatus status, String price) {
        fx.ctx.visitRepository.save(new Visit(0, animalId, fx.vet.getId(), time, "Check",
                status == VisitStatus.COMPLETED ? "Fine" : null, new BigDecimal(price), status));
    }
}
