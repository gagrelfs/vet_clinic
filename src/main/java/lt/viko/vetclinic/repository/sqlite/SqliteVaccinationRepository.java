package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.model.Vaccination;
import lt.viko.vetclinic.repository.VaccinationRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteVaccinationRepository extends JdbcSupport implements VaccinationRepository {
    private static final String SELECT = """
            SELECT v.*, a.name AS animal_name, u.full_name AS vet_name
            FROM vaccinations v
            JOIN animals a ON a.id = v.animal_id
            JOIN users u ON u.id = v.vet_id""";

    public SqliteVaccinationRepository(Database database) {
        super(database);
    }

    @Override
    public Vaccination save(Vaccination vaccination) {
        return execute(connection -> {
            if (vaccination.getId() == 0) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO vaccinations(animal_id, vet_id, vaccine_name, date_given, next_due) VALUES (?,?,?,?,?)")) {
                    fill(ps, vaccination);
                    ps.executeUpdate();
                }
                vaccination.setId(lastInsertId(connection));
            } else {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE vaccinations SET animal_id=?, vet_id=?, vaccine_name=?, date_given=?, next_due=? WHERE id=?")) {
                    fill(ps, vaccination);
                    ps.setInt(6, vaccination.getId());
                    requireUpdated(ps.executeUpdate(), "Vaccination");
                }
            }
            return vaccination;
        });
    }

    private static void fill(PreparedStatement ps, Vaccination v) throws SQLException {
        ps.setInt(1, v.getAnimalId());
        ps.setInt(2, v.getVetId());
        ps.setString(3, v.getVaccineName());
        ps.setString(4, v.getDateGiven().toString());
        ps.setString(5, v.getNextDue().toString());
    }

    @Override
    public void delete(int id) {
        execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM vaccinations WHERE id=?")) {
                ps.setInt(1, id);
                requireUpdated(ps.executeUpdate(), "Vaccination");
            }
            return null;
        });
    }

    @Override
    public Optional<Vaccination> findById(int id) {
        return queryList(SELECT + " WHERE v.id = ?", List.of(id)).stream().findFirst();
    }

    @Override
    public List<Vaccination> findAll() {
        return search("", null);
    }

    @Override
    public List<Vaccination> findByAnimal(int animalId) {
        return queryList(SELECT + " WHERE v.animal_id = ? ORDER BY v.date_given DESC", List.of(animalId));
    }

    @Override
    public List<Vaccination> search(String text, LocalDate dueUntil) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (!isBlank(text)) {
            sql.append(" AND (a.name LIKE ? ESCAPE '\\' OR v.vaccine_name LIKE ? ESCAPE '\\')");
            String pattern = like(text);
            params.add(pattern);
            params.add(pattern);
        }
        if (dueUntil != null) {
            // only the latest dose of each vaccine matters for reminders
            sql.append(" AND v.next_due <= ? AND NOT EXISTS (SELECT 1 FROM vaccinations v2 "
                    + "WHERE v2.animal_id = v.animal_id AND v2.vaccine_name = v.vaccine_name "
                    + "AND v2.date_given > v.date_given)");
            params.add(dueUntil.toString());
        }
        sql.append(" ORDER BY v.next_due");
        return queryList(sql.toString(), params);
    }

    private List<Vaccination> queryList(String sql, List<Object> params) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<Vaccination> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                    return result;
                }
            }
        });
    }

    private static Vaccination map(ResultSet rs) throws SQLException {
        Vaccination v = new Vaccination(rs.getInt("id"), rs.getInt("animal_id"), rs.getInt("vet_id"),
                rs.getString("vaccine_name"), LocalDate.parse(rs.getString("date_given")),
                LocalDate.parse(rs.getString("next_due")));
        v.setAnimalName(rs.getString("animal_name"));
        v.setVetName(rs.getString("vet_name"));
        return v;
    }
}
