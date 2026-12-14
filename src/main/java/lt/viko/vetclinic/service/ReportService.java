package lt.viko.vetclinic.service;

import lt.viko.vetclinic.exception.ClinicException;
import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.repository.ReportRepository;
import lt.viko.vetclinic.repository.ReportRepository.RevenueRow;
import lt.viko.vetclinic.repository.VaccinationRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportService {
    private final ReportRepository reports;
    private final VaccinationRepository vaccinations;
    private final Session session;
    private final Clock clock;

    public ReportService(ReportRepository reports, VaccinationRepository vaccinations, Session session, Clock clock) {
        this.reports = reports;
        this.vaccinations = vaccinations;
        this.session = session;
        this.clock = clock;
    }

    public List<RevenueRow> revenueByVet(LocalDate from, LocalDate to) {
        session.require(Permission.VIEW_REPORTS);
        if (from == null || to == null || to.isBefore(from)) {
            throw new ValidationException("The end date must not be before the start date.");
        }
        return reports.revenueByVet(from, to);
    }

    public BigDecimal totalRevenue(List<RevenueRow> rows) {
        return rows.stream().map(RevenueRow::total).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<Species, Integer> animalsBySpecies() {
        session.require(Permission.VIEW_REPORTS);
        return reports.countAnimalsBySpecies();
    }

    /** Overdue vaccinations and those due within the next {@code daysAhead} days, earliest first. */
    public List<Vaccination> dueVaccinations(int daysAhead) {
        session.require(Permission.VIEW_REPORTS);
        return vaccinations.search("", LocalDate.now(clock).plusDays(daysAhead));
    }

    /** Writes the revenue report as a semicolon-separated CSV file that opens correctly in Excel. */
    public void exportRevenueCsv(Path file, List<RevenueRow> rows) {
        session.require(Permission.VIEW_REPORTS);
        StringBuilder csv = new StringBuilder("Veterinarian;Completed visits;Revenue (EUR)\n");
        for (RevenueRow row : rows) {
            csv.append(escape(row.vetName())).append(';').append(row.completedVisits()).append(';')
                    .append(row.total().toPlainString()).append('\n');
        }
        csv.append("Total;;").append(totalRevenue(rows).toPlainString()).append('\n');
        try {
            Files.writeString(file, csv, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ClinicException("Cannot write the file " + file + ": " + e.getMessage(), e);
        }
    }

    private static String escape(String value) {
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
