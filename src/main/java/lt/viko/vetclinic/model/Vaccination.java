package lt.viko.vetclinic.model;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.util.Validator;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Vaccination {
    private int id;
    private int animalId;
    private int vetId;
    private String vaccineName;
    private LocalDate dateGiven;
    private LocalDate nextDue;
    /** Read-only values filled by joins, used only for display. */
    private String animalName;
    private String vetName;

    public Vaccination(int id, int animalId, int vetId, String vaccineName, LocalDate dateGiven, LocalDate nextDue) {
        this.id = id;
        this.animalId = animalId;
        this.vetId = vetId;
        setVaccineName(vaccineName);
        setDateGiven(dateGiven);
        setNextDue(nextDue);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAnimalId() {
        return animalId;
    }

    public int getVetId() {
        return vetId;
    }

    public String getVaccineName() {
        return vaccineName;
    }

    public final void setVaccineName(String vaccineName) {
        this.vaccineName = Validator.requireText(vaccineName, "Vaccine name", 60);
    }

    public LocalDate getDateGiven() {
        return dateGiven;
    }

    public final void setDateGiven(LocalDate dateGiven) {
        this.dateGiven = Validator.requireNotFuture(dateGiven, "Vaccination date");
    }

    public LocalDate getNextDue() {
        return nextDue;
    }

    public final void setNextDue(LocalDate nextDue) {
        if (nextDue == null) {
            throw new ValidationException("Next due date is required.");
        }
        if (dateGiven != null && nextDue.isBefore(dateGiven)) {
            throw new ValidationException("Next due date must not be before the vaccination date.");
        }
        this.nextDue = nextDue;
    }

    /** Days from {@code today} until the next dose is due; negative when overdue. */
    public long daysUntilDue(LocalDate today) {
        return ChronoUnit.DAYS.between(today, nextDue);
    }

    public String getAnimalName() {
        return animalName;
    }

    public void setAnimalName(String animalName) {
        this.animalName = animalName;
    }

    public String getVetName() {
        return vetName;
    }

    public void setVetName(String vetName) {
        this.vetName = vetName;
    }
}
