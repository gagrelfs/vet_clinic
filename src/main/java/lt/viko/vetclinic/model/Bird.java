package lt.viko.vetclinic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Bird extends Animal {
    public Bird(int id, String name, LocalDate birthDate, double weightKg, String microchip, int ownerId) {
        super(id, name, birthDate, weightKg, microchip, ownerId);
    }

    @Override
    public Species getSpecies() {
        return Species.BIRD;
    }

    /** Birds are checked twice a year in this clinic. */
    @Override
    public int getVaccinationIntervalDays() {
        return 180;
    }

    @Override
    public List<String> getRequiredVaccines() {
        return List.of("Polyomavirus");
    }

    @Override
    public BigDecimal calculateExamFee() {
        return new BigDecimal("20.00");
    }

    @Override
    public String getCareNotes() {
        return "Check-up every 6 months, beak and claw inspection, species-specific diet.";
    }
}
