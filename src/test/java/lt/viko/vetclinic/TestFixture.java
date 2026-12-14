package lt.viko.vetclinic;

import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.AnimalFactory;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.repository.sqlite.Database;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Builds an application context on a fresh temporary SQLite file with a fixed clock. */
public final class TestFixture {
    /** Wednesday 2026-06-10, 12:00 - all time-based tests use this moment. */
    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-10T09:00:00Z"), ZoneId.of("Europe/Vilnius"));
    public static final LocalDate TODAY = LocalDate.now(CLOCK);

    public final AppContext ctx;
    public final User admin;
    public final User vet;
    public final User vet2;
    public final User receptionist;

    public TestFixture(Path tempDir) {
        ctx = new AppContext(new Database(tempDir.resolve("test.db")), CLOCK);
        admin = ctx.userRepository.findByUsername("admin").orElseThrow();
        vet = ctx.userRepository.findByUsername("vet").orElseThrow();
        vet2 = ctx.userRepository.findByUsername("vet2").orElseThrow();
        receptionist = ctx.userRepository.findByUsername("reception").orElseThrow();
        signIn(admin);
    }

    public void signIn(User user) {
        ctx.session.start(user);
    }

    public Owner newOwner(String name) {
        return ctx.ownerRepository.save(new Owner(0, name, "+370 600 00000", null, null));
    }

    public Animal newAnimal(Species species, String name, int ownerId) {
        return ctx.animalRepository.save(AnimalFactory.create(species, 0, name, TODAY.minusYears(3), 12, null, ownerId));
    }

    public static boolean isVet(User user) {
        return user.getRole() == Role.VET;
    }
}
