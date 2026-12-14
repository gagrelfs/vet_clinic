# Veterinary Clinic (Topic 08) - Object-oriented Programming Practice

Desktop application for a small veterinary clinic: owners, animals (dogs, cats, birds), visits and vaccinations,
with role-based login, search/filtering, reports and event notifications.

Technology stack **B**: Java 21 - Swing - SQLite - JDBC - JUnit 5 (build tool: Maven).

## Run

Requirements: JDK 21 and Maven 3.9+.

```bash
mvn test                      # run the 67 unit tests
mvn package                   # builds target/vet-clinic-1.0.0.jar (all dependencies inside)
java -jar target/vet-clinic-1.0.0.jar --demo
```

* `--demo` fills an **empty** database with sample owners, animals, visits and vaccinations (use it for the first start / demonstration).
* The database file is created automatically: `data/vetclinic.db` (or pass another path as the first argument).
* Without Maven: `mvn exec:java -Dexec.args="--demo"` also works from the sources.

## Accounts (created on the first start)

| User name   | Password       | Role          | Can do                                                         |
|-------------|----------------|---------------|----------------------------------------------------------------|
| `admin`     | `admin123`     | Administrator | everything, including deleting records and all reports         |
| `vet`       | `vet123`       | Veterinarian  | animals, visits, vaccinations, reports                         |
| `vet2`      | `vet123`       | Veterinarian  | same as `vet` (second doctor, used for scheduling conflicts)   |
| `reception` | `reception123` | Receptionist  | owners, animals, scheduling visits; no vaccinations/reports    |

Passwords are stored as PBKDF2-HMAC-SHA256 hashes with a random salt (never in plain text). Change the defaults before real use.

## Architecture

```
ui          Swing screens and dialogs (no SQL, no business rules)
service     business rules, permission checks, events      (AuthService, VisitService, ...)
repository  interfaces (Repository<T>, AnimalRepository ...)   <- dependency inversion
repository.sqlite   JDBC implementations (the only place with SQL)
model       Animal -> Dog / Cat / Bird, Owner, Visit, Vaccination, User, Role
event       EventBus, VaccinationDueEvent, VisitStatusChangedEvent
exception   ClinicException -> Validation / DataAccess / Authentication / AccessDenied / InvalidVisit
```

`AppContext` is the composition root: the only class that knows the concrete SQLite repositories.

## Where the course requirements are

| Requirement                              | Implementation                                                                                         |
|------------------------------------------|--------------------------------------------------------------------------------------------------------|
| 4-5 database tables                      | `users`, `owners`, `animals`, `visits`, `vaccinations` (`repository/sqlite/Database.java`)             |
| Hierarchy of 3+ classes                  | `Animal` -> `Dog`, `Cat`, `Bird`                                                                       |
| Programming interface                    | `Repository<T>` and its specialisations; used by every service                                        |
| 4 dialog forms                           | `LoginDialog`, `OwnerDialog`, `AnimalDialog`, `VisitDialog`, `VaccinationDialog`                       |
| CRUD, search, filtering                  | every tab: add / edit / delete, text search, species / status / date / "due soon" filters             |
| Report                                   | Reports tab: revenue per veterinarian (+CSV export), vaccinations to repeat, animals by species        |
| Input validation, error handling         | validation in model setters, `Parsers`, services; exceptions shown by `Dialogs`                        |
| Events                                   | `EventBus`: vaccination reminders and visit status changes appear in the status bar                    |
| Roles and login                          | `Role`, `Permission`, `Session`, `AuthService`                                                         |
| Tests (JUnit 5)                          | `src/test/java` - boundary dates, invalid input, polymorphic pricing, database failures, permissions   |
