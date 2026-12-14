package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.model.Vaccination;

import java.time.LocalDate;
import java.util.List;

public interface VaccinationRepository extends Repository<Vaccination> {
    /**
     * Search by animal name or vaccine name. When {@code dueUntil} is not null, only the latest
     * dose of each vaccine whose next-due date is on or before that date is returned
     * (overdue vaccinations included).
     */
    List<Vaccination> search(String text, LocalDate dueUntil);

    List<Vaccination> findByAnimal(int animalId);
}
