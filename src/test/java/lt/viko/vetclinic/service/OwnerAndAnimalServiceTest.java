package lt.viko.vetclinic.service;

import lt.viko.vetclinic.TestFixture;
import lt.viko.vetclinic.exception.AccessDeniedException;
import lt.viko.vetclinic.exception.ValidationException;
import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.AnimalFactory;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Species;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerAndAnimalServiceTest {
    @TempDir
    Path tempDir;
    TestFixture fx;

    @BeforeEach
    void setUp() {
        fx = new TestFixture(tempDir);
    }

    private Animal dog(String name, String chip, int ownerId) {
        return AnimalFactory.create(Species.DOG, 0, name, LocalDate.of(2020, 1, 1), 12, chip, ownerId);
    }

    @Test
    void duplicateMicrochipGivesFriendlyMessage() {
        Owner owner = fx.newOwner("Owner");
        fx.ctx.animals.save(dog("Rex", "CHIP-1", owner.getId()));
        ValidationException e = assertThrows(ValidationException.class,
                () -> fx.ctx.animals.save(dog("Max", "CHIP-1", owner.getId())));
        assertTrue(e.getMessage().contains("Rex"));
    }

    @Test
    void animalKeepsItsOwnMicrochipWhenEdited() {
        Owner owner = fx.newOwner("Owner");
        Animal rex = fx.ctx.animals.save(dog("Rex", "CHIP-1", owner.getId()));
        rex.setName("Rex II");
        fx.ctx.animals.save(rex);
        assertEquals("Rex II", fx.ctx.animals.search("", null).get(0).getName());
    }

    @Test
    void animalNeedsExistingOwner() {
        assertThrows(ValidationException.class, () -> fx.ctx.animals.save(dog("Rex", null, 4242)));
    }

    @Test
    void ownerWithAnimalsCannotBeDeletedAndMessageSaysWhy() {
        Owner owner = fx.newOwner("Owner");
        fx.newAnimal(Species.CAT, "Luna", owner.getId());
        ValidationException e = assertThrows(ValidationException.class, () -> fx.ctx.owners.delete(owner));
        assertTrue(e.getMessage().contains("1 animal"));

        // after the animal is removed the owner can be deleted
        fx.ctx.animals.delete(fx.ctx.animals.search("Luna", null).get(0));
        fx.ctx.owners.delete(owner);
        assertTrue(fx.ctx.owners.search("").isEmpty());
    }

    @Test
    void roleRestrictionsAreEnforcedInServices() {
        Owner owner = fx.newOwner("Owner");
        fx.signIn(fx.vet);
        assertThrows(AccessDeniedException.class,
                () -> fx.ctx.owners.save(new Owner(0, "New", "+370 600 00000", null, null)));
        assertThrows(AccessDeniedException.class, () -> fx.ctx.owners.delete(owner));

        fx.signIn(fx.receptionist);
        fx.ctx.owners.save(new Owner(0, "New", "+370 600 00000", null, null));
        assertThrows(AccessDeniedException.class, () -> fx.ctx.owners.delete(owner));
    }
}
