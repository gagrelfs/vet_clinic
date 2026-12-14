package lt.viko.vetclinic.model;

import java.util.EnumSet;
import java.util.Set;

/** User role together with the permissions it grants. */
public enum Role {
    ADMIN("Administrator", EnumSet.allOf(Permission.class)),
    VET("Veterinarian", EnumSet.of(Permission.MANAGE_ANIMALS, Permission.MANAGE_VISITS,
            Permission.MANAGE_VACCINATIONS, Permission.VIEW_REPORTS)),
    RECEPTIONIST("Receptionist", EnumSet.of(Permission.MANAGE_OWNERS, Permission.MANAGE_ANIMALS,
            Permission.MANAGE_VISITS));

    private final String label;
    private final Set<Permission> permissions;

    Role(String label, Set<Permission> permissions) {
        this.label = label;
        this.permissions = permissions;
    }

    public boolean can(Permission permission) {
        return permissions.contains(permission);
    }

    @Override
    public String toString() {
        return label;
    }
}
