package lt.viko.vetclinic;

import lt.viko.vetclinic.event.EventBus;
import lt.viko.vetclinic.repository.AnimalRepository;
import lt.viko.vetclinic.repository.OwnerRepository;
import lt.viko.vetclinic.repository.ReportRepository;
import lt.viko.vetclinic.repository.UserRepository;
import lt.viko.vetclinic.repository.VaccinationRepository;
import lt.viko.vetclinic.repository.VisitRepository;
import lt.viko.vetclinic.repository.sqlite.Database;
import lt.viko.vetclinic.repository.sqlite.SqliteAnimalRepository;
import lt.viko.vetclinic.repository.sqlite.SqliteOwnerRepository;
import lt.viko.vetclinic.repository.sqlite.SqliteReportRepository;
import lt.viko.vetclinic.repository.sqlite.SqliteUserRepository;
import lt.viko.vetclinic.repository.sqlite.SqliteVaccinationRepository;
import lt.viko.vetclinic.repository.sqlite.SqliteVisitRepository;
import lt.viko.vetclinic.service.AnimalService;
import lt.viko.vetclinic.service.AuthService;
import lt.viko.vetclinic.service.OwnerService;
import lt.viko.vetclinic.service.ReportService;
import lt.viko.vetclinic.service.Session;
import lt.viko.vetclinic.service.VaccinationService;
import lt.viko.vetclinic.service.VisitService;

import java.time.Clock;

/**
 * Composition root: the only place that knows the concrete SQLite classes.
 * Everything else receives interfaces (repositories) through constructors.
 */
public final class AppContext {
    public final Session session = new Session();
    public final EventBus events = new EventBus();

    public final OwnerRepository ownerRepository;
    public final AnimalRepository animalRepository;
    public final UserRepository userRepository;
    public final VisitRepository visitRepository;
    public final VaccinationRepository vaccinationRepository;
    public final ReportRepository reportRepository;

    public final AuthService auth;
    public final OwnerService owners;
    public final AnimalService animals;
    public final VisitService visits;
    public final VaccinationService vaccinations;
    public final ReportService reports;

    public AppContext(Database database, Clock clock) {
        database.initSchema();
        ownerRepository = new SqliteOwnerRepository(database);
        animalRepository = new SqliteAnimalRepository(database);
        userRepository = new SqliteUserRepository(database);
        visitRepository = new SqliteVisitRepository(database);
        vaccinationRepository = new SqliteVaccinationRepository(database);
        reportRepository = new SqliteReportRepository(database);

        auth = new AuthService(userRepository, session);
        owners = new OwnerService(ownerRepository, animalRepository, session);
        animals = new AnimalService(animalRepository, ownerRepository, session);
        visits = new VisitService(visitRepository, animalRepository, userRepository, session, events, clock);
        vaccinations = new VaccinationService(vaccinationRepository, animalRepository, session, events, clock);
        reports = new ReportService(reportRepository, vaccinationRepository, session, clock);

        auth.seedDefaultUsers();
    }
}
