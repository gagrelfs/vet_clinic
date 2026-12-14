package lt.viko.vetclinic;

import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.AnimalFactory;
import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Fills an empty database with sample records (started with the {@code --demo} argument). */
public final class DemoData {
    private DemoData() {
    }

    public static void seed(AppContext ctx) {
        if (!ctx.ownerRepository.findAll().isEmpty()) {
            return;
        }
        User vet1 = ctx.userRepository.findByUsername("vet").orElseThrow();
        User vet2 = ctx.userRepository.findByUsername("vet2").orElseThrow();
        assert vet1.getRole() == Role.VET;
        LocalDate today = LocalDate.now();

        Owner o1 = ctx.ownerRepository.save(new Owner(0, "Mantas Jonaitis", "+370 600 11111", "mantas@example.com", "Vilnius, Gedimino pr. 10"));
        Owner o2 = ctx.ownerRepository.save(new Owner(0, "Greta Kazlauskaite", "+370 600 22222", "greta@example.com", "Kaunas, Laisves al. 5"));
        Owner o3 = ctx.ownerRepository.save(new Owner(0, "Tomas Petrauskas", "+370 600 33333", null, "Klaipeda, Taikos pr. 21"));
        Owner o4 = ctx.ownerRepository.save(new Owner(0, "Ieva Stankute", "+370 600 44444", "ieva@example.com", null));

        Animal rex = ctx.animalRepository.save(AnimalFactory.create(Species.DOG, 0, "Rex", today.minusYears(5), 32.5, "900100000000001", o1.getId()));
        Animal luna = ctx.animalRepository.save(AnimalFactory.create(Species.CAT, 0, "Luna", today.minusYears(3), 4.2, "900100000000002", o2.getId()));
        Animal kiwi = ctx.animalRepository.save(AnimalFactory.create(Species.BIRD, 0, "Kiwi", today.minusYears(2), 0.09, null, o3.getId()));
        Animal bella = ctx.animalRepository.save(AnimalFactory.create(Species.DOG, 0, "Bella", today.minusYears(1), 12.0, "900100000000004", o4.getId()));
        Animal misa = ctx.animalRepository.save(AnimalFactory.create(Species.CAT, 0, "Misa", today.minusYears(8), 5.1, "900100000000005", o1.getId()));

        visit(ctx, rex, vet1, today.minusDays(20), 10, "Annual check-up", "Healthy", "40.00", VisitStatus.COMPLETED);
        visit(ctx, luna, vet2, today.minusDays(12), 11, "Vomiting", "Mild gastritis, diet prescribed", "25.00", VisitStatus.COMPLETED);
        visit(ctx, bella, vet1, today.minusDays(5), 9, "Skin rash", "Allergic dermatitis", "55.00", VisitStatus.COMPLETED);
        visit(ctx, kiwi, vet2, today.minusDays(2), 15, "Wing injury", "Sprain, rest advised", "20.00", VisitStatus.COMPLETED);
        visit(ctx, misa, vet1, today.plusDays(1), 10, "Dental check", null, "25.00", VisitStatus.SCHEDULED);
        visit(ctx, rex, vet2, today.plusDays(3), 14, "Limping", null, "40.00", VisitStatus.SCHEDULED);
        visit(ctx, luna, vet1, today.plusDays(6), 16, "Vaccination", null, "25.00", VisitStatus.SCHEDULED);

        vaccinate(ctx, rex, vet1, "Rabies", today.minusDays(350));   // due in 15 days
        vaccinate(ctx, rex, vet1, "DHPP", today.minusDays(400));     // overdue
        vaccinate(ctx, luna, vet2, "Rabies", today.minusDays(100));
        vaccinate(ctx, luna, vet2, "FVRCP", today.minusDays(380));   // overdue
        vaccinate(ctx, kiwi, vet2, "Polyomavirus", today.minusDays(170)); // due in 10 days
        vaccinate(ctx, bella, vet1, "Rabies", today.minusDays(30));
    }

    private static void visit(AppContext ctx, Animal animal, User vet, LocalDate date, int hour,
                              String reason, String diagnosis, String price, VisitStatus status) {
        ctx.visitRepository.save(new Visit(0, animal.getId(), vet.getId(),
                LocalDateTime.of(date, LocalTime.of(hour, 0)), reason, diagnosis, new BigDecimal(price), status));
    }

    private static void vaccinate(AppContext ctx, Animal animal, User vet, String vaccine, LocalDate given) {
        ctx.vaccinationRepository.save(new Vaccination(0, animal.getId(), vet.getId(), vaccine, given,
                animal.calculateNextVaccinationDate(given)));
    }
}
