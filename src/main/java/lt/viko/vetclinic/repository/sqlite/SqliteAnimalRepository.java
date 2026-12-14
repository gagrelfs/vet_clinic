package lt.viko.vetclinic.repository.sqlite;

import lt.viko.vetclinic.model.Animal;
import lt.viko.vetclinic.model.AnimalFactory;
import lt.viko.vetclinic.model.Species;
import lt.viko.vetclinic.repository.AnimalRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SqliteAnimalRepository extends JdbcSupport implements AnimalRepository {
    private static final String SELECT =
            "SELECT a.*, o.full_name AS owner_name FROM animals a JOIN owners o ON o.id = a.owner_id";

    public SqliteAnimalRepository(Database database) {
        super(database);
    }

    @Override
    public Animal save(Animal animal) {
        return execute(connection -> {
            if (animal.getId() == 0) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO animals(species, name, birth_date, weight_kg, microchip, owner_id) VALUES (?,?,?,?,?,?)")) {
                    ps.setString(1, animal.getSpecies().name());
                    ps.setString(2, animal.getName());
                    ps.setString(3, animal.getBirthDate().toString());
                    ps.setDouble(4, animal.getWeightKg());
                    ps.setString(5, animal.getMicrochip());
                    ps.setInt(6, animal.getOwnerId());
                    ps.executeUpdate();
                }
                animal.setId(lastInsertId(connection));
            } else {
                try (PreparedStatement ps = connection.prepareStatement(
                        "UPDATE animals SET name=?, birth_date=?, weight_kg=?, microchip=?, owner_id=? WHERE id=?")) {
                    ps.setString(1, animal.getName());
                    ps.setString(2, animal.getBirthDate().toString());
                    ps.setDouble(3, animal.getWeightKg());
                    ps.setString(4, animal.getMicrochip());
                    ps.setInt(5, animal.getOwnerId());
                    ps.setInt(6, animal.getId());
                    requireUpdated(ps.executeUpdate(), "Animal");
                }
            }
            return animal;
        });
    }

    @Override
    public void delete(int id) {
        execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM animals WHERE id=?")) {
                ps.setInt(1, id);
                requireUpdated(ps.executeUpdate(), "Animal");
            }
            return null;
        });
    }

    @Override
    public Optional<Animal> findById(int id) {
        return queryOne(SELECT + " WHERE a.id = ?", List.of(id));
    }

    @Override
    public Optional<Animal> findByMicrochip(String microchip) {
        return queryOne(SELECT + " WHERE a.microchip = ?", List.of(microchip));
    }

    @Override
    public List<Animal> findAll() {
        return search("", null);
    }

    @Override
    public List<Animal> findByOwner(int ownerId) {
        return queryList(SELECT + " WHERE a.owner_id = ? ORDER BY a.name", List.of(ownerId));
    }

    @Override
    public List<Animal> search(String text, Species species) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (!isBlank(text)) {
            sql.append(" AND (a.name LIKE ? ESCAPE '\\' OR a.microchip LIKE ? ESCAPE '\\' OR o.full_name LIKE ? ESCAPE '\\')");
            String pattern = like(text);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (species != null) {
            sql.append(" AND a.species = ?");
            params.add(species.name());
        }
        sql.append(" ORDER BY a.name");
        return queryList(sql.toString(), params);
    }

    private Optional<Animal> queryOne(String sql, List<Object> params) {
        List<Animal> list = queryList(sql, params);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    private List<Animal> queryList(String sql, List<Object> params) {
        return execute(connection -> {
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<Animal> result = new ArrayList<>();
                    while (rs.next()) {
                        result.add(map(rs));
                    }
                    return result;
                }
            }
        });
    }

    private static Animal map(ResultSet rs) throws SQLException {
        Animal animal = AnimalFactory.create(Species.valueOf(rs.getString("species")), rs.getInt("id"),
                rs.getString("name"), LocalDate.parse(rs.getString("birth_date")), rs.getDouble("weight_kg"),
                rs.getString("microchip"), rs.getInt("owner_id"));
        animal.setOwnerName(rs.getString("owner_name"));
        return animal;
    }
}
