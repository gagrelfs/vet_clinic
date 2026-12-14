package lt.viko.vetclinic.model;

import lt.viko.vetclinic.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimalTest {
    private static final LocalDate BORN = LocalDate.now().minusYears(2);

    @Test
    void rejectsBlankName() {
        assertThrows(ValidationException.class, () -> new Dog(0, "  ", BORN, 10, null, 1));
    }

    @Test
    void rejectsNonPositiveWeight() {
        assertThrows(ValidationException.class, () -> new Cat(0, "Luna", BORN, 0, null, 1));
        assertThrows(ValidationException.class, () -> new Cat(0, "Luna", BORN, -3.5, null, 1));
    }

    @Test
    void rejectsBirthDateInTheFuture() {
        assertThrows(ValidationException.class,
                () -> new Bird(0, "Kiwi", LocalDate.now().plusDays(1), 0.1, null, 1));
    }

    @Test
    void blankMicrochipBecomesNull() {
        assertEquals(null, new Dog(0, "Rex", BORN, 10, "   ", 1).getMicrochip());
    }

    @Test
    void polymorphicFeesDiffer() {
        List<Animal> animals = List.of(
                new Dog(0, "Small", BORN, 10, null, 1),
                new Dog(0, "Big", BORN, 30, null, 1),
                new Cat(0, "Cat", BORN, 4, null, 1),
                new Bird(0, "Bird", BORN, 0.1, null, 1));
        assertEquals(new BigDecimal("30.00"), animals.get(0).calculateExamFee());
        assertEquals(new BigDecimal("40.00"), animals.get(1).calculateExamFee());
        assertEquals(new BigDecimal("25.00"), animals.get(2).calculateExamFee());
        assertEquals(new BigDecimal("20.00"), animals.get(3).calculateExamFee());
    }

    @Test
    void nextVaccinationDateUsesSpeciesInterval() {
        LocalDate given = LocalDate.of(2026, 1, 10);
        assertEquals(given.plusDays(365), new Dog(0, "Rex", BORN, 10, null, 1).calculateNextVaccinationDate(given));
        assertEquals(given.plusDays(180), new Bird(0, "Kiwi", BORN, 0.1, null, 1).calculateNextVaccinationDate(given));
    }

    @ParameterizedTest
    @EnumSource(Species.class)
    void factoryCreatesMatchingSubclass(Species species) {
        Animal animal = AnimalFactory.create(species, 0, "Test", BORN, 5, null, 1);
        assertEquals(species, animal.getSpecies());
        assertTrue(animal.getRequiredVaccines().size() >= 1);
        assertTrue(animal.getVaccinationIntervalDays() > 0);
    }
}
