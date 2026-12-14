package lt.viko.vetclinic.service;

import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.repository.AnimalRepository;
import lt.viko.vetclinic.repository.OwnerRepository;

import java.util.List;

public class OwnerService {
    private final OwnerRepository owners;
    private final AnimalRepository animals;
    private final Session session;

    public OwnerService(OwnerRepository owners, AnimalRepository animals, Session session) {
        this.owners = owners;
        this.animals = animals;
        this.session = session;
    }

    public List<Owner> search(String text) {
        return owners.search(text);
    }

    public Owner save(Owner owner) {
        session.require(Permission.MANAGE_OWNERS);
        return owners.save(owner);
    }

    public void delete(Owner owner) {
        session.require(Permission.DELETE_RECORDS);
        int count = animals.findByOwner(owner.getId()).size();
        if (count > 0) {
            throw new ValidationException("Owner '" + owner.getFullName() + "' still has " + count
                    + " animal(s). Delete or reassign the animals first.");
        }
        owners.delete(owner.getId());
    }
}
