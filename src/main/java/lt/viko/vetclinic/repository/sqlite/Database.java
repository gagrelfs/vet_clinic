package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.exception.DataAccessException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/** Opens SQLite connections (one per operation) and creates the schema. */
public class Database {
    private static final List<String> SCHEMA = List.of(
            """
            CREATE TABLE IF NOT EXISTS users (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                username      TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                salt          TEXT NOT NULL,
                full_name     TEXT NOT NULL,
                role          TEXT NOT NULL CHECK (role IN ('ADMIN','VET','RECEPTIONIST'))
            )""",
            """
            CREATE TABLE IF NOT EXISTS owners (
                id        INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT NOT NULL,
                phone     TEXT NOT NULL,
                email     TEXT,
                address   TEXT
            )""",
            """
            CREATE TABLE IF NOT EXISTS animals (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                species    TEXT NOT NULL CHECK (species IN ('DOG','CAT','BIRD')),
                name       TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                weight_kg  REAL NOT NULL CHECK (weight_kg > 0),
                microchip  TEXT UNIQUE,
                owner_id   INTEGER NOT NULL REFERENCES owners(id) ON DELETE RESTRICT
            )""",
            """
            CREATE TABLE IF NOT EXISTS visits (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                animal_id  INTEGER NOT NULL REFERENCES animals(id) ON DELETE CASCADE,
                vet_id     INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
                visit_time TEXT NOT NULL,
                reason     TEXT NOT NULL,
                diagnosis  TEXT,
                price      REAL NOT NULL CHECK (price >= 0),
                status     TEXT NOT NULL CHECK (status IN ('SCHEDULED','COMPLETED','CANCELLED'))
            )""",
            """
            CREATE TABLE IF NOT EXISTS vaccinations (
                id           INTEGER PRIMARY KEY AUTOINCREMENT,
                animal_id    INTEGER NOT NULL REFERENCES animals(id) ON DELETE CASCADE,
                vet_id       INTEGER NOT NULL REFERENCES users(id) ON DELETE RESTRICT,
                vaccine_name TEXT NOT NULL,
                date_given   TEXT NOT NULL,
                next_due     TEXT NOT NULL,
                UNIQUE (animal_id, vaccine_name, date_given)
            )""",
            "CREATE INDEX IF NOT EXISTS idx_animals_owner ON animals(owner_id)",
            "CREATE INDEX IF NOT EXISTS idx_visits_animal ON visits(animal_id)",
            "CREATE INDEX IF NOT EXISTS idx_visits_time ON visits(visit_time)",
            "CREATE INDEX IF NOT EXISTS idx_vacc_animal ON vaccinations(animal_id)"
    );

    private final String url;

    public Database(Path file) {
        Path absolute = file.toAbsolutePath();
        try {
            if (absolute.getParent() != null) {
                Files.createDirectories(absolute.getParent());
            }
        } catch (IOException e) {
            throw new DataAccessException("Cannot create the database folder: " + absolute.getParent(), e);
        }
        this.url = "jdbc:sqlite:" + absolute;
    }

    /** Opens a new connection with foreign key checks enabled (SQLite disables them by default). */
    public Connection open() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }
        return connection;
    }

    public void initSchema() {
        try (Connection connection = open(); Statement statement = connection.createStatement()) {
            for (String sql : SCHEMA) {
                statement.execute(sql);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Cannot create the database schema.", e);
        }
    }
}
