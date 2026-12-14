package lt.viko.vetclinic.exception;

/** Thrown when user input or an object state violates a business rule (logical error). */
public class ValidationException extends ClinicException {
    public ValidationException(String message) {
        super(message);
    }
}
