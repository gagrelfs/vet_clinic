package lt.viko.vetclinic.service;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.repository.AnimalRepository;
import lt.viko.vetclinic.repository.OwnerRepository;

import java.util.List;
import java.util.Optional;

public class AnimalService {
    private final AnimalRepository animals;
    private final OwnerRepository owners;
    private final Session session;

    public AnimalService(AnimalRepository animals, OwnerRepository owners, Session session) {
        this.animals = animals;
        this.owners = owners;
        this.session = session;
    }

    public List<Animal> search(String text, Species species) {
        return animals.search(text, species);
    }

    public Animal save(Animal animal) {
        session.require(Permission.MANAGE_ANIMALS);
        if (owners.findById(animal.getOwnerId()).isEmpty()) {
            throw new ValidationException("The selected owner does not exist.");
        }
        if (animal.getMicrochip() != null) {
            Optional<Animal> same = animals.findByMicrochip(animal.getMicrochip());
            if (same.isPresent() && same.get().getId() != animal.getId()) {
                throw new ValidationException("Microchip " + animal.getMicrochip()
                        + " is already registered to " + same.get().getName() + ".");
            }
        }
        return animals.save(animal);
    }

    public void delete(Animal animal) {
        session.require(Permission.DELETE_RECORDS);
        animals.delete(animal.getId());
    }
}
