package lt.viko.vetclinic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Cat extends Animal {
    public Cat(int id, String name, LocalDate birthDate, double weightKg, String microchip, int ownerId) {
        super(id, name, birthDate, weightKg, microchip, ownerId);
    }

    @Override
    public Species getSpecies() {
        return Species.CAT;
    }

    @Override
    public int getVaccinationIntervalDays() {
        return 365;
    }

    @Override
    public List<String> getRequiredVaccines() {
        return List.of("Rabies", "FVRCP");
    }

    @Override
    public BigDecimal calculateExamFee() {
        return new BigDecimal("25.00");
    }

    @Override
    public String getCareNotes() {
        return "Annual booster vaccination, regular dental check, indoor cats need weight control.";
    }
}
