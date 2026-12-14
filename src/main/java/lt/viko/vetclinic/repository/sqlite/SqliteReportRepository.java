package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.repository.ReportRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class SqliteReportRepository extends JdbcSupport implements ReportRepository {
    public SqliteReportRepository(Database database) {
        super(database);
    }

    @Override
    public List<RevenueRow> revenueByVet(LocalDate from, LocalDate to) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("""
                    SELECT u.full_name AS vet_name, COUNT(*) AS cnt, COALESCE(SUM(v.price), 0) AS total
                    FROM visits v JOIN users u ON u.id = v.vet_id
                    WHERE v.status = 'COMPLETED'
                      AND substr(v.visit_time, 1, 10) >= ? AND substr(v.visit_time, 1, 10) <= ?
                    GROUP BY u.id, u.full_name
                    ORDER BY total DESC""")) {
                ps.setString(1, from.toString());
                ps.setString(2, to.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    List<RevenueRow> rows = new ArrayList<>();
                    while (rs.next()) {
                        rows.add(new RevenueRow(rs.getString("vet_name"), rs.getInt("cnt"),
                                BigDecimal.valueOf(rs.getDouble("total")).setScale(2, RoundingMode.HALF_UP)));
                    }
                    return rows;
                }
            }
        });
    }

    @Override
    public Map<Species, Integer> countAnimalsBySpecies() {
        return execute(connection -> {
            Map<Species, Integer> result = new EnumMap<>(Species.class);
            for (Species species : Species.values()) {
                result.put(species, 0);
            }
            try (Statement st = connection.createStatement();
                 ResultSet rs = st.executeQuery("SELECT species, COUNT(*) AS cnt FROM animals GROUP BY species")) {
                while (rs.next()) {
                    result.put(Species.valueOf(rs.getString("species")), rs.getInt("cnt"));
                }
            }
            return result;
        });
    }
}
