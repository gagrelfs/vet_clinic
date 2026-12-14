package lt.viko.vetclinic.service;

import lt.viko.vetclinic.exception.AccessDeniedException;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.User;

/** Holds the signed-in user and answers "may this user do X?". */
public class Session {
    private User user;

    public void start(User user) {
        this.user = user;
    }

    public void end() {
        this.user = null;
    }

    public User getUser() {
        return user;
    }

    public boolean isActive() {
        return user != null;
    }

    public boolean can(Permission permission) {
        return user != null && user.getRole().can(permission);
    }

    /** Throws {@link AccessDeniedException} unless the current user has the permission. */
    public void require(Permission permission) {
        if (!can(permission)) {
            String who = user == null ? "Nobody is signed in" : "Role '" + user.getRole() + "' is not allowed";
            throw new AccessDeniedException(who + " to perform this operation (" + permission + ").");
        }
    }
}
