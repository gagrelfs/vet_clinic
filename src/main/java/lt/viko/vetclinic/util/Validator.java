package lt.viko.vetclinic.util;

import lt.viko.vetclinic.exception.ValidationException;

import java.time.LocalDate;
import java.util.regex.Pattern;

/** Reusable input checks. Every method returns the cleaned value or throws {@link ValidationException}. */
public final class Validator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9 ()-]{6,20}$");

    private Validator() {
    }

    public static String requireText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " must not be empty.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(field + " must be at most " + maxLength + " characters.");
        }
        return trimmed;
    }

    /** Returns null for blank input, otherwise the same as {@link #requireText}. */
    public static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return requireText(value, field, maxLength);
    }

    public static double requirePositive(double value, String field) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0) {
            throw new ValidationException(field + " must be a positive number.");
        }
        return value;
    }

    public static LocalDate requireNotFuture(LocalDate date, String field) {
        if (date == null) {
            throw new ValidationException(field + " is required.");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException(field + " must not be in the future.");
        }
        return date;
    }

    public static String requireEmail(String value) {
        String text = optionalText(value, "E-mail", 100);
        if (text != null && !EMAIL.matcher(text).matches()) {
            throw new ValidationException("E-mail address is not valid: " + text);
        }
        return text;
    }

    public static String requirePhone(String value) {
        String text = requireText(value, "Phone", 20);
        if (!PHONE.matcher(text).matches()) {
            throw new ValidationException("Phone number is not valid: " + text);
        }
        return text;
    }
}
