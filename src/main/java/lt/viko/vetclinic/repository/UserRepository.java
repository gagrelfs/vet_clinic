package lt.viko.vetclinic.repository;

import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends Repository<User> {
    Optional<User> findByUsername(String username);

    List<User> findByRole(Role role);
}
