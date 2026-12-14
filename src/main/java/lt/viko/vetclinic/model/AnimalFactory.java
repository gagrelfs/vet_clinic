package lt.viko.vetclinic.model;

import java.time.LocalDate;

/** Creates the correct {@link Animal} subclass for a {@link Species}. */
public final class AnimalFactory {
    private AnimalFactory() {
    }

    public static Animal create(Species species, int id, String name, LocalDate birthDate,
                                double weightKg, String microchip, int ownerId) {
        return switch (species) {
            case DOG -> new Dog(id, name, birthDate, weightKg, microchip, ownerId);
            case CAT -> new Cat(id, name, birthDate, weightKg, microchip, ownerId);
            case BIRD -> new Bird(id, name, birthDate, weightKg, microchip, ownerId);
        };
    }
}
