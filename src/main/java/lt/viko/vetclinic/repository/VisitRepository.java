package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends Repository<Visit> {
    /**
     * Filters visits. Every argument is optional (null or blank = no filter).
     * {@code text} matches animal name, vet name or reason.
     */
    List<Visit> search(String text, VisitStatus status, LocalDate from, LocalDate to);

    /** True when the vet already has a scheduled visit less than {@code minutes} away from {@code time}. */
    boolean isVetBusy(int vetId, LocalDateTime time, int minutes, int excludeVisitId);
}
