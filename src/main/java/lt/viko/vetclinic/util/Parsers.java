package lt.viko.vetclinic.util;

import lt.viko.vetclinic.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Converts text typed in forms into typed values with user-friendly error messages. */
public final class Parsers {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Parsers() {
    }

    public static LocalDate date(String text, String field) {
        try {
            return LocalDate.parse(text == null ? "" : text.trim(), DATE);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " must be a date in the format yyyy-MM-dd.");
        }
    }

    public static LocalDateTime dateTime(String text, String field) {
        try {
            return LocalDateTime.parse(text == null ? "" : text.trim(), DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " must be in the format yyyy-MM-dd HH:mm.");
        }
    }

    public static double number(String text, String field) {
        try {
            return Double.parseDouble((text == null ? "" : text.trim()).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
    }

    public static BigDecimal money(String text, String field) {
        return BigDecimal.valueOf(number(text, field)).setScale(2, RoundingMode.HALF_UP);
    }
}
