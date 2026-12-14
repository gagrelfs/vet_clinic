package lt.viko.vetclinic.exception;

/** Base class of all application exceptions that carry a message suitable for showing to the user. */
public class ClinicException extends RuntimeException {
    public ClinicException(String message) {
        super(message);
    }

    public ClinicException(String message, Throwable cause) {
        super(message, cause);
    }
}
