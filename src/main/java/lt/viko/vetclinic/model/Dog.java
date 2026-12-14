package lt.viko.vetclinic.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Dog extends Animal {
    public Dog(int id, String name, LocalDate birthDate, double weightKg, String microchip, int ownerId) {
        super(id, name, birthDate, weightKg, microchip, ownerId);
    }

    @Override
    public Species getSpecies() {
        return Species.DOG;
    }

    @Override
    public int getVaccinationIntervalDays() {
        return 365;
    }

    @Override
    public List<String> getRequiredVaccines() {
        return List.of("Rabies", "DHPP");
    }

    /** Large dogs (over 25 kg) need more time and staff, so the fee is higher. */
    @Override
    public BigDecimal calculateExamFee() {
        BigDecimal fee = new BigDecimal("30.00");
        return getWeightKg() > 25 ? fee.add(new BigDecimal("10.00")) : fee;
    }

    @Override
    public String getCareNotes() {
        return "Annual booster vaccination, deworming every 3 months, daily exercise.";
    }
}
