package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.model.Visit;
import lt.viko.vetclinic.model.VisitStatus;
import lt.viko.vetclinic.repository.VisitRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteVisitRepository extends JdbcSupport implements VisitRepository {
    private static final String SELECT = """
            SELECT v.*, a.name AS animal_name, u.full_name AS vet_name
            FROM visits v
            JOIN animals a ON a.id = v.animal_id
            JOIN users u ON u.id = v.vet_id""";

    public SqliteVisitRepository(Database database) {
        super(database);
    }

    @Override
    public Visit save(Visit visit) {
        return execute(connection -> {
            if (visit.getId() == 0) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO visits(animal_id, vet_id, visit_time, reason, diagnosis, price, status) VALUES (?,?,?,?,?,?,?)")) {
                    fill(ps, visit);
                    ps.executeUpdate();
                }
                visit.setId(lastInsertId(connection));
            } else {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE visits SET animal_id=?, vet_id=?, visit_time=?, reason=?, diagnosis=?, price=?, status=? WHERE id=?")) {
                    fill(ps, visit);
                    ps.setInt(8, visit.getId());
                    requireUpdated(ps.executeUpdate(), "Visit");
                }
            }
            return visit;
        });
    }

    private static void fill(PreparedStatement ps, Visit visit) throws SQLException {
        ps.setInt(1, visit.getAnimalId());
        ps.setInt(2, visit.getVetId());
        ps.setString(3, visit.getVisitTime().toString());
        ps.setString(4, visit.getReason());
        ps.setString(5, visit.getDiagnosis());
        ps.setDouble(6, visit.getPrice().doubleValue());
        ps.setString(7, visit.getStatus().name());
    }

    @Override
    public void delete(int id) {
        execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM visits WHERE id=?")) {
                ps.setInt(1, id);
                requireUpdated(ps.executeUpdate(), "Visit");
            }
            return null;
        });
    }

    @Override
    public Optional<Visit> findById(int id) {
        return queryList(SELECT + " WHERE v.id = ?", List.of(id)).stream().findFirst();
    }

    @Override
    public List<Visit> findAll() {
        return search("", null, null, null);
    }

    @Override
    public List<Visit> search(String text, VisitStatus status, LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (!isBlank(text)) {
            sql.append(" AND (a.name LIKE ? ESCAPE '\\' OR u.full_name LIKE ? ESCAPE '\\' OR v.reason LIKE ? ESCAPE '\\')");
            String pattern = like(text);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (status != null) {
            sql.append(" AND v.status = ?");
            params.add(status.name());
        }
        if (from != null) {
            sql.append(" AND substr(v.visit_time, 1, 10) >= ?");
            params.add(from.toString());
        }
        if (to != null) {
            sql.append(" AND substr(v.visit_time, 1, 10) <= ?");
            params.add(to.toString());
        }
        sql.append(" ORDER BY v.visit_time DESC");
        return queryList(sql.toString(), params);
    }

    @Override
    public boolean isVetBusy(int vetId, LocalDateTime time, int minutes, int excludeVisitId) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT COUNT(*) FROM visits WHERE vet_id = ? AND status = 'SCHEDULED' AND id <> ? "
                            + "AND visit_time > ? AND visit_time < ?")) {
                ps.setInt(1, vetId);
                ps.setInt(2, excludeVisitId);
                ps.setString(3, time.minusMinutes(minutes).toString());
                ps.setString(4, time.plusMinutes(minutes).toString());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getInt(1) > 0;
                }
            }
        });
    }

    private List<Visit> queryList(String sql, List<Object> params) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<Visit> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                    return result;
                }
            }
        });
    }

    private static Visit map(ResultSet rs) throws SQLException {
        Visit visit = new Visit(rs.getInt("id"), rs.getInt("animal_id"), rs.getInt("vet_id"),
                LocalDateTime.parse(rs.getString("visit_time")), rs.getString("reason"), rs.getString("diagnosis"),
                BigDecimal.valueOf(rs.getDouble("price")).setScale(2, RoundingMode.HALF_UP),
                VisitStatus.valueOf(rs.getString("status")));
        visit.setAnimalName(rs.getString("animal_name"));
        visit.setVetName(rs.getString("vet_name"));
        return visit;
    }
}
