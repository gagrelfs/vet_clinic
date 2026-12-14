package lt.viko.vetclinic.model;

import lt.viko.vetclinic.util.Validator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

/**
 * Base class of the animal hierarchy (Animal -> Dog / Cat / Bird).
 * <p>
 * Encapsulation: fields are private and every setter validates its input, so an invalid
 * animal can never exist. Polymorphism: subclasses override the abstract methods to give
 * species-specific vaccination schedules, fees and care advice.
 */
public abstract class Animal {
    private int id;
    private String name;
    private LocalDate birthDate;
    private double weightKg;
    private String microchip;
    private int ownerId;
    /** Read-only value filled by joins, used only for display. */
    private String ownerName;

    protected Animal(int id, String name, LocalDate birthDate, double weightKg, String microchip, int ownerId) {
        this.id = id;
        setName(name);
        setBirthDate(birthDate);
        setWeightKg(weightKg);
        setMicrochip(microchip);
        this.ownerId = ownerId;
    }

    // ---- species specific behaviour (polymorphism) ----

    public abstract Species getSpecies();

    /** Number of days after which a vaccine given to this species must be repeated. */
    public abstract int getVaccinationIntervalDays();

    /** Vaccines that are normally given to this species. */
    public abstract List<String> getRequiredVaccines();

    /** Price of a standard examination. */
    public abstract BigDecimal calculateExamFee();

    public abstract String getCareNotes();

    // ---- common behaviour ----

    public LocalDate calculateNextVaccinationDate(LocalDate dateGiven) {
        return dateGiven.plusDays(getVaccinationIntervalDays());
    }

    public int getAgeYears() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    // ---- accessors with validation ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        this.name = Validator.requireText(name, "Animal name", 50);
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public final void setBirthDate(LocalDate birthDate) {
        this.birthDate = Validator.requireNotFuture(birthDate, "Birth date");
    }

    public double getWeightKg() {
        return weightKg;
    }

    public final void setWeightKg(double weightKg) {
        this.weightKg = Validator.requirePositive(weightKg, "Weight");
    }

    public String getMicrochip() {
        return microchip;
    }

    public final void setMicrochip(String microchip) {
        this.microchip = Validator.optionalText(microchip, "Microchip", 20);
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    @Override
    public String toString() {
        return name + " (" + getSpecies() + ")";
    }
}
