package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Species;

import java.util.List;
import java.util.Optional;

public interface AnimalRepository extends Repository<Animal> {
    /** Search by animal name, microchip or owner name; {@code species} may be null for "all species". */
    List<Animal> search(String text, Species species);

    List<Animal> findByOwner(int ownerId);

    Optional<Animal> findByMicrochip(String microchip);
}
