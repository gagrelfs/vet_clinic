package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.repository.UserRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteUserRepository extends JdbcSupport implements UserRepository {
    public SqliteUserRepository(Database database) {
        super(database);
    }

    @Override
    public User save(User user) {
        return execute(connection -> {
            if (user.getId() == 0) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO users(username, password_hash, salt, full_name, role) VALUES (?,?,?,?,?)")) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getPasswordHash());
                    ps.setString(3, user.getSalt());
                    ps.setString(4, user.getFullName());
                    ps.setString(5, user.getRole().name());
                    ps.executeUpdate();
                }
                user.setId(lastInsertId(connection));
            } else {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE users SET username=?, password_hash=?, salt=?, full_name=?, role=? WHERE id=?")) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getPasswordHash());
                    ps.setString(3, user.getSalt());
                    ps.setString(4, user.getFullName());
                    ps.setString(5, user.getRole().name());
                    ps.setInt(6, user.getId());
                    requireUpdated(ps.executeUpdate(), "User");
                }
            }
            return user;
        });
    }

    @Override
    public void delete(int id) {
        execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM users WHERE id=?")) {
                ps.setInt(1, id);
                requireUpdated(ps.executeUpdate(), "User");
            }
            return null;
        });
    }

    @Override
    public Optional<User> findById(int id) {
        return queryList("SELECT * FROM users WHERE id=?", List.of(id)).stream().findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return queryList("SELECT * FROM users WHERE username=?", List.of(username)).stream().findFirst();
    }

    @Override
    public List<User> findByRole(Role role) {
        return queryList("SELECT * FROM users WHERE role=? ORDER BY full_name", List.of(role.name()));
    }

    @Override
    public List<User> findAll() {
        return queryList("SELECT * FROM users ORDER BY full_name", List.of());
    }

    private List<User> queryList(String sql, List<Object> params) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<User> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                    return result;
                }
            }
        });
    }

    private static User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("salt"), rs.getString("full_name"), Role.valueOf(rs.getString("role")));
    }
}
