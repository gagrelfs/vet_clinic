package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.model.Species;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportRepository {
    /** One line of the revenue report. */
    record RevenueRow(String vetName, int completedVisits, BigDecimal total) {
    }

    /** Completed visits grouped by veterinarian within the date range (inclusive). */
    List<RevenueRow> revenueByVet(LocalDate from, LocalDate to);

    Map<Species, Integer> countAnimalsBySpecies();
}
