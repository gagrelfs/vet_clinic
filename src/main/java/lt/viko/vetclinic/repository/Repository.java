package lt.viko.vetclinic.repository;

import java.util.List;
import java.util.Optional;

/**
 * Abstraction of persistent storage (Dependency Inversion): services depend on this
 * interface, not on JDBC or SQLite.
 */
public interface Repository<T> {
    /** Inserts the entity when its id is 0, otherwise updates it. Returns the saved entity with its id. */
    T save(T entity);

    void delete(int id);

    Optional<T> findById(int id);

    List<T> findAll();
}
