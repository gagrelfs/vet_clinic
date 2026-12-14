package lt.viko.vetclinic.service;

import lt.viko.vetclinic.TestFixture;
import lt.viko.vetclinic.event.VaccinationDueEvent;
import lt.viko.vetclinic.exception.AccessDeniedException;
import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import lt.viko.vetclinic.repository.ReportRepository.RevenueRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VaccinationAndReportTest {
    @TempDir
    Path tempDir;
    TestFixture fx;
    Animal dog;
    Animal bird;
    final LocalDate today = TestFixture.TODAY;

    @BeforeEach
    void setUp() {
        fx = new TestFixture(tempDir);
        int owner = fx.newOwner("Owner").getId();
        dog = fx.newAnimal(Species.DOG, "Rex", owner);
        bird = fx.newAnimal(Species.BIRD, "Kiwi", owner);
        fx.signIn(fx.vet);
    }

    private Vaccination record(Animal animal, String vaccine, LocalDate given) {
        // the next-due value passed here is deliberately wrong: the service must replace it
        return fx.ctx.vaccinations.save(new Vaccination(0, animal.getId(), fx.vet.getId(), vaccine, given, given.plusDays(1)));
    }

    @Test
    void nextDueIsCalculatedFromSpecies() {
        assertEquals(today.plusDays(365), record(dog, "Rabies", today).getNextDue());
        assertEquals(today.plusDays(180), record(bird, "Polyomavirus", today).getNextDue());
    }

    @Test
    void rejectsVaccinationDateInTheFuture() {
        assertThrows(ValidationException.class, () -> record(dog, "Rabies", today.plusDays(1)));
    }

    @Test
    void receptionistCannotRecordVaccinations() {
        fx.signIn(fx.receptionist);
        assertThrows(AccessDeniedException.class, () -> record(dog, "Rabies", today));
    }

    @Test
    void remindersCoverOverdueAndBoundaryDay() {
        // dog: given 365 days ago -> due exactly today (boundary, must be reported as 0 days left)
        record(dog, "Rabies", today.minusDays(365));
        // dog: given 400 days ago -> overdue by 35 days
        record(dog, "DHPP", today.minusDays(400));
        // bird: due in 31 days -> outside the 30-day window
        record(bird, "Polyomavirus", today.minusDays(149));

        List<VaccinationDueEvent> events = new ArrayList<>();
        fx.ctx.events.subscribe(VaccinationDueEvent.class, events::add);

        int published = fx.ctx.vaccinations.publishDueReminders(30);

        assertEquals(2, published);
        assertEquals(2, events.size());
        assertTrue(events.stream().anyMatch(e -> e.daysLeft() == 0 && !e.isOverdue()));
        assertTrue(events.stream().anyMatch(e -> e.daysLeft() == -35 && e.isOverdue()));
    }

    @Test
    void vaccinationDueExactlyAtWindowEndIsIncluded() {
        record(bird, "Polyomavirus", today.minusDays(150)); // due in 30 days
        assertEquals(1, fx.ctx.vaccinations.publishDueReminders(30));
        assertEquals(0, fx.ctx.vaccinations.publishDueReminders(29));
    }

    @Test
    void revenueReportValidatesDatesAndSumsTotal() {
        fx.signIn(fx.admin);
        fx.ctx.visitRepository.save(new Visit(0, dog.getId(), fx.vet.getId(), LocalDateTime.of(2026, 6, 1, 10, 0),
                "Check", "Fine", new BigDecimal("40.00"), VisitStatus.COMPLETED));
        fx.ctx.visitRepository.save(new Visit(0, bird.getId(), fx.vet2.getId(), LocalDateTime.of(2026, 6, 2, 10, 0),
                "Check", "Fine", new BigDecimal("20.00"), VisitStatus.COMPLETED));

        List<RevenueRow> rows = fx.ctx.reports.revenueByVet(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 6, 30));
        assertEquals(2, rows.size());
        assertEquals(new BigDecimal("60.00"), fx.ctx.reports.totalRevenue(rows));
        assertThrows(ValidationException.class,
                () -> fx.ctx.reports.revenueByVet(LocalDate.of(2026, 6, 30), LocalDate.of(2026, 6, 1)));
    }

    @Test
    void receptionistCannotViewReports() {
        fx.signIn(fx.receptionist);
        assertThrows(AccessDeniedException.class, () -> fx.ctx.reports.animalsBySpecies());
    }

    @Test
    void csvExportEscapesSeparatorsAndAddsTotal() throws IOException {
        Path file = tempDir.resolve("revenue.csv");
        List<RevenueRow> rows = List.of(new RevenueRow("Dr. \"A;B\"", 2, new BigDecimal("60.00")));
        fx.ctx.reports.exportRevenueCsv(file, rows);

        List<String> lines = Files.readAllLines(file);
        assertEquals("Veterinarian;Completed visits;Revenue (EUR)", lines.get(0));
        assertEquals("\"Dr. \"\"A;B\"\"\";2;60.00", lines.get(1));
        assertEquals("Total;;60.00", lines.get(2));
    }

    @Test
    void speciesStatisticsIncludeEmptySpecies() {
        var counts = fx.ctx.reports.animalsBySpecies();
        assertEquals(1, counts.get(Species.DOG));
        assertEquals(1, counts.get(Species.BIRD));
        assertEquals(0, counts.get(Species.CAT));
    }
}
