package lt.viko.vetclinic.model;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.util.Validator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Visit {
    private int id;
    private int animalId;
    private int vetId;
    private LocalDateTime visitTime;
    private String reason;
    private String diagnosis;
    private BigDecimal price;
    private VisitStatus status;
    /** Read-only values filled by joins, used only for display. */
    private String animalName;
    private String vetName;

    public Visit(int id, int animalId, int vetId, LocalDateTime visitTime, String reason,
                 String diagnosis, BigDecimal price, VisitStatus status) {
        this.id = id;
        this.animalId = animalId;
        this.vetId = vetId;
        setVisitTime(visitTime);
        setReason(reason);
        setDiagnosis(diagnosis);
        setPrice(price);
        setStatus(status);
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

    public void setAnimalId(int animalId) {
        this.animalId = animalId;
    }

    public int getVetId() {
        return vetId;
    }

    public void setVetId(int vetId) {
        this.vetId = vetId;
    }

    public LocalDateTime getVisitTime() {
        return visitTime;
    }

    public final void setVisitTime(LocalDateTime visitTime) {
        if (visitTime == null) {
            throw new ValidationException("Visit date and time are required.");
        }
        this.visitTime = visitTime.truncatedTo(ChronoUnit.MINUTES);
    }

    public String getReason() {
        return reason;
    }

    public final void setReason(String reason) {
        this.reason = Validator.requireText(reason, "Reason", 200);
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public final void setDiagnosis(String diagnosis) {
        this.diagnosis = Validator.optionalText(diagnosis, "Diagnosis", 500);
    }

    public BigDecimal getPrice() {
        return price;
    }

    public final void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new ValidationException("Price must not be negative.");
        }
        this.price = price;
    }

    public VisitStatus getStatus() {
        return status;
    }

    public final void setStatus(VisitStatus status) {
        if (status == null) {
            throw new ValidationException("Visit status is required.");
        }
        this.status = status;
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
