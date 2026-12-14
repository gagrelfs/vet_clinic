package lt.viko.vetclinic.service;

import lt.viko.vetclinic.TestFixture;
import lt.viko.vetclinic.exception.AccessDeniedException;
import lt.viko.vetclinic.exception.AuthenticationException;
import lt.viko.vetclinic.model.Permission;
import lt.viko.vetclinic.model.Role;
import lt.viko.vetclinic.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {
    @TempDir
    Path tempDir;
    TestFixture fx;

    @BeforeEach
    void setUp() {
        fx = new TestFixture(tempDir);
        fx.ctx.session.end();
    }

    @Test
    void defaultUsersAreSeededOnce() {
        assertEquals(4, fx.ctx.userRepository.findAll().size());
        fx.ctx.auth.seedDefaultUsers();
        assertEquals(4, fx.ctx.userRepository.findAll().size());
    }

    @Test
    void loginWithCorrectPasswordStartsSession() {
        User user = fx.ctx.auth.login("vet", "vet123".toCharArray());
        assertEquals(Role.VET, user.getRole());
        assertTrue(fx.ctx.session.isActive());
    }

    @Test
    void wrongPasswordAndUnknownUserGiveTheSameError() {
        AuthenticationException wrongPassword = assertThrows(AuthenticationException.class,
                () -> fx.ctx.auth.login("vet", "nope".toCharArray()));
        AuthenticationException unknownUser = assertThrows(AuthenticationException.class,
                () -> fx.ctx.auth.login("ghost", "vet123".toCharArray()));
        assertEquals(wrongPassword.getMessage(), unknownUser.getMessage());
        assertFalse(fx.ctx.session.isActive());
    }

    @Test
    void passwordsAreStoredHashedWithPerUserSalt() {
        User first = fx.ctx.userRepository.findByUsername("vet").orElseThrow();
        User second = fx.ctx.userRepository.findByUsername("vet2").orElseThrow();
        assertNotEquals("vet123", first.getPasswordHash());
        // same password, different salt -> different hash
        assertNotEquals(first.getSalt(), second.getSalt());
        assertNotEquals(first.getPasswordHash(), second.getPasswordHash());
    }

    @Test
    void operationsRequireSignIn() {
        assertThrows(AccessDeniedException.class, () -> fx.ctx.session.require(Permission.MANAGE_OWNERS));
    }

    @Test
    void receptionistCannotDeleteOrRecordVaccinations() {
        fx.ctx.auth.login("reception", "reception123".toCharArray());
        assertThrows(AccessDeniedException.class, () -> fx.ctx.session.require(Permission.DELETE_RECORDS));
        assertThrows(AccessDeniedException.class, () -> fx.ctx.session.require(Permission.MANAGE_VACCINATIONS));
        fx.ctx.session.require(Permission.MANAGE_OWNERS);
    }

    @Test
    void listVetsReturnsOnlyVeterinarians() {
        assertEquals(2, fx.ctx.auth.listVets().size());
        assertTrue(fx.ctx.auth.listVets().stream().allMatch(TestFixture::isVet));
    }
}
