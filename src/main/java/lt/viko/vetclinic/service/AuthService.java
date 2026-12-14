package lt.viko.vetclinic.service;

import lt.viko.vetclinic.exception.AuthenticationException;
import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.User;
import lt.viko.vetclinic.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class AuthService {
    private final UserRepository users;
    private final Session session;

    public AuthService(UserRepository users, Session session) {
        this.users = users;
        this.session = session;
    }

    /**
     * Creates the default accounts when the users table is empty. This is how login credentials
     * are "generated" on the first start (see the user manual).
     */
    public void seedDefaultUsers() {
        if (!users.findAll().isEmpty()) {
            return;
        }
        createUser("admin", "admin123", "System Administrator", Role.ADMIN);
        createUser("vet", "vet123", "Dr. Jonas Petrauskas", Role.VET);
        createUser("vet2", "vet123", "Dr. Ona Kazlauskaite", Role.VET);
        createUser("reception", "reception123", "Rasa Receptionist", Role.RECEPTIONIST);
    }

    public User createUser(String username, String password, String fullName, Role role) {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(password.toCharArray(), salt);
        return users.save(new User(0, username, hash, salt, fullName, role));
    }

    /** Checks the credentials and starts the session. The same message is used for both failure causes on purpose. */
    public User login(String username, char[] password) {
        Optional<User> found = username == null ? Optional.empty() : users.findByUsername(username.trim());
        if (found.isEmpty() || !PasswordHasher.matches(password, found.get().getSalt(), found.get().getPasswordHash())) {
            throw new AuthenticationException("Wrong user name or password.");
        }
        session.start(found.get());
        return found.get();
    }

    public void logout() {
        session.end();
    }

    public List<User> listVets() {
        return users.findByRole(Role.VET);
    }
}
