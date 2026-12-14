package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.model.Owner;
import lt.viko.vetclinic.repository.OwnerRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteOwnerRepository extends JdbcSupport implements OwnerRepository {
    public SqliteOwnerRepository(Database database) {
        super(database);
    }

    @Override
    public Owner save(Owner owner) {
        return execute(connection -> {
            if (owner.getId() == 0) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO owners(full_name, phone, email, address) VALUES (?,?,?,?)")) {
                    ps.setString(1, owner.getFullName());
                    ps.setString(2, owner.getPhone());
                    ps.setString(3, owner.getEmail());
                    ps.setString(4, owner.getAddress());
                    ps.executeUpdate();
                }
                owner.setId(lastInsertId(connection));
            } else {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE owners SET full_name=?, phone=?, email=?, address=? WHERE id=?")) {
                    ps.setString(1, owner.getFullName());
                    ps.setString(2, owner.getPhone());
                    ps.setString(3, owner.getEmail());
                    ps.setString(4, owner.getAddress());
                    ps.setInt(5, owner.getId());
                    requireUpdated(ps.executeUpdate(), "Owner");
                }
            }
            return owner;
        });
    }

    @Override
    public void delete(int id) {
        execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM owners WHERE id=?")) {
                ps.setInt(1, id);
                requireUpdated(ps.executeUpdate(), "Owner");
            }
            return null;
        });
    }

    @Override
    public Optional<Owner> findById(int id) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("SELECT * FROM owners WHERE id=?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(map(rs)) : Optional.empty();
                }
            }
        });
    }

    @Override
    public List<Owner> findAll() {
        return search("");
    }

    @Override
    public List<Owner> search(String text) {
        return execute(connection -> {
            String sql = "SELECT * FROM owners";
            List<Object> params = new ArrayList<>();
            if (!isBlank(text)) {
                sql += " WHERE full_name LIKE ? ESCAPE '\\' OR phone LIKE ? ESCAPE '\\' OR email LIKE ? ESCAPE '\\'";
                String pattern = like(text);
                params.add(pattern);
                params.add(pattern);
                params.add(pattern);
            }
            sql += " ORDER BY full_name";
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<Owner> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                    return result;
                }
            }
        });
    }

    private static Owner map(ResultSet rs) throws SQLException {
        return new Owner(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                rs.getString("email"), rs.getString("address"));
    }
}
