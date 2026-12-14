package lt.viko.vetclinic.model;

import lt.viko.vetclinic.util.Validator;

/** Application user (staff member) who can sign in. Veterinarians are users with {@link Role#VET}. */
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String salt;
    private String fullName;
    private Role role;

    public User(int id, String username, String passwordHash, String salt, String fullName, Role role) {
        this.id = id;
        this.username = Validator.requireText(username, "User name", 30);
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.fullName = Validator.requireText(fullName, "Full name", 100);
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getSalt() {
        return salt;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    @Override
    public String toString() {
        return fullName;
    }
}
