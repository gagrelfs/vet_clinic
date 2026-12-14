package lt.viko.vetclinic.model;

import lt.viko.vetclinic.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationTest {
    @ParameterizedTest
    @ValueSource(strings = {"plainaddress", "a@b", "@example.com", "a b@example.com"})
    void ownerRejectsInvalidEmail(String email) {
        assertThrows(ValidationException.class, () -> new Owner(0, "Jonas", "+370 600 00000", email, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "12", "++370", ""})
    void ownerRejectsInvalidPhone(String phone) {
        assertThrows(ValidationException.class, () -> new Owner(0, "Jonas", phone, null, null));
    }

    @Test
    void ownerAcceptsValidData() {
        assertDoesNotThrow(() -> new Owner(0, "Jonas", "+370 600 00000", "jonas@example.com", "Vilnius"));
        assertDoesNotThrow(() -> new Owner(0, "Jonas", "861234567", "", ""));
    }

    @Test
    void visitRejectsNegativePrice() {
        assertThrows(ValidationException.class, () -> new Visit(0, 1, 1, LocalDateTime.now(), "Check",
                null, new BigDecimal("-1"), VisitStatus.SCHEDULED));
    }

    @Test
    void vaccinationRejectsFutureDateAndInvertedDates() {
        LocalDate today = LocalDate.now();
        assertThrows(ValidationException.class,
                () -> new Vaccination(0, 1, 1, "Rabies", today.plusDays(1), today.plusDays(366)));
        assertThrows(ValidationException.class,
                () -> new Vaccination(0, 1, 1, "Rabies", today, today.minusDays(1)));
    }

    @Test
    void vaccinationDaysUntilDueIsNegativeWhenOverdue() {
        LocalDate today = LocalDate.of(2026, 6, 1);
        Vaccination overdue = new Vaccination(0, 1, 1, "Rabies", LocalDate.of(2025, 1, 1), LocalDate.of(2026, 5, 30));
        Vaccination dueToday = new Vaccination(0, 1, 1, "Rabies", LocalDate.of(2025, 1, 1), today);
        org.junit.jupiter.api.Assertions.assertEquals(-2, overdue.daysUntilDue(today));
        org.junit.jupiter.api.Assertions.assertEquals(0, dueToday.daysUntilDue(today));
    }

    @Test
    void rolesHaveExpectedPermissions() {
        org.junit.jupiter.api.Assertions.assertTrue(Role.ADMIN.can(Permission.DELETE_RECORDS));
        org.junit.jupiter.api.Assertions.assertTrue(Role.VET.can(Permission.MANAGE_VACCINATIONS));
        org.junit.jupiter.api.Assertions.assertFalse(Role.VET.can(Permission.MANAGE_OWNERS));
        org.junit.jupiter.api.Assertions.assertFalse(Role.RECEPTIONIST.can(Permission.MANAGE_VACCINATIONS));
        org.junit.jupiter.api.Assertions.assertFalse(Role.RECEPTIONIST.can(Permission.VIEW_REPORTS));
    }
}
